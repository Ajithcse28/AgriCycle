const API_BASE = '';

function getToken() {
    return localStorage.getItem('agricycle_token');
}

function setToken(token) {
    localStorage.setItem('agricycle_token', token);
}

function setUser(user) {
    localStorage.setItem('agricycle_user', JSON.stringify(user));
}

function getUser() {
    const raw = localStorage.getItem('agricycle_user');
    return raw ? JSON.parse(raw) : null;
}

function isLoggedIn() {
    return !!getToken();
}

function getUserRole() {
    const user = getUser();
    return user ? user.role : null;
}

function logout() {
    localStorage.removeItem('agricycle_token');
    localStorage.removeItem('agricycle_user');
    window.location.href = '/login.html';
}

async function authFetch(url, options = {}) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...(options.headers || {})
    };
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const response = await fetch(API_BASE + url, {
        ...options,
        headers
    });

    if (response.status === 401) {
        logout();
        throw new Error('Session expired. Please login again.');
    }

    const data = await response.json();
    if (!response.ok || data.success === false) {
        throw new Error(data.message || 'Request failed');
    }
    return data;
}

function redirectToDashboard(role) {
    const r = (role || getUserRole() || '').toUpperCase();
    switch (r) {
        case 'FARMER':
            window.location.href = '/farmer-dashboard.html';
            break;
        case 'INDUSTRY':
            window.location.href = '/industry-dashboard.html';
            break;
        case 'LOGISTICS':
            window.location.href = '/logistics-dashboard.html';
            break;
        case 'ADMIN':
            window.location.href = '/admin-dashboard.html';
            break;
        default:
            window.location.href = '/index.html';
    }
}
