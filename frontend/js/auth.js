
const API_URL = "https://smart-expense-tracker-production-133daf8a.up.railway.app/api/auth";

// Helper function to display messages
function showMessage(message, color) {
    const messageElement = document.getElementById("message");

    if (messageElement) {
        messageElement.textContent = message;
        messageElement.style.color = color;
    }
}

// Helper function to read API responses
async function readResponse(response) {
    const text = await response.text();

    try {
        return text ? JSON.parse(text) : {};
    } catch {
        return { message: text };
    }
}


// =====================================
// REGISTRATION
// =====================================

const registerForm = document.getElementById("registerForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        showMessage("Registering...", "blue");

        try {

            const response = await fetch(`${API_URL}/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name: name,
                    email: email,
                    password: password
                })
            });

            const data = await readResponse(response);

            if (!response.ok) {
                throw new Error(data.message || "Registration failed!");
            }

            showMessage("Registration successful! Redirecting to login...", "green");

            setTimeout(function () {
                window.location.href = "login.html";
            }, 1500);

        } catch (error) {

            console.error("Registration Error:", error);
            showMessage(error.message || "Unable to connect to server.", "red");

        }

    });

}


// =====================================
// LOGIN
// =====================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        showMessage("Logging in...", "blue");

        try {

            const response = await fetch(`${API_URL}/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            });

            const data = await readResponse(response);

            if (!response.ok) {
                throw new Error(data.message || "Invalid email or password!");
            }

            // Get JWT token from backend response
            const token = data.accessToken;

            if (!token) {
                throw new Error("Login successful, but access token was not received.");
            }

            // Save JWT token in browser session storage
            sessionStorage.setItem("token", token);

            showMessage("Login successful! Redirecting...", "green");

            // Open dashboard
            setTimeout(function () {
                window.location.href = "tracker.html";
            }, 500);

        } catch (error) {

            console.error("Login Error:", error);
            showMessage(error.message || "Unable to connect to server.", "red");

        }

    });

}
