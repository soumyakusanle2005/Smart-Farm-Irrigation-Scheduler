let cachedZones = [];
let cachedValves = [];

function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function showGlobalAlert(message, isError = false) {
    const el = document.getElementById("globalAlert");
    el.textContent = message;
    el.className = "alert show " + (isError ? "alert-error" : "alert-success");
    setTimeout(() => el.classList.remove("show"), 4500);
}

async function apiRequest(url, options = {}) {
    const config = {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    };
    const res = await fetch(url, config);
    if (res.status === 401) {
        window.location.href = "/login";
        throw new Error("Authentication required.");
    }
    const payload = await res.json().catch(() => ({}));
    if (!res.ok || payload.success === false) {
        throw new Error(payload.message || "Request failed.");
    }
    return payload;
}

function switchSection(section) {
    const headings = {
        overview: "Dashboard Overview",
        zones: "Farm Zones",
        valves: "Water Valves",
        schedules: "Irrigation Schedules",
        weather: "Weather & Farm Locations",
        analytics: "Irrigation Analytics"
    };
    document.querySelectorAll(".nav-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.section === section);
    });
    document.querySelectorAll(".section").forEach(sec => {
        sec.classList.toggle("active", sec.id === "section-" + section);
    });
    document.getElementById("sectionHeading").textContent = headings[section] || "Dashboard";

    if (section === "overview") loadDashboard();
    if (section === "zones") loadZones();
    if (section === "valves") loadValves();
    if (section === "schedules") loadSchedules();
    if (section === "weather") loadLocations();
    if (section === "analytics") loadAnalytics();
}

async function loadCurrentUser() {
    const res = await apiRequest("/api/auth/me");
    const user = res.data;
    document.getElementById("userBadge").textContent = `${user.fullName} (@${user.username})`;
}

async function loadDashboard() {
    try {
        const res = await apiRequest("/api/dashboard");
        const d = res.data;
        document.getElementById("dashboardKpis").innerHTML = `
            <div class="kpi-card"><div class="kpi-label">Total Zones</div><div class="kpi-value">${d.totalZones}</div></div>
            <div class="kpi-card"><div class="kpi-label">Total Valves</div><div class="kpi-value">${d.totalValves}</div></div>
            <div class="kpi-card"><div class="kpi-label">Active Valves (ON)</div><div class="kpi-value">${d.activeValves}</div></div>
            <div class="kpi-card"><div class="kpi-label">Today Schedules</div><div class="kpi-value">${d.todaySchedules}</div></div>
            <div class="kpi-card"><div class="kpi-label">Total Schedules</div><div class="kpi-value">${d.totalSchedules}</div></div>
        `;

        const upBody = document.getElementById("upcomingSchedulesBody");
        upBody.innerHTML = d.upcomingSchedules.length
            ? d.upcomingSchedules.map(s => `
                <tr>
                    <td>${escapeHtml(s.scheduleDate)}</td>
                    <td>${escapeHtml(s.startTime)}</td>
                    <td>${s.duration} min</td>
                    <td>${escapeHtml(s.zoneName)}</td>
                    <td>${escapeHtml(s.valveName)}</td>
                </tr>`).join("")
            : `<tr><td colspan="5" class="muted">No upcoming schedules found.</td></tr>`;

        const actList = document.getElementById("recentActivitiesList");
        actList.innerHTML = d.recentActivities.length
            ? d.recentActivities.map(a => `
                <li class="activity-item">
                    <div>
                        <strong>${escapeHtml(a.title)}</strong>
                        <div class="muted">${escapeHtml(a.detail)}</div>
                    </div>
                    <span class="badge badge-info">${escapeHtml(a.badge)}</span>
                </li>`).join("")
            : `<li class="muted">No recent activity yet.</li>`;

        const zBody = document.getElementById("zoneStatsBody");
        zBody.innerHTML = d.zoneStatistics.length
            ? d.zoneStatistics.map(z => `
                <tr>
                    <td>${escapeHtml(z.zoneName)}</td>
                    <td>${escapeHtml(z.soilType)}</td>
                    <td>${escapeHtml(z.cropName)}</td>
                    <td>${z.activeValveCount} / ${z.valveCount}</td>
                    <td>${z.scheduleCount}</td>
                </tr>`).join("")
            : `<tr><td colspan="5" class="muted">No zones configured yet.</td></tr>`;
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

async function populateZoneSelects() {
    const res = await apiRequest("/api/zones");
    cachedZones = res.data || [];
    const options = cachedZones.length
        ? cachedZones.map(z => `<option value="${z.zoneId}">${escapeHtml(z.zoneName)} (${escapeHtml(z.cropName)})</option>`).join("")
        : `<option value="">No zones available</option>`;
    document.getElementById("valveZoneId").innerHTML = options;
    document.getElementById("scheduleZoneId").innerHTML = options;
    await updateScheduleValveOptions();
}

async function updateScheduleValveOptions() {
    const zoneId = document.getElementById("scheduleZoneId").value;
    const url = zoneId ? `/api/valves?zoneId=${encodeURIComponent(zoneId)}` : "/api/valves";
    const res = await apiRequest(url);
    cachedValves = res.data || [];
    const valveSelect = document.getElementById("scheduleValveId");
    valveSelect.innerHTML = cachedValves.length
        ? cachedValves.map(v => `<option value="${v.valveId}">${escapeHtml(v.valveName)} (${escapeHtml(v.valveStatus)})</option>`).join("")
        : `<option value="">No valves in selected zone</option>`;
}

async function loadZones() {
    try {
        const search = document.getElementById("zoneSearch").value.trim();
        const url = search ? `/api/zones?search=${encodeURIComponent(search)}` : "/api/zones";
        const res = await apiRequest(url);
        cachedZones = res.data || [];
        const tbody = document.getElementById("zonesTableBody");
        tbody.innerHTML = cachedZones.length
            ? cachedZones.map(z => `
                <tr>
                    <td>${z.zoneId}</td>
                    <td>${escapeHtml(z.zoneName)}</td>
                    <td>${escapeHtml(z.soilType)}</td>
                    <td>${escapeHtml(z.cropName)}</td>
                    <td>${z.valveCount ?? 0}</td>
                    <td>${z.scheduleCount ?? 0}</td>
                    <td>
                        <button class="btn btn-secondary btn-sm" onclick="editZone(${z.zoneId})">Edit</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteZone(${z.zoneId})">Delete</button>
                    </td>
                </tr>`).join("")
            : `<tr><td colspan="7" class="muted">No zones found.</td></tr>`;
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

window.editZone = function (zoneId) {
    const zone = cachedZones.find(z => z.zoneId === zoneId);
    if (!zone) return;
    document.getElementById("zoneId").value = zone.zoneId;
    document.getElementById("zoneName").value = zone.zoneName;
    document.getElementById("soilType").value = zone.soilType;
    document.getElementById("cropName").value = zone.cropName;
    document.getElementById("zoneFormTitle").textContent = "Edit Farm Zone #" + zone.zoneId;
    document.getElementById("cancelZoneEditBtn").classList.remove("hidden");
};

window.deleteZone = async function (zoneId) {
    if (!confirm("Delete this farm zone?")) return;
    try {
        const res = await apiRequest(`/api/zones/${zoneId}`, { method: "DELETE" });
        showGlobalAlert(res.message);
        await loadZones();
        await populateZoneSelects();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

async function loadValves() {
    try {
        await populateZoneSelects();
        const search = document.getElementById("valveSearch").value.trim();
        const status = document.getElementById("valveStatusFilter").value;
        const params = new URLSearchParams();
        if (search) params.set("search", search);
        if (status) params.set("status", status);
        const res = await apiRequest("/api/valves" + (params.toString() ? "?" + params : ""));
        const valves = res.data || [];
        cachedValves = valves;
        const tbody = document.getElementById("valvesTableBody");
        tbody.innerHTML = valves.length
            ? valves.map(v => `
                <tr>
                    <td>${v.valveId}</td>
                    <td>${escapeHtml(v.valveName)}</td>
                    <td>${escapeHtml(v.zoneName)}</td>
                    <td><span class="badge ${v.valveStatus === "ON" ? "badge-on" : "badge-off"}">${escapeHtml(v.valveStatus)}</span></td>
                    <td>
                        <button class="btn btn-secondary btn-sm" onclick="toggleValve(${v.valveId}, '${v.valveStatus === "ON" ? "OFF" : "ON"}')">
                            Turn ${v.valveStatus === "ON" ? "OFF" : "ON"}
                        </button>
                        <button class="btn btn-secondary btn-sm" onclick="editValve(${v.valveId})">Edit</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteValve(${v.valveId})">Delete</button>
                    </td>
                </tr>`).join("")
            : `<tr><td colspan="5" class="muted">No valves found.</td></tr>`;
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

window.toggleValve = async function (valveId, nextStatus) {
    try {
        const res = await apiRequest(`/api/valves/${valveId}/status`, {
            method: "PATCH",
            body: JSON.stringify({ valveStatus: nextStatus })
        });
        showGlobalAlert(res.message);
        await loadValves();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

window.editValve = function (valveId) {
    const valve = cachedValves.find(v => v.valveId === valveId);
    if (!valve) return;
    document.getElementById("valveId").value = valve.valveId;
    document.getElementById("valveZoneId").value = valve.zoneId;
    document.getElementById("valveName").value = valve.valveName;
    document.getElementById("valveStatus").value = valve.valveStatus;
    document.getElementById("valveFormTitle").textContent = "Edit Water Valve #" + valve.valveId;
    document.getElementById("cancelValveEditBtn").classList.remove("hidden");
};

window.deleteValve = async function (valveId) {
    if (!confirm("Delete this water valve?")) return;
    try {
        const res = await apiRequest(`/api/valves/${valveId}`, { method: "DELETE" });
        showGlobalAlert(res.message);
        await loadValves();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

async function loadSchedules() {
    try {
        await populateZoneSelects();
        const search = document.getElementById("scheduleSearch").value.trim();
        const scope = document.getElementById("scheduleScopeFilter").value;
        const params = new URLSearchParams();
        if (search) params.set("search", search);
        if (scope) params.set("scope", scope);
        const res = await apiRequest("/api/schedules" + (params.toString() ? "?" + params : ""));
        const schedules = res.data || [];
        window._schedules = schedules;
        const tbody = document.getElementById("schedulesTableBody");
        tbody.innerHTML = schedules.length
            ? schedules.map(s => `
                <tr>
                    <td>${s.scheduleId}</td>
                    <td>${escapeHtml(s.scheduleDate)}</td>
                    <td>${escapeHtml(s.startTime)}</td>
                    <td>${s.duration} min</td>
                    <td>${escapeHtml(s.zoneName)}</td>
                    <td>${escapeHtml(s.valveName)}</td>
                    <td>
                        <button class="btn btn-secondary btn-sm" onclick="editSchedule(${s.scheduleId})">Edit</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteSchedule(${s.scheduleId})">Delete</button>
                    </td>
                </tr>`).join("")
            : `<tr><td colspan="7" class="muted">No irrigation schedules found.</td></tr>`;
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

window.editSchedule = async function (scheduleId) {
    const s = (window._schedules || []).find(item => item.scheduleId === scheduleId);
    if (!s) return;
    document.getElementById("scheduleId").value = s.scheduleId;
    document.getElementById("scheduleZoneId").value = s.zoneId;
    await updateScheduleValveOptions();
    document.getElementById("scheduleValveId").value = s.valveId;
    document.getElementById("scheduleDate").value = s.scheduleDate;
    document.getElementById("scheduleStartTime").value = String(s.startTime).slice(0, 5);
    document.getElementById("scheduleDuration").value = s.duration;
    document.getElementById("scheduleFormTitle").textContent = "Edit Schedule #" + s.scheduleId;
    document.getElementById("cancelScheduleEditBtn").classList.remove("hidden");
};

window.deleteSchedule = async function (scheduleId) {
    if (!confirm("Delete this schedule?")) return;
    try {
        const res = await apiRequest(`/api/schedules/${scheduleId}`, { method: "DELETE" });
        showGlobalAlert(res.message);
        await loadSchedules();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

async function loadLocations() {
    try {
        const res = await apiRequest("/api/locations");
        const locations = res.data || [];
        window._locations = locations;
        const tbody = document.getElementById("locationsTableBody");
        tbody.innerHTML = locations.length
            ? locations.map((loc, idx) => `
                <tr>
                    <td>${escapeHtml(loc.locationName)}</td>
                    <td>${loc.latitude}</td>
                    <td>${loc.longitude}</td>
                    <td>
                        <button class="btn btn-secondary btn-sm" onclick="fetchSavedLocationWeather(${idx})">Weather</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteLocation(${loc.locationId})">Delete</button>
                    </td>
                </tr>`).join("")
            : `<tr><td colspan="4" class="muted">No saved farm locations yet.</td></tr>`;

        if (locations.length > 0 && document.getElementById("weatherCard").classList.contains("hidden")) {
            const first = locations[0];
            fetchWeather(first.latitude, first.longitude, first.locationName);
        }
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

window.fetchSavedLocationWeather = function (index) {
    const loc = (window._locations || [])[index];
    if (!loc) return;
    fetchWeather(loc.latitude, loc.longitude, loc.locationName);
};

window.fetchWeather = async function (lat, lon, name) {
    try {
        const params = new URLSearchParams({ lat, lon });
        if (name) params.set("locationName", name);
        const res = await apiRequest("/api/weather?" + params.toString());
        const w = res.data;
        document.getElementById("weatherCard").classList.remove("hidden");
        document.getElementById("weatherTitle").textContent = `Weather: ${w.locationName} (${w.weatherCondition})`;
        document.getElementById("weatherSource").textContent = w.dataSource;
        document.getElementById("weatherNote").textContent = w.soilMoistureNote;
        document.getElementById("weatherCurrent").innerHTML = `
            <div class="kpi-card"><div class="kpi-label">Temperature</div><div class="kpi-value">${w.temperatureCelsius} &deg;C</div></div>
            <div class="kpi-card"><div class="kpi-label">Atmospheric Humidity</div><div class="kpi-value">${w.atmosphericHumidityPercent}%</div></div>
            <div class="kpi-card"><div class="kpi-label">Wind Speed</div><div class="kpi-value">${w.windSpeedKmh} km/h</div></div>
            <div class="kpi-card"><div class="kpi-label">Current Rainfall</div><div class="kpi-value">${w.currentRainfallMm} mm</div></div>
        `;
        document.getElementById("weatherAdvisories").innerHTML = (w.advisorySuggestions || [])
            .map(item => `<li>${escapeHtml(item)}</li>`).join("");
        document.getElementById("weatherForecast").innerHTML = (w.forecast || [])
            .map(day => `
                <div class="forecast-card">
                    <strong>${escapeHtml(day.date)}</strong>
                    <div class="muted">${escapeHtml(day.weatherCondition)}</div>
                    <div>${day.tempMinCelsius}&deg;C – ${day.tempMaxCelsius}&deg;C</div>
                    <div class="muted">Rain: ${day.precipitationSumMm} mm (${day.precipitationProbabilityMax}%)</div>
                </div>`).join("");
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

window.deleteLocation = async function (locationId) {
    if (!confirm("Delete this saved location?")) return;
    try {
        const res = await apiRequest(`/api/locations/${locationId}`, { method: "DELETE" });
        showGlobalAlert(res.message);
        await loadLocations();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
};

async function loadAnalytics() {
    try {
        const res = await apiRequest("/api/analytics");
        const a = res.data;
        document.getElementById("analyticsKpis").innerHTML = `
            <div class="kpi-card"><div class="kpi-label">Zones</div><div class="kpi-value">${a.totalZones}</div></div>
            <div class="kpi-card"><div class="kpi-label">Active Valves</div><div class="kpi-value">${a.activeValves} / ${a.totalValves}</div></div>
            <div class="kpi-card"><div class="kpi-label">Total Schedules</div><div class="kpi-value">${a.totalSchedules}</div></div>
            <div class="kpi-card"><div class="kpi-label">Scheduled Minutes</div><div class="kpi-value">${a.totalScheduledMinutes}</div></div>
        `;
        document.getElementById("soilDistBody").innerHTML = (a.soilTypeDistribution || [])
            .map(s => `<tr><td>${escapeHtml(s.label)}</td><td>${s.count}</td></tr>`).join("") || `<tr><td colspan="2" class="muted">No data</td></tr>`;
        document.getElementById("dailySummaryBody").innerHTML = (a.dailyScheduleSummaries || [])
            .map(d => `<tr><td>${escapeHtml(d.scheduleDate)}</td><td>${d.scheduleCount}</td><td>${d.totalDurationMinutes}</td></tr>`).join("") || `<tr><td colspan="3" class="muted">No data</td></tr>`;
        document.getElementById("analyticsZoneBody").innerHTML = (a.zoneScheduleStats || [])
            .map(z => `<tr><td>${escapeHtml(z.zoneName)}</td><td>${escapeHtml(z.cropName)}</td><td>${z.valveCount}</td><td>${z.scheduleCount}</td><td>${z.totalDurationMinutes}</td></tr>`).join("") || `<tr><td colspan="5" class="muted">No data</td></tr>`;
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
}

document.addEventListener("DOMContentLoaded", async () => {
    document.querySelectorAll(".nav-btn").forEach(btn => {
        btn.addEventListener("click", () => switchSection(btn.dataset.section));
    });

    document.getElementById("logoutBtn").addEventListener("click", async () => {
        await fetch("/api/auth/logout", { method: "POST" });
        window.location.href = "/login";
    });

    document.getElementById("zoneForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const zoneId = document.getElementById("zoneId").value;
        const body = {
            zoneName: document.getElementById("zoneName").value.trim(),
            soilType: document.getElementById("soilType").value.trim(),
            cropName: document.getElementById("cropName").value.trim()
        };
        try {
            const res = await apiRequest(zoneId ? `/api/zones/${zoneId}` : "/api/zones", {
                method: zoneId ? "PUT" : "POST",
                body: JSON.stringify(body)
            });
            showGlobalAlert(res.message);
            e.target.reset();
            document.getElementById("zoneId").value = "";
            document.getElementById("zoneFormTitle").textContent = "Add Farm Zone";
            document.getElementById("cancelZoneEditBtn").classList.add("hidden");
            await loadZones();
        } catch (err) {
            showGlobalAlert(err.message, true);
        }
    });

    document.getElementById("cancelZoneEditBtn").addEventListener("click", () => {
        document.getElementById("zoneForm").reset();
        document.getElementById("zoneId").value = "";
        document.getElementById("zoneFormTitle").textContent = "Add Farm Zone";
        document.getElementById("cancelZoneEditBtn").classList.add("hidden");
    });

    document.getElementById("zoneFilterBtn").addEventListener("click", loadZones);

    document.getElementById("valveForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const valveId = document.getElementById("valveId").value;
        const body = {
            zoneId: Number(document.getElementById("valveZoneId").value),
            valveName: document.getElementById("valveName").value.trim(),
            valveStatus: document.getElementById("valveStatus").value
        };
        try {
            const res = await apiRequest(valveId ? `/api/valves/${valveId}` : "/api/valves", {
                method: valveId ? "PUT" : "POST",
                body: JSON.stringify(body)
            });
            showGlobalAlert(res.message);
            e.target.reset();
            document.getElementById("valveId").value = "";
            document.getElementById("valveFormTitle").textContent = "Add Water Valve";
            document.getElementById("cancelValveEditBtn").classList.add("hidden");
            await loadValves();
        } catch (err) {
            showGlobalAlert(err.message, true);
        }
    });

    document.getElementById("cancelValveEditBtn").addEventListener("click", () => {
        document.getElementById("valveForm").reset();
        document.getElementById("valveId").value = "";
        document.getElementById("valveFormTitle").textContent = "Add Water Valve";
        document.getElementById("cancelValveEditBtn").classList.add("hidden");
    });

    document.getElementById("valveFilterBtn").addEventListener("click", loadValves);
    document.getElementById("scheduleZoneId").addEventListener("change", updateScheduleValveOptions);

    document.getElementById("scheduleForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const scheduleId = document.getElementById("scheduleId").value;
        const body = {
            zoneId: Number(document.getElementById("scheduleZoneId").value),
            valveId: Number(document.getElementById("scheduleValveId").value),
            scheduleDate: document.getElementById("scheduleDate").value,
            startTime: document.getElementById("scheduleStartTime").value,
            duration: Number(document.getElementById("scheduleDuration").value)
        };
        try {
            const res = await apiRequest(scheduleId ? `/api/schedules/${scheduleId}` : "/api/schedules", {
                method: scheduleId ? "PUT" : "POST",
                body: JSON.stringify(body)
            });
            showGlobalAlert(res.message);
            e.target.reset();
            document.getElementById("scheduleId").value = "";
            document.getElementById("scheduleFormTitle").textContent = "Add Irrigation Schedule";
            document.getElementById("cancelScheduleEditBtn").classList.add("hidden");
            await loadSchedules();
        } catch (err) {
            showGlobalAlert(err.message, true);
        }
    });

    document.getElementById("cancelScheduleEditBtn").addEventListener("click", () => {
        document.getElementById("scheduleForm").reset();
        document.getElementById("scheduleId").value = "";
        document.getElementById("scheduleFormTitle").textContent = "Add Irrigation Schedule";
        document.getElementById("cancelScheduleEditBtn").classList.add("hidden");
    });

    document.getElementById("scheduleFilterBtn").addEventListener("click", loadSchedules);

    document.getElementById("citySearchBtn").addEventListener("click", async () => {
        const query = document.getElementById("citySearchInput").value.trim();
        try {
            const res = await apiRequest(`/api/weather/search?query=${encodeURIComponent(query)}`);
            const cities = res.data || [];
            window._cityResults = cities;
            const container = document.getElementById("citySearchResults");
            container.innerHTML = cities.map((item, idx) => {
                const label = [item.name, item.admin1, item.country].filter(Boolean).join(", ");
                return `<button type="button" class="btn btn-secondary btn-sm"
                    onclick="selectCityByIndex(${idx})">
                    ${escapeHtml(label)}
                </button>`;
            }).join("") || `<span class="muted">No matching cities found.</span>`;
        } catch (err) {
            showGlobalAlert(err.message, true);
        }
    });

    window.selectCityByIndex = function (index) {
        const item = (window._cityResults || [])[index];
        if (!item) return;
        const label = [item.name, item.admin1, item.country].filter(Boolean).join(", ");
        document.getElementById("locationName").value = label;
        document.getElementById("locationLat").value = item.latitude;
        document.getElementById("locationLon").value = item.longitude;
        fetchWeather(item.latitude, item.longitude, label);
    };

    document.getElementById("useGpsBtn").addEventListener("click", () => {
        if (!navigator.geolocation) {
            showGlobalAlert("Geolocation is not supported by your browser.", true);
            return;
        }
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                const lat = pos.coords.latitude.toFixed(6);
                const lon = pos.coords.longitude.toFixed(6);
                document.getElementById("locationLat").value = lat;
                document.getElementById("locationLon").value = lon;
                if (!document.getElementById("locationName").value.trim()) {
                    document.getElementById("locationName").value = `Farm (${lat}, ${lon})`;
                }
                fetchWeather(lat, lon, "");
            },
            () => showGlobalAlert("Unable to retrieve GPS location.", true)
        );
    });

    document.getElementById("locationForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const res = await apiRequest("/api/locations", {
                method: "POST",
                body: JSON.stringify({
                    locationName: document.getElementById("locationName").value.trim(),
                    latitude: Number(document.getElementById("locationLat").value),
                    longitude: Number(document.getElementById("locationLon").value)
                })
            });
            showGlobalAlert(res.message);
            await loadLocations();
        } catch (err) {
            showGlobalAlert(err.message, true);
        }
    });

    document.getElementById("loadWeatherBtn").addEventListener("click", () => {
        const lat = document.getElementById("locationLat").value;
        const lon = document.getElementById("locationLon").value;
        const name = document.getElementById("locationName").value.trim();
        if (!lat || !lon) {
            showGlobalAlert("Enter latitude and longitude first.", true);
            return;
        }
        fetchWeather(lat, lon, name);
    });

    try {
        await loadCurrentUser();
        await loadDashboard();
    } catch (err) {
        showGlobalAlert(err.message, true);
    }
});
