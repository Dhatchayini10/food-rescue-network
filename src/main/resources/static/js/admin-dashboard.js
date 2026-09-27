const user = JSON.parse(sessionStorage.getItem('user'));
if (!user || user.role !== 'ADMIN') {
    window.location.href = 'login.html';
}

document.getElementById('userName').textContent = user.name;
document.getElementById('navUserName').textContent = user.name;

document.getElementById('logoutBtn').addEventListener('click', function () {
    sessionStorage.removeItem('user');
    window.location.href = 'login.html';
});

let allUsers = [], allNgos = [], allDonations = [], allDeliveries = [], allFeedback = [];
let currentTab = 'donors';

const tabTitles = {
    donors: 'Donors', ngos: 'NGOs', volunteers: 'Volunteers',
    donations: 'Donations', deliveries: 'Deliveries', feedback: 'Feedback'
};

async function loadAll() {
    try {
        const [usersRes, ngosRes, donationsRes, deliveriesRes, feedbackRes] = await Promise.all([
            fetch('/api/users'),
            fetch('/api/ngos'),
            fetch('/api/donations'),
            fetch('/api/deliveries'),
            fetch('/api/feedback')
        ]);
        allUsers = await usersRes.json();
        allNgos = await ngosRes.json();
        allDonations = await donationsRes.json();
        allDeliveries = await deliveriesRes.json();
        allFeedback = await feedbackRes.json();

        renderSummary();
        renderTab();
    } catch (err) {
        document.getElementById('tabContent').innerHTML = '<p class="error">Could not load admin data.</p>';
    }
}

function renderSummary() {
    const donorCount = allUsers.filter(u => u.role === 'DONOR').length;
    const ngoCount = allUsers.filter(u => u.role === 'NGO').length;
    const volunteerCount = allUsers.filter(u => u.role === 'VOLUNTEER').length;
    const activeDeliveries = allDeliveries.filter(d => d.status === 'ASSIGNED' || d.status === 'IN_TRANSIT').length;

    document.getElementById('summaryStats').innerHTML = `
        <div class="stat-pill"><span class="stat-number">${donorCount}</span><span class="stat-label">Donors</span></div>
        <div class="stat-pill"><span class="stat-number">${ngoCount}</span><span class="stat-label">NGOs</span></div>
        <div class="stat-pill"><span class="stat-number">${volunteerCount}</span><span class="stat-label">Volunteers</span></div>
        <div class="stat-pill"><span class="stat-number">${activeDeliveries}</span><span class="stat-label">Active Deliveries</span></div>
    `;
}

document.getElementById('adminTabs').addEventListener('click', function (e) {
    if (!e.target.classList.contains('tab')) return;
    document.querySelectorAll('#adminTabs .tab').forEach(t => t.classList.remove('active'));
    e.target.classList.add('active');
    currentTab = e.target.dataset.tab;
    document.getElementById('panelTitle').textContent = tabTitles[currentTab];
    renderTab();
});

function renderTab() {
    const contentEl = document.getElementById('tabContent');

    if (currentTab === 'donors' || currentTab === 'volunteers') {
        const role = currentTab === 'donors' ? 'DONOR' : 'VOLUNTEER';
        const users = allUsers.filter(u => u.role === role);
        contentEl.innerHTML = users.length === 0
            ? `<p>No ${tabTitles[currentTab].toLowerCase()} registered yet.</p>`
            : users.map(u => `
                <div class="donation-item">
                    <strong>${u.name}</strong>
                    <br>${u.email} &middot; ${u.phone || 'No phone'}
                    <br>Joined: ${u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '-'}
                </div>
            `).join('');
    }

    else if (currentTab === 'ngos') {
        contentEl.innerHTML = allNgos.length === 0
            ? '<p>No NGOs registered yet.</p>'
            : allNgos.map(ngo => `
                <div class="donation-item">
                    <strong>${ngo.organizationName}</strong>
                    <br>Contact: ${ngo.user.name} (${ngo.user.email})
                    <br>Address: ${ngo.address || 'Not provided'}
                    <br>Status:
                    <span class="${ngo.verified ? 'status-picked_up' : 'status-claimed'}">
                        ${ngo.verified ? 'Verified' : 'Pending Verification'}
                    </span>
                    ${!ngo.verified ? `<div class="assign-row"><button onclick="verifyNgo(${ngo.ngoId})">Verify This NGO</button></div>` : ''}
                </div>
            `).join('');
    }

    else if (currentTab === 'donations') {
        contentEl.innerHTML = allDonations.length === 0
            ? '<p>No donations yet.</p>'
            : allDonations.map(d => `
                <div class="donation-item">
                    <strong>${d.foodName}</strong> - ${d.quantity} ${d.unit}
                    <br>Donor: ${d.donor.name || 'Unknown'}
                    <br>Status: <span class="status-${d.status.toLowerCase()}">${d.status}</span>
                </div>
            `).join('');
    }

    else if (currentTab === 'deliveries') {
        contentEl.innerHTML = allDeliveries.length === 0
            ? '<p>No deliveries yet.</p>'
            : allDeliveries.map(d => `
                <div class="donation-item">
                    <strong>${d.donation.foodName}</strong> - ${d.donation.quantity} ${d.donation.unit}
                    <br>NGO: ${d.ngo.organizationName}
                    <br>Volunteer: ${d.volunteer ? d.volunteer.user.name : 'Not assigned yet'}
                    <br>Status: <span class="status-${d.status.toLowerCase()}">${d.status}</span>
                </div>
            `).join('');
    }

    else if (currentTab === 'feedback') {
        contentEl.innerHTML = allFeedback.length === 0
            ? '<p>No feedback submitted yet.</p>'
            : allFeedback.map(f => `
                <div class="donation-item">
                    <strong>${'⭐'.repeat(f.rating)}</strong>
                    <br>${f.comments || 'No comments'}
                    <br>Delivery: ${f.delivery.donation.foodName}
                </div>
            `).join('');
    }
}

async function verifyNgo(ngoId) {
    try {
        const res = await fetch(`/api/ngos/${ngoId}/verify`, { method: 'PUT' });
        if (res.ok) {
            loadAll();
        } else {
            alert('Could not verify this NGO.');
        }
    } catch (err) {
        alert('Could not connect to the server.');
    }
}

loadAll();