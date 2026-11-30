import * as maplibregl from 'https://unpkg.com/maplibre-gl@6.16.0/dist/maplibre-gl.mjs';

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
// Coordinates are approximate campus locations.

const sampleReports = [
    {
        location: "Revelle College",
        coordinates: [-117.2410, 32.8758],
        reports: 4
    },
    {
        location: "John Muir College",
        coordinates: [-117.2430, 32.8800],
        reports: 7
    },
    {
        location: "Thurgood Marshall College",
        coordinates: [-117.2350, 32.8815],
        reports: 3
    },
    {
        location: "Earl Warren College",
        coordinates: [-117.2340, 32.8840],
        reports: 6
    },
    {
        location: "Eleanor Roosevelt College",
        coordinates: [-117.2420, 32.8835],
        reports: 2
    },
    {
        location: "Sixth College",
        coordinates: [-117.2370, 32.8785],
        reports: 9
    },
    {
        location: "Seventh College",
        coordinates: [-117.2310, 32.8785],
        reports: 5
    },
    {
        location: "Eighth College",
        coordinates: [-117.2290, 32.8815],
        reports: 3
    },
    {
        location: "Geisel Library",
        coordinates: [-117.2374, 32.8812],
        reports: 12
    },
    {
        location: "Price Center",
        coordinates: [-117.2340, 32.8792],
        reports: 5
    }
];

sampleReports.forEach((report) => {

    // More reports = larger dot
    const dotSize = 16 + report.reports * 1.5;

    const dot = document.createElement('div');

    dot.style.width = `${dotSize}px`;
    dot.style.height = `${dotSize}px`;
    dot.style.borderRadius = '50%';

    
    dot.style.backgroundColor = '#D95C5C';

   
    dot.style.border = '2px solid white';
    dot.style.boxShadow = '0 1px 5px rgba(0, 0, 0, 0.35)';
    dot.style.cursor = 'pointer';

    // Add a popup showing the sample report count
    const popup = new maplibregl.Popup({
        offset: 12
    }).setText(
        `${report.location}: ${report.reports} sample flu reports`
    );

    // Place the dot on the map
    new maplibregl.Marker({
        element: dot,
        anchor: 'center'
    })
        .setLngLat(report.coordinates)
        .setPopup(popup)
        .addTo(map);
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

// Temporary frontend data
// Replace with backend data when connected

let frontendReports = [];

// UPDATE DASHBOARD

function updateDashboard() {

    const reportTable =
        document.getElementById("report-table");

    reportTable.replaceChildren();

    // Display each report

    frontendReports.forEach(report => {

        const row = document.createElement("tr");

        [report.date, report.location, report.symptoms.join(", ")]
            .forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value;

                row.appendChild(cell);

            });

        reportTable.appendChild(row);

    });

    // Update total number of reports

    document.getElementById("total-reports")
        .textContent = frontendReports.length;

    // Count unique reported locations

    const uniqueLocations = new Set(

        frontendReports.map(report => report.location)

    );

    document.getElementById("total-locations")
        .textContent = uniqueLocations.size;

}

// SYMPTOM SUBMISSION FORM

const symptomForm =
    document.getElementById("symptom-form");

symptomForm.addEventListener("submit", event => {

    // Prevent the website from refreshing

    event.preventDefault();

    const confirmation =
        document.getElementById("confirmation");

    // Collect every checked symptom box into a list

    const checkedSymptoms = Array.from(
        document.querySelectorAll('input[name="symptoms"]:checked')
    ).map(box => box.value);

    // Checkboxes can't be "required" as a group, so check by hand

    if (checkedSymptoms.length === 0) {
        confirmation.style.color = "#b00020";
        confirmation.textContent = "Please select at least one symptom.";
        return;
    }

    // Collect the form information

    const newReport = {

        location:
            document.getElementById("location").value,

        symptoms: checkedSymptoms,

        severity:
            document.getElementById("severity").value,

        date:
            document.getElementById("report-date").value

    };

    // Add report to the beginning of the list

    frontendReports.unshift(newReport);

    // Update the dashboard

    updateDashboard();

    // Clear the form

    symptomForm.reset();

    setReportDate();

    // Show confirmation

    confirmation.style.color = "";
    confirmation.textContent = "Report submitted successfully!";

    // Automatically open the dashboard

    openTab("dashboard-page");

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
