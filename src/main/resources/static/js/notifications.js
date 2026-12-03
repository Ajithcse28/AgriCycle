async function loadUnreadCount() {
    if (!isLoggedIn()) return;
    try {
        const res = await authFetch('/api/notifications/unread-count');
        const badge = document.getElementById('notifBadge');
        if (badge) {
            const count = res.data || 0;
            badge.textContent = count;
            badge.style.display = count > 0 ? 'inline-block' : 'none';
        }
    } catch (ignored) {}
}

async function toggleNotifications() {
    const dropdown = document.getElementById('notifDropdown');
    if (!dropdown) return;
    dropdown.classList.toggle('show');
    if (dropdown.classList.contains('show')) {
        await loadNotifications();
    }
}

async function loadNotifications() {
    const dropdown = document.getElementById('notifDropdown');
    if (!dropdown) return;
    try {
        const res = await authFetch('/api/notifications');
        const list = res.data || [];
        if (list.length === 0) {
            dropdown.innerHTML = '<div class="notif-item">No notifications yet.</div>';
            return;
        }
        dropdown.innerHTML = `
            <div style="padding:10px 16px;border-bottom:1px solid #dce5df;display:flex;justify-content:space-between;align-items:center;">
                <strong>Notifications</strong>
                <button class="btn btn-sm btn-outline" onclick="markAllRead()">Mark all read</button>
            </div>
            ${list.slice(0, 10).map(n => `
                <div class="notif-item ${n.isRead ? '' : 'unread'}" onclick="markNotifRead(${n.id})">
                    <strong>${escapeHtml(n.title)}</strong><br/>
                    <span>${escapeHtml(n.message)}</span><br/>
                    <small style="color:#6c757d;">${formatDate(n.createdAt)}</small>
                </div>
            `).join('')}
        `;
    } catch (err) {
        dropdown.innerHTML = '<div class="notif-item">Failed to load notifications</div>';
    }
}

async function markNotifRead(id) {
    await authFetch(`/api/notifications/${id}/read`, { method: 'PUT' });
    await loadUnreadCount();
    await loadNotifications();
}

async function markAllRead() {
    await authFetch('/api/notifications/read-all', { method: 'PUT' });
    await loadUnreadCount();
    await loadNotifications();
}
