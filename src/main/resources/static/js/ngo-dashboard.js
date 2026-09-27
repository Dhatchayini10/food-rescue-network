const user = JSON.parse(sessionStorage.getItem('user'));

if (!user || user.role !== 'NGO') {
    window.location.href = 'login.html';
}


// Display user name

document.getElementById('userName').textContent = user.name;
document.getElementById('navUserName').textContent = user.name;


// Logout

document.getElementById('logoutBtn').addEventListener('click', function () {

    sessionStorage.removeItem('user');

    window.location.href = 'login.html';

});


let ngoId = null;


// Initialize dashboard

async function init() {

    try {

        const response = await fetch(`/api/ngos/user/${user.userId}`);

        if (!response.ok) {

            document.getElementById('availableList').innerHTML =
                '<p class="error">No NGO profile found for this account.</p>';

            return;
        }


        const ngo = await response.json();

        ngoId = ngo.ngoId;


        // Verification message

        if (ngo.verified) {

            document.getElementById('verifiedNote').textContent =
                'Your organization is verified.';

        } else {

            document.getElementById('verifiedNote').textContent =
                'Your organization is pending verification.';

        }


        loadAvailableDonations();

        loadDeliveries();

    } catch (error) {

        console.error(error);

        document.getElementById('availableList').innerHTML =
            '<p class="error">Could not connect to the server.</p>';

    }

}


// Load available donations

async function loadAvailableDonations() {

    const listEl = document.getElementById('availableList');

    try {

        const response = await fetch('/api/donations/available');

        const donations = await response.json();


        document.getElementById('statAvailable').textContent =
            donations.length;


        if (donations.length === 0) {

            listEl.innerHTML =
                '<p>No donations available right now.</p>';

            return;
        }


        listEl.innerHTML = donations.map(donation => `

            <div class="donation-item">

                <strong>${donation.foodName}</strong>

                <br>

                Quantity:
                ${donation.quantity}
                ${donation.unit}

                <br>

                Pickup:
                ${donation.pickupAddress}

                <br>

                Expiry:
                ${formatDate(donation.expiryTime)}

                <br>

                <button
                    class="claim-btn"
                    data-id="${donation.donationId}">
                    Claim Donation
                </button>

            </div>

        `).join('');


        document.querySelectorAll('.claim-btn').forEach(button => {

            button.addEventListener('click', function () {

                claimDonation(this.dataset.id);

            });

        });


    } catch (error) {

        console.error(error);

        listEl.innerHTML =
            '<p class="error">Could not load donations.</p>';

    }

}


// Claim donation

async function claimDonation(donationId) {

    try {

        const response = await fetch('/api/deliveries', {

            method: 'POST',

            headers: {
                'Content-Type': 'application/json'
            },

            body: JSON.stringify({

                donationId: parseInt(donationId),

                ngoId: ngoId

            })

        });


        const data = await response.json();


        if (response.ok) {

            alert('Donation claimed successfully!');

            loadAvailableDonations();

            loadDeliveries();

        } else {

            alert(
                data.error ||
                'Could not claim this donation.'
            );

        }

    } catch (error) {

        alert('Could not connect to the server.');

    }

}


// Load NGO deliveries

async function loadDeliveries() {

    const listEl = document.getElementById('deliveriesList');

    try {

        const response =
            await fetch(`/api/deliveries/ngo/${ngoId}`);

        const deliveries = await response.json();


        let claimed = 0;
        let delivered = 0;


        deliveries.forEach(delivery => {

            if (
                delivery.status === 'ASSIGNED' ||
                delivery.status === 'IN_TRANSIT'
            ) {

                claimed++;

            }

            if (delivery.status === 'DELIVERED') {

                delivered++;

            }

        });


        document.getElementById('statClaimed').textContent =
            claimed;

        document.getElementById('statDelivered').textContent =
            delivered;


        if (deliveries.length === 0) {

            listEl.innerHTML =
                '<p>You have not claimed any donations yet.</p>';

            return;

        }


        // Get available volunteers

        const volunteerResponse =
            await fetch('/api/volunteers/available');

        const volunteers =
            await volunteerResponse.json();


        const volunteerOptions = volunteers.map(volunteer => `

            <option value="${volunteer.volunteerId}">
                ${volunteer.user?.name || 'Volunteer'}
                (${volunteer.vehicleType || 'No vehicle'})
            </option>

        `).join('');


        listEl.innerHTML = deliveries.map(delivery => `

            <div class="donation-item">

                <strong>
                    ${delivery.donation.foodName}
                </strong>

                <br>

                Quantity:
                ${delivery.donation.quantity}
                ${delivery.donation.unit}

                <br>

                Status:

                <span class="status-${delivery.status.toLowerCase()}">
                    ${delivery.status}
                </span>

                ${
                    delivery.volunteer
                    ?
                    `
                    <br>
                    Volunteer:
                    ${delivery.volunteer.user?.name || 'Assigned'}
                    `
                    :
                    ''
                }


                ${
                    !delivery.volunteer &&
                    delivery.status === 'ASSIGNED'
                    ?
                    `

                    <div class="assign-row">

                        <select id="vol-${delivery.deliveryId}">

                            <option value="">
                                -- Choose volunteer --
                            </option>

                            ${volunteerOptions}

                        </select>


                        <button
                            onclick="assignVolunteer(${delivery.deliveryId})">
                            Assign
                        </button>

                    </div>

                    `
                    :
                    ''
                }

            </div>

        `).join('');


    } catch (error) {

        console.error(error);

        listEl.innerHTML =
            '<p class="error">Could not load deliveries.</p>';

    }

}


// Assign volunteer

async function assignVolunteer(deliveryId) {

    const select =
        document.getElementById(`vol-${deliveryId}`);


    const volunteerId =
        select.value;


    if (!volunteerId) {

        alert('Please choose a volunteer first.');

        return;

    }


    try {

        const response = await fetch(
            `/api/deliveries/${deliveryId}/assign-volunteer`,
            {

                method: 'PUT',

                headers: {
                    'Content-Type': 'application/json'
                },

                body: JSON.stringify({

                    volunteerId:
                        parseInt(volunteerId)

                })

            }
        );


        const data = await response.json();


        if (response.ok) {

            alert('Volunteer assigned successfully!');

            loadDeliveries();

        } else {

            alert(
                data.error ||
                'Could not assign volunteer.'
            );

        }

    } catch (error) {

        alert('Could not connect to the server.');

    }

}


// Format date

function formatDate(dateString) {

    if (!dateString) {
        return 'Not specified';
    }

    const date = new Date(dateString);

    return date.toLocaleString();

}


// Start dashboard

init();