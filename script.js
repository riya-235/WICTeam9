import * as maplibregl from 'https://unpkg.com/maplibre-gl@6.16.0/dist/maplibre-gl.mjs';
import { apiRequest } from "./firebase.js";

const map = new maplibregl.Map({
    container: 'map',
    style: 'https://tiles.openfreemap.org/styles/liberty',
    center: [-117.2340, 32.8801],
    zoom: 14,
    
    //restrict the zoom range to prevent users from zooming out too far or in too close
    minZoom: 15,
    maxZoom: 20,
});

map.addControl(new maplibregl.NavigationControl());


// Report counts are made up for testing purposes.
// Real campus locations and report counts
let campusLocations = [];
let mapMarkers = [];

// Keep track of campus location loading
let locationLoadPromise = null;

const locationSubmitButton = document.querySelector(
    '#symptom-form button[type="submit"]'
);

const locationStatus = document.getElementById("confirmation");

// Load locations with retries if the backend is waking up
async function loadCampusLocations() {
    if (campusLocations.length > 0) {
        return campusLocations;
    }

    if (locationLoadPromise) {
        return locationLoadPromise;
    }

    locationSubmitButton.disabled = true;
    locationStatus.textContent = "Connecting to server...";

    locationLoadPromise = (async () => {
        for (let attempt = 1; attempt <= 5; attempt++) {
            try {
                const locations = await apiRequest(
                    "/api/reports/summary"
                );

                if (!Array.isArray(locations) ||
                    locations.length === 0) {
                    throw new Error("No campus locations returned");
                }

                campusLocations = locations;
                locationSubmitButton.disabled = false;
                locationStatus.textContent = "";

                return campusLocations;

            } catch (error) {
                console.warn(
                    `Location loading attempt ${attempt} failed:`,
                    error
                );

                if (attempt === 5) {
                    locationStatus.style.color = "#b00020";
                    locationStatus.textContent =
                        "Unable to connect to server. Please refresh and try again.";
                    throw error;
                }

                await new Promise(resolve =>
                    setTimeout(resolve, 5000)
                );
            }
        }
    })();

    try {
        return await locationLoadPromise;
    } finally {
        locationLoadPromise = null;
    }
}
// Retrieve report counts from the backend
async function updateMap(refresh = false) {

    if (refresh && campusLocations.length > 0) {
        campusLocations = await apiRequest("/api/reports/summary");
    } else {
        campusLocations = await loadCampusLocations();
    }

    // Remove previous markers
    mapMarkers.forEach(marker => marker.remove());
    mapMarkers = [];

    campusLocations.forEach(location => {

        const count = location.reportCount;

        // Do not display locations with zero reports
        if (count === 0) return;

        const dotSize = Math.min(50, 16 + count * 1.5);

        const dot = document.createElement("div");

        dot.style.width = `${dotSize}px`;
        dot.style.height = `${dotSize}px`;
        dot.style.borderRadius = "50%";

        // Color based on number of active reports
        if (count <= 3) {
            dot.style.backgroundColor = "#EAC54F";
        } else if (count <= 7) {
            dot.style.backgroundColor = "#F28C28";
        } else {
            dot.style.backgroundColor = "#D95C5C";
        }

        dot.style.border = "2px solid white";
        dot.style.boxShadow =
            "0 1px 5px rgba(0, 0, 0, 0.35)";
        dot.style.cursor = "pointer";

        const popup = new maplibregl.Popup({
            offset: 12
        }).setText(
            `${location.name}: ${count} active symptom reports`
        );

        const marker = new maplibregl.Marker({
            element: dot,
            anchor: "center"
        })
            .setLngLat([
                location.longitude,
                location.latitude
            ])
            .setPopup(popup)
            .addTo(map);

        mapMarkers.push(marker);
    });
}

// Load real report counts on page load
updateMap().catch(error => {
    console.error("Unable to load campus reports:", error);
});
// FRONTEND NAVIGATION TABS

const tabButtons = document.querySelectorAll(".tab-button");
const tabPages = document.querySelectorAll(".tab-page");

function openTab(tabId) {

    tabPages.forEach(page => {
        page.classList.remove("active");
    });

    tabButtons.forEach(button => {
        button.classList.remove("active");
    });

    document.getElementById(tabId)
        .classList.add("active");

    document.querySelector(`[data-tab="${tabId}"]`)
        .classList.add("active");

    // Resize the map when returning to the map tab
    if (tabId === "map-page") {
        requestAnimationFrame(() => {
            map.resize();
        });
    }
}

tabButtons.forEach(button => {

    button.addEventListener("click", () => {

        openTab(button.dataset.tab);

    });

});

// SAMPLE SYMPTOM REPORTS

// DASHBOARD INTEGRATION

let frontendReports = [];

// Convert coordinates into a campus location name
function getLocationName(location) {

    let closest = null;
    let minDistance = Infinity;

    campusLocations.forEach(campus => {

        const distance = Math.hypot(
            (campus.latitude - location.latitude),
            (campus.longitude - location.longitude) *
                Math.cos(location.latitude * Math.PI / 180)
        );

        if (distance < minDistance) {
            minDistance = distance;
            closest = campus;
        }
    });

    return closest ? closest.name : "Unknown location";
}

// Retrieve and display active reports
async function updateDashboard() {

    try {

        if (campusLocations.length === 0) {
            await updateMap();
        }

        frontendReports = await apiRequest("/api/reports");

        const reportTable =
            document.getElementById("report-table");

        reportTable.replaceChildren();

        frontendReports.forEach(report => {

            const row = document.createElement("tr");

            const symptoms = report.symptoms.map(symptom =>
                symptom.toLowerCase()
                    .replace(/_/g, " ")
                    .replace(/\b\w/g, char => char.toUpperCase())
            );

            const values = [
                report.loggedDate,
                getLocationName(report.location),
                symptoms.join(", ")
            ];

            values.forEach(value => {

                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);

            });

            reportTable.appendChild(row);
        });

        document.getElementById("total-reports")
            .textContent = frontendReports.length;

        const uniqueLocations = new Set(
            frontendReports.map(report =>
                getLocationName(report.location)
            )
        );

        document.getElementById("total-locations")
            .textContent = uniqueLocations.size;

    } catch (error) {

        console.error("Unable to load dashboard:", error);

        document.getElementById("total-reports")
            .textContent = "Unavailable";

        document.getElementById("total-locations")
            .textContent = "Unavailable";
    }
}


// SYMPTOM SUBMISSION FORM

const symptomForm = document.getElementById("symptom-form");

symptomForm.addEventListener("submit", async event => {

    event.preventDefault();

    const confirmation = document.getElementById("confirmation");
    const submitButton = symptomForm.querySelector('button[type="submit"]');

    const checkedSymptoms = Array.from(
        document.querySelectorAll('input[name="symptoms"]:checked')
    ).map(box => box.value.toUpperCase().replace(/\s+/g, "_"));

    if (checkedSymptoms.length === 0) {
        confirmation.style.color = "#b00020";
        confirmation.textContent = "Please select at least one symptom.";
        return;
    }

    if (campusLocations.length === 0) {
    	confirmation.style.color = "#b00020";
    	confirmation.textContent =
        	"Still connecting to the server. Please wait.";
    	return;
    }

    const selectedLocation = document.getElementById("location").value;

    const campusLocation = campusLocations.find(
        location => location.name === selectedLocation
    );

    if (!campusLocation) {
        confirmation.style.color = "#b00020";
        confirmation.textContent = "Campus location unavailable. Please refresh and try again.";
        return;
    }

    const newReport = {
        location: {
            latitude: campusLocation.latitude,
            longitude: campusLocation.longitude
        },
        symptoms: checkedSymptoms,
        severity: document.getElementById("severity").value
    };

    submitButton.disabled = true;
    confirmation.style.color = "";
    confirmation.textContent = "Submitting report...";

    try {

        await apiRequest("/api/reports", {
            method: "POST",
            body: JSON.stringify(newReport)
        });

        symptomForm.reset();
        setReportDate();

        confirmation.style.color = "green";
        confirmation.textContent = "Report submitted successfully!";

	updateMap(true).catch(error => console.error(error));
	updateDashboard();

    } catch (error) {

        confirmation.style.color = "#b00020";
        confirmation.textContent = error.message;

    } finally {

        submitButton.disabled = false;

    }
});


// DEFAULT DATE

function setReportDate() {

    const today = new Date();

    const year = today.getFullYear();

    const month = String(today.getMonth() + 1)
        .padStart(2, "0");

    const day = String(today.getDate())
        .padStart(2, "0");

    document.getElementById("report-date").value =
        `${year}-${month}-${day}`;

}

setReportDate();

updateDashboard();
