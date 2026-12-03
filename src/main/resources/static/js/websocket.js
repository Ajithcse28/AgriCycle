let stompClient = null;
const wsCallbacks = {
    crops: [],
    waste: [],
    orders: [],
    notifications: []
};

function connectWebSocket(userId) {
    if (typeof SockJS === 'undefined' || typeof Stomp === 'undefined') return;
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.debug = null;

    stompClient.connect({}, function () {
        stompClient.subscribe('/topic/crops', function (msg) {
            const payload = JSON.parse(msg.body);
            wsCallbacks.crops.forEach(cb => cb(payload));
        });
        stompClient.subscribe('/topic/waste', function (msg) {
            const payload = JSON.parse(msg.body);
            wsCallbacks.waste.forEach(cb => cb(payload));
        });
        stompClient.subscribe('/topic/orders', function (msg) {
            const payload = JSON.parse(msg.body);
            wsCallbacks.orders.forEach(cb => cb(payload));
        });
        if (userId) {
            stompClient.subscribe('/queue/notifications-' + userId, function (msg) {
                const notif = JSON.parse(msg.body);
                showToast(notif.title + ': ' + notif.message, 'info');
                if (typeof loadUnreadCount === 'function') loadUnreadCount();
                wsCallbacks.notifications.forEach(cb => cb(notif));
            });
        }
    }, function () {
        setTimeout(() => connectWebSocket(userId), 5000);
    });
}

function subscribeToCrops(cb) { wsCallbacks.crops.push(cb); }
function subscribeToWaste(cb) { wsCallbacks.waste.push(cb); }
function subscribeToOrders(cb) { wsCallbacks.orders.push(cb); }
