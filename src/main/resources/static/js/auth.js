 
function showAuthAlert(elementId, message, isError) {
    const el = document.getElementById(elementId);
    if (!el) return;

    el.textContent = message;
    el.className = "alert show " + (isError ? "alert-error" : "alert-success");
}

async function postJson(url, payload) {
    const response = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });

    const body = await response.json().catch(() => ({}));

    if (!response.ok || body.success === false) {
        throw new Error(body.message || "Request failed.");
    }

    return body;
}

document.addEventListener("DOMContentLoaded", () => {

    // LOGIN WITH EMAIL
    const loginForm = document.getElementById("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            try {
                const email = document.getElementById("email");
                const password = document.getElementById("password");
                const rememberMe = document.getElementById("rememberMe");

                if (!email || !password || !rememberMe) {
                    throw new Error("Login form fields are missing.");
                }

                await postJson("/api/auth/login", {
                    email: email.value.trim(),
                    password: password.value,
                    rememberMe: rememberMe.checked
                });

                window.location.href = "/dashboard";

            } catch (err) {
                showAuthAlert("loginAlert", err.message, true);
            }
        });
    }

    // FORGOT PASSWORD TOGGLE
    const toggleForgotBtn = document.getElementById("toggleForgotBtn");
    const forgotPanel = document.getElementById("forgotPanel");

    if (toggleForgotBtn && forgotPanel) {
        toggleForgotBtn.addEventListener("click", (e) => {
            e.preventDefault();
            forgotPanel.classList.toggle("hidden");
        });
    }

    // FORGOT PASSWORD WITH EMAIL
    const forgotForm = document.getElementById("forgotForm");

    if (forgotForm) {
        forgotForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            try {
                const email = document.getElementById("forgotEmail");
                const newPassword = document.getElementById("forgotNewPassword");
                const confirmPassword = document.getElementById("forgotConfirmPassword");

                if (!email || !newPassword || !confirmPassword) {
                    throw new Error("Forgot-password form fields are missing.");
                }

                const res = await postJson("/api/auth/forgot-password", {
                    email: email.value.trim(),
                    newPassword: newPassword.value,
                    confirmNewPassword: confirmPassword.value
                });

                showAuthAlert("forgotAlert", res.message, false);
                forgotForm.reset();

            } catch (err) {
                showAuthAlert("forgotAlert", err.message, true);
            }
        });
    }

    // REGISTRATION WITH EMAIL
    const registerForm = document.getElementById("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            try {
                const fullName = document.getElementById("fullName");
                const email = document.getElementById("email");
                const password = document.getElementById("regPassword");
                const confirmPassword = document.getElementById("confirmPassword");

                if (!fullName || !email || !password || !confirmPassword) {
                    throw new Error("Registration form fields are missing.");
                }

                const res = await postJson("/api/auth/register", {
                    fullName: fullName.value.trim(),
                    email: email.value.trim(),
                    password: password.value,
                    confirmPassword: confirmPassword.value
                });

                showAuthAlert(
                    "registerAlert",
                    (res.message || "Registration successful.") + " Redirecting to login...",
                    false
                );

                setTimeout(() => {
                    window.location.href = "/login";
                }, 1200);

            } catch (err) {
                showAuthAlert("registerAlert", err.message, true);
            }
        });
    }
});
