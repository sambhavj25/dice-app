const STORAGE_KEY = "dice_admin_state_v1";

const defaultState = {
  announcements: [
    { id: "ann-1", title: "Prototype review due Friday", description: "Upload your DECA hardware demo video before 5:00 PM.", time: "2h ago" },
    { id: "ann-2", title: "IoT kit issue window", description: "Collect ESP32 boards at Turing Block Lab 108, 2:00–4:30 PM.", time: "5h ago" }
  ],
  events: [
    { id: "evt-1", category: "Workshop", time: "18 Dec · 10:00 AM", title: "Embedded AI & Edge Robotics", venue: "Turing Block, Lab 204", url: "https://forms.gle/dice-embedded-ai-workshop" },
    { id: "evt-2", category: "Hackathon", time: "21 Dec · 09:30 AM", title: "DICE Winter Hardware Sprint", venue: "Exploretorium Hall", url: "https://forms.gle/dice-winter-hardware-sprint" }
  ],
  projects: [
    { id: "prj-1", code: "PRJ-09", tag: "Grant · Patent Filed", title: "EV Battery Thermal Telemetry", roles: "Embedded C, PCB Design", description: "Real-time CAN bus sensor array for two-wheeler electric packs." },
    { id: "prj-2", code: "PRJ-07", tag: "Robotics Lab", title: "Autonomous Campus Drone", roles: "Computer Vision, ROS2", description: "Vision-guided quadcopter for agricultural field mapping." }
  ],
  diceApplications: [
    { id: "app-1", name: "Aarav Sharma", roll: "2310990142", branch: "B.E. CSE · Sem 4", track: "Robotics & Embedded", pitch: "Built an ESP32 line-follower and want to work on autonomous campus rovers.", status: "Pending" },
    { id: "app-2", name: "Riya Verma", roll: "2310990218", branch: "B.E. ECE · Sem 4", track: "VLSI & Hardware", pitch: "Interested in FPGA synthesis and sensor interfacing.", status: "Accepted" }
  ],
  projectApplications: [
    { id: "pa-1", projectCode: "PRJ-09", projectTitle: "EV Battery Thermal Telemetry", student: "Kabir Gill (2310990311)", note: "Worked with STM32 CAN bus drivers in semester 3.", status: "Pending" }
  ]
};

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : structuredClone(defaultState);
  } catch {
    return structuredClone(defaultState);
  }
}

function saveState(state) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

let state = loadState();

// Tab switching
document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(`tab-${btn.dataset.tab}`).classList.add("active");
  });
});

function renderAll() {
  // Announcements
  const annList = document.getElementById("announcements-list");
  annList.innerHTML = state.announcements.map((a) => `
    <li>
      <strong>${a.title}</strong> <span class="mono muted">(${a.time})</span>
      <div class="muted" style="margin-top:4px;">${a.description}</div>
    </li>
  `).join("");

  // Events
  const evtList = document.getElementById("events-list");
  evtList.innerHTML = state.events.map((e) => `
    <li>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span class="tag">${e.category}</span>
        <span class="mono muted">${e.time}</span>
      </div>
      <div style="margin-top:6px;"><strong>${e.title}</strong></div>
      <div class="muted">${e.venue}</div>
      <a href="${e.url}" target="_blank" rel="noopener">Registration Link ↗</a>
    </li>
  `).join("");

  // Projects
  const prjList = document.getElementById("projects-list");
  prjList.innerHTML = state.projects.map((p) => `
    <li>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span class="tag">${p.tag}</span>
        <span class="mono muted">${p.code}</span>
      </div>
      <div style="margin-top:6px;"><strong>${p.title}</strong></div>
      <div class="muted">Roles: ${p.roles}</div>
    </li>
  `).join("");

  // DICE Applications
  const diceApps = document.getElementById("dice-apps-list");
  diceApps.innerHTML = state.diceApplications.map((app) => {
    const badgeClass = app.status === "Accepted" ? "accepted" : app.status === "Needs Revision" ? "rejected" : "";
    return `
      <div class="card">
        <div class="card-header">
          <div>
            <strong>${app.name}</strong>
            <span class="mono muted"> · ${app.roll} · ${app.branch}</span>
          </div>
          <span class="tag ${badgeClass}">${app.status}</span>
        </div>
        <div class="muted">Track: <strong>${app.track}</strong></div>
        <p style="margin-top:8px;font-size:13px;">${app.pitch}</p>
        <div class="app-card-actions">
          <button class="btn-accept" onclick="updateDiceAppStatus('${app.id}', 'Accepted')">Accept &amp; Unlock WhatsApp</button>
          <button class="btn-secondary" onclick="updateDiceAppStatus('${app.id}', 'Needs Revision')">Needs Revision</button>
          ${app.status === "Accepted" ? '<span class="mono muted">WhatsApp button active on student app</span>' : ""}
        </div>
      </div>
    `;
  }).join("");

  // Project Applications
  const projApps = document.getElementById("project-apps-list");
  projApps.innerHTML = state.projectApplications.map((pa) => {
    const badgeClass = pa.status === "Approved" ? "accepted" : pa.status === "Declined" ? "rejected" : "";
    return `
      <div class="card">
        <div class="card-header">
          <div>
            <strong>${pa.student}</strong>
            <span class="mono muted"> · ${pa.projectCode} (${pa.projectTitle})</span>
          </div>
          <span class="tag ${badgeClass}">${pa.status}</span>
        </div>
        <p style="margin-top:6px;font-size:13px;">${pa.note}</p>
        <div class="app-card-actions">
          <button class="btn-accept" onclick="updateProjectAppStatus('${pa.id}', 'Approved')">Approve</button>
          <button class="btn-secondary" onclick="updateProjectAppStatus('${pa.id}', 'Declined')">Decline</button>
        </div>
      </div>
    `;
  }).join("");
}

window.updateDiceAppStatus = (id, status) => {
  state.diceApplications = state.diceApplications.map((a) => (a.id === id ? { ...a, status } : a));
  saveState(state);
  renderAll();
};

window.updateProjectAppStatus = (id, status) => {
  state.projectApplications = state.projectApplications.map((p) => (p.id === id ? { ...p, status } : p));
  saveState(state);
  renderAll();
};

document.getElementById("announcement-form").addEventListener("submit", (e) => {
  e.preventDefault();
  const title = document.getElementById("ann-title").value.trim();
  const description = document.getElementById("ann-desc").value.trim();
  state.announcements.unshift({ id: `ann-${Date.now()}`, title, description, time: "Just now" });
  saveState(state);
  e.target.reset();
  renderAll();
});

document.getElementById("event-form").addEventListener("submit", (e) => {
  e.preventDefault();
  const title = document.getElementById("evt-title").value.trim();
  const category = document.getElementById("evt-category").value;
  const time = document.getElementById("evt-time").value.trim();
  const venue = document.getElementById("evt-venue").value.trim();
  const url = document.getElementById("evt-url").value.trim();
  state.events.unshift({ id: `evt-${Date.now()}`, category, time, title, venue, url });
  saveState(state);
  e.target.reset();
  renderAll();
});

document.getElementById("project-form").addEventListener("submit", (e) => {
  e.preventDefault();
  const code = document.getElementById("prj-code").value.trim();
  const tag = document.getElementById("prj-tag").value.trim();
  const title = document.getElementById("prj-title").value.trim();
  const roles = document.getElementById("prj-roles").value.trim();
  const description = document.getElementById("prj-desc").value.trim();
  state.projects.unshift({ id: `prj-${Date.now()}`, code, tag, title, roles, description });
  saveState(state);
  e.target.reset();
  renderAll();
});

renderAll();
