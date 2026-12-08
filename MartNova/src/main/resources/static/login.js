// Spring Security sends us back here with ?error or ?logout in the address bar.
const params = new URLSearchParams(window.location.search);
const message = document.getElementById("loginMessage");

if (params.has("error")) {
  message.textContent = "Wrong username or password. Please try again.";
  message.className = "login-message error";
} else if (params.has("logout")) {
  message.textContent = "You have been logged out.";
  message.className = "login-message";
}

// Show / hide the password
const passwordInput = document.getElementById("password");
const toggleButton = document.getElementById("togglePassword");

toggleButton.addEventListener("click", () => {
  const isHidden = passwordInput.type === "password";
  passwordInput.type = isHidden ? "text" : "password";
  toggleButton.textContent = isHidden ? "Hide" : "Show";
});
