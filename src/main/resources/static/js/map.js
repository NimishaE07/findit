function initLocationPicker(elementId, latitudeId, longitudeId) {
  const mapElement = document.getElementById(elementId);
  if (!mapElement || !window.L) return;
  const latitude = document.getElementById(latitudeId);
  const longitude = document.getElementById(longitudeId);
  const hasPoint = latitude.value && longitude.value;
  const center = hasPoint ? [Number(latitude.value), Number(longitude.value)] : [20.5937, 78.9629];
  const map = L.map(mapElement).setView(center, hasPoint ? 14 : 5);
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: "&copy; OpenStreetMap contributors"
  }).addTo(map);
  let marker;
  function setPoint(lat, lng) {
    latitude.value = lat.toFixed(6);
    longitude.value = lng.toFixed(6);
    if (marker) marker.setLatLng([lat, lng]);
    else marker = L.marker([lat, lng]).addTo(map);
  }
  if (hasPoint) setPoint(Number(latitude.value), Number(longitude.value));
  map.on("click", event => setPoint(event.latlng.lat, event.latlng.lng));
  window.setTimeout(() => map.invalidateSize(), 100);
}

function initItemsMap(elementId) {
  const mapElement = document.getElementById(elementId);
  if (!mapElement || !window.L) return;
  const map = L.map(mapElement).setView([20.5937, 78.9629], 5);
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: "&copy; OpenStreetMap contributors"
  }).addTo(map);
  const points = [];
  document.querySelectorAll("[data-map-item]").forEach(node => {
    const lat = Number(node.dataset.lat);
    const lng = Number(node.dataset.lng);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) return;
    const urgent = node.dataset.urgent === "true";
    const marker = L.circleMarker([lat, lng], {
      radius: urgent ? 10 : 8,
      color: urgent ? "#800020" : node.dataset.type === "LOST" ? "#800020" : "#477A5B",
      fillOpacity: 0.75
    });
    const content = document.createElement("div");
    const title = document.createElement("strong");
    title.textContent = node.dataset.name;
    const meta = document.createElement("p");
    meta.textContent = `${node.dataset.type} · ${node.dataset.city} · approximate area`;
    const link = document.createElement("a");
    link.href = `/items/${encodeURIComponent(node.dataset.id)}`;
    link.textContent = "View item";
    content.append(title, meta, link);
    marker.bindPopup(content).addTo(map);
    points.push([lat, lng]);
  });
  if (points.length > 0) map.fitBounds(points, { padding: [30, 30], maxZoom: 12 });
}
