function initMap(containerId, lat = 11.1271, lng = 78.6569, zoom = 7) {
    const map = L.map(containerId).setView([lat, lng], zoom);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);
    return map;
}

function createMarkerIcon(color, emoji) {
    return L.divIcon({
        className: 'custom-div-icon',
        html: `<div style="background:${color};width:32px;height:32px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:white;border:2px solid white;box-shadow:0 2px 6px rgba(0,0,0,0.3);font-size:15px;">${emoji}</div>`,
        iconSize: [32, 32],
        iconAnchor: [16, 16]
    });
}

const mapIcons = {
    FARMER: () => createMarkerIcon('#2d6a4f', '🌾'),
    INDUSTRY: () => createMarkerIcon('#1d4ed8', '🏭'),
    CROP: () => createMarkerIcon('#d97706', '🌿'),
    WASTE: () => createMarkerIcon('#8b6914', '♻️')
};

function getUserLocation() {
    return new Promise((resolve) => {
        if (!navigator.geolocation) {
            resolve({ lat: 11.1271, lng: 78.6569 });
            return;
        }
        navigator.geolocation.getCurrentPosition(
            (pos) => resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude }),
            () => resolve({ lat: 11.1271, lng: 78.6569 }),
            { timeout: 5000 }
        );
    });
}

function createPopupContent(m) {
    return `
        <div style="min-width:190px;">
            <strong style="color:#2d6a4f;">${escapeHtml(m.name)}</strong><br/>
            <small>Type: ${escapeHtml(m.type)}</small><br/>
            ${m.details ? `<small>${escapeHtml(m.details)}</small><br/>` : ''}
            ${m.quantityTons ? `<small>Qty: <b>${m.quantityTons} tons</b></small><br/>` : ''}
            ${m.pricePerTon ? `<small>Price: <b>${formatCurrency(m.pricePerTon)}/ton</b></small><br/>` : ''}
            ${m.distance != null ? `<small>Distance: <b>${formatDistance(m.distance)}</b></small><br/>` : ''}
            ${m.type === 'CROP' ? `<a href="/crop-marketplace.html" class="btn btn-sm btn-primary" style="margin-top:6px;color:white;">View Crop</a>` : ''}
            ${m.type === 'WASTE' ? `<a href="/waste-marketplace.html" class="btn btn-sm btn-secondary" style="margin-top:6px;color:white;">View Waste</a>` : ''}
        </div>
    `;
}

async function loadMarkersToGroup(url, markerGroup) {
    const res = await fetch(url);
    const json = await res.json();
    const markers = json.data || [];
    markers.forEach(m => {
        if (m.latitude && m.longitude) {
            const iconFn = mapIcons[m.type] || mapIcons.CROP;
            L.marker([m.latitude, m.longitude], { icon: iconFn() })
                .bindPopup(createPopupContent(m))
                .addTo(markerGroup);
        }
    });
    return markers;
}
