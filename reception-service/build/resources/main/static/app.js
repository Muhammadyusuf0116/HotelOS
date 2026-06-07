const API_RECEPTION = "http://localhost:8081/api/reception";
const API_HOUSEKEEPING = "http://localhost:8082/api/housekeeping";
const API_ROOMSERVICE = "http://localhost:8083/api/roomservice";
const API_MAINTENANCE = "http://localhost:8084/api/maintenance";

let ws;
let currentRooms = [];

// Authentication (Security Principle)
function authenticate() {
    const password = document.getElementById("auth-password").value;
    const errorDiv = document.getElementById("auth-error");

    if (password === "admin123") {
        document.getElementById("auth-overlay").classList.add("hidden");
        document.getElementById("app-container").classList.remove("hidden");
        showToast("Xush kelibsiz! Tizimga kirildi.");
        
        // Fetch initial data & connect WebSocket
        fetchInitialRooms();
        connectWebSocket();
    } else {
        errorDiv.textContent = "Noto'g'ri parol! Qayta urinib ko'ring.";
    }
}

// Fetch Initial Rooms via REST API
async function fetchInitialRooms() {
    try {
        const response = await fetch(`${API_RECEPTION}/rooms`);
        const rooms = await response.json();
        currentRooms = rooms;
        renderRooms(rooms);
        updateFormDropdowns(rooms);
    } catch (e) {
        showToast("Xatolik: Reception servisiga bog'lanib bo'lmadi.", "error");
    }
}

// Connect WebSocket to Gateway (Reception Service)
function connectWebSocket() {
    const wsStatus = document.getElementById("ws-status");
    ws = new WebSocket("ws://localhost:8081/ws/dashboard");

    ws.onopen = () => {
        wsStatus.textContent = "JONLI ALOQA FAOL";
        wsStatus.className = "status-indicator connected";
    };

    ws.onclose = () => {
        wsStatus.textContent = "ALOQA UZILDI (RECONNECTING...)";
        wsStatus.className = "status-indicator disconnected";
        setTimeout(connectWebSocket, 3000); // Reconnect in 3s
    };

    ws.onmessage = (event) => {
        const state = JSON.parse(event.data);
        if (state.rooms) {
            currentRooms = state.rooms;
            renderRooms(state.rooms);
            updateFormDropdowns(state.rooms);
        }
        renderHousekeeping(state.rooms);
        renderRoomService(state.activeOrders);
        renderMaintenance(state.activeMaintenance);
    };
}

// Render Room Cards
function renderRooms(rooms) {
    const container = document.getElementById("rooms-container");
    container.innerHTML = "";

    rooms.forEach(room => {
        const card = document.createElement("div");
        card.className = `room-card ${room.status.toLowerCase()}`;
        
        let guestHtml = "";
        let actionHtml = "";

        if (room.status === "OCCUPIED" && room.currentGuest) {
            guestHtml = `
                <div class="guest-name">👤 ${room.currentGuest.name}</div>
                <div>Nights: ${room.serviceTotal > 0 ? `<strong>Xona xizmati: $${room.serviceTotal}</strong>` : 'Yo\'q'}</div>
            `;
            actionHtml = `
                <div class="room-actions">
                    <button class="btn-danger" onclick="handleCheckOut(${room.roomId})">Check-out</button>
                </div>
            `;
        } else if (room.status === "CLEAN") {
            guestHtml = `<div style="color: var(--text-muted)">Bo'sh / Toza</div>`;
        } else if (room.status === "DIRTY") {
            guestHtml = `<div style="color: var(--color-dirty)">Tozalash kutilmoqda</div>`;
        } else if (room.status === "CLEANING") {
            guestHtml = `<div style="color: var(--color-cleaning)">Tozalanmoqda...</div>`;
        }

        card.innerHTML = `
            <div class="room-header">
                <div class="room-num">${room.roomNumber}</div>
                <div class="room-type">${room.type}</div>
            </div>
            <div class="room-details">
                ${guestHtml}
            </div>
            <span class="room-status-badge">${room.status}</span>
            ${actionHtml}
        `;
        container.appendChild(card);
    });
}

// Populate dropdown select inputs
function updateFormDropdowns(rooms) {
    const orderRoomSelect = document.getElementById("ord-room");
    const mntRoomSelect = document.getElementById("mnt-room");

    // Save scroll state/selection if any
    const selectedOrderRoom = orderRoomSelect.value;
    const selectedMntRoom = mntRoomSelect.value;

    orderRoomSelect.innerHTML = "";
    mntRoomSelect.innerHTML = "";

    rooms.forEach(room => {
        // Dropdown for maintenance (all rooms)
        const optMnt = document.createElement("option");
        optMnt.value = room.roomId;
        optMnt.textContent = `${room.roomNumber} (${room.type})`;
        mntRoomSelect.appendChild(optMnt);

        // Dropdown for room service (only occupied rooms)
        if (room.status === "OCCUPIED") {
            const optOrd = document.createElement("option");
            optOrd.value = room.roomId;
            optOrd.textContent = `${room.roomNumber} - ${room.currentGuest ? room.currentGuest.name : ''}`;
            orderRoomSelect.appendChild(optOrd);
        }
    });

    if (selectedOrderRoom) orderRoomSelect.value = selectedOrderRoom;
    if (selectedMntRoom) mntRoomSelect.value = selectedMntRoom;
}

// Check-in REST call
async function handleCheckIn(event) {
    event.preventDefault();
    const payload = {
        guestName: document.getElementById("ci-name").value,
        passportNumber: document.getElementById("ci-passport").value,
        roomType: document.getElementById("ci-type").value,
        plannedNights: parseInt(document.getElementById("ci-nights").value),
        floorPreference: document.getElementById("ci-floor").value ? parseInt(document.getElementById("ci-floor").value) : null,
        nearLiftPreferred: document.getElementById("ci-lift").checked
    };

    try {
        const response = await fetch(`${API_RECEPTION}/check-in`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const data = await response.json();
        if (response.ok) {
            showToast(`Xona ${data.roomNumber} muvaffaqiyatli tayinlandi!`);
            document.getElementById("checkin-form").reset();
        } else {
            showToast(`Joylashtirib bo'lmadi: ${data.message}`, "error");
        }
    } catch (e) {
        showToast("Tarmoq xatosi (Check-in)", "error");
    }
}

// Check-out REST call (Billing trigger)
async function handleCheckOut(roomId) {
    if (!confirm(`Xona ${roomId} ni check-out qilishga ishonchingiz komilmi?`)) return;

    try {
        const response = await fetch(`${API_RECEPTION}/check-out/${roomId}`, { method: "POST" });
        const bill = await response.json();
        
        if (response.ok) {
            alert(`
======= MEHMONXONA HISOB-KITOBI =======
Mehmon: ${bill.guestName}
Xona: ${bill.roomId}
Tunlar soni: ${bill.nights}
Xona narxi: $${bill.baseRoomCharge} ($${bill.ratePerNight}/tun)
Xona xizmati to'lovlari: $${bill.roomServiceTotal}
Kech check-out jarimasi: $${bill.lateCheckoutFee}
---------------------------------------
JAMI TO'LOV: $${bill.totalCharge}
=======================================
            `);
            showToast("Mehmon check-out qilindi. Xona 'DIRTY' holatiga o'tkazildi.");
        } else {
            showToast(`Check-out xatosi: ${bill.message}`, "error");
        }
    } catch (e) {
        showToast("Tarmoq xatosi (Check-out)", "error");
    }
}

// Place Room Service order
async function handlePlaceOrder(event) {
    event.preventDefault();
    const roomId = parseInt(document.getElementById("ord-room").value);
    if (!roomId) {
        showToast("Hozirda band bo'lgan xonalar yo'q!", "error");
        return;
    }

    const itemCombo = document.getElementById("ord-item").value;
    let items = [];
    if (itemCombo === "CoffeeAndSandwich") {
        items = [{ name: "Coffee", price: 4.0, qty: 2 }, { name: "Sandwich", price: 7.0, qty: 1 }];
    } else if (itemCombo === "LunchMenu") {
        items = [{ name: "Steak Lunch Combo", price: 25.0, qty: 1 }];
    } else if (itemCombo === "TeaAndCake") {
        items = [{ name: "Hot Tea", price: 3.0, qty: 1 }, { name: "Chocolate Cake", price: 7.0, qty: 1 }];
    }

    try {
        const response = await fetch(`${API_RECEPTION}/trigger-order`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ roomId, items })
        });
        const res = await response.json();
        if (response.ok) {
            showToast("Buyurtma xabar brokeriga yuborildi!");
        } else {
            showToast(res.message, "error");
        }
    } catch (e) {
        showToast("Buyurtma yuborishda xatolik", "error");
    }
}

// Report Maintenance REST call
async function handleReportMaintenance(event) {
    event.preventDefault();
    const roomId = parseInt(document.getElementById("mnt-room").value);
    const description = document.getElementById("mnt-desc").value;
    const priority = document.getElementById("mnt-priority").value;

    try {
        const response = await fetch(`${API_RECEPTION}/trigger-maintenance`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ roomId, description, priority })
        });
        const res = await response.json();
        if (response.ok) {
            showToast("Muammo xabar brokeriga e'lon qilindi!");
            document.getElementById("maintenance-form").reset();
        } else {
            showToast(res.message, "error");
        }
    } catch (e) {
        showToast("Xabar yuborishda xatolik", "error");
    }
}

// Render Housekeeping simulated terminal
function renderHousekeeping(rooms) {
    const list = document.getElementById("housekeeping-list");
    list.innerHTML = "";

    const dirtyRooms = rooms.filter(r => r.status === "DIRTY" || r.status === "CLEANING");
    
    if (dirtyRooms.length === 0) {
        list.innerHTML = `<div style="color: var(--text-muted); font-size:13px; text-align:center; padding: 20px;">Tozalash kerak bo'lgan xonalar yo'q.</div>`;
        return;
    }

    dirtyRooms.forEach(room => {
        const item = document.createElement("div");
        item.className = "queue-item";
        
        let actionButton = "";
        if (room.status === "DIRTY") {
            actionButton = `<button class="btn-sm-warning" onclick="startCleaning(${room.roomId})">Tozalashni boshlash</button>`;
        } else if (room.status === "CLEANING") {
            actionButton = `<button class="btn-sm-success" onclick="finishCleaning(${room.roomId})">Tayyor deb belgilash</button>`;
        }

        item.innerHTML = `
            <div class="queue-info">
                <h4>Xona ${room.roomNumber}</h4>
                <p>Holati: <strong style="color: ${room.status === "CLEANING" ? "var(--color-cleaning)" : "var(--color-dirty)"}">${room.status}</strong></p>
            </div>
            <div class="queue-action">${actionButton}</div>
        `;
        list.appendChild(item);
    });
}

// Housekeeping Microservice Direct REST Invocation (demonstrates microservice independence)
async function startCleaning(roomId) {
    try {
        const response = await fetch(`${API_HOUSEKEEPING}/start-cleaning/${roomId}`, { method: "POST" });
        if (response.ok) showToast(`Xona ${roomId} tozalanmoqda.`);
    } catch (e) {
        showToast("Housekeeping servisi ishlamayapti (Port 8082)", "error");
    }
}

async function finishCleaning(roomId) {
    try {
        const response = await fetch(`${API_HOUSEKEEPING}/finish-cleaning/${roomId}`, { method: "POST" });
        if (response.ok) showToast(`Xona ${roomId} tozalab bo'lindi va brokerga e'lon qilindi.`);
    } catch (e) {
        showToast("Housekeeping servisi ishlamayapti (Port 8082)", "error");
    }
}

// Render Room Service simulated kitchen panel
function renderRoomService(orders) {
    const list = document.getElementById("roomservice-list");
    list.innerHTML = "";

    if (!orders || orders.length === 0) {
        list.innerHTML = `<div style="color: var(--text-muted); font-size:13px; text-align:center; padding: 20px;">Aktiv buyurtmalar yo'q.</div>`;
        return;
    }

    orders.forEach(order => {
        const item = document.createElement("div");
        item.className = "queue-item";
        
        let actionButton = "";
        let nextStatus = "";
        let btnText = "";

        if (order.status === "RECEIVED") { nextStatus = "PREPARING"; btnText = "Tayyorlashni boshlash"; }
        else if (order.status === "PREPARING") { nextStatus = "DELIVERING"; btnText = "Yetkazishga chiqarish"; }
        else if (order.status === "DELIVERING") { nextStatus = "DELIVERED"; btnText = "Topshirildi"; }

        if (nextStatus) {
            actionButton = `<button class="btn-sm-primary" onclick="updateOrderStatus('${order.orderId}', '${nextStatus}')">${btnText}</button>`;
        }

        let itemsStr = order.items ? order.items.map(i => `${i.name} (${i.qty}x)`).join(", ") : "Taomlar";

        item.innerHTML = `
            <div class="queue-info">
                <h4>Buyurtma: ${order.orderId} (Xona ${order.roomId})</h4>
                <p>Tarkibi: ${itemsStr}</p>
                <p>Holati: <strong style="color: var(--color-cleaning)">${order.status}</strong></p>
            </div>
            <div class="queue-action">${actionButton}</div>
        `;
        list.appendChild(item);
    });
}

// Room Service Microservice Direct REST Invocation
async function updateOrderStatus(orderId, status) {
    try {
        const response = await fetch(`${API_ROOMSERVICE}/update-status`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ orderId, status })
        });
        if (response.ok) showToast(`Buyurtma holati ${status} ga o'zgardi.`);
    } catch (e) {
        showToast("RoomService servisi ishlamayapti (Port 8083)", "error");
    }
}

// Render Maintenance simulated panel (Sorted by urgency)
function renderMaintenance(issues) {
    const list = document.getElementById("maintenance-list");
    list.innerHTML = "";

    if (!issues || issues.length === 0) {
        list.innerHTML = `<div style="color: var(--text-muted); font-size:13px; text-align:center; padding: 20px;">Faol texnik muammolar yo'q.</div>`;
        return;
    }

    issues.forEach(issue => {
        const item = document.createElement("div");
        item.className = "queue-item";
        
        let actionButton = "";
        if (issue.status === "REPORTED") {
            actionButton = `<button class="btn-sm-primary" onclick="assignTechnician('${issue.issueId}', 'Ustoz Sobir')">Texnik tayinlash</button>`;
        } else if (issue.status === "ASSIGNED") {
            actionButton = `<button class="btn-sm-success" onclick="resolveMaintenance('${issue.issueId}')">Hal etildi</button>`;
        }

        let priorityClass = issue.priority.toLowerCase();

        item.innerHTML = `
            <div class="queue-info">
                <h4>Muammo: ${issue.description} (Xona ${issue.roomId})</h4>
                <p>Shoshilinchlik: <span class="badge-priority ${priorityClass}">${issue.priority}</span></p>
                <p>Holati: <strong>${issue.status}</strong> ${issue.technician ? `(Texnik: ${issue.technician})` : ""}</p>
            </div>
            <div class="queue-action">${actionButton}</div>
        `;
        list.appendChild(item);
    });
}

// Maintenance Microservice Direct REST Invocation
async function assignTechnician(issueId, technician) {
    try {
        const response = await fetch(`${API_MAINTENANCE}/assign`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ issueId, technician })
        });
        if (response.ok) showToast(`Texnik ${technician} biriktirildi.`);
    } catch (e) {
        showToast("Maintenance servisi ishlamayapti (Port 8084)", "error");
    }
}

async function resolveMaintenance(issueId) {
    try {
        const response = await fetch(`${API_MAINTENANCE}/resolve/${issueId}`, { method: "POST" });
        if (response.ok) showToast(`Muammo hal etildi. Xona 'CLEAN' ga o'zgardi.`);
    } catch (e) {
        showToast("Maintenance servisi ishlamayapti (Port 8084)", "error");
    }
}

// Toasts notifications
function showToast(message, type = "success") {
    const toast = document.getElementById("notification-toast");
    toast.textContent = message;
    toast.style.borderColor = type === "error" ? "var(--color-dirty)" : "var(--color-occupied)";
    toast.classList.remove("hidden");
    toast.style.opacity = 1;
    
    setTimeout(() => {
        toast.style.opacity = 0;
        setTimeout(() => toast.classList.add("hidden"), 300);
    }, 3000);
}
