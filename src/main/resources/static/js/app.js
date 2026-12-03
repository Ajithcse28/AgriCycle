function initNavbar() {
    const user = getUser();
    const navEl = document.getElementById('navbar');
    if (!navEl) return;

    const whatsappSupport = whatsAppButton(
        '8778219768',
        'Hello AgriCycle, I need help with the platform.',
        'WhatsApp Support'
    );
    navEl.innerHTML = `
        <div style="display:flex;align-items:center;gap:12px;">
            <button class="hamburger-btn" onclick="toggleSidebar()"><i class="fas fa-bars"></i></button>
            <a href="/index.html" class="navbar-brand"><i class="fas fa-seedling"></i> AgriCycle</a>
        </div>
        <div class="navbar-actions">
            ${whatsappSupport}
            ${user ? `
                <div class="notif-wrapper">
                    <button class="notif-bell" onclick="toggleNotifications()">
                        <i class="fas fa-bell"></i>
                        <span id="notifBadge" class="notif-badge">0</span>
                    </button>
                    <div id="notifDropdown" class="notif-dropdown"></div>
                </div>
                <div class="navbar-user">
                    <span><i class="fas fa-user-circle"></i> ${escapeHtml(user.fullName)} (${escapeHtml(user.role)})</span>
                    <button class="btn btn-sm btn-outline" style="color:white;border-color:white;" onclick="logout()">Logout</button>
                </div>
            ` : `
                <a href="/login.html" class="btn btn-sm btn-outline" style="color:white;border-color:white;">Login</a>
                <a href="/register-farmer.html" class="btn btn-sm btn-secondary">Register</a>
            `}
        </div>
    `;
}

function toggleSidebar() {
    const sb = document.getElementById('sidebar');
    if (sb) sb.classList.toggle('open');
}

function initSidebar(role) {
    const sb = document.getElementById('sidebar');
    if (!sb) return;
    const current = window.location.pathname;
    const links = {
        FARMER: [
            { href: '/farmer-dashboard.html', icon: 'fa-tachometer-alt', label: 'Dashboard' },
            { href: '/crop-marketplace.html', icon: 'fa-wheat-awn', label: 'Crop Marketplace' },
            { href: '/create-crop-listing.html', icon: 'fa-plus-circle', label: 'Post Crop' },
            { href: '/waste-marketplace.html', icon: 'fa-recycle', label: 'Buy Agri Waste' },
            { href: '/purchase-requests.html', icon: 'fa-handshake', label: 'Purchase Requests' },
            { href: '/orders.html', icon: 'fa-box', label: 'My Orders' },
            { href: '/gis-map.html', icon: 'fa-map-location-dot', label: 'GIS Map' },
            { href: '/ai-assistant.html', icon: 'fa-robot', label: 'AgriCycle AI' },
            { href: '/transactions.html', icon: 'fa-receipt', label: 'Transactions' },
            { href: '/profile.html', icon: 'fa-user', label: 'Profile' }
        ],
        INDUSTRY: [
            { href: '/industry-dashboard.html', icon: 'fa-tachometer-alt', label: 'Dashboard' },
            { href: '/crop-marketplace.html', icon: 'fa-wheat-awn', label: 'Buy Crops' },
            { href: '/waste-marketplace.html', icon: 'fa-recycle', label: 'Waste Marketplace' },
            { href: '/create-waste-listing.html', icon: 'fa-plus-circle', label: 'Post Agri Waste' },
            { href: '/purchase-requests.html', icon: 'fa-handshake', label: 'Purchase Requests' },
            { href: '/orders.html', icon: 'fa-box', label: 'My Orders' },
            { href: '/gis-map.html', icon: 'fa-map-location-dot', label: 'GIS Map' },
            { href: '/ai-assistant.html', icon: 'fa-robot', label: 'AgriCycle AI' },
            { href: '/transactions.html', icon: 'fa-receipt', label: 'Transactions' },
            { href: '/profile.html', icon: 'fa-user', label: 'Profile' }
        ],
        LOGISTICS: [
            { href: '/logistics-dashboard.html', icon: 'fa-tachometer-alt', label: 'Dashboard' },
            { href: '/logistics-management.html', icon: 'fa-truck', label: 'Trucks & Deliveries' },
            { href: '/gis-map.html', icon: 'fa-map-location-dot', label: 'GIS Map' },
            { href: '/profile.html', icon: 'fa-user', label: 'Profile' }
        ],
        ADMIN: [
            { href: '/admin-dashboard.html', icon: 'fa-tachometer-alt', label: 'Admin Dashboard' },
            { href: '/crop-marketplace.html', icon: 'fa-wheat-awn', label: 'All Crops' },
            { href: '/waste-marketplace.html', icon: 'fa-recycle', label: 'All Waste' },
            { href: '/gis-map.html', icon: 'fa-map-location-dot', label: 'GIS Map' }
        ]
    };

    const items = links[(role || 'FARMER').toUpperCase()] || links.FARMER;
    sb.innerHTML = `<ul class="sidebar-nav">${items.map(i => `
        <li><a href="${i.href}" class="${current.endsWith(i.href) ? 'active' : ''}">
            <i class="fas ${i.icon}"></i> <span>${i.label}</span>
        </a></li>
    `).join('')}</ul>`;
}

function initPage(requiredRole = null) {
    if (!isLoggedIn()) {
        window.location.href = '/login.html';
        return false;
    }
    const user = getUser();
    if (requiredRole && user.role !== requiredRole) {
        redirectToDashboard(user.role);
        return false;
    }
    initNavbar();
    initSidebar(user.role);
    if (typeof loadUnreadCount === 'function') loadUnreadCount();
    if (typeof initChatbot === 'function' && user.role !== 'ADMIN') initChatbot();
    if (typeof connectWebSocket === 'function') connectWebSocket(user.userId);
    return true;
}

function showToast(message, type = 'info') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4000);
}

function formatCurrency(amount) {
    if (amount == null) return '₹0';
    return '₹' + Number(amount).toLocaleString('en-IN');
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function formatDistance(km) {
    if (km == null) return '';
    return `${Number(km).toFixed(1)} km`;
}

function whatsAppButton(phone, message, label = 'WhatsApp') {
    let number = String(phone || '').replace(/\D/g, '');
    if (number.length === 11 && number.startsWith('0')) {
        number = number.slice(1);
    }
    if (number.length === 10) {
        number = '91' + number;
    }
    if (number.length < 11 || number.length > 15) return '';

    const url = `https://wa.me/${number}?text=${encodeURIComponent(message)}`;
    return `<a class="btn btn-sm btn-success" href="${url}" target="_blank" rel="noopener noreferrer" aria-label="${escapeHtml(label)}"><i class="fab fa-whatsapp"></i> ${escapeHtml(label)}</a>`;
}

async function viewOrderDetails(orderId) {
    try {
        const order = (await authFetch(`/api/orders/${orderId}`)).data;
        let modal = document.getElementById('orderDetailsModal');
        if (!modal) {
            modal = document.createElement('div');
            modal.id = 'orderDetailsModal';
            modal.className = 'modal-overlay';
            modal.innerHTML = `
                <div class="modal-box" role="dialog" aria-modal="true" aria-labelledby="orderDetailsTitle">
                    <div class="modal-header">
                        <h3 id="orderDetailsTitle">Order Details</h3>
                        <button type="button" class="btn btn-sm btn-outline" onclick="closeOrderDetails()" aria-label="Close order details">&times;</button>
                    </div>
                    <div class="modal-body" id="orderDetailsContent"></div>
                    <div class="modal-footer"><button type="button" class="btn btn-primary" onclick="closeOrderDetails()">Close</button></div>
                </div>`;
            modal.addEventListener('click', event => {
                if (event.target === modal) closeOrderDetails();
            });
            document.body.appendChild(modal);
        }

        document.getElementById('orderDetailsTitle').textContent = `Order #${order.orderId}`;
        document.getElementById('orderDetailsContent').innerHTML = `
            <p><strong>Status:</strong> ${escapeHtml(order.orderStatus)}</p>
            <p><strong>Item:</strong> ${escapeHtml(order.listingName)}</p>
            <p><strong>Quantity:</strong> ${order.quantityTons} t</p>
            <p><strong>Total:</strong> ${formatCurrency(order.totalAmount)}</p>
            <p><strong>Pickup:</strong> ${escapeHtml(order.location || '-')}</p>
            <p><strong>Buyer:</strong> ${escapeHtml(order.buyerName)}</p>
            <p><strong>Seller:</strong> ${escapeHtml(order.sellerName)}</p>
            <p><strong>Truck:</strong> ${escapeHtml(order.truckRegistrationNumber || 'Not assigned')}</p>
            <p><strong>Delivery status:</strong> ${escapeHtml(order.logisticsStatus || 'Not assigned')}</p>
            ${order.trackingNotes ? `<p><strong>Tracking:</strong> ${escapeHtml(order.trackingNotes)}</p>` : ''}
            <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:16px;">
                ${whatsAppButton(order.buyerPhone, `Hello ${order.buyerName}, I'm contacting you about AgriCycle Order #${order.orderId}.`, 'Chat with buyer')}
                ${whatsAppButton(order.sellerPhone, `Hello ${order.sellerName}, I'm contacting you about AgriCycle Order #${order.orderId}.`, 'Chat with seller')}
                ${whatsAppButton(order.driverPhone, `Hello ${order.driverName}, I'm contacting you about delivery for AgriCycle Order #${order.orderId}.`, 'Chat with driver')}
            </div>`;
        modal.classList.add('show');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function closeOrderDetails() {
    const modal = document.getElementById('orderDetailsModal');
    if (modal) modal.classList.remove('show');
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
