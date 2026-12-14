import { initializeApp } from
    "https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js";

import { getAuth, signInAnonymously } from
    "https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js";

// Firebase web configuration
const firebaseConfig = {
    apiKey: "AIzaSyCqpnApSJ-VjLT9ZhdV6aulJIYhsMTszHo",
    authDomain: "wic9-325f0.firebaseapp.com",
    projectId: "wic9-325f0",
    storageBucket: "wic9-325f0.firebasestorage.app",
    messagingSenderId: "168045062312",
    appId: "1:168045062312:web:f33f24efd0abbf2bb93a9d"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const auth = getAuth(app);

// Authenticate anonymously on page load
const authReady = (async () => {
    await auth.authStateReady();

    if (auth.currentUser) {
        return auth.currentUser;
    }

    const credential = await signInAnonymously(auth);
    return credential.user;
})();

// Temporary backend URL for local testing
const API_BASE_URL = "https://wic9-backend.onrender.com";

// Send authenticated requests to the backend
export async function apiRequest(path, options = {}) {
    const user = await authReady;
    const token = await user.getIdToken();

    const headers = new Headers(options.headers);
    headers.set("Authorization", `Bearer ${token}`);

    if (options.body) {
        headers.set("Content-Type", "application/json");
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        headers
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));

        throw new Error(
            error.error || `Request failed: ${response.status}`
        );
    }

    return response.json();
}
