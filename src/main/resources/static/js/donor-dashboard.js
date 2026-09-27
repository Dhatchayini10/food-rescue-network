// Guard: redirect to login if not logged in, or wrong role
const user = JSON.parse(sessionStorage.getItem('user'));
if (!user || user.role !== 'DONOR') {
    window.location.href = 'login.html';
}

document.getElementById('userName').textContent = user.name;
document.getElementById('navUserName').textContent = user.name;

document.getElementById('logoutBtn').addEventListener('click', function () {
    sessionStorage.removeItem('user');
    window.location.href = 'login.html';
});

let allDonations = [];
let currentFilter = 'ALL';

const statusIcons = {
    AVAILABLE: '🟢',
    CLAIMED: '🧡',
    PICKED_UP: '✅',
    EXPIRED: '⚪'
};

function renderList() {
    const listEl = document.getElementById('donationsList');
    const filtered = currentFilter === 'ALL'
        ? allDonations
        : allDonations.filter(d => d.status === currentFilter);

    if (filtered.length === 0) {
        listEl.innerHTML = `
            <div class="empty-state">
                <svg width="56" height="56" viewBox="0 0 24 24" fill="none">
                    <path d="M4 10h16l-1.5 9a2 2 0 0 1-2 1.7H7.5a2 2 0 0 1-2-1.7L4 10z" stroke="#c9c1b3" stroke-width="1.5"/>
                    <path d="M8 10V7a4 4 0 0 1 8 0v3" stroke="#c9c1b3" stroke-width="1.5"/>
                </svg>
                <p>No donations to show here yet.</p>
            </div>`;
        return;
    }

    listEl.innerHTML = filtered.map(d => `
        <div class="donation-item status-border-${d.status.toLowerCase()}">
            <div class="donation-item-head">
                <strong>${d.foodName}</strong>
                <span class="status-tag status-${d.status.toLowerCase()}">${statusIcons[d.status] || ''} ${d.status.replace('_', ' ')}</span>
            </div>
            <div class="donation-item-details">
                ${d.quantity} ${d.unit} &middot; ${d.pickupAddress}
            </div>
        </div>
    `).join('');
}

document.getElementById('filterTabs').addEventListener('click', function (e) {
    if (!e.target.classList.contains('tab')) return;
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    e.target.classList.add('active');
    currentFilter = e.target.dataset.filter;
    renderList();
});

async function loadDonations() {
    const listEl = document.getElementById('donationsList');
    try {
        const response = await fetch(`/api/donations/donor/${user.userId}`);
        allDonations = await response.json();

        document.getElementById('statTotal').textContent = allDonations.length;
        document.getElementById('statAvailable').textContent =
            allDonations.filter(d => d.status === 'AVAILABLE' || d.status === 'CLAIMED').length;
        document.getElementById('statCompleted').textContent =
            allDonations.filter(d => d.status === 'PICKED_UP').length;

        renderList();
    } catch (err) {
        listEl.innerHTML = '<p class="error">Could not load donations.</p>';
    }
}

document.getElementById('donationForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const foodName = document.getElementById('foodName').value;
    const quantity = document.getElementById('quantity').value;
    const unit = document.getElementById('unit').value;
    const expiryTime = document.getElementById('expiryTime').value;
    const pickupAddress = document.getElementById('pickupAddress').value;
    const messageEl = document.getElementById('formMessage');

    try {
        const response = await fetch('/api/donations', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                donor: { userId: user.userId },
                foodName,
                quantity: parseFloat(quantity),
                unit,
                expiryTime,
                pickupAddress
            })
        });

        const data = await response.json();

        if (response.ok) {
            messageEl.textContent = 'Donation submitted successfully!';
            messageEl.className = 'success';
            document.getElementById('donationForm').reset();
            loadDonations();
        } else {
            messageEl.textContent = data.error || 'Failed to submit donation.';
            messageEl.className = 'error';
        }
    } catch (err) {
        messageEl.textContent = 'Could not connect to the server.';
        messageEl.className = 'error';
    }
});

loadDonations();