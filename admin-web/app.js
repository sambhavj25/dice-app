// DICE Admin Dashboard - Authentication, Role-Based Access & Super Admin Management

const ROLE_META = {
  SUPER_ADMIN: {
    label: "Super Admin",
    badgeClass: "role-super",
    summary: "Full system control including Admin Account Management, content publishing, and application reviews.",
    permissions: [
      "Add, suspend, and remove Admin accounts",
      "Promote or demote roles (Super Admin / Content Admin / Reviewer)",
      "Manage DICE Members allowlist & all mobile app feeds",
      "Review DICE & Project applications and IdeaBox submissions"
    ]
  },
  CONTENT_ADMIN: {
    label: "Content Admin",
    badgeClass: "role-content",
    summary: "Manage announcements, events, open projects, opportunities, achievements, and push notifications.",
    permissions: [
      "Publish, pin, and archive announcements",
      "Create and update events, projects, opportunities & achievements",
      "Manage DICE Members allowlist (cannot modify Admin accounts)"
    ]
  },
  REVIEWER: {
    label: "Reviewer",
    badgeClass: "role-reviewer",
    summary: "Review student DICE applications, open project applications, and IdeaBox feedback.",
    permissions: [
      "Accept or request revision on DICE membership applications",
      "Update IdeaBox submission statuses & reviewer notes",
      "View admin directory (read-only)"
    ]
  }
};

let currentAdmin = null;
let adminDirectory = [];

const authGate = document.getElementById("auth-gate");
const adminShell = document.getElementById("admin-shell");
const authErrorEl = document.getElementById("auth-error");
const authInfoEl = document.getElementById("auth-info");
const adminsAlertEl = document.getElementById("admins-alert");

function showAlert(el, message, isError = true) {
  el.textContent = message;
  el.className = `alert ${isError ? "alert-error" : "alert-success"}`;
  el.classList.remove("hidden");
}

function clearAlert(el) {
  el.textContent = "";
  el.classList.add("hidden");
}

function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

// Tab switching
document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    const target = btn.dataset.tab;
    if (target === "admins" && currentAdmin?.role !== "SUPER_ADMIN") return;
    document.querySelectorAll(".tab").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(`tab-${target}`).classList.add("active");
  });
});

// Pre-fill Supabase Connection form if stored
(function initConfigForm() {
  const cfg = window.getDiceSupabaseConfig();
  const urlInput = document.getElementById("sb-url-input");
  const keyInput = document.getElementById("sb-key-input");
  const details = document.getElementById("sb-config-details");
  if (!cfg.url.includes("YOUR_PROJECT_REF")) urlInput.value = cfg.url;
  if (!cfg.anonKey.includes("YOUR_SUPABASE_ANON_KEY")) keyInput.value = cfg.anonKey;
  if (!cfg.isConfigured) {
    details.open = true;
    showAlert(authErrorEl, "Configure your Supabase Project URL and Publishable/Anon Key below to enable Admin login.", true);
  }
})();

document.getElementById("sb-config-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(authErrorEl);
  const url = document.getElementById("sb-url-input").value.trim();
  const key = document.getElementById("sb-key-input").value.trim();
  window.setDiceSupabaseConfig(url, key);
  if (window.diceSupabase) {
    showAlert(authInfoEl, "Supabase connection saved. You can now sign in.", false);
    document.getElementById("sb-config-details").open = false;
  } else {
    showAlert(authErrorEl, "Invalid Supabase URL or key.", true);
  }
});

// Verify authenticated user against public.admin_users
async function loadAndVerifyAdminSession() {
  const sb = window.diceSupabase;
  if (!sb) {
    showAuthGate();
    return;
  }
  const { data: sessionData } = await sb.auth.getSession();
  const user = sessionData?.session?.user;
  if (!user || !user.email) {
    showAuthGate();
    return;
  }

  const email = user.email.trim().toLowerCase();
  const { data: adminRow, error } = await sb
    .from("admin_users")
    .select("*")
    .ilike("email", email)
    .maybeSingle();

  if (error) {
    await sb.auth.signOut();
    showAuthGate(`Admin verification failed: ${error.message}. Ensure 005_admin_auth_rbac.sql has been run.`);
    return;
  }
  if (!adminRow) {
    await sb.auth.signOut();
    showAuthGate(`Access denied: ${email} is not registered in admin_users.`);
    return;
  }
  if (!adminRow.is_active) {
    await sb.auth.signOut();
    showAuthGate(`Account suspended: ${email} has been deactivated by a Super Admin.`);
    return;
  }

  currentAdmin = adminRow;
  showAdminShell();
  await Promise.all([fetchOverviewData(), fetchAdminDirectory()]);
}

function showAuthGate(errorMessage = null) {
  currentAdmin = null;
  adminShell.classList.add("hidden");
  authGate.classList.remove("hidden");
  if (errorMessage) {
    showAlert(authErrorEl, errorMessage, true);
  }
}

function showAdminShell() {
  clearAlert(authErrorEl);
  clearAlert(authInfoEl);
  authGate.classList.add("hidden");
  adminShell.classList.remove("hidden");

  const meta = ROLE_META[currentAdmin.role] || ROLE_META.REVIEWER;
  document.getElementById("current-admin-email").textContent = currentAdmin.email;
  const roleBadge = document.getElementById("current-admin-role");
  roleBadge.textContent = meta.label;
  roleBadge.className = `tag ${meta.badgeClass}`;

  document.getElementById("overview-role-label").textContent = meta.label;
  document.getElementById("overview-role-summary").textContent = meta.summary;
  document.getElementById("overview-permissions-list").innerHTML = meta.permissions
    .map((p) => `<li><strong>${escapeHtml(p)}</strong></li>`)
    .join("");

  // Role-based UI gating: Admin Accounts tab is Super Admin only
  const adminsTabBtn = document.getElementById("tab-btn-admins");
  if (currentAdmin.role === "SUPER_ADMIN") {
    adminsTabBtn.classList.remove("hidden");
  } else {
    adminsTabBtn.classList.add("hidden");
    // Ensure non-super-admins stay on Overview if they were on Admins
    document.querySelector('[data-tab="overview"]').click();
  }
}

// Login submit
document.getElementById("admin-login-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(authErrorEl);
  clearAlert(authInfoEl);
  const sb = window.diceSupabase;
  if (!sb) {
    showAlert(authErrorEl, "Please configure your Supabase Project URL and Key first.", true);
    return;
  }
  const btn = document.getElementById("login-submit-btn");
  btn.disabled = true;
  btn.textContent = "Verifying...";

  try {
    const email = document.getElementById("login-email").value.trim().toLowerCase();
    const password = document.getElementById("login-password").value;
    const { error } = await sb.auth.signInWithPassword({ email, password });
    if (error) {
      showAlert(authErrorEl, error.message, true);
      return;
    }
    await loadAndVerifyAdminSession();
  } finally {
    btn.disabled = false;
    btn.textContent = "Sign In to Dashboard";
  }
});

// Sign Out
document.getElementById("signout-btn").addEventListener("click", async () => {
  if (window.diceSupabase) {
    await window.diceSupabase.auth.signOut();
  }
  showAuthGate();
});

// Fetch Admin Directory
async function fetchAdminDirectory() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const { data, error } = await sb
    .from("admin_users")
    .select("*")
    .order("created_at", { ascending: true });

  if (error) {
    showAlert(adminsAlertEl, `Failed to load admin directory: ${error.message}`, true);
    return;
  }
  adminDirectory = data || [];
  document.getElementById("admin-count-badge").textContent = `${adminDirectory.length} Admin${adminDirectory.length === 1 ? "" : "s"}`;
  renderAdminDirectory();
}

// Fetch Dashboard Overview Metrics, Upcoming Events, Recent Activity & Engagement Analytics
async function fetchOverviewData() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const safeQuery = async (promise) => {
    try {
      const { data, error } = await promise;
      return error ? [] : (data || []);
    } catch {
      return [];
    }
  };

  const [
    announcements,
    events,
    opportunities,
    ideas,
    projects,
    achievements,
    diceMembers,
    profiles,
    eventRegs,
    eventBookmarks,
    savedOpps
  ] = await Promise.all([
    safeQuery(sb.from("announcements").select("id,title,category,is_pinned,is_archived,is_members_only,published_at,created_at").order("created_at", { ascending: false })),
    safeQuery(sb.from("events").select("id,title,category,status,date_label,time_label,venue,organizer,is_featured,is_members_only,created_at").order("created_at", { ascending: false })),
    safeQuery(sb.from("opportunities").select("id,title,category,expires_at_millis,created_at").order("created_at", { ascending: false })),
    safeQuery(sb.from("idea_submissions").select("id,title,category,status,submitted_at").order("submitted_at", { ascending: false })),
    safeQuery(sb.from("projects").select("id,title,domain,is_open_for_applications,created_at").order("created_at", { ascending: false })),
    safeQuery(sb.from("achievements").select("id,title,category,date_label,created_at").order("created_at", { ascending: false })),
    safeQuery(sb.from("dice_members").select("email")),
    safeQuery(sb.from("profiles").select("id")),
    safeQuery(sb.from("event_registrations").select("event_id")),
    safeQuery(sb.from("event_bookmarks").select("event_id")),
    safeQuery(sb.from("saved_opportunities").select("opportunity_id"))
  ]);

  const publishedAnnouncements = announcements.filter((a) => !a.is_archived);
  const upcomingEvents = events.filter((e) => e.status === "UPCOMING" || e.status === "POSTPONED");
  const nowMillis = Date.now();
  const activeOpportunities = opportunities.filter((o) => !o.expires_at_millis || Number(o.expires_at_millis) > nowMillis);
  const pendingIdeas = ideas.filter((i) => i.status === "RECEIVED" || i.status === "UNDER_REVIEW");

  document.getElementById("kpi-announcements").textContent = publishedAnnouncements.length;
  document.getElementById("kpi-events").textContent = events.length;
  document.getElementById("kpi-events-sub").textContent = `${upcomingEvents.length} upcoming · ${events.length - upcomingEvents.length} past`;
  document.getElementById("kpi-opportunities").textContent = activeOpportunities.length;
  document.getElementById("kpi-pending-ideas").textContent = pendingIdeas.length;
  document.getElementById("kpi-students").textContent = profiles.length;
  document.getElementById("overview-last-sync").textContent = `Synced ${new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}`;

  renderUpcomingEventsOverview(upcomingEvents, eventRegs);
  renderRecentContentActivity({ announcements, events, opportunities, projects, achievements, ideas });
  renderEngagementAnalytics({
    studentsCount: profiles.length,
    membersCount: diceMembers.length,
    registrationsCount: eventRegs.length,
    bookmarksCount: eventBookmarks.length,
    savedOppsCount: savedOpps.length,
    ideas
  });
}

function renderUpcomingEventsOverview(upcomingEvents, eventRegs) {
  const listEl = document.getElementById("overview-upcoming-events");
  document.getElementById("overview-upcoming-count").textContent = `${upcomingEvents.length} Upcoming`;
  if (!upcomingEvents.length) {
    listEl.innerHTML = `<li class="muted" style="font-size:13px;">No upcoming events scheduled yet.</li>`;
    return;
  }
  const regCounts = {};
  eventRegs.forEach((r) => {
    regCounts[r.event_id] = (regCounts[r.event_id] || 0) + 1;
  });
  listEl.innerHTML = upcomingEvents.slice(0, 5).map((e) => {
    const count = regCounts[e.id] || 0;
    const membersTag = e.is_members_only ? `<span class="tag role-content">Members Only</span>` : "";
    const statusTag = e.status === "POSTPONED" ? `<span class="tag rejected">Postponed</span>` : `<span class="tag">${escapeHtml(e.category)}</span>`;
    return `
      <li>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:4px;">
          <div style="display:flex;gap:6px;align-items:center;">${statusTag}${membersTag}</div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(e.date_label)}${e.time_label ? " · " + escapeHtml(e.time_label) : ""}</span>
        </div>
        <strong style="font-size:14px;">${escapeHtml(e.title)}</strong>
        <div class="muted" style="font-size:12px;margin-top:2px;">${escapeHtml(e.venue)} · <span class="mono">${count} registered</span></div>
      </li>
    `;
  }).join("");
}

function renderRecentContentActivity({ announcements, events, opportunities, projects, achievements, ideas }) {
  const items = [
    ...announcements.slice(0, 4).map((a) => ({
      type: "Announcement",
      title: a.title,
      meta: a.published_at || "Announcement",
      ts: new Date(a.created_at || 0).getTime()
    })),
    ...events.slice(0, 4).map((e) => ({
      type: e.status === "PAST" ? "Past Event" : "Event",
      title: e.title,
      meta: e.date_label || e.venue || "Event",
      ts: new Date(e.created_at || 0).getTime()
    })),
    ...opportunities.slice(0, 3).map((o) => ({
      type: "Opportunity",
      title: o.title,
      meta: o.category,
      ts: new Date(o.created_at || 0).getTime()
    })),
    ...projects.slice(0, 3).map((p) => ({
      type: "Open Project",
      title: p.title,
      meta: p.domain || "DICE Lab",
      ts: new Date(p.created_at || 0).getTime()
    })),
    ...achievements.slice(0, 3).map((a) => ({
      type: "Achievement",
      title: a.title,
      meta: a.date_label || "Hall of Fame",
      ts: new Date(a.created_at || 0).getTime()
    })),
    ...ideas.slice(0, 3).map((i) => ({
      type: "IdeaBox",
      title: i.title,
      meta: i.status,
      ts: new Date(i.submitted_at || 0).getTime()
    }))
  ]
    .sort((a, b) => b.ts - a.ts)
    .slice(0, 6);

  const listEl = document.getElementById("overview-recent-activity");
  if (!items.length) {
    listEl.innerHTML = `<li class="muted" style="font-size:13px;">No content activity recorded yet.</li>`;
    return;
  }
  listEl.innerHTML = items.map((item) => `
    <li>
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:3px;">
        <span class="tag">${escapeHtml(item.type)}</span>
        <span class="mono muted" style="font-size:11px;">${escapeHtml(item.meta)}</span>
      </div>
      <strong style="font-size:13px;">${escapeHtml(item.title)}</strong>
    </li>
  `).join("");
}

function renderEngagementAnalytics({ studentsCount, membersCount, registrationsCount, bookmarksCount, savedOppsCount, ideas }) {
  const maxVal = Math.max(studentsCount, membersCount, registrationsCount, bookmarksCount, savedOppsCount, ideas.length, 1);
  const pct = (v) => Math.max(v > 0 ? 6 : 0, Math.round((v / maxVal) * 100));
  const acceptedIdeas = ideas.filter((i) => i.status === "ACCEPTED").length;
  const pendingIdeas = ideas.filter((i) => i.status === "RECEIVED" || i.status === "UNDER_REVIEW").length;

  const rows = [
    { label: "Event Registrations", value: registrationsCount, cls: "" },
    { label: "Bookmarked Events", value: bookmarksCount, cls: "gold" },
    { label: "Saved Opportunities", value: savedOppsCount, cls: "charcoal" },
    { label: "DICE Lab Members", value: membersCount, cls: "gold" },
    { label: `IdeaBox (${pendingIdeas} pending · ${acceptedIdeas} accepted)`, value: ideas.length, cls: "" }
  ];

  document.getElementById("overview-engagement").innerHTML = rows.map((r) => `
    <div class="metric-row">
      <div class="metric-head">
        <span>${escapeHtml(r.label)}</span>
        <strong class="mono">${r.value}</strong>
      </div>
      <div class="metric-track">
        <div class="metric-fill ${r.cls}" style="width:${pct(r.value)}%;"></div>
      </div>
    </div>
  `).join("");
}

function renderAdminDirectory() {
  const container = document.getElementById("admin-directory-list");
  if (!adminDirectory.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No admin accounts found.</div>`;
    return;
  }
  const isSuper = currentAdmin?.role === "SUPER_ADMIN";
  container.innerHTML = adminDirectory.map((adm) => {
    const meta = ROLE_META[adm.role] || ROLE_META.REVIEWER;
    const isSelf = adm.email.toLowerCase() === currentAdmin.email.toLowerCase();
    const statusTag = adm.is_active
      ? `<span class="tag accepted">Active</span>`
      : `<span class="tag rejected">Suspended</span>`;

    const controls = isSuper && !isSelf
      ? `
        <div class="admin-actions">
          <select aria-label="Role for ${escapeHtml(adm.email)}" onchange="window.updateAdminRole('${escapeHtml(adm.email)}', this.value)">
            <option value="SUPER_ADMIN" ${adm.role === "SUPER_ADMIN" ? "selected" : ""}>SUPER_ADMIN</option>
            <option value="CONTENT_ADMIN" ${adm.role === "CONTENT_ADMIN" ? "selected" : ""}>CONTENT_ADMIN</option>
            <option value="REVIEWER" ${adm.role === "REVIEWER" ? "selected" : ""}>REVIEWER</option>
          </select>
          <button type="button" class="btn-secondary" onclick="window.toggleAdminActive('${escapeHtml(adm.email)}', ${!adm.is_active})">
            ${adm.is_active ? "Suspend" : "Activate"}
          </button>
          <button type="button" class="btn-danger" onclick="window.removeAdmin('${escapeHtml(adm.email)}')">Remove</button>
        </div>
      `
      : `<span class="mono muted" style="font-size:11px;">${isSelf ? "Current Session" : "Read Only"}</span>`;

    return `
      <div class="admin-row">
        <div>
          <div style="display:flex;flex-wrap:wrap;align-items:center;gap:8px;margin-bottom:4px;">
            <strong>${escapeHtml(adm.full_name || adm.email)}</strong>
            <span class="tag ${meta.badgeClass}">${meta.label}</span>
            ${statusTag}
          </div>
          <div class="mono muted" style="font-size:12px;">${escapeHtml(adm.email)}</div>
        </div>
        ${controls}
      </div>
    `;
  }).join("");
}

// Add / Authorize Admin (Super Admin only)
document.getElementById("add-admin-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(adminsAlertEl);
  if (currentAdmin?.role !== "SUPER_ADMIN") return;

  const fullName = document.getElementById("new-admin-name").value.trim();
  const email = document.getElementById("new-admin-email").value.trim().toLowerCase();
  const role = document.getElementById("new-admin-role").value;

  const { error } = await window.diceSupabase.from("admin_users").upsert({
    email,
    full_name: fullName,
    role,
    is_active: true,
    added_by: currentAdmin.email
  });

  if (error) {
    showAlert(adminsAlertEl, `Could not add admin: ${error.message}`, true);
    return;
  }
  e.target.reset();
  showAlert(adminsAlertEl, `${email} authorized as ${role}.`, false);
  await fetchAdminDirectory();
});

window.updateAdminRole = async (email, newRole) => {
  clearAlert(adminsAlertEl);
  if (currentAdmin?.role !== "SUPER_ADMIN") return;
  const { error } = await window.diceSupabase
    .from("admin_users")
    .update({ role: newRole, updated_at: new Date().toISOString() })
    .eq("email", email);
  if (error) {
    showAlert(adminsAlertEl, `Role update failed: ${error.message}`, true);
    return;
  }
  showAlert(adminsAlertEl, `Updated ${email} role to ${newRole}.`, false);
  await fetchAdminDirectory();
};

window.toggleAdminActive = async (email, nextActive) => {
  clearAlert(adminsAlertEl);
  if (currentAdmin?.role !== "SUPER_ADMIN") return;
  const { error } = await window.diceSupabase
    .from("admin_users")
    .update({ is_active: nextActive, updated_at: new Date().toISOString() })
    .eq("email", email);
  if (error) {
    showAlert(adminsAlertEl, `Status update failed: ${error.message}`, true);
    return;
  }
  showAlert(adminsAlertEl, `${email} is now ${nextActive ? "Active" : "Suspended"}.`, false);
  await fetchAdminDirectory();
};

window.removeAdmin = async (email) => {
  clearAlert(adminsAlertEl);
  if (currentAdmin?.role !== "SUPER_ADMIN") return;
  const { error } = await window.diceSupabase
    .from("admin_users")
    .delete()
    .eq("email", email);
  if (error) {
    showAlert(adminsAlertEl, `Remove failed: ${error.message}`, true);
    return;
  }
  showAlert(adminsAlertEl, `Removed ${email} from admin_users.`, false);
  await fetchAdminDirectory();
};

document.getElementById("refresh-admins-btn").addEventListener("click", fetchAdminDirectory);
document.getElementById("refresh-overview-btn").addEventListener("click", fetchOverviewData);

// Boot
loadAndVerifyAdminSession();
