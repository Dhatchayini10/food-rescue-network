document.getElementById('registerForm').addEventListener('submit', async function(e) {
  e.preventDefault();

  const data = {
    name: document.getElementById('name').value,
    email: document.getElementById('email').value,
    password: document.getElementById('password').value,
    role: document.getElementById('role').value,
    phone: document.getElementById('phone').value
  };

  const messageEl = document.getElementById('message');
  messageEl.textContent = '';
  messageEl.className = '';

  try {
    const response = await fetch('/api/users/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });

    const result = await response.json();

    if (response.ok) {
      messageEl.textContent = 'Registration successful! Redirecting to login...';
      messageEl.className = 'success';
      setTimeout(() => window.location.href = 'login.html', 1500);
    } else {
      messageEl.textContent = result.error || 'Registration failed.';
      messageEl.className = 'error';
    }
  } catch (err) {
    messageEl.textContent = 'Could not connect to server.';
    messageEl.className = 'error';
  }
});