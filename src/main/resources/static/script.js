const API_BASE = 'http://localhost:8080/api';
let districtsData = [];
let toursData = [];
let map, routeLayer;

document.addEventListener('DOMContentLoaded', () => {
    fetchDistricts();
    fetchTours();
    initMap();
    checkLoginState();
});

// Check Login State
function checkLoginState() {
    const user = localStorage.getItem('currentUser');
    if(user) {
        if(user === 'admin') {
            document.getElementById('nav-login').innerHTML = `<a href="#" onclick="showSection('admin'); loadAdminPortal();">Admin</a>`;
        } else {
            document.getElementById('nav-login').innerHTML = `<a href="#" onclick="showSection('dashboard'); loadDashboard();">Dashboard</a>`;
        }
    }
}
function logout() {
    localStorage.removeItem('currentUser');
    document.getElementById('nav-login').innerHTML = `<a href="#" onclick="showSection('login')">Login</a>`;
    showSection('explore');
}

// Navigation
function showSection(sectionId) {
    document.querySelectorAll('section').forEach(sec => sec.style.display = 'none');
    document.getElementById(sectionId + '-section').style.display = 'block';
    
    if(sectionId === 'book' && map) {
        setTimeout(() => map.invalidateSize(), 100);
    }
}

// Theme Toggle
function toggleTheme() {
    const html = document.documentElement;
    if (html.getAttribute('data-theme') === 'dark') {
        html.removeAttribute('data-theme');
    } else {
        html.setAttribute('data-theme', 'dark');
    }
}

// Fetch Data
async function fetchDistricts() {
    try {
        const res = await fetch(`${API_BASE}/districts`);
        districtsData = await res.json();
        renderDistricts();
        populateDropdowns();
        renderMediaGrid();
    } catch (e) {
        console.error('Error fetching districts', e);
    }
}

async function fetchTours() {
    try {
        const res = await fetch(`${API_BASE}/tours`);
        toursData = await res.json();
        renderTours(toursData);
    } catch (e) {
        console.error('Error fetching tours', e);
    }
}

// Render Functions
function renderMediaGrid() {
    const grid = document.getElementById('dynamic-media-grid');
    grid.innerHTML = '';
    districtsData.forEach(d => {
        grid.innerHTML += `<img src="${d.imageUrl}" alt="${d.name}" title="${d.name}" onclick="openInfoModal(${d.id})" style="cursor:pointer;">`;
    });
}

function renderDistricts() {
    const grid = document.getElementById('districts-grid');
    grid.innerHTML = '';
    districtsData.forEach(d => {
        grid.innerHTML += `
            <div class="card" onclick="openInfoModal(${d.id})" style="cursor:pointer;">
                <img src="${d.imageUrl}" alt="${d.name}">
                <div class="card-content">
                    <h3>${d.name}</h3>
                    <p>${d.description}</p>
                    <small style="color:var(--primary-color);font-weight:bold;margin-top:10px;display:block;">Click to read more ↗</small>
                </div>
            </div>
        `;
    });
}

function openInfoModal(id) {
    const d = districtsData.find(x => x.id === id);
    if(!d) return;
    document.getElementById('info-title').innerText = d.name;
    document.getElementById('info-image').src = d.imageUrl;
    document.getElementById('info-desc').innerText = d.fullDescription || d.description;
    document.getElementById('info-modal').style.display = 'flex';
}
function closeInfoModal() {
    document.getElementById('info-modal').style.display = 'none';
}

function renderTours(tours) {
    const grid = document.getElementById('tours-grid');
    grid.innerHTML = '';
    tours.forEach(t => {
        grid.innerHTML += `
            <div class="card" onclick="openTourModal(${t.id})" style="cursor:pointer;">
                <img src="${t.imageUrl}" alt="${t.title}">
                <div class="card-content">
                    <h3>${t.title}</h3>
                    <p>Duration: ${t.duration}</p>
                    <p><strong>Price: ${t.price}</strong></p>
                    <small style="color:var(--primary-color);font-weight:bold;margin-top:10px;display:block;">Click to see details ↗</small>
                </div>
            </div>
        `;
    });
}

function openTourModal(id) {
    const t = toursData.find(x => x.id === id);
    if(!t) return;
    document.getElementById('tour-title').innerText = t.title;
    document.getElementById('tour-image').src = t.imageUrl;
    document.getElementById('tour-desc').innerText = t.fullDescription || "A beautiful curated eco-tour package for you.";
    document.getElementById('tour-duration').innerText = t.duration;
    document.getElementById('tour-price').innerText = t.price;
    document.getElementById('tour-modal').style.display = 'flex';
}
function closeTourModal() {
    document.getElementById('tour-modal').style.display = 'none';
}

function populateDropdowns() {
    const src = document.getElementById('book-source');
    const dest = document.getElementById('book-destination');
    districtsData.forEach(d => {
        let opt1 = new Option(d.name, d.id);
        let opt2 = new Option(d.name, d.id);
        src.add(opt1);
        dest.add(opt2);
    });
}

// Map Logic
function initMap() {
    map = L.map('map').setView([20.2961, 85.8245], 7); // Center of Odisha
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);
}

function updateMapRoute(srcId, destId) {
    const src = districtsData.find(d => d.id == srcId);
    const dest = districtsData.find(d => d.id == destId);
    
    if(!src || !dest) return;
    
    if(routeLayer) map.removeLayer(routeLayer);

    const latlngs = [
        [src.lat, src.lng],
        [dest.lat, dest.lng]
    ];
    
    routeLayer = L.polyline(latlngs, {color: 'red', weight: 4}).addTo(map);
    map.fitBounds(routeLayer.getBounds(), {padding: [50, 50]});
}

// Booking Logic
async function calculatePrice(e) {
    e.preventDefault();
    const srcId = document.getElementById('book-source').value;
    const destId = document.getElementById('book-destination').value;
    const vehicle = document.getElementById('book-vehicle').value;
    const name = document.getElementById('book-name').value;
    
    if(srcId === destId) {
        alert("Source and Destination cannot be the same!");
        return;
    }
    
    updateMapRoute(srcId, destId);

    const booking = {
        passengerName: name,
        source: districtsData.find(d=>d.id==srcId).name,
        destination: districtsData.find(d=>d.id==destId).name,
        vehicleMode: vehicle,
        username: localStorage.getItem('currentUser') || 'GUEST'
    };

    window.currentBooking = booking;

    // Simulate calling book endpoint to just get price preview (or use mock algo)
    try {
        const res = await fetch(`${API_BASE}/book`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(booking)
        });
        const data = await res.json();
        document.getElementById('price-display').style.display = 'block';
        document.getElementById('price-amount').innerText = '₹ ' + data.priceCalculated;
        window.confirmedBookingData = data;
    } catch (e) {
        console.error(e);
    }
}

function confirmBooking() {
    // Show Modal
    const modal = document.getElementById('payment-modal');
    modal.style.display = 'flex';
    document.getElementById('payment-loader').style.display = 'block';
    document.getElementById('ticket-view').style.display = 'none';

    // Simulate 2s Payment Gateway processing
    setTimeout(() => {
        document.getElementById('payment-loader').style.display = 'none';
        document.getElementById('ticket-view').style.display = 'block';
        
        let data = window.confirmedBookingData;
        document.getElementById('ticket-name').innerText = data.passengerName;
        document.getElementById('ticket-pnr').innerText = data.pnr;
        document.getElementById('ticket-route').innerText = data.source + " -> " + data.destination;
        document.getElementById('ticket-vehicle').innerText = data.vehicleMode;
        document.getElementById('ticket-price').innerText = data.priceCalculated;
        
        document.getElementById('price-display').style.display = 'none';
        document.getElementById('booking-form').reset();
    }, 2000);
}

function closeModal() {
    document.getElementById('payment-modal').style.display = 'none';
}

function downloadTicket() {
    const element = document.getElementById('ticket-view');
    const opt = {
      margin:       0.5,
      filename:     'odisha_tourism_ticket.pdf',
      image:        { type: 'jpeg', quality: 0.98 },
      html2canvas:  { scale: 2 },
      jsPDF:        { unit: 'in', format: 'letter', orientation: 'portrait' }
    };
    html2pdf().set(opt).from(element).save();
}

async function fetchWeather() {
    const destId = document.getElementById('book-destination').value;
    const dest = districtsData.find(d => d.id == destId);
    if(!dest) {
        document.getElementById('weather-widget').innerText = '';
        return;
    }
    
    document.getElementById('weather-widget').innerText = "Fetching Live Weather...";
    try {
        const res = await fetch(`https://api.open-meteo.com/v1/forecast?latitude=${dest.lat}&longitude=${dest.lng}&current_weather=true`);
        const data = await res.json();
        const t = data.current_weather.temperature;
        document.getElementById('weather-widget').innerText = `🌞 Live Weather at ${dest.name}: ${t}°C`;
    } catch(e) {
        document.getElementById('weather-widget').innerText = "Weather API Unavailable";
    }
}

// Contact Logic
async function submitContact(e) {
    e.preventDefault();
    const msg = {
        name: document.getElementById('contact-name').value,
        email: document.getElementById('contact-email').value,
        issueType: document.getElementById('contact-type').value,
        content: document.getElementById('contact-message').value
    };
    
    try {
        const res = await fetch(`${API_BASE}/contact`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(msg)
        });
        document.getElementById('contact-alert').innerHTML = `<span style="color:green;">Message sent successfully!</span>`;
        document.getElementById('contact-form').reset();
    } catch(e) {}
}

// Login & Signup Logic
function toggleAuthForm(type) {
    document.getElementById('login-form-box').style.display = type === 'login' ? 'block' : 'none';
    document.getElementById('signup-form-box').style.display = type === 'signup' ? 'block' : 'none';
}

async function submitSignup(e) {
    e.preventDefault();
    const user = {
        username: document.getElementById('signup-username').value,
        email: document.getElementById('signup-email').value,
        password: document.getElementById('signup-password').value
    };
    try {
        const res = await fetch(`${API_BASE}/signup`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(user)
        });
        if(res.ok) {
            document.getElementById('signup-alert').innerHTML = `<span style="color:green;">Account Created! Redirecting to Login...</span>`;
            setTimeout(() => toggleAuthForm('login'), 1500);
        } else {
            const data = await res.json();
            document.getElementById('signup-alert').innerHTML = `<span style="color:red;">${data.message}</span>`;
        }
    } catch(e) {}
}

async function submitLogin(e) {
    e.preventDefault();
    const user = {
        username: document.getElementById('login-username').value,
        password: document.getElementById('login-password').value
    };
    try {
        const res = await fetch(`${API_BASE}/login`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(user)
        });
        if(res.ok) {
            document.getElementById('login-alert').innerHTML = `<span style="color:green;">Login Successful!</span>`;
            localStorage.setItem('currentUser', user.username);
            checkLoginState();
            setTimeout(() => {
                if(user.username === 'admin') {
                    showSection('admin');
                    loadAdminPortal();
                } else {
                    showSection('dashboard');
                    loadDashboard();
                }
            }, 1000);
        } else {
            document.getElementById('login-alert').innerHTML = `<span style="color:red;">Invalid Credentials.</span>`;
        }
    } catch(e) {}
}

async function loadDashboard() {
    const user = localStorage.getItem('currentUser');
    if(!user) return;
    
    try {
        const res = await fetch(`${API_BASE}/mybookings?username=${user}`);
        const bookings = await res.json();
        const grid = document.getElementById('my-bookings-grid');
        grid.innerHTML = '';
        if(bookings.length === 0) {
            grid.innerHTML = '<p>No bookings found yet.</p>';
            return;
        }
        bookings.forEach(b => {
            grid.innerHTML += `
                <div class="booking-card">
                    <h3>Ticket: ${b.pnr || 'N/A'}</h3>
                    <p><strong>Route:</strong> ${b.source} -> ${b.destination}</p>
                    <p><strong>Passenger:</strong> ${b.passengerName}</p>
                    <p><strong>Vehicle:</strong> ${b.vehicleMode}</p>
                    <p><strong>Price:</strong> ₹${b.priceCalculated}</p>
                    <p><strong>Date:</strong> ${b.bookingDate}</p>
                </div>
            `;
        });
    } catch(e) {
        console.error('Error fetching dashboard', e);
    }
}

async function loadAdminPortal() {
    try {
        const res = await fetch(`${API_BASE}/admin/bookings`);
        const bookings = await res.json();
        const grid = document.getElementById('admin-bookings-grid');
        grid.innerHTML = '';
        if(bookings.length === 0) {
            grid.innerHTML = '<p>No system bookings yet.</p>';
            return;
        }
        bookings.forEach(b => {
            grid.innerHTML += `
                <div class="booking-card" style="border-left: 4px solid #2ecc71;">
                    <h3>Ticket: ${b.pnr || 'N/A'}</h3>
                    <p><strong>Route:</strong> ${b.source} -> ${b.destination}</p>
                    <p><strong>User:</strong> ${b.username} | <strong>Passenger:</strong> ${b.passengerName}</p>
                    <p><strong>Vehicle:</strong> ${b.vehicleMode}</p>
                    <p><strong>Revenue:</strong> <span style="color:#2ecc71;">₹${b.priceCalculated}</span></p>
                    <p><strong>Date:</strong> ${b.bookingDate}</p>
                </div>
            `;
        });
    } catch(e) {
        console.error('Error fetching admin data', e);
    }
}

// Chatbot Logic
function toggleChatbot() {
    const chat = document.getElementById('chatbot-window');
    chat.style.display = chat.style.display === 'none' ? 'block' : 'none';
}

function sendMessage() {
    const input = document.getElementById('chat-input');
    const msg = input.value.trim();
    if(!msg) return;
    
    const body = document.getElementById('chat-messages');
    body.innerHTML += `<p class="user-msg">${msg}</p>`;
    input.value = '';
    
    setTimeout(() => {
        const response = generateBotResponse(msg);
        body.innerHTML += `<p class="bot-msg">🤖 ${response}</p>`;
        body.scrollTop = body.scrollHeight;
    }, 600);
}

function generateBotResponse(msg) {
    const lower = msg.toLowerCase();
    
    // 1. Greetings
    if(lower.match(/\\b(hi|hello|hey|namaskar)\\b/)) {
        return "Namaskar! I am your Odisha Tourism Guide. You can ask me about specific districts, our tour packages, or how to book tickets!";
    }
    
    // 2. Weather
    if(lower.includes('weather') || lower.includes('temperature')) {
        return "You can check the live weather for any destination instantly inside the 'Book A Tour' engine! Just select your destination and my system checks the Open-Meteo satellites.";
    }
    
    // 3. Booking & Tours (General)
    if(lower.includes('book') || lower.includes('ticket') || lower.includes('price')) {
        return "We offer premium eco-tours from ₹3,200 to ₹8,500. You can also generate a custom ticket from the 'Book A Tour' menu. If you are logged in, see the 'My Dashboard' for verified packages!";
    }
    
    // 4. Match Database Districts
    for(let d of districtsData) {
        if(lower.includes(d.name.toLowerCase())) {
            return `Ah, ${d.name}! ${d.description} Would you like to visit there?`;
        }
    }
    
    // 5. Match Database Tours
    if(typeof toursData !== 'undefined') {
        for(let t of toursData) {
            if(lower.includes(t.title.toLowerCase().split(' ')[0])) {
                return `We have the amazing '${t.title}' package available for ${t.price}!`;
            }
        }
    }
    
    return "I am an evolving AI! Try asking me about specific districts (like 'Tell me about Puri'), or ask about 'tours' and 'weather'.";
}
