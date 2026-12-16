(function () {
  'use strict';

  const api = '/api/rendement/ai/translations/resolve';
  const languages = new Set(['fr', 'en', 'ar']);
  const textState = new WeakMap();
  const attributeState = new WeakMap();
  let currentLanguage = localStorage.getItem('codLanguage') || 'fr';
  if (!languages.has(currentLanguage)) currentLanguage = 'fr';
  let generation = 0;
  let scanScheduled = false;

  function loadStyle() {
    if (document.querySelector('link[data-app-language-style]')) return;
    const link = document.createElement('link');
    link.rel = 'stylesheet';
    link.href = '/css/app-language.css?v=20261029-language-select-style';
    link.dataset.appLanguageStyle = 'true';
    document.head.appendChild(link);
  }

  function makeSelector() {
    let selector = document.querySelector('[data-cod-language-select]');
    if (selector) return selector;

    const wrapper = document.createElement('label');
    wrapper.className = 'cod-language-switcher cod-language-switcher-floating';
    wrapper.dataset.noI18n = 'true';
    wrapper.innerHTML = '<span data-language-label>Language</span><select data-cod-language-select aria-label="Application language"><option value="fr">Français</option><option value="en">English</option><option value="ar">العربية</option></select>';
    const appbar = document.querySelector('.cod-appbar');
    const dashboardActions = document.querySelector('.dashboard-header-actions');
    const topbarActions = document.querySelector('.ai-v2-topbar-actions');
    if (appbar) appbar.appendChild(wrapper);
    else if (dashboardActions) dashboardActions.prepend(wrapper);
    else if (topbarActions) topbarActions.prepend(wrapper);
    else document.body.appendChild(wrapper);
    return wrapper.querySelector('[data-cod-language-select]');
  }

  function directionFor(language) {
    return language === 'ar' ? 'rtl' : 'ltr';
  }

  function updateSelectorLanguage(language) {
    const labels = { fr: 'Langue', en: 'Language', ar: 'اللغة' };
    document.querySelectorAll('[data-language-label]').forEach((label) => { label.textContent = labels[language]; });
    document.querySelectorAll('[data-cod-language-select]').forEach((select) => {
      select.value = language;
      const accessibleLabel = { fr: 'Langue de l’application', en: 'Application language', ar: 'لغة التطبيق' }[language];
      if (select.getAttribute('aria-label') !== accessibleLabel) select.setAttribute('aria-label', accessibleLabel);
    });
  }

  function isLabelCandidate(value) {
    const text = String(value || '').trim();
    return text.length <= 500 && /\p{L}/u.test(text)
      && !/^\d+\s*[·•]\s*/u.test(text)
      && !/[.!?…](?:["'»)]?\s*)$/u.test(text)
      && text.split(/\s+/u).length <= 14
      && !/^[\s\d.,:%+\-−/\u00a0\u2009\u202f]+(?:[\s\u00a0\u2009\u202f]*\p{L}{1,12})?$/u.test(text)
      && !/^\s*\d{4}-\d{2}-\d{2}\s*[•·]\s*[\d\s.,]+\p{L}{1,12}\s*$/u.test(text);
  }

  function applyPageLanguage(language) {
    currentLanguage = languages.has(language) ? language : 'fr';
    const direction = directionFor(currentLanguage);
    document.documentElement.lang = currentLanguage;
    document.documentElement.dir = direction;
    if (document.body) {
      document.body.lang = currentLanguage;
      document.body.dir = direction;
    }
    updateSelectorLanguage(currentLanguage);
    document.dispatchEvent(new CustomEvent('cod:language-change', { detail: { language: currentLanguage } }));
    translateDocument(currentLanguage);
  }

  function shouldSkip(element) {
    if (!element || !(element instanceof Element)) return true;
    return !!element.closest('script,style,noscript,code,pre,textarea,[contenteditable="true"],[data-no-i18n],#aiAssistant,#aiMessages,[aria-live="polite"],.ai-message,.ai-message-content,.ai-message-text,[data-chat-response],.chat-response,.bot-response,.ai-v2-topbar');
  }

  function sourceForText(node) {
    let state = textState.get(node);
    if (!state) {
      state = { source: node.nodeValue, rendered: node.nodeValue };
      textState.set(node, state);
    } else if (node.nodeValue !== state.rendered) {
      state.source = node.nodeValue;
      state.rendered = node.nodeValue;
    }
    return state;
  }

  function sourceForAttribute(element, name) {
    let state = attributeState.get(element);
    if (!state) {
      state = {};
      attributeState.set(element, state);
    }
    if (!state[name]) state[name] = { source: element.getAttribute(name), rendered: element.getAttribute(name) };
    else if (element.getAttribute(name) !== state[name].rendered) {
      state[name].source = element.getAttribute(name);
      state[name].rendered = element.getAttribute(name);
    }
    return state[name];
  }

  function sourceEntries() {
    const entries = [];
    const unique = new Set();
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    let node;
    while ((node = walker.nextNode())) {
      if (!node.nodeValue || !node.nodeValue.trim() || shouldSkip(node.parentElement)) continue;
      const state = sourceForText(node);
      const source = state.source.trim();
      if (isLabelCandidate(source) && !unique.has(source)) {
        unique.add(source);
        entries.push({ kind: 'text', node, state, source, leading: state.source.match(/^\s*/)?.[0] || '', trailing: state.source.match(/\s*$/)?.[0] || '' });
      }
    }
    document.querySelectorAll('input[placeholder],button[title],a[title],[aria-label],img[alt]').forEach((element) => {
      if (shouldSkip(element)) return;
      ['placeholder', 'title', 'aria-label', 'alt'].forEach((name) => {
        if (!element.hasAttribute(name)) return;
        const state = sourceForAttribute(element, name);
        const source = (state.source || '').trim();
        if (isLabelCandidate(source) && !unique.has(source)) {
          unique.add(source);
          entries.push({ kind: 'attribute', element, name, state, source });
        }
      });
    });
    return entries;
  }

  async function resolveBatch(labels, language) {
    const token = localStorage.getItem('jwt');
    const response = await fetch(api, {
      method: 'POST',
      credentials: 'same-origin',
      headers: Object.assign({ 'Content-Type': 'application/json' }, token ? { Authorization: 'Bearer ' + token } : {}),
      body: JSON.stringify({ language, labels })
    });
    if (!response.ok) throw new Error('Translation lookup failed: ' + response.status);
    const records = await response.json();
    const result = new Map();
    records.forEach((record) => {
      const translated = language === 'ar' ? record.labelAr : language === 'en' ? record.labelEn : record.labelFr;
      result.set(String(record.labelFr).toLowerCase(), translated || record.labelFr);
    });
    return result;
  }

  async function translateDocument(language) {
    const version = ++generation;
    const entries = sourceEntries();
    const labels = [...new Set(entries.map((entry) => entry.source))];
    for (let index = 0; index < labels.length; index += 250) {
      let translations;
      try { translations = await resolveBatch(labels.slice(index, index + 250), language); }
      catch (_) { return; }
      if (version !== generation || language !== currentLanguage) return;
      entries.filter((entry) => labels.slice(index, index + 250).includes(entry.source)).forEach((entry) => {
        const translated = translations.get(entry.source.toLowerCase()) || entry.source;
        applyTranslation(entry, translated);
      });
    }
  }

  function applyTranslation(entry, translated) {
    if (entry.kind === 'text') {
      if (!entry.node.isConnected || entry.node.nodeValue !== entry.state.rendered) return;
      const value = entry.state.source.trim();
      entry.state.rendered = entry.state.source === value ? translated : entry.leading + translated + entry.trailing;
      if (entry.node.nodeValue !== entry.state.rendered) entry.node.nodeValue = entry.state.rendered;
    } else {
      if (!entry.element.isConnected || entry.element.getAttribute(entry.name) !== entry.state.rendered) return;
      entry.state.rendered = translated;
      if (entry.element.getAttribute(entry.name) !== translated) entry.element.setAttribute(entry.name, translated);
    }
  }

  function scheduleScan() {
    if (scanScheduled) return;
    scanScheduled = true;
    window.requestAnimationFrame(() => {
      scanScheduled = false;
      translateDocument(currentLanguage);
    });
  }

  function init() {
    if (document.body?.classList.contains('ai-assistant-v2-page')) {
      document.documentElement.lang = 'fr';
      document.documentElement.dir = 'ltr';
      document.body.lang = 'fr';
      document.body.dir = 'ltr';
      return;
    }
    loadStyle();
    makeSelector();
    document.addEventListener('change', (event) => {
      const selector = event.target.closest('[data-cod-language-select]');
      if (!selector) return;
      const language = languages.has(selector.value) ? selector.value : 'fr';
      localStorage.setItem('codLanguage', language);
      applyPageLanguage(language);
    });
    window.addEventListener('storage', (event) => {
      if (event.key === 'codLanguage' && languages.has(event.newValue)) applyPageLanguage(event.newValue);
    });
    applyPageLanguage(currentLanguage);
    new MutationObserver((records) => {
      const hasPageChange = records.some((record) => {
        if (record.type === 'childList') {
          const target = record.target.nodeType === Node.ELEMENT_NODE ? record.target : record.target.parentElement;
          return !target?.closest('[data-no-i18n]');
        }
        if (record.type === 'characterData') return textState.get(record.target)?.rendered !== record.target.nodeValue;
        if (record.target.closest('[data-no-i18n]')) return false;
        const state = attributeState.get(record.target)?.[record.attributeName];
        return !state || state.rendered !== record.target.getAttribute(record.attributeName);
      });
      if (hasPageChange) {
        updateSelectorLanguage(currentLanguage);
        scheduleScan();
      }
    }).observe(document.body, { childList: true, characterData: true, subtree: true, attributes: true, attributeFilter: ['placeholder', 'title', 'aria-label', 'alt'] });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init, { once: true });
  else init();
})();
