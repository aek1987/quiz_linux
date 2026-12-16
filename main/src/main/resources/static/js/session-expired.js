(function () {
  'use strict';

  let noticeShown = false;

  function isApiRequest(input) {
    const rawUrl = typeof input === 'string' ? input : input && input.url;
    if (!rawUrl) return false;
    try {
      const url = new URL(rawUrl, window.location.href);
      return url.origin === window.location.origin && url.pathname.startsWith('/api/');
    } catch (_) {
      return false;
    }
  }

  function showSessionExpiredNotice() {
    if (noticeShown || document.getElementById('codSessionExpiredNotice')) return;
    noticeShown = true;
    const language = localStorage.getItem('codLanguage') || document.documentElement.lang || 'fr';
    const text = language === 'ar'
      ? { title: 'انتهت صلاحية الجلسة', detail: 'يرجى تسجيل الدخول مجدداً لمتابعة العمل.', action: 'تسجيل الدخول' }
      : language === 'en'
        ? { title: 'Your session has expired', detail: 'Please sign in again to continue.', action: 'Sign in' }
        : { title: 'Votre session a expiré', detail: 'Veuillez vous reconnecter pour continuer.', action: 'Se reconnecter' };
    const notice = document.createElement('section');
    notice.id = 'codSessionExpiredNotice';
    notice.setAttribute('role', 'alert');
    notice.setAttribute('aria-live', 'assertive');
    notice.dir = language === 'ar' ? 'rtl' : 'ltr';
    notice.style.cssText = 'position:fixed;z-index:2147483647;top:16px;left:50%;transform:translateX(-50%);width:min(680px,calc(100vw - 32px));box-sizing:border-box;padding:16px 18px;border:1px solid #e5b85c;border-left:5px solid #c89125;border-radius:10px;background:#fffaf0;color:#243447;box-shadow:0 12px 36px rgba(17,34,51,.24);font:500 15px/1.45 system-ui,-apple-system,"Segoe UI",sans-serif;display:flex;align-items:center;justify-content:space-between;gap:16px;';
    const message = document.createElement('div');
    const title = document.createElement('strong');
    title.textContent = text.title;
    title.style.cssText = 'display:block;margin-bottom:3px;font-size:16px;';
    const detail = document.createElement('span');
    detail.textContent = text.detail;
    message.append(title, detail);
    const action = document.createElement('a');
    action.textContent = text.action;
    action.href = '/login?next=' + encodeURIComponent(window.location.pathname + window.location.search + window.location.hash);
    action.style.cssText = 'flex:none;display:inline-block;padding:9px 13px;border-radius:7px;background:#173b63;color:#fff;text-decoration:none;font-weight:700;';
    notice.append(message, action);
    document.body.appendChild(notice);
    document.dispatchEvent(new CustomEvent('cod:session-expired'));
  }

  const originalFetch = window.fetch;
  window.fetch = function (input, init) {
    return originalFetch.call(this, input, init).then(function (response) {
      if (response.status === 401 && isApiRequest(input)) showSessionExpiredNotice();
      return response;
    });
  };

  const originalOpen = XMLHttpRequest.prototype.open;
  XMLHttpRequest.prototype.open = function (method, url) {
    this.__codSessionApiRequest = isApiRequest(url);
    return originalOpen.apply(this, arguments);
  };
  const originalSend = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.send = function () {
    if (this.__codSessionApiRequest) {
      this.addEventListener('loadend', function () {
        if (this.status === 401) showSessionExpiredNotice();
      }, { once: true });
    }
    return originalSend.apply(this, arguments);
  };
})();
