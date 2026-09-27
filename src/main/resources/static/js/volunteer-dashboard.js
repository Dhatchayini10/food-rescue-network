const user = JSON.parse(sessionStorage.getItem('user'));
if (!user || user.role !== 'VOLUNTEER') {
    window.location.href = 'login.html';
}

document.getElementById('userName').textContent = user.name;
document.getElementById('navUserName').textContent = user.name;

document.getElementById('logoutBtn').addEventListener('click', function () {
    sessionStorage.removeItem('user');
    window.location.href = 'login.html';
});

let volunteerId = null;

async function init() {
    try {
        const res = await fetch(`/api/volunteers/user/${user.userId}`);
        if (!res.ok) {
            document.getElementById('deliveriesList').innerHTML =
                '<p class="error">No volunteer profile found for this account. Contact an admin.</p>';
            return;
        }
        const volunteer = await res.json();
        volunteerId = volunteer.volunteerId;
        document.getElementById('currentStatus').textContent = volunteer.availabilityStatus;

        loadDeliveries();
    } catch (err) {
        console.error(err);
    }
}

document.querySelectorAll('.availability-buttons button').forEach(btn => {
    btn.addEventListener('click', async () => {
        const status = btn.dataset.status;
        try {
            const res = await fetch(`/api/volunteers/${volunteerId}/availability`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ status })
            });
            if (res.ok) {
                document.getElementById('currentStatus').textContent = status;
            } else {
                alert('Could not update availability.');
            }
        } catch (err) {
            alert('Could not connect to the server.');
        }
    });
});

async function loadDeliveries() {
    const listEl = document.getElementById('deliveriesList');
    try {
        const res = await fetch(`/api/deliveries/volunteer/${volunteerId}`);
        const deliveries = await res.json();

        if (deliveries.length === 0) {
            listEl.innerHTML = '<p>No deliveries assigned to you yet.</p>';
            return;
        }

        listEl.innerHTML = deliveries.map(d => `
            <div class="donation-item">
                <strong>${d.donation.foodName}</strong> - ${d.donation.quantity} ${d.donation.unit}
                <br>Pickup: ${d.donation.pickupAddress}
                <br>NGO: ${d.ngo.organizationName}
                <br>Status: <span class="status-${d.status.toLowerCase()}">${d.status}</span>
                <div class="assign-row">
                    ${d.status === 'ASSIGNED' ? `<button onclick="startTransit(${d.deliveryId})">Start Transit</button>` : ''}
                    ${d.status === 'IN_TRANSIT' ? `<button onclick="completeDelivery(${d.deliveryId})">Mark Delivered</button>` : ''}
                </div>
            </div>
        `).join('');
    } catch (err) {
        listEl.innerHTML = '<p class="error">Could not load deliveries.</p>';
    }
}

async function startTransit(deliveryId) {
    try {
        const res = await fetch(`/api/deliveries/${deliveryId}/start-transit`, { method: 'PUT' });
        if (res.ok) {
            loadDeliveries();
        } else {
            alert('Could not start transit.');
        }
    } catch (err) {
        alert('Could not connect to the server.');
    }
}

async function completeDelivery(deliveryId) {
    try {
        const res = await fetch(`/api/deliveries/${deliveryId}/complete`, { method: 'PUT' });
        if (res.ok) {
            loadDeliveries();
            init(); // refresh availability status since backend auto-frees the volunteer
        } else {
            alert('Could not complete delivery.');
        }
    } catch (err) {
        alert('Could not connect to the server.');
    }
}

init();