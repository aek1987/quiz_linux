async function redirectIfSessionExists() {
  const token = localStorage.getItem("jwt");
  if (!token) return;

  try {
    const response = await fetch("/api/v3/session/verify", {
      method: "POST",
      credentials: "same-origin",
      headers: { Authorization: "Bearer " + token }
    });
    if (response.ok) {
      const userInfo = await response.json().catch(() => ({}));
      localStorage.setItem("userInfo", JSON.stringify(userInfo));
      setSessionCookie(token);
      clearLearnSpaceSession();
      window.location.replace(getPostLoginPath(userInfo));
      return;
    }
  } catch (error) {
    console.warn("Could not verify the saved session:", error);
  }

  localStorage.removeItem("jwt");
  localStorage.removeItem("userInfo");
  clearSessionCookie();
}

function setSessionCookie(token) {
  document.cookie = "brg-rend-token=" + encodeURIComponent(token) + "; Path=/; SameSite=Lax";
}

function clearSessionCookie() {
  document.cookie = "brg-rend-token=; Path=/; Max-Age=0; SameSite=Lax";
}

function clearLearnSpaceSession() {
  localStorage.removeItem("learnspace-user-v1");
  localStorage.removeItem("learnspace-student-token");
  sessionStorage.removeItem("learnspace-admin-token");
}

function getPostLoginPath(userInfo = {}) {
  const requestedPath = new URLSearchParams(window.location.search).get("next");
  if (requestedPath && requestedPath.startsWith("/") && !requestedPath.startsWith("//")) return requestedPath;
  return (userInfo.authorities || []).includes("ROLE_ADMIN") ? "/admin/dashboard" : "/home";
}

redirectIfSessionExists();

document.querySelector("form")?.addEventListener("submit", async function (event) {
  event.preventDefault();
  const form = event.currentTarget;
  const submit = form.querySelector("button[type='submit']");
  const credentials = {
    username: form.querySelector("input[name='username']").value.trim(),
    password: form.querySelector("input[name='password']").value
  };

  if (submit) { submit.disabled = true; submit.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Connexion…'; }
  try {
    const response = await fetch("/api/v3/session/demo-login", {
      method: "POST",
      credentials: "same-origin",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(credentials)
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok || !result.token) {
      throw new Error(result.detail || result.message || "Identifiant ou mot de passe invalide.");
    }

    localStorage.setItem("jwt", result.token);
    localStorage.setItem("userInfo", JSON.stringify(result.userInfo || {}));
    setSessionCookie(result.token);
    clearLearnSpaceSession();
    window.location.assign(getPostLoginPath(result.userInfo));
  } catch (error) {
    let message = form.querySelector("[data-login-error]");
    if (!message) {
      message = document.createElement("div");
      message.dataset.loginError = "true";
      message.className = "alert alert-danger mt-3 mb-0 py-2";
      message.setAttribute("role", "alert");
      form.appendChild(message);
    }
    message.textContent = error.message || "Connexion au serveur impossible. Réessayez.";
  } finally {
    if (submit) { submit.disabled = false; submit.innerHTML = '<i class="fas fa-sign-in-alt mr-2"></i>Se connecter'; }
  }
});
