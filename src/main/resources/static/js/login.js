document.getElementById('loginForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const messageEl = document.getElementById('message');

    messageEl.textContent = '';
    messageEl.className = '';

    try {
        const response = await fetch('/api/users/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            // Save user info so other pages know who's logged in
            sessionStorage.setItem('user', JSON.stringify(data));

            messageEl.textContent = 'Login successful! Redirecting...';
            messageEl.className = 'success';

            // Redirect based on role
            setTimeout(() => {
                if (data.role === 'DONOR') {
                    window.location.href = 'donor-dashboard.html';
                } else if (data.role === 'NGO') {
                    window.location.href = 'ngo-dashboard.html';
                } else if (data.role === 'VOLUNTEER') {
                    window.location.href = 'volunteer-dashboard.html';
                } else if (data.role === 'ADMIN') {
                    window.location.href = 'admin-dashboard.html';
                }
            }, 1000);
        } else {
            messageEl.textContent = data.error || 'Login failed. Please try again.';
            messageEl.className = 'error';
        }
    } catch (err) {
        messageEl.textContent = 'Could not connect to the server.';
        messageEl.className = 'error';
    }
});