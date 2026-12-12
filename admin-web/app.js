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
let allAnnouncements = [];
let annFilter = "ALL";
let annPreviewObjectUrl = null;
let allEvents = [];
let allEventFeedbacks = [];
let evtFilter = "UPCOMING";
let pevtFilter = "ALL";
let allAchievements = [];
let achFilter = "ALL";
let allOpportunities = [];
let oppFilter = "ACTIVE";
let allIdeas = [];
let ideaProfileMap = {};
let ideaFilter = "PENDING";
let cmFilter = "ALL";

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
  if ((target === "announcements" || target === "events" || target === "past-events" || target === "opportunities" || target === "content") && currentAdmin?.role === "REVIEWER") return;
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
  try { await sb.rpc("run_content_maintenance"); } catch {}
  await Promise.all([fetchOverviewData(), fetchAdminDirectory(), fetchAnnouncements(), fetchEvents(), fetchAchievements(), fetchOpportunities(), fetchIdeaSubmissions(), fetchNotifications(), fetchDiceMemberSystem(), fetchProjects(), fetchAppConfig(), fetchAuditLogs()]);
  renderContentHub();
  fetchMediaBucket();
  initNotificationComposer();
  fetchAnalytics();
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

  // Role-based UI gating
  const adminsTabBtn = document.getElementById("tab-btn-admins");
  const annsTabBtn = document.getElementById("tab-btn-announcements");
  const evtsTabBtn = document.getElementById("tab-btn-events");
  const pevtsTabBtn = document.getElementById("tab-btn-past-events");
  const achsTabBtn = document.getElementById("tab-btn-achievements");
  const oppsTabBtn = document.getElementById("tab-btn-opportunities");
  const prjTabBtn = document.getElementById("tab-btn-projects");
  const ideasTabBtn = document.getElementById("tab-btn-ideabox");
  const cmTabBtn = document.getElementById("tab-btn-content");
  const notifTabBtn = document.getElementById("tab-btn-notifications");
  const membersTabBtn = document.getElementById("tab-btn-members");
  const configTabBtn = document.getElementById("tab-btn-config");
  const auditTabBtn = document.getElementById("tab-btn-audit");
  achsTabBtn.classList.remove("hidden");
  ideasTabBtn.classList.remove("hidden");
  if (currentAdmin.role === "SUPER_ADMIN" || currentAdmin.role === "CONTENT_ADMIN") {
    annsTabBtn.classList.remove("hidden");
    evtsTabBtn.classList.remove("hidden");
    pevtsTabBtn.classList.remove("hidden");
    oppsTabBtn.classList.remove("hidden");
    prjTabBtn.classList.remove("hidden");
    cmTabBtn.classList.remove("hidden");
    notifTabBtn.classList.remove("hidden");
    membersTabBtn.classList.remove("hidden");
    configTabBtn.classList.remove("hidden");
  } else {
    annsTabBtn.classList.add("hidden");
    evtsTabBtn.classList.add("hidden");
    pevtsTabBtn.classList.add("hidden");
    oppsTabBtn.classList.add("hidden");
    prjTabBtn.classList.add("hidden");
    cmTabBtn.classList.add("hidden");
    notifTabBtn.classList.add("hidden");
    membersTabBtn.classList.add("hidden");
    configTabBtn.classList.add("hidden");
  }
  if (currentAdmin.role === "SUPER_ADMIN") {
    adminsTabBtn.classList.remove("hidden");
    auditTabBtn.classList.remove("hidden");
  } else {
    adminsTabBtn.classList.add("hidden");
    auditTabBtn.classList.add("hidden");
    document.querySelector('[data-tab="overview"]').click();
  }
  renderAnnouncementPreview();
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
    safeQuery(sb.from("announcements").select("id,title,category,status,is_pinned,is_archived,is_members_only,published_at,created_at").order("created_at", { ascending: false })),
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

  const publishedAnnouncements = announcements.filter((a) => !a.is_archived && (!a.status || a.status === "PUBLISHED"));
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

// =============================================================================
// ANNOUNCEMENT MANAGEMENT
// =============================================================================
const annAlertEl = document.getElementById("ann-alert");

async function fetchAnnouncements() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const { data, error } = await sb
    .from("announcements")
    .select("*")
    .order("is_pinned", { ascending: false })
    .order("created_at", { ascending: false });

  if (error) {
    showAlert(annAlertEl, `Failed to load announcements: ${error.message}`, true);
    return;
  }
  allAnnouncements = data || [];
  renderAnnouncementsList();
}

function renderAnnouncementsList() {
  const filtered = allAnnouncements.filter((a) => {
    const status = a.status || "PUBLISHED";
    if (annFilter === "ARCHIVED") return Boolean(a.is_archived);
    if (annFilter === "ALL") return !a.is_archived;
    return !a.is_archived && status === annFilter;
  });

  document.getElementById("ann-count-badge").textContent = `${filtered.length} Shown · ${allAnnouncements.length} Total`;
  const container = document.getElementById("ann-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No announcements match this filter.</div>`;
    return;
  }

  container.innerHTML = filtered.map((a) => {
    const status = a.status || "PUBLISHED";
    const statusBadge = status === "DRAFT"
      ? `<span class="tag">Draft</span>`
      : status === "SCHEDULED"
      ? `<span class="tag role-content">Scheduled</span>`
      : `<span class="tag accepted">Published</span>`;
    const pinnedBadge = a.is_pinned ? `<span class="tag role-super">Pinned</span>` : "";
    const membersBadge = a.is_members_only ? `<span class="tag role-content">Members Only</span>` : "";
    const archivedBadge = a.is_archived ? `<span class="tag rejected">Archived</span>` : "";

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(a.category)}</span>
            <span class="tag">${escapeHtml(a.priority)}</span>
            ${statusBadge}
            ${pinnedBadge}
            ${membersBadge}
            ${archivedBadge}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(a.published_at || "")}</span>
        </div>
        <div>
          <strong style="font-size:15px;">${escapeHtml(a.title)}</strong>
          <div class="muted" style="font-size:13px;margin-top:2px;">${escapeHtml(a.summary || "")}</div>
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.editAnnouncement('${escapeHtml(a.id)}')">Edit</button>
          <button type="button" class="btn-secondary" onclick="window.toggleAnnouncementPin('${escapeHtml(a.id)}', ${!a.is_pinned})">${a.is_pinned ? "Unpin" : "Pin"}</button>
          <button type="button" class="btn-secondary" onclick="window.toggleAnnouncementArchive('${escapeHtml(a.id)}', ${!a.is_archived})">${a.is_archived ? "Unarchive" : "Archive"}</button>
          ${status !== "PUBLISHED" ? `<button type="button" class="btn-primary" style="padding:7px 12px;" onclick="window.publishDraftAnnouncement('${escapeHtml(a.id)}')">Publish Now</button>` : ""}
          <button type="button" class="btn-danger" onclick="window.deleteAnnouncement('${escapeHtml(a.id)}')">Delete</button>
        </div>
      </div>
    `;
  }).join("");
}

function renderAnnouncementPreview() {
  const title = document.getElementById("ann-title").value.trim() || "Announcement Headline";
  const summary = document.getElementById("ann-summary").value.trim() || "Short summary shown in the student feed...";
  const body = document.getElementById("ann-body").value.trim() || "Full announcement details will appear here when students tap the card.";
  const category = document.getElementById("ann-category").value;
  const priority = document.getElementById("ann-priority").value;
  const author = document.getElementById("ann-author").value.trim() || "DICE Office · CUIET";
  const isPinned = document.getElementById("ann-pinned").checked;
  const isMembersOnly = document.getElementById("ann-members-only").checked;
  const posterUrl = annPreviewObjectUrl || document.getElementById("ann-poster-url").value.trim();

  const posterHtml = posterUrl
    ? `<img src="${escapeHtml(posterUrl)}" alt="Poster Preview" class="preview-poster" />`
    : "";

  document.getElementById("ann-live-preview").innerHTML = `
    <div class="hazard-stripe-tight"></div>
    ${posterHtml}
    <div class="preview-body">
      <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:10px;">
        <span class="eyebrow-yellow">${escapeHtml(category)}</span>
        ${priority === "HIGH" ? `<span class="tag rejected">High Priority</span>` : `<span class="tag">${escapeHtml(priority)}</span>`}
        ${isPinned ? `<span class="eyebrow-dark">Pinned</span>` : ""}
        ${isMembersOnly ? `<span class="tag role-content">DICE Members</span>` : ""}
      </div>
      <h4 style="font-size:16px;font-weight:700;margin-bottom:6px;">${escapeHtml(title)}</h4>
      <p class="muted" style="font-size:13px;margin-bottom:10px;">${escapeHtml(summary)}</p>
      <div style="font-size:13px;white-space:pre-line;padding-top:10px;border-top:1px solid var(--border);margin-bottom:10px;">${escapeHtml(body)}</div>
      <div class="mono muted" style="font-size:11px;">Issued by ${escapeHtml(author)}</div>
    </div>
  `;
}

function resetAnnouncementForm() {
  document.getElementById("ann-form").reset();
  document.getElementById("ann-id").value = "";
  document.getElementById("ann-author").value = "DICE Office · CUIET";
  document.getElementById("ann-notify").checked = true;
  document.getElementById("ann-editor-mode").textContent = "Create";
  document.getElementById("ann-editor-title").textContent = "Create Announcement";
  document.getElementById("ann-editing-id").textContent = "New Announcement";
  document.getElementById("ann-reset-btn").classList.add("hidden");
  if (annPreviewObjectUrl) {
    URL.revokeObjectURL(annPreviewObjectUrl);
    annPreviewObjectUrl = null;
  }
  renderAnnouncementPreview();
}

async function uploadImageToBucket(fileInputId, bucketName, existingUrl) {
  const fileInput = document.getElementById(fileInputId);
  const file = fileInput?.files?.[0];
  if (!file) return existingUrl;

  const sb = window.diceSupabase;
  const ext = (file.name.split(".").pop() || "jpg").replace(/[^a-zA-Z0-9]/g, "");
  const path = `posters/${Date.now()}-${Math.random().toString(36).slice(2, 8)}.${ext}`;
  const { error: uploadError } = await sb.storage
    .from(bucketName)
    .upload(path, file, { upsert: true });

  if (uploadError) {
    throw new Error(`Poster upload failed: ${uploadError.message}`);
  }
  const { data } = sb.storage.from(bucketName).getPublicUrl(path);
  return data.publicUrl;
}

async function saveAnnouncement(targetStatus) {
  clearAlert(annAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const title = document.getElementById("ann-title").value.trim();
  const summary = document.getElementById("ann-summary").value.trim();
  const body = document.getElementById("ann-body").value.trim();
  if (!title || !summary || !body) {
    showAlert(annAlertEl, "Title, summary, and full body are required.", true);
    return;
  }

  const scheduleRaw = document.getElementById("ann-schedule-at").value;
  if (targetStatus === "SCHEDULED" && !scheduleRaw) {
    showAlert(annAlertEl, "Select a date & time to schedule this announcement.", true);
    return;
  }

  try {
    const existingId = document.getElementById("ann-id").value.trim();
    const id = existingId || `ann-${Date.now()}`;
    const manualPosterUrl = document.getElementById("ann-poster-url").value.trim();
    const posterUrl = await uploadImageToBucket("ann-poster-file", "announcement-posters", manualPosterUrl);
    const isPinned = document.getElementById("ann-pinned").checked;
    const isMembersOnly = document.getElementById("ann-members-only").checked;
    const notifyOnPublish = document.getElementById("ann-notify").checked;
    const category = document.getElementById("ann-category").value;
    const priority = document.getElementById("ann-priority").value;
    const author = document.getElementById("ann-author").value.trim() || "DICE Office · CUIET";

    const now = new Date();
    const publishedLabel = targetStatus === "SCHEDULED"
      ? `Scheduled · ${new Date(scheduleRaw).toLocaleDateString("en-GB", { day: "2-digit", month: "short" })}`
      : now.toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" });

    const payload = {
      id,
      title,
      summary,
      body,
      category,
      priority,
      author,
      published_at: publishedLabel,
      is_pinned: isPinned,
      is_members_only: isMembersOnly,
      poster_url: posterUrl || null,
      status: targetStatus,
      scheduled_at: targetStatus === "SCHEDULED" ? new Date(scheduleRaw).toISOString() : null,
      notify_on_publish: notifyOnPublish
    };

    const { error } = await sb.from("announcements").upsert(payload);
    if (error) {
      showAlert(annAlertEl, `Save failed: ${error.message}`, true);
      return;
    }

    if (targetStatus === "PUBLISHED" && notifyOnPublish) {
      await sb.from("notifications").upsert({
        id: `not-${id}`,
        title: `${isPinned ? "Pinned: " : ""}${title}`,
        body: summary,
        type: "ANNOUNCEMENT",
        target_id: id,
        timestamp_label: "Just now",
        is_members_only: isMembersOnly
      });
    }

    const msg = targetStatus === "DRAFT"
      ? "Saved as draft."
      : targetStatus === "SCHEDULED"
      ? "Announcement scheduled."
      : "Announcement published to the DICE app!";
    showAlert(annAlertEl, msg, false);
    resetAnnouncementForm();
    await Promise.all([fetchAnnouncements(), fetchOverviewData()]);
  } catch (err) {
    showAlert(annAlertEl, err.message || "Unexpected error saving announcement.", true);
  }
}

window.editAnnouncement = (id) => {
  const item = allAnnouncements.find((a) => a.id === id);
  if (!item) return;
  document.getElementById("ann-id").value = item.id;
  document.getElementById("ann-title").value = item.title || "";
  document.getElementById("ann-summary").value = item.summary || "";
  document.getElementById("ann-body").value = item.body || "";
  document.getElementById("ann-category").value = item.category || "GENERAL";
  document.getElementById("ann-priority").value = item.priority || "NORMAL";
  document.getElementById("ann-author").value = item.author || "DICE Office · CUIET";
  document.getElementById("ann-poster-url").value = item.poster_url || "";
  document.getElementById("ann-pinned").checked = Boolean(item.is_pinned);
  document.getElementById("ann-members-only").checked = Boolean(item.is_members_only);
  document.getElementById("ann-notify").checked = item.notify_on_publish !== false;
  if (item.scheduled_at) {
    const dt = new Date(item.scheduled_at);
    document.getElementById("ann-schedule-at").value = new Date(dt.getTime() - dt.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
  } else {
    document.getElementById("ann-schedule-at").value = "";
  }
  document.getElementById("ann-editor-mode").textContent = "Edit";
  document.getElementById("ann-editor-title").textContent = "Edit Announcement";
  document.getElementById("ann-editing-id").textContent = item.id;
  document.getElementById("ann-reset-btn").classList.remove("hidden");
  renderAnnouncementPreview();
  document.getElementById("tab-announcements").scrollIntoView({ behavior: "smooth" });
};

window.toggleAnnouncementPin = async (id, nextPinned) => {
  const { error } = await window.diceSupabase.from("announcements").update({ is_pinned: nextPinned }).eq("id", id);
  if (error) showAlert(annAlertEl, error.message, true);
  else await fetchAnnouncements();
};

window.toggleAnnouncementArchive = async (id, nextArchived) => {
  const { error } = await window.diceSupabase.from("announcements").update({ is_archived: nextArchived }).eq("id", id);
  if (error) showAlert(annAlertEl, error.message, true);
  else await Promise.all([fetchAnnouncements(), fetchOverviewData()]);
};

window.publishDraftAnnouncement = async (id) => {
  const item = allAnnouncements.find((a) => a.id === id);
  const { error } = await window.diceSupabase
    .from("announcements")
    .update({
      status: "PUBLISHED",
      scheduled_at: null,
      published_at: new Date().toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" })
    })
    .eq("id", id);
  if (error) {
    showAlert(annAlertEl, error.message, true);
    return;
  }
  if (item?.notify_on_publish !== false) {
    await window.diceSupabase.from("notifications").upsert({
      id: `not-${id}`,
      title: item.title,
      body: item.summary || item.body,
      type: "ANNOUNCEMENT",
      target_id: id,
      timestamp_label: "Just now",
      is_members_only: Boolean(item.is_members_only)
    });
  }
  showAlert(annAlertEl, "Announcement published.", false);
  await Promise.all([fetchAnnouncements(), fetchOverviewData()]);
};

window.deleteAnnouncement = async (id) => {
  const { error } = await window.diceSupabase.from("announcements").delete().eq("id", id);
  if (error) showAlert(annAlertEl, error.message, true);
  else {
    showAlert(annAlertEl, "Announcement deleted.", false);
    await Promise.all([fetchAnnouncements(), fetchOverviewData()]);
  }
};

document.getElementById("ann-form").addEventListener("submit", (e) => {
  e.preventDefault();
  saveAnnouncement("PUBLISHED");
});
document.getElementById("ann-draft-btn").addEventListener("click", () => saveAnnouncement("DRAFT"));
document.getElementById("ann-schedule-btn").addEventListener("click", () => saveAnnouncement("SCHEDULED"));
document.getElementById("ann-reset-btn").addEventListener("click", resetAnnouncementForm);
document.getElementById("ann-new-btn").addEventListener("click", resetAnnouncementForm);
document.getElementById("refresh-anns-btn").addEventListener("click", fetchAnnouncements);

document.querySelectorAll("#ann-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#ann-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    annFilter = pill.dataset.filter;
    renderAnnouncementsList();
  });
});

["ann-title", "ann-summary", "ann-body", "ann-category", "ann-priority", "ann-author", "ann-poster-url", "ann-pinned", "ann-members-only"].forEach((elId) => {
  const el = document.getElementById(elId);
  el.addEventListener("input", renderAnnouncementPreview);
  el.addEventListener("change", renderAnnouncementPreview);
});

document.getElementById("ann-poster-file").addEventListener("change", (e) => {
  if (annPreviewObjectUrl) {
    URL.revokeObjectURL(annPreviewObjectUrl);
    annPreviewObjectUrl = null;
  }
  const file = e.target.files?.[0];
  if (file) {
    annPreviewObjectUrl = URL.createObjectURL(file);
  }
  renderAnnouncementPreview();
});

// =============================================================================
// EVENT MANAGEMENT & FEEDBACK REVIEW
// =============================================================================
const evtAlertEl = document.getElementById("evt-alert");

async function fetchEvents() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const [{ data: eventsData, error: evtErr }, { data: feedbackData }] = await Promise.all([
    sb.from("events").select("*").order("is_featured", { ascending: false }).order("created_at", { ascending: false }),
    sb.from("event_feedbacks").select("*").order("created_at", { ascending: false })
  ]);

  if (evtErr) {
    showAlert(evtAlertEl, `Failed to load events: ${evtErr.message}`, true);
    return;
  }
  allEvents = eventsData || [];
  allEventFeedbacks = feedbackData || [];
  renderEventsList();
  renderEventFeedbacks();
  renderPastEventsList();
}

function renderEventsList() {
  const filtered = allEvents.filter((e) => {
    const pub = e.publish_status || "PUBLISHED";
    if (evtFilter === "SCHEDULED") return pub === "DRAFT" || pub === "SCHEDULED";
    if (evtFilter === "ALERTS") return pub === "PUBLISHED" && (e.status === "POSTPONED" || e.status === "CANCELLED");
    if (evtFilter === "PAST") return pub === "PUBLISHED" && e.status === "PAST";
    if (evtFilter === "UPCOMING") return pub === "PUBLISHED" && e.status === "UPCOMING";
    return true;
  });

  document.getElementById("evt-count-badge").textContent = `${filtered.length} Shown · ${allEvents.length} Total`;
  const container = document.getElementById("evt-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No events match this filter.</div>`;
    return;
  }

  container.innerHTML = filtered.slice(0, 30).map((e) => {
    const pub = e.publish_status || "PUBLISHED";
    const statusBadge = e.status === "UPCOMING"
      ? `<span class="tag accepted">Upcoming</span>`
      : e.status === "POSTPONED"
      ? `<span class="tag role-content">Postponed</span>`
      : e.status === "CANCELLED"
      ? `<span class="tag rejected">Cancelled</span>`
      : `<span class="tag">Past Archive</span>`;
    const pubBadge = pub !== "PUBLISHED" ? `<span class="tag role-super">${escapeHtml(pub)}</span>` : "";
    const featBadge = e.is_featured ? `<span class="tag role-content">Featured</span>` : "";
    const memBadge = e.is_members_only ? `<span class="tag role-super">Members Only</span>` : "";

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(e.category)}</span>
            ${statusBadge}
            ${pubBadge}
            ${featBadge}
            ${memBadge}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(e.date_label)}${e.time_label ? " · " + escapeHtml(e.time_label) : ""}</span>
        </div>
        <div>
          <strong style="font-size:15px;">${escapeHtml(e.title)}</strong>
          <div class="muted" style="font-size:12px;margin-top:2px;">${escapeHtml(e.venue)} · ${escapeHtml(e.organizer)}</div>
          ${e.status_note ? `<div class="mono" style="font-size:11px;color:var(--primary);margin-top:4px;">Note: ${escapeHtml(e.status_note)}</div>` : ""}
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.editEvent('${escapeHtml(e.id)}')">Edit</button>
          <button type="button" class="btn-secondary" onclick="window.exportEventRegistrantsCsv('${escapeHtml(e.id)}', '${escapeHtml(e.title)}')">Registrants CSV</button>
          <button type="button" class="btn-secondary" onclick="window.toggleEventFeatured('${escapeHtml(e.id)}', ${!e.is_featured})">${e.is_featured ? "Unfeature" : "Feature"}</button>
          ${e.status !== "POSTPONED" && e.status !== "PAST" ? `<button type="button" class="btn-secondary" onclick="window.updateEventStatus('${escapeHtml(e.id)}', 'POSTPONED')">Postpone</button>` : ""}
          ${e.status !== "CANCELLED" && e.status !== "PAST" ? `<button type="button" class="btn-danger" onclick="window.updateEventStatus('${escapeHtml(e.id)}', 'CANCELLED')">Cancel</button>` : ""}
          ${e.status !== "PAST" ? `<button type="button" class="btn-secondary" onclick="window.updateEventStatus('${escapeHtml(e.id)}', 'PAST')">Archive</button>` : ""}
          <button type="button" class="btn-danger" onclick="window.deleteEvent('${escapeHtml(e.id)}')">Delete</button>
        </div>
      </div>
    `;
  }).join("");
}

function renderEventFeedbacks() {
  const badge = document.getElementById("evt-feedback-badge");
  const container = document.getElementById("evt-feedback-list");
  badge.textContent = `${allEventFeedbacks.length} Review${allEventFeedbacks.length === 1 ? "" : "s"}`;

  if (!allEventFeedbacks.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No student event ratings submitted yet.</div>`;
    return;
  }

  const evtMap = {};
  allEvents.forEach((e) => { evtMap[e.id] = e.title; });

  container.innerHTML = allEventFeedbacks.slice(0, 20).map((fb) => {
    const stars = "★".repeat(fb.rating || 5) + "☆".repeat(Math.max(0, 5 - (fb.rating || 5)));
    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <strong style="font-size:13px;">${escapeHtml(evtMap[fb.event_id] || fb.event_id)}</strong>
          <span class="tag role-content">${stars} (${fb.rating}/5)</span>
        </div>
        <div class="muted" style="font-size:13px;">${escapeHtml(fb.comment || "No written comment.")}</div>
      </div>
    `;
  }).join("");
}

function resetEventForm() {
  document.getElementById("evt-form").reset();
  document.getElementById("evt-id").value = "";
  document.getElementById("evt-organizer").value = "DICE · CUIET";
  document.getElementById("evt-editor-mode").textContent = "Create";
  document.getElementById("evt-editor-title").textContent = "Create Event";
  document.getElementById("evt-editing-id").textContent = "New Event";
  document.getElementById("evt-reset-btn").classList.add("hidden");
}

async function saveEvent(publishStatus) {
  clearAlert(evtAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const title = document.getElementById("evt-title").value.trim();
  const dateLabel = document.getElementById("evt-date").value.trim();
  const timeLabel = document.getElementById("evt-time").value.trim();
  const venue = document.getElementById("evt-venue").value.trim();
  const organizer = document.getElementById("evt-organizer").value.trim() || "DICE · CUIET";
  const description = document.getElementById("evt-desc").value.trim();
  if (!title || !dateLabel || !timeLabel || !venue || !description) {
    showAlert(evtAlertEl, "Title, date, time, venue, and description are required.", true);
    return;
  }

  const scheduleRaw = document.getElementById("evt-schedule-at").value;
  if (publishStatus === "SCHEDULED" && !scheduleRaw) {
    showAlert(evtAlertEl, "Select a date & time to schedule event publication.", true);
    return;
  }

  try {
    const existingId = document.getElementById("evt-id").value.trim();
    const id = existingId || `evt-${Date.now()}`;
    const manualPoster = document.getElementById("evt-poster-url").value.trim();
    const posterUrl = await uploadImageToBucket("evt-poster-file", "event-media", manualPoster);
    const status = document.getElementById("evt-status").value;
    const isFeatured = document.getElementById("evt-featured").checked;
    const isMembersOnly = document.getElementById("evt-members-only").checked;

    const payload = {
      id,
      title,
      description,
      category: document.getElementById("evt-category").value,
      status,
      date_label: dateLabel,
      time_label: timeLabel,
      venue,
      organizer,
      registration_url: document.getElementById("evt-reg-url").value.trim(),
      registration_deadline: document.getElementById("evt-reg-deadline").value.trim() || "Open until seats fill",
      is_featured: isFeatured,
      is_members_only: isMembersOnly,
      poster_url: posterUrl || null,
      publish_status: publishStatus,
      scheduled_at: publishStatus === "SCHEDULED" ? new Date(scheduleRaw).toISOString() : null,
      status_note: document.getElementById("evt-status-note").value.trim()
    };

    const { error } = await sb.from("events").upsert(payload);
    if (error) {
      showAlert(evtAlertEl, `Save failed: ${error.message}`, true);
      return;
    }

    if (publishStatus === "PUBLISHED" && !existingId && status === "UPCOMING") {
      await sb.from("notifications").upsert({
        id: `not-${id}`,
        title: `New Event: ${title}`,
        body: `${dateLabel} · ${timeLabel} at ${venue}`,
        type: "EVENT",
        target_id: id,
        timestamp_label: "Just now",
        is_members_only: isMembersOnly
      });
    }

    showAlert(
      evtAlertEl,
      publishStatus === "DRAFT" ? "Event saved as draft." : publishStatus === "SCHEDULED" ? "Event publication scheduled." : "Event published!",
      false
    );
    resetEventForm();
    await Promise.all([fetchEvents(), fetchOverviewData()]);
  } catch (err) {
    showAlert(evtAlertEl, err.message || "Unexpected error saving event.", true);
  }
}

window.editEvent = (id) => {
  const e = allEvents.find((item) => item.id === id);
  if (!e) return;
  document.getElementById("evt-id").value = e.id;
  document.getElementById("evt-title").value = e.title || "";
  document.getElementById("evt-category").value = e.category || "WORKSHOP";
  document.getElementById("evt-status").value = e.status || "UPCOMING";
  document.getElementById("evt-date").value = e.date_label || "";
  document.getElementById("evt-time").value = e.time_label || "";
  document.getElementById("evt-venue").value = e.venue || "";
  document.getElementById("evt-organizer").value = e.organizer || "DICE · CUIET";
  document.getElementById("evt-reg-url").value = e.registration_url || "";
  document.getElementById("evt-reg-deadline").value = e.registration_deadline || "";
  document.getElementById("evt-desc").value = e.description || "";
  document.getElementById("evt-status-note").value = e.status_note || "";
  document.getElementById("evt-poster-url").value = e.poster_url || "";
  document.getElementById("evt-featured").checked = Boolean(e.is_featured);
  document.getElementById("evt-members-only").checked = Boolean(e.is_members_only);
  if (e.scheduled_at) {
    const dt = new Date(e.scheduled_at);
    document.getElementById("evt-schedule-at").value = new Date(dt.getTime() - dt.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
  } else {
    document.getElementById("evt-schedule-at").value = "";
  }
  document.getElementById("evt-editor-mode").textContent = "Edit";
  document.getElementById("evt-editor-title").textContent = "Edit Event";
  document.getElementById("evt-editing-id").textContent = e.id;
  document.getElementById("evt-reset-btn").classList.remove("hidden");
  document.getElementById("tab-events").scrollIntoView({ behavior: "smooth" });
};

window.toggleEventFeatured = async (id, nextFeatured) => {
  const { error } = await window.diceSupabase.from("events").update({ is_featured: nextFeatured }).eq("id", id);
  if (error) showAlert(evtAlertEl, error.message, true);
  else await fetchEvents();
};

window.updateEventStatus = async (id, nextStatus) => {
  const item = allEvents.find((e) => e.id === id);
  let statusNote = item?.status_note || "";
  if (nextStatus === "POSTPONED" || nextStatus === "CANCELLED") {
    const note = window.prompt(`Optional note for ${nextStatus.toLowerCase()} event "${item?.title || id}":`, statusNote);
    if (note === null) return;
    statusNote = note.trim();
  }
  const { error } = await window.diceSupabase
    .from("events")
    .update({ status: nextStatus, status_note: statusNote })
    .eq("id", id);
  if (error) {
    showAlert(evtAlertEl, error.message, true);
    return;
  }
  if ((nextStatus === "POSTPONED" || nextStatus === "CANCELLED") && item) {
    await window.diceSupabase.from("notifications").upsert({
      id: `not-alert-${id}-${Date.now()}`,
      title: `Event ${nextStatus === "CANCELLED" ? "Cancelled" : "Postponed"}: ${item.title}`,
      body: statusNote || `${item.date_label} at ${item.venue}`,
      type: "ALERT",
      target_id: id,
      timestamp_label: "Just now",
      is_members_only: Boolean(item.is_members_only)
    });
  }
  showAlert(evtAlertEl, `Event status updated to ${nextStatus}.`, false);
  await Promise.all([fetchEvents(), fetchOverviewData()]);
};

window.deleteEvent = async (id) => {
  const { error } = await window.diceSupabase.from("events").delete().eq("id", id);
  if (error) showAlert(evtAlertEl, error.message, true);
  else {
    showAlert(evtAlertEl, "Event deleted.", false);
    await Promise.all([fetchEvents(), fetchOverviewData()]);
  }
};

document.getElementById("evt-form").addEventListener("submit", (e) => {
  e.preventDefault();
  saveEvent("PUBLISHED");
});
document.getElementById("evt-draft-btn").addEventListener("click", () => saveEvent("DRAFT"));
document.getElementById("evt-schedule-btn").addEventListener("click", () => saveEvent("SCHEDULED"));
document.getElementById("evt-reset-btn").addEventListener("click", resetEventForm);
document.getElementById("evt-new-btn").addEventListener("click", resetEventForm);
document.getElementById("refresh-evts-btn").addEventListener("click", fetchEvents);

document.querySelectorAll("#evt-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#evt-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    evtFilter = pill.dataset.filter;
    renderEventsList();
  });
});

// =============================================================================
// PAST EVENTS MANAGEMENT
// =============================================================================
const pevtAlertEl = document.getElementById("pevt-alert");

function renderPastEventsList() {
  const pastEvents = allEvents.filter((e) => e.status === "PAST");
  const filtered = pastEvents.filter((e) => {
    const visible = e.is_archive_visible !== false;
    if (pevtFilter === "HIDDEN") return !visible;
    if (pevtFilter === "ALL") return true;
    return e.category === pevtFilter;
  });

  document.getElementById("pevt-count-badge").textContent = `${filtered.length} Shown · ${pastEvents.length} Past`;
  const container = document.getElementById("pevt-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No past events match this filter.</div>`;
    return;
  }

  container.innerHTML = filtered.slice(0, 60).map((e) => {
    const visible = e.is_archive_visible !== false;
    const visBadge = visible
      ? `<span class="tag accepted">Visible</span>`
      : `<span class="tag rejected">Hidden</span>`;
    const galleryCount = Array.isArray(e.gallery_urls) ? e.gallery_urls.length : 0;
    const hlCount = Array.isArray(e.highlights) ? e.highlights.length : 0;

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(e.time_label || e.category)}</span>
            ${visBadge}
            ${galleryCount ? `<span class="tag role-content">${galleryCount} Photo${galleryCount === 1 ? "" : "s"}</span>` : ""}
            ${hlCount ? `<span class="tag">${hlCount} Highlights</span>` : ""}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(e.date_label)}</span>
        </div>
        <div>
          <strong style="font-size:14px;">${escapeHtml(e.title)}</strong>
          <div class="muted" style="font-size:12px;margin-top:2px;">${escapeHtml(e.venue)} · ${escapeHtml(e.organizer)}</div>
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.editPastEvent('${escapeHtml(e.id)}')">Edit</button>
          <button type="button" class="btn-secondary" onclick="window.togglePastArchiveVisibility('${escapeHtml(e.id)}', ${!visible})">
            ${visible ? "Hide from Archive" : "Show in Archive"}
          </button>
          <button type="button" class="btn-danger" onclick="window.deletePastEvent('${escapeHtml(e.id)}')">Delete</button>
        </div>
      </div>
    `;
  }).join("");
}

function resetPastEventForm() {
  document.getElementById("pevt-form").reset();
  document.getElementById("pevt-id").value = "";
  document.getElementById("pevt-organizer").value = "DICE · Chitkara University";
  document.getElementById("pevt-visible").checked = true;
  document.getElementById("pevt-editor-mode").textContent = "Create";
  document.getElementById("pevt-editor-title").textContent = "Create Past Event Entry";
  document.getElementById("pevt-editing-id").textContent = "New Archive Entry";
  document.getElementById("pevt-reset-btn").classList.add("hidden");
}

async function uploadMultipleGalleryPhotos(fileInputId, bucketName, existingUrls) {
  const fileInput = document.getElementById(fileInputId);
  const files = Array.from(fileInput?.files || []);
  const urls = [...existingUrls];
  const sb = window.diceSupabase;

  for (const file of files) {
    const ext = (file.name.split(".").pop() || "jpg").replace(/[^a-zA-Z0-9]/g, "");
    const path = `gallery/${Date.now()}-${Math.random().toString(36).slice(2, 8)}.${ext}`;
    const { error } = await sb.storage.from(bucketName).upload(path, file, { upsert: true });
    if (error) throw new Error(`Gallery upload failed (${file.name}): ${error.message}`);
    const { data } = sb.storage.from(bucketName).getPublicUrl(path);
    if (data?.publicUrl) urls.push(data.publicUrl);
  }
  return urls;
}

document.getElementById("pevt-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(pevtAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  try {
    const existingId = document.getElementById("pevt-id").value.trim();
    const id = existingId || `past-evt-${Date.now()}`;
    const title = document.getElementById("pevt-title").value.trim();
    const category = document.getElementById("pevt-category").value;
    const tag = document.getElementById("pevt-tag").value;
    const dateLabel = document.getElementById("pevt-date").value.trim();
    const venue = document.getElementById("pevt-venue").value.trim();
    const organizer = document.getElementById("pevt-organizer").value.trim() || "DICE · Chitkara University";
    const description = document.getElementById("pevt-recap").value.trim();

    const highlights = document.getElementById("pevt-highlights").value
      .split(/\r?\n/)
      .map((s) => s.trim())
      .filter(Boolean);
    const outcomes = document.getElementById("pevt-outcomes").value
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean);
    const manualUrls = document.getElementById("pevt-gallery-urls").value
      .split(/\r?\n/)
      .map((s) => s.trim())
      .filter(Boolean);
    const galleryUrls = await uploadMultipleGalleryPhotos("pevt-gallery-files", "event-media", manualUrls);
    const isVisible = document.getElementById("pevt-visible").checked;

    const payload = {
      id,
      title,
      description,
      category,
      status: "PAST",
      publish_status: "PUBLISHED",
      date_label: dateLabel,
      time_label: tag,
      venue,
      organizer,
      registration_deadline: "Completed",
      registration_url: "",
      highlights,
      outcomes,
      gallery_urls: galleryUrls,
      poster_url: galleryUrls[0] || null,
      is_archive_visible: isVisible
    };

    const { error } = await sb.from("events").upsert(payload);
    if (error) {
      showAlert(pevtAlertEl, `Save failed: ${error.message}`, true);
      return;
    }

    showAlert(pevtAlertEl, "Past event saved to archive!", false);
    resetPastEventForm();
    await Promise.all([fetchEvents(), fetchOverviewData()]);
  } catch (err) {
    showAlert(pevtAlertEl, err.message || "Unexpected error saving past event.", true);
  }
});

window.editPastEvent = (id) => {
  const e = allEvents.find((item) => item.id === id);
  if (!e) return;
  document.getElementById("pevt-id").value = e.id;
  document.getElementById("pevt-title").value = e.title || "";
  document.getElementById("pevt-category").value = e.category || "WORKSHOP";
  document.getElementById("pevt-tag").value = e.time_label || "Event";
  document.getElementById("pevt-date").value = e.date_label || "";
  document.getElementById("pevt-venue").value = e.venue || "";
  document.getElementById("pevt-organizer").value = e.organizer || "DICE · Chitkara University";
  document.getElementById("pevt-recap").value = e.description || "";
  document.getElementById("pevt-highlights").value = Array.isArray(e.highlights) ? e.highlights.join("\n") : "";
  document.getElementById("pevt-outcomes").value = Array.isArray(e.outcomes) ? e.outcomes.join(", ") : "";
  document.getElementById("pevt-gallery-urls").value = Array.isArray(e.gallery_urls) ? e.gallery_urls.join("\n") : "";
  document.getElementById("pevt-visible").checked = e.is_archive_visible !== false;
  document.getElementById("pevt-editor-mode").textContent = "Edit";
  document.getElementById("pevt-editor-title").textContent = "Edit Past Event Entry";
  document.getElementById("pevt-editing-id").textContent = e.id;
  document.getElementById("pevt-reset-btn").classList.remove("hidden");
  document.getElementById("tab-past-events").scrollIntoView({ behavior: "smooth" });
};

window.togglePastArchiveVisibility = async (id, nextVisible) => {
  const { error } = await window.diceSupabase
    .from("events")
    .update({ is_archive_visible: nextVisible })
    .eq("id", id);
  if (error) showAlert(pevtAlertEl, error.message, true);
  else {
    showAlert(pevtAlertEl, nextVisible ? "Event is now visible in Past Events Archive." : "Event hidden from Past Events Archive.", false);
    await fetchEvents();
  }
};

window.deletePastEvent = async (id) => {
  const { error } = await window.diceSupabase.from("events").delete().eq("id", id);
  if (error) showAlert(pevtAlertEl, error.message, true);
  else {
    showAlert(pevtAlertEl, "Past event deleted.", false);
    await Promise.all([fetchEvents(), fetchOverviewData()]);
  }
};

document.getElementById("pevt-reset-btn").addEventListener("click", resetPastEventForm);
document.getElementById("pevt-new-btn").addEventListener("click", resetPastEventForm);
document.getElementById("refresh-pevts-btn").addEventListener("click", fetchEvents);

document.querySelectorAll("#pevt-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#pevt-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    pevtFilter = pill.dataset.filter;
    renderPastEventsList();
  });
});

// =============================================================================
// DICE ACHIEVEMENTS MANAGEMENT
// =============================================================================
const achAlertEl = document.getElementById("ach-alert");

async function fetchAchievements() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const { data, error } = await sb
    .from("achievements")
    .select("*")
    .order("is_featured", { ascending: false })
    .order("created_at", { ascending: false });

  if (error) {
    showAlert(achAlertEl, `Failed to load achievements: ${error.message}`, true);
    return;
  }
  allAchievements = data || [];
  renderAchievementsList();
}

function renderAchievementsList() {
  const filtered = allAchievements.filter((a) => {
    const vStatus = a.verification_status || "VERIFIED";
    if (achFilter === "VERIFIED") return vStatus === "VERIFIED";
    if (achFilter === "PENDING_VERIFICATION") return vStatus === "PENDING_VERIFICATION";
    if (achFilter === "FEATURED") return Boolean(a.is_featured);
    if (achFilter === "AWARDS_MILESTONES") return a.category === "AWARDS" || a.category === "MILESTONES";
    return true;
  });

  document.getElementById("ach-count-badge").textContent = `${filtered.length} Shown · ${allAchievements.length} Total`;
  const container = document.getElementById("ach-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No achievements match this filter.</div>`;
    return;
  }

  container.innerHTML = filtered.map((a) => {
    const vStatus = a.verification_status || "VERIFIED";
    const verifyBadge = vStatus === "VERIFIED"
      ? `<span class="tag accepted">Verified</span>`
      : `<span class="tag role-content">Pending Verification</span>`;
    const featBadge = a.is_featured ? `<span class="tag role-super">Featured</span>` : "";
    const mediaCount = Array.isArray(a.media_urls) ? a.media_urls.length : 0;

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(a.category)}</span>
            ${verifyBadge}
            ${featBadge}
            ${mediaCount ? `<span class="tag">${mediaCount} Media</span>` : ""}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(a.date_label)}</span>
        </div>
        <div>
          <strong style="font-size:14px;">${escapeHtml(a.title)}</strong>
          <div class="muted" style="font-size:12px;margin-top:2px;">Credited: ${escapeHtml(a.team_or_winner)}</div>
          ${a.verified_by ? `<div class="mono muted" style="font-size:11px;margin-top:2px;">Verified by ${escapeHtml(a.verified_by)}</div>` : ""}
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.editAchievement('${escapeHtml(a.id)}')">Edit</button>
          <button type="button" class="btn-secondary" onclick="window.toggleAchievementFeatured('${escapeHtml(a.id)}', ${!a.is_featured})">${a.is_featured ? "Unfeature" : "Feature"}</button>
          ${vStatus !== "VERIFIED" ? `<button type="button" class="btn-primary" style="padding:7px 12px;" onclick="window.verifyAchievement('${escapeHtml(a.id)}')">Verify &amp; Publish</button>` : ""}
          <button type="button" class="btn-danger" onclick="window.deleteAchievement('${escapeHtml(a.id)}')">Delete</button>
        </div>
      </div>
    `;
  }).join("");
}

function resetAchievementForm() {
  document.getElementById("ach-form").reset();
  document.getElementById("ach-id").value = "";
  document.getElementById("ach-editor-mode").textContent = "Create";
  document.getElementById("ach-editor-title").textContent = "Add Achievement / Milestone";
  document.getElementById("ach-editing-id").textContent = "New Achievement";
  document.getElementById("ach-reset-btn").classList.add("hidden");
}

async function saveAchievement(verificationStatus) {
  clearAlert(achAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const title = document.getElementById("ach-title").value.trim();
  const dateLabel = document.getElementById("ach-date").value.trim();
  const teamOrWinner = document.getElementById("ach-team").value.trim();
  const description = document.getElementById("ach-desc").value.trim();
  if (!title || !dateLabel || !teamOrWinner || !description) {
    showAlert(achAlertEl, "Title, date, credited team/students, and description are required.", true);
    return;
  }

  try {
    const existingId = document.getElementById("ach-id").value.trim();
    const id = existingId || `ach-${Date.now()}`;
    const manualUrls = document.getElementById("ach-media-urls").value
      .split(/\r?\n/)
      .map((s) => s.trim())
      .filter(Boolean);
    const mediaUrls = await uploadMultipleGalleryPhotos("ach-media-files", "achievements-media", manualUrls);

    const payload = {
      id,
      title,
      category: document.getElementById("ach-category").value,
      date_label: dateLabel,
      team_or_winner: teamOrWinner,
      description,
      is_featured: document.getElementById("ach-featured").checked,
      media_urls: mediaUrls,
      verification_status: verificationStatus,
      verified_by: verificationStatus === "VERIFIED" ? currentAdmin.email : null,
      verified_at: verificationStatus === "VERIFIED" ? new Date().toISOString() : null
    };

    const { error } = await sb.from("achievements").upsert(payload);
    if (error) {
      showAlert(achAlertEl, `Save failed: ${error.message}`, true);
      return;
    }

    showAlert(
      achAlertEl,
      verificationStatus === "VERIFIED" ? "Achievement verified and published!" : "Submitted for verification.",
      false
    );
    resetAchievementForm();
    await Promise.all([fetchAchievements(), fetchOverviewData()]);
  } catch (err) {
    showAlert(achAlertEl, err.message || "Unexpected error saving achievement.", true);
  }
}

window.editAchievement = (id) => {
  const a = allAchievements.find((item) => item.id === id);
  if (!a) return;
  document.getElementById("ach-id").value = a.id;
  document.getElementById("ach-title").value = a.title || "";
  document.getElementById("ach-category").value = a.category || "COMPETITIONS";
  document.getElementById("ach-date").value = a.date_label || "";
  document.getElementById("ach-team").value = a.team_or_winner || "";
  document.getElementById("ach-desc").value = a.description || "";
  document.getElementById("ach-media-urls").value = Array.isArray(a.media_urls) ? a.media_urls.join("\n") : "";
  document.getElementById("ach-featured").checked = Boolean(a.is_featured);
  document.getElementById("ach-editor-mode").textContent = "Edit";
  document.getElementById("ach-editor-title").textContent = "Edit Achievement / Milestone";
  document.getElementById("ach-editing-id").textContent = a.id;
  document.getElementById("ach-reset-btn").classList.remove("hidden");
  document.getElementById("tab-achievements").scrollIntoView({ behavior: "smooth" });
};

window.toggleAchievementFeatured = async (id, nextFeatured) => {
  const { error } = await window.diceSupabase.from("achievements").update({ is_featured: nextFeatured }).eq("id", id);
  if (error) showAlert(achAlertEl, error.message, true);
  else await fetchAchievements();
};

window.verifyAchievement = async (id) => {
  const { error } = await window.diceSupabase
    .from("achievements")
    .update({
      verification_status: "VERIFIED",
      verified_by: currentAdmin.email,
      verified_at: new Date().toISOString()
    })
    .eq("id", id);
  if (error) showAlert(achAlertEl, error.message, true);
  else {
    showAlert(achAlertEl, "Achievement verified and published!", false);
    await fetchAchievements();
  }
};

window.deleteAchievement = async (id) => {
  const { error } = await window.diceSupabase.from("achievements").delete().eq("id", id);
  if (error) showAlert(achAlertEl, error.message, true);
  else {
    showAlert(achAlertEl, "Achievement deleted.", false);
    await Promise.all([fetchAchievements(), fetchOverviewData()]);
  }
};

document.getElementById("ach-form").addEventListener("submit", (e) => {
  e.preventDefault();
  saveAchievement("VERIFIED");
});
document.getElementById("ach-pending-btn").addEventListener("click", () => saveAchievement("PENDING_VERIFICATION"));
document.getElementById("ach-reset-btn").addEventListener("click", resetAchievementForm);
document.getElementById("ach-new-btn").addEventListener("click", resetAchievementForm);
document.getElementById("refresh-achs-btn").addEventListener("click", fetchAchievements);

document.querySelectorAll("#ach-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#ach-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    achFilter = pill.dataset.filter;
    renderAchievementsList();
  });
});

// =============================================================================
// OPPORTUNITY MANAGEMENT
// =============================================================================
const oppAlertEl = document.getElementById("opp-alert");

function isOppExpired(o) {
  const exp = Number(o.expires_at_millis || 0);
  return exp > 0 && exp <= Date.now();
}

async function fetchOpportunities() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const { data, error } = await sb
    .from("opportunities")
    .select("*")
    .order("expires_at_millis", { ascending: true });

  if (error) {
    showAlert(oppAlertEl, `Failed to load opportunities: ${error.message}`, true);
    return;
  }
  allOpportunities = data || [];
  renderOpportunitiesList();
}

function renderOpportunitiesList() {
  const activeCount = allOpportunities.filter((o) => !isOppExpired(o)).length;
  const filtered = allOpportunities.filter((o) => {
    const expired = isOppExpired(o);
    if (oppFilter === "ACTIVE") return !expired;
    if (oppFilter === "FEATURED") return !expired && Boolean(o.is_featured);
    if (oppFilter === "EXPIRED") return expired;
    return true;
  });

  document.getElementById("opp-count-badge").textContent = `${filtered.length} Shown · ${activeCount} Active`;
  const container = document.getElementById("opp-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No opportunities match this filter.</div>`;
    return;
  }

  container.innerHTML = filtered.map((o) => {
    const expired = isOppExpired(o);
    const statusBadge = expired
      ? `<span class="tag rejected">Expired</span>`
      : `<span class="tag accepted">Active</span>`;
    const featBadge = o.is_featured ? `<span class="tag role-super">Featured</span>` : "";

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(o.category)}</span>
            ${statusBadge}
            ${featBadge}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(o.deadline_label)}</span>
        </div>
        <div>
          <strong style="font-size:14px;">${escapeHtml(o.title)}</strong>
          <div class="muted" style="font-size:12px;margin-top:2px;">${escapeHtml(o.organization)} · ${escapeHtml(o.domain)}</div>
          <div class="mono muted" style="font-size:11px;margin-top:2px;">Eligibility: ${escapeHtml(o.eligibility)}</div>
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.editOpportunity('${escapeHtml(o.id)}')">Edit</button>
          <button type="button" class="btn-secondary" onclick="window.toggleOpportunityFeatured('${escapeHtml(o.id)}', ${!o.is_featured})">${o.is_featured ? "Unfeature" : "Feature"}</button>
          <a href="${escapeHtml(o.apply_url)}" target="_blank" rel="noopener" class="btn-secondary" style="text-decoration:none;">Link ↗</a>
          <button type="button" class="btn-danger" onclick="window.deleteOpportunity('${escapeHtml(o.id)}')">Delete</button>
        </div>
      </div>
    `;
  }).join("");
}

function resetOpportunityForm() {
  document.getElementById("opp-form").reset();
  document.getElementById("opp-id").value = "";
  document.getElementById("opp-editor-mode").textContent = "Create";
  document.getElementById("opp-editor-title").textContent = "Publish Opportunity";
  document.getElementById("opp-editing-id").textContent = "New Opportunity";
  document.getElementById("opp-reset-btn").classList.add("hidden");
}

document.getElementById("opp-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(oppAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const existingId = document.getElementById("opp-id").value.trim();
  const id = existingId || `opp-${Date.now()}`;
  const title = document.getElementById("opp-title").value.trim();
  const organization = document.getElementById("opp-org").value.trim();
  const category = document.getElementById("opp-category").value;
  const domain = document.getElementById("opp-domain").value.trim();
  const eligibility = document.getElementById("opp-eligibility").value.trim();
  const deadlineLabel = document.getElementById("opp-deadline-label").value.trim();
  const expiresAtRaw = document.getElementById("opp-expires-at").value;
  const applyUrl = document.getElementById("opp-apply-url").value.trim();
  const description = document.getElementById("opp-desc").value.trim();
  const isFeatured = document.getElementById("opp-featured").checked;

  const expiresAtMillis = expiresAtRaw ? new Date(expiresAtRaw).getTime() : 0;

  const { error } = await sb.from("opportunities").upsert({
    id,
    title,
    organization,
    category,
    domain,
    eligibility,
    deadline_label: deadlineLabel,
    expires_at_millis: expiresAtMillis,
    apply_url: applyUrl,
    description,
    is_featured: isFeatured
  });

  if (error) {
    showAlert(oppAlertEl, `Save failed: ${error.message}`, true);
    return;
  }

  if (!existingId && expiresAtMillis > Date.now()) {
    await sb.from("notifications").upsert({
      id: `not-${id}`,
      title: `New Opportunity: ${title}`,
      body: `${organization} · ${deadlineLabel}`,
      type: "DEADLINE",
      target_id: id,
      timestamp_label: "Just now",
      is_members_only: false
    });
  }

  showAlert(oppAlertEl, "Opportunity saved!", false);
  resetOpportunityForm();
  await Promise.all([fetchOpportunities(), fetchOverviewData()]);
});

window.editOpportunity = (id) => {
  const o = allOpportunities.find((item) => item.id === id);
  if (!o) return;
  document.getElementById("opp-id").value = o.id;
  document.getElementById("opp-title").value = o.title || "";
  document.getElementById("opp-org").value = o.organization || "";
  document.getElementById("opp-category").value = o.category || "HACKATHONS";
  document.getElementById("opp-domain").value = o.domain || "";
  document.getElementById("opp-eligibility").value = o.eligibility || "";
  document.getElementById("opp-deadline-label").value = o.deadline_label || "";
  if (o.expires_at_millis && Number(o.expires_at_millis) > 0) {
    const dt = new Date(Number(o.expires_at_millis));
    document.getElementById("opp-expires-at").value = new Date(dt.getTime() - dt.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
  } else {
    document.getElementById("opp-expires-at").value = "";
  }
  document.getElementById("opp-apply-url").value = o.apply_url || "";
  document.getElementById("opp-desc").value = o.description || "";
  document.getElementById("opp-featured").checked = Boolean(o.is_featured);
  document.getElementById("opp-editor-mode").textContent = "Edit";
  document.getElementById("opp-editor-title").textContent = "Edit Opportunity";
  document.getElementById("opp-editing-id").textContent = o.id;
  document.getElementById("opp-reset-btn").classList.remove("hidden");
  document.getElementById("tab-opportunities").scrollIntoView({ behavior: "smooth" });
};

window.toggleOpportunityFeatured = async (id, nextFeatured) => {
  const { error } = await window.diceSupabase.from("opportunities").update({ is_featured: nextFeatured }).eq("id", id);
  if (error) showAlert(oppAlertEl, error.message, true);
  else await fetchOpportunities();
};

window.deleteOpportunity = async (id) => {
  const { error } = await window.diceSupabase.from("opportunities").delete().eq("id", id);
  if (error) showAlert(oppAlertEl, error.message, true);
  else {
    showAlert(oppAlertEl, "Opportunity deleted.", false);
    await Promise.all([fetchOpportunities(), fetchOverviewData()]);
  }
};

document.getElementById("opp-purge-expired-btn").addEventListener("click", async () => {
  clearAlert(oppAlertEl);
  const expiredIds = allOpportunities.filter((o) => isOppExpired(o)).map((o) => o.id);
  if (!expiredIds.length) {
    showAlert(oppAlertEl, "No expired opportunities to purge.", false);
    return;
  }
  const { error } = await window.diceSupabase.from("opportunities").delete().in("id", expiredIds);
  if (error) showAlert(oppAlertEl, `Purge failed: ${error.message}`, true);
  else {
    showAlert(oppAlertEl, `Purged ${expiredIds.length} expired opportunit${expiredIds.length === 1 ? "y" : "ies"}.`, false);
    await Promise.all([fetchOpportunities(), fetchOverviewData()]);
  }
});

document.getElementById("opp-reset-btn").addEventListener("click", resetOpportunityForm);
document.getElementById("opp-new-btn").addEventListener("click", resetOpportunityForm);
document.getElementById("refresh-opps-btn").addEventListener("click", fetchOpportunities);

document.querySelectorAll("#opp-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#opp-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    oppFilter = pill.dataset.filter;
    renderOpportunitiesList();
  });
});

// =============================================================================
// IDEABOX MANAGEMENT
// =============================================================================
const ideaAlertEl = document.getElementById("idea-alert");

async function fetchIdeaSubmissions() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const [{ data: ideasData, error: ideaErr }, { data: profilesData }] = await Promise.all([
    sb.from("idea_submissions").select("*").order("submitted_at", { ascending: false }),
    sb.from("profiles").select("id,full_name,roll_number,email,department")
  ]);

  if (ideaErr) {
    showAlert(ideaAlertEl, `Failed to load IdeaBox submissions: ${ideaErr.message}`, true);
    return;
  }
  allIdeas = ideasData || [];
  ideaProfileMap = {};
  (profilesData || []).forEach((p) => { ideaProfileMap[p.id] = p; });
  renderIdeaSubmissions();
}

function renderIdeaSubmissions() {
  const total = allIdeas.length;
  const pending = allIdeas.filter((i) => i.status === "RECEIVED" || i.status === "UNDER_REVIEW").length;
  const reviewed = total - pending;
  const accepted = allIdeas.filter((i) => i.status === "ACCEPTED").length;

  document.getElementById("idea-kpi-total").textContent = total;
  document.getElementById("idea-kpi-pending").textContent = pending;
  document.getElementById("idea-kpi-reviewed").textContent = reviewed;
  document.getElementById("idea-kpi-accepted").textContent = accepted;

  const catFilter = document.getElementById("idea-category-filter").value;
  const q = document.getElementById("idea-search").value.trim().toLowerCase();

  const filtered = allIdeas.filter((i) => {
    if (ideaFilter === "PENDING" && i.status !== "RECEIVED" && i.status !== "UNDER_REVIEW") return false;
    if (ideaFilter !== "ALL" && ideaFilter !== "PENDING" && i.status !== ideaFilter) return false;
    if (catFilter !== "ALL" && i.category !== catFilter) return false;
    if (q) {
      const stu = ideaProfileMap[i.user_id];
      const hay = `${i.title} ${i.description} ${stu?.full_name || ""} ${stu?.roll_number || ""} ${stu?.email || ""}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });

  document.getElementById("idea-count-badge").textContent = `${filtered.length} Shown · ${total} Total`;
  const container = document.getElementById("idea-list");
  if (!filtered.length) {
    container.innerHTML = `<div class="muted" style="font-size:13px;">No IdeaBox submissions match these filters.</div>`;
    return;
  }

  container.innerHTML = filtered.map((i) => {
    const stu = ideaProfileMap[i.user_id];
    const studentLabel = stu
      ? `${escapeHtml(stu.full_name)} (${escapeHtml(stu.roll_number || stu.email)}) · ${escapeHtml(stu.department || "")}`
      : `Student ID: ${escapeHtml(String(i.user_id).slice(0, 8))}`;
    const statusBadge = i.status === "ACCEPTED"
      ? `<span class="tag accepted">Accepted</span>`
      : i.status === "DECLINED"
      ? `<span class="tag rejected">Declined</span>`
      : i.status === "UNDER_REVIEW"
      ? `<span class="tag role-content">Under Review</span>`
      : `<span class="tag">Received</span>`;
    const dateText = i.submitted_at ? new Date(i.submitted_at).toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }) : "";

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(i.category)}</span>
            ${statusBadge}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(dateText)}</span>
        </div>
        <div>
          <strong style="font-size:15px;">${escapeHtml(i.title)}</strong>
          <div class="mono muted" style="font-size:11px;margin-top:2px;">Submitted by: ${studentLabel}</div>
          <p class="muted" style="font-size:13px;margin-top:6px;">${escapeHtml(i.description)}</p>
        </div>
        <div class="admin-actions" style="width:100%;">
          <select id="idea-status-${escapeHtml(i.id)}" aria-label="Status">
            <option value="RECEIVED" ${i.status === "RECEIVED" ? "selected" : ""}>Received</option>
            <option value="UNDER_REVIEW" ${i.status === "UNDER_REVIEW" ? "selected" : ""}>Under Review</option>
            <option value="ACCEPTED" ${i.status === "ACCEPTED" ? "selected" : ""}>Accepted</option>
            <option value="DECLINED" ${i.status === "DECLINED" ? "selected" : ""}>Declined</option>
          </select>
          <input type="text" id="idea-note-${escapeHtml(i.id)}" value="${escapeHtml(i.reviewer_note || "")}" placeholder="Internal / student review note..." style="flex:1;min-width:200px;font-size:13px;padding:7px 10px;border:1px solid var(--input);border-radius:var(--radius);background:var(--card);" />
          <button type="button" class="btn-primary" style="padding:7px 14px;" onclick="window.saveIdeaReview('${escapeHtml(i.id)}')">Save Review</button>
        </div>
      </div>
    `;
  }).join("");
}

window.saveIdeaReview = async (id) => {
  clearAlert(ideaAlertEl);
  const status = document.getElementById(`idea-status-${id}`).value;
  const note = document.getElementById(`idea-note-${id}`).value.trim();

  const { error } = await window.diceSupabase
    .from("idea_submissions")
    .update({ status, reviewer_note: note })
    .eq("id", id);

  if (error) {
    showAlert(ideaAlertEl, `Review update failed: ${error.message}`, true);
    return;
  }
  showAlert(ideaAlertEl, `Updated submission to ${status}.`, false);
  await Promise.all([fetchIdeaSubmissions(), fetchOverviewData()]);
};

document.getElementById("refresh-ideas-btn").addEventListener("click", fetchIdeaSubmissions);
document.getElementById("idea-category-filter").addEventListener("change", renderIdeaSubmissions);
document.getElementById("idea-search").addEventListener("input", renderIdeaSubmissions);

document.querySelectorAll("#idea-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#idea-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    ideaFilter = pill.dataset.filter;
    renderIdeaSubmissions();
  });
});

// =============================================================================
// CONTENT MANAGEMENT HUB (FEATURED, CATEGORIES, STATUS, PREVIEW, MEDIA, AUTO-ARCHIVE)
// =============================================================================
const cmAlertEl = document.getElementById("cm-alert");

const CM_CATEGORIES = {
  ANNOUNCEMENT: ["GENERAL", "IMPORTANT", "DEADLINES", "UPDATES"],
  EVENT: ["WORKSHOP", "HACKATHON", "SEMINAR"],
  OPPORTUNITY: ["HACKATHONS", "INTERNSHIPS", "COMPETITIONS", "WORKSHOPS", "FELLOWSHIPS", "RESEARCH"],
  ACHIEVEMENT: ["COMPETITIONS", "HACKATHONS", "AWARDS", "MILESTONES", "COLLABORATIONS"]
};

function buildUnifiedContentItems() {
  return [
    ...allAnnouncements.map((a) => ({
      kind: "ANNOUNCEMENT",
      table: "announcements",
      id: a.id,
      title: a.title,
      category: a.category,
      featured: Boolean(a.is_pinned),
      featuredField: "is_pinned",
      status: a.is_archived ? "ARCHIVED" : (a.status || "PUBLISHED"),
      meta: a.published_at || "",
      body: a.body || a.summary || "",
      imageUrl: a.poster_url || "",
      raw: a
    })),
    ...allEvents.map((e) => ({
      kind: "EVENT",
      table: "events",
      id: e.id,
      title: e.title,
      category: e.category,
      featured: Boolean(e.is_featured),
      featuredField: "is_featured",
      status: e.status === "PAST" ? "ARCHIVED" : (e.publish_status || "PUBLISHED"),
      meta: `${e.date_label || ""} · ${e.venue || ""}`,
      body: e.description || "",
      imageUrl: e.poster_url || (Array.isArray(e.gallery_urls) && e.gallery_urls[0]) || "",
      raw: e
    })),
    ...allOpportunities.map((o) => ({
      kind: "OPPORTUNITY",
      table: "opportunities",
      id: o.id,
      title: o.title,
      category: o.category,
      featured: Boolean(o.is_featured),
      featuredField: "is_featured",
      status: o.is_archived || isOppExpired(o) ? "ARCHIVED" : "PUBLISHED",
      meta: `${o.organization || ""} · ${o.deadline_label || ""}`,
      body: o.description || "",
      imageUrl: "",
      raw: o
    })),
    ...allAchievements.map((a) => ({
      kind: "ACHIEVEMENT",
      table: "achievements",
      id: a.id,
      title: a.title,
      category: a.category,
      featured: Boolean(a.is_featured),
      featuredField: "is_featured",
      status: a.verification_status === "PENDING_VERIFICATION" ? "DRAFT" : "PUBLISHED",
      meta: `${a.date_label || ""} · ${a.team_or_winner || ""}`,
      body: a.description || "",
      imageUrl: (Array.isArray(a.media_urls) && a.media_urls[0]) || "",
      raw: a
    }))
  ];
}

function renderContentHub() {
  const items = buildUnifiedContentItems();
  const featuredItems = items.filter((it) => it.featured);

  document.getElementById("cm-featured-badge").textContent = `${featuredItems.length} Featured / Pinned`;
  const featEl = document.getElementById("cm-featured-list");
  featEl.innerHTML = featuredItems.length
    ? featuredItems.map((it) => `
      <div class="admin-row">
        <div>
          <div style="display:flex;gap:6px;align-items:center;margin-bottom:4px;">
            <span class="tag role-content">${escapeHtml(it.kind)}</span>
            <span class="tag">${escapeHtml(it.category)}</span>
          </div>
          <strong style="font-size:13px;">${escapeHtml(it.title)}</strong>
        </div>
        <div class="admin-actions">
          <button type="button" class="btn-secondary" onclick="window.openContentPreview('${escapeHtml(it.kind)}', '${escapeHtml(it.id)}')">Preview</button>
          <button type="button" class="btn-secondary" onclick="window.cmToggleFeatured('${escapeHtml(it.table)}', '${escapeHtml(it.id)}', '${escapeHtml(it.featuredField)}', false)">Remove</button>
        </div>
      </div>
    `).join("")
    : `<div class="muted" style="font-size:13px;">No featured or pinned items right now.</div>`;

  const filtered = cmFilter === "ALL" ? items : items.filter((it) => it.kind === cmFilter);
  document.getElementById("cm-all-badge").textContent = `${filtered.length} Shown`;
  const listEl = document.getElementById("cm-unified-list");
  listEl.innerHTML = filtered.slice(0, 35).map((it) => {
    const cats = CM_CATEGORIES[it.kind] || [];
    const catOpts = cats.map((c) => `<option value="${c}" ${c === it.category ? "selected" : ""}>${c}</option>`).join("");
    const statusTag = it.status === "PUBLISHED"
      ? `<span class="tag accepted">Published</span>`
      : it.status === "SCHEDULED"
      ? `<span class="tag role-content">Scheduled</span>`
      : it.status === "ARCHIVED"
      ? `<span class="tag rejected">Archived</span>`
      : `<span class="tag">Draft</span>`;

    return `
      <div class="admin-row" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;">
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
            <span class="tag">${escapeHtml(it.kind)}</span>
            ${statusTag}
          </div>
          <span class="mono muted" style="font-size:11px;">${escapeHtml(it.meta)}</span>
        </div>
        <strong style="font-size:14px;">${escapeHtml(it.title)}</strong>
        <div class="admin-actions">
          <select aria-label="Category" onchange="window.cmChangeCategory('${escapeHtml(it.table)}', '${escapeHtml(it.id)}', this.value)">
            ${catOpts}
          </select>
          <button type="button" class="btn-secondary" onclick="window.cmToggleFeatured('${escapeHtml(it.table)}', '${escapeHtml(it.id)}', '${escapeHtml(it.featuredField)}', ${!it.featured})">${it.featured ? "Unfeature" : "Feature"}</button>
          <button type="button" class="btn-secondary" onclick="window.openContentPreview('${escapeHtml(it.kind)}', '${escapeHtml(it.id)}')">Preview</button>
          ${it.status !== "PUBLISHED" ? `<button type="button" class="btn-primary" style="padding:6px 10px;" onclick="window.cmPublishNow('${escapeHtml(it.kind)}', '${escapeHtml(it.id)}')">Publish</button>` : ""}
        </div>
      </div>
    `;
  }).join("");
}

window.cmToggleFeatured = async (table, id, field, nextVal) => {
  const { error } = await window.diceSupabase.from(table).update({ [field]: nextVal }).eq("id", id);
  if (error) showAlert(cmAlertEl, error.message, true);
  else await refreshAllContentModules();
};

window.cmChangeCategory = async (table, id, newCat) => {
  const { error } = await window.diceSupabase.from(table).update({ category: newCat }).eq("id", id);
  if (error) showAlert(cmAlertEl, error.message, true);
  else {
    showAlert(cmAlertEl, `Updated category to ${newCat}.`, false);
    await refreshAllContentModules();
  }
};

window.cmPublishNow = async (kind, id) => {
  let err = null;
  if (kind === "ANNOUNCEMENT") {
    ({ error: err } = await window.diceSupabase.from("announcements").update({ status: "PUBLISHED", is_archived: false, scheduled_at: null }).eq("id", id));
  } else if (kind === "EVENT") {
    ({ error: err } = await window.diceSupabase.from("events").update({ publish_status: "PUBLISHED", status: "UPCOMING", scheduled_at: null }).eq("id", id));
  } else if (kind === "OPPORTUNITY") {
    ({ error: err } = await window.diceSupabase.from("opportunities").update({ is_archived: false }).eq("id", id));
  } else if (kind === "ACHIEVEMENT") {
    ({ error: err } = await window.diceSupabase.from("achievements").update({ verification_status: "VERIFIED", verified_by: currentAdmin.email, verified_at: new Date().toISOString() }).eq("id", id));
  }
  if (err) showAlert(cmAlertEl, err.message, true);
  else {
    showAlert(cmAlertEl, "Content published!", false);
    await refreshAllContentModules();
  }
};

window.openContentPreview = (kind, id) => {
  const item = buildUnifiedContentItems().find((it) => it.kind === kind && it.id === id);
  if (!item) return;
  document.getElementById("cm-preview-type").textContent = `${kind} · ${item.category}`;
  const imgHtml = item.imageUrl ? `<img src="${escapeHtml(item.imageUrl)}" alt="Media preview" class="preview-poster" />` : "";
  document.getElementById("cm-preview-body").innerHTML = `
    <div class="hazard-stripe-tight"></div>
    ${imgHtml}
    <div class="preview-body">
      <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:8px;">
        <span class="tag">${escapeHtml(item.category)}</span>
        <span class="tag">${escapeHtml(item.status)}</span>
        ${item.featured ? `<span class="tag role-content">Featured</span>` : ""}
      </div>
      <h4 style="font-size:17px;font-weight:700;margin-bottom:6px;">${escapeHtml(item.title)}</h4>
      <div class="mono muted" style="font-size:11px;margin-bottom:10px;">${escapeHtml(item.meta)}</div>
      <div style="font-size:13px;white-space:pre-line;">${escapeHtml(item.body)}</div>
    </div>
  `;
  document.getElementById("content-preview-modal").classList.remove("hidden");
};

document.getElementById("cm-preview-close").addEventListener("click", () => {
  document.getElementById("content-preview-modal").classList.add("hidden");
});
document.getElementById("content-preview-modal").addEventListener("click", (e) => {
  if (e.target.id === "content-preview-modal") {
    e.currentTarget.classList.add("hidden");
  }
});

async function refreshAllContentModules() {
  await Promise.all([fetchOverviewData(), fetchAnnouncements(), fetchEvents(), fetchAchievements(), fetchOpportunities()]);
  renderContentHub();
}

async function fetchMediaBucket() {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  const bucket = document.getElementById("cm-media-bucket").value;
  const grid = document.getElementById("cm-media-grid");
  grid.innerHTML = `<div class="muted" style="font-size:13px;">Loading files from ${escapeHtml(bucket)}...</div>`;

  const folders = ["", "posters", "gallery"];
  const allFiles = [];
  for (const folder of folders) {
    const { data, error } = await sb.storage.from(bucket).list(folder, { limit: 50, sortBy: { column: "created_at", order: "desc" } });
    if (!error && Array.isArray(data)) {
      data.forEach((entry) => {
        if (entry.id && entry.name && !entry.name.startsWith(".")) {
          const fullPath = folder ? `${folder}/${entry.name}` : entry.name;
          const { data: pub } = sb.storage.from(bucket).getPublicUrl(fullPath);
          allFiles.push({
            name: entry.name,
            path: fullPath,
            sizeKb: entry.metadata?.size ? Math.round(entry.metadata.size / 1024) : null,
            url: pub?.publicUrl || ""
          });
        }
      });
    }
  }

  if (!allFiles.length) {
    grid.innerHTML = `<div class="muted" style="font-size:13px;">No uploaded files found in ${escapeHtml(bucket)}.</div>`;
    return;
  }

  grid.innerHTML = allFiles.map((f) => `
    <div class="media-tile">
      <img src="${escapeHtml(f.url)}" alt="${escapeHtml(f.name)}" class="media-thumb" />
      <div class="media-meta">
        <div class="mono" style="font-size:11px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${escapeHtml(f.path)}">${escapeHtml(f.name)}</div>
        <div class="mono muted" style="font-size:10px;">${f.sizeKb !== null ? `${f.sizeKb} KB` : "Storage Object"}</div>
        <div class="btn-row">
          <button type="button" class="btn-secondary" style="padding:4px 8px;font-size:11px;" onclick="window.copyMediaUrl('${escapeHtml(f.url)}')">Copy URL</button>
          <button type="button" class="btn-danger" style="padding:4px 8px;font-size:11px;" onclick="window.deleteMediaFile('${escapeHtml(bucket)}', '${escapeHtml(f.path)}')">Delete</button>
        </div>
      </div>
    </div>
  `).join("");
}

window.copyMediaUrl = async (url) => {
  try {
    await navigator.clipboard.writeText(url);
    showAlert(cmAlertEl, "Copied public media URL to clipboard.", false);
  } catch {
    showAlert(cmAlertEl, url, false);
  }
};

window.deleteMediaFile = async (bucket, path) => {
  const { error } = await window.diceSupabase.storage.from(bucket).remove([path]);
  if (error) showAlert(cmAlertEl, `Delete failed: ${error.message}`, true);
  else {
    showAlert(cmAlertEl, `Deleted ${path} from ${bucket}.`, false);
    await fetchMediaBucket();
  }
};

document.getElementById("cm-run-maintenance-btn").addEventListener("click", async () => {
  clearAlert(cmAlertEl);
  const { data, error } = await window.diceSupabase.rpc("run_content_maintenance");
  if (error) {
    showAlert(cmAlertEl, `Maintenance failed: ${error.message} (Run 012_content_management_helpers.sql first)`, true);
    return;
  }
  showAlert(
    cmAlertEl,
    `Maintenance complete: ${data.published_announcements} announcements & ${data.published_events} events published; ${data.archived_opportunities} expired opportunities archived.`,
    false
  );
  await refreshAllContentModules();
});

document.getElementById("refresh-cm-btn").addEventListener("click", refreshAllContentModules);
document.getElementById("refresh-media-btn").addEventListener("click", fetchMediaBucket);
document.getElementById("cm-media-bucket").addEventListener("change", fetchMediaBucket);

document.querySelectorAll("#cm-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#cm-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    cmFilter = pill.dataset.filter;
    renderContentHub();
  });
});

// ============================================================================
// NOTIFICATION MANAGEMENT
// ============================================================================

const NOTIF_INTERESTS = [
  "Embedded Systems",
  "Robotics & Drones",
  "Edge AI & Vision",
  "IoT & LoRaWAN",
  "EV & Power Systems",
  "VLSI & FPGA",
  "3D Printing & CAD",
  "Assistive Tech",
  "Hackathons",
  "Patent & Grants",
];

let allNotifications = [];
let notifReadCounts = {};
let notifFilter = "ALL";
let selectedNotifInterests = new Set();
let lastEstimatedReach = 0;

const notifAlertEl = document.getElementById("notif-alert");
const notifTypeEl = document.getElementById("notif-type");
const notifPriorityEl = document.getElementById("notif-priority");
const notifLinkedEl = document.getElementById("notif-linked-item");
const notifTitleEl = document.getElementById("notif-title");
const notifBodyEl = document.getElementById("notif-body");
const notifAudienceEl = document.getElementById("notif-audience");
const notifMembersOnlyEl = document.getElementById("notif-members-only");
const notifReachBadgeEl = document.getElementById("notif-reach-badge");
const notifInterestsGridEl = document.getElementById("notif-interests-grid");
const notifLogsListEl = document.getElementById("notif-logs-list");
const notifLogsBadgeEl = document.getElementById("notif-logs-badge");

function initNotificationComposer() {
  renderNotificationInterests();
  populateLinkedNotificationItems();
  updateNotificationReach();
}

function renderNotificationInterests() {
  notifInterestsGridEl.innerHTML = NOTIF_INTERESTS.map((interest) => {
    const active = selectedNotifInterests.has(interest);
    return `<button type="button" class="interest-chip ${active ? "selected" : ""}" data-interest="${escapeHtml(interest)}">${escapeHtml(interest)}</button>`;
  }).join("");

  notifInterestsGridEl.querySelectorAll(".interest-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      const val = btn.dataset.interest;
      if (selectedNotifInterests.has(val)) {
        selectedNotifInterests.delete(val);
      } else {
        selectedNotifInterests.add(val);
      }
      renderNotificationInterests();
      updateNotificationReach();
    });
  });
}

function populateLinkedNotificationItems() {
  const type = notifTypeEl.value;
  let items = [];
  if (type === "ANNOUNCEMENT") {
    items = allAnnouncements.map((a) => ({
      id: a.id,
      title: a.title,
      body: (a.summary || a.body || "").slice(0, 180),
      membersOnly: !!a.is_members_only,
    }));
  } else if (type === "EVENT") {
    items = allEvents.map((ev) => ({
      id: ev.id,
      title: ev.title,
      body: `${ev.date_label || ""} · ${ev.venue || "DICE Lab"} — ${(ev.summary || ev.description || "").slice(0, 120)}`.trim(),
      membersOnly: false,
    }));
  } else if (type === "OPPORTUNITY") {
    items = allOpportunities.map((o) => ({
      id: o.id,
      title: o.title,
      body: `${o.category || "Opportunity"} · Deadline: ${o.deadline_label || "Open"} — ${(o.summary || "").slice(0, 120)}`,
      membersOnly: false,
    }));
  }

  if (items.length === 0) {
    notifLinkedEl.innerHTML = `<option value="">— Custom / No linked item —</option>`;
    return;
  }

  notifLinkedEl.innerHTML =
    `<option value="">— Custom / No linked item —</option>` +
    items
      .map((item) => `<option value="${escapeHtml(item.id)}">${escapeHtml(item.title)}</option>`)
      .join("");
  notifLinkedEl._itemsMap = Object.fromEntries(items.map((i) => [i.id, i]));
}

async function updateNotificationReach() {
  const sb = window.diceSupabase;
  if (!sb) return;
  const audience = notifAudienceEl.value;
  const interests = Array.from(selectedNotifInterests);
  const { data, error } = await sb.rpc("estimate_notification_reach", {
    p_audience: audience,
    p_interests: interests,
  });
  if (error) {
    notifReachBadgeEl.textContent = "Est. Reach: —";
    return;
  }
  lastEstimatedReach = Number(data || 0);
  notifReachBadgeEl.textContent = `Est. Reach: ${lastEstimatedReach} student${lastEstimatedReach === 1 ? "" : "s"}`;
}

async function fetchNotifications() {
  const sb = window.diceSupabase;
  if (!sb) return;
  const [{ data: notifs, error }, { data: reads }] = await Promise.all([
    sb.from("notifications").select("*").order("created_at", { ascending: false }).limit(100),
    sb.from("read_notifications").select("notification_id"),
  ]);

  if (error) {
    showAlert(notifAlertEl, `Failed to load notification logs: ${error.message}`, true);
    return;
  }

  notifReadCounts = {};
  (reads || []).forEach((r) => {
    notifReadCounts[r.notification_id] = (notifReadCounts[r.notification_id] || 0) + 1;
  });

  allNotifications = notifs || [];
  renderNotificationLogs();
}

function renderNotificationLogs() {
  const filtered = allNotifications.filter((n) => {
    if (notifFilter === "ALL") return true;
    if (notifFilter === "URGENT") return (n.priority || "NORMAL").toUpperCase() === "URGENT";
    return (n.type || "ANNOUNCEMENT").toUpperCase() === notifFilter;
  });

  notifLogsBadgeEl.textContent = `${filtered.length} Sent`;
  if (filtered.length === 0) {
    notifLogsListEl.innerHTML = `<div class="muted" style="font-size:13px;">No notification logs match this filter.</div>`;
    return;
  }

  notifLogsListEl.innerHTML = filtered
    .map((n) => {
      const priority = (n.priority || "NORMAL").toUpperCase();
      const prioClass =
        priority === "URGENT"
          ? "priority-urgent"
          : priority === "HIGH"
          ? "priority-high"
          : priority === "LOW"
          ? "priority-low"
          : "";
      const reads = notifReadCounts[n.id] || n.read_count || 0;
      const reach = n.recipient_count || 0;
      const interests = Array.isArray(n.target_interests) && n.target_interests.length > 0
        ? n.target_interests.join(", ")
        : "All Interests";
      const sentAt = n.delivered_at || n.created_at;
      const dateStr = sentAt ? new Date(sentAt).toLocaleString() : n.timestamp_label || "Just now";

      return `
        <div class="list-item">
          <div class="list-item-head">
            <div>
              <strong>${escapeHtml(n.title)}</strong>
              <div class="btn-row" style="margin-top:4px;gap:6px;">
                <span class="tag">${escapeHtml(n.type || "ANNOUNCEMENT")}</span>
                <span class="tag ${prioClass}">${escapeHtml(priority)}</span>
                <span class="tag">${escapeHtml(n.target_audience || "ALL")}</span>
                ${n.is_members_only ? `<span class="tag role-super">MEMBERS ONLY</span>` : ""}
              </div>
            </div>
            <button type="button" class="btn-danger btn-sm" onclick="deleteNotificationLog('${escapeHtml(n.id)}')">Delete</button>
          </div>
          <p style="font-size:13px;color:var(--muted-foreground);margin:6px 0;">${escapeHtml(n.body || "")}</p>
          <div class="mono muted" style="font-size:11px;display:flex;flex-wrap:wrap;gap:12px;">
            <span>Status: ${escapeHtml(n.delivery_status || "DELIVERED")}</span>
            <span>Reach: ${reach}</span>
            <span>Reads: ${reads}</span>
            <span>Interests: ${escapeHtml(interests)}</span>
            <span>Sent: ${escapeHtml(dateStr)}</span>
          </div>
        </div>
      `;
    })
    .join("");
}

window.deleteNotificationLog = async function (id) {
  clearAlert(notifAlertEl);
  const { error } = await window.diceSupabase.from("notifications").delete().eq("id", id);
  if (error) {
    showAlert(notifAlertEl, `Delete failed: ${error.message}`, true);
    return;
  }
  showAlert(notifAlertEl, "Notification log entry deleted.", false);
  await fetchNotifications();
};

notifTypeEl.addEventListener("change", () => {
  populateLinkedNotificationItems();
});

notifLinkedEl.addEventListener("change", () => {
  const map = notifLinkedEl._itemsMap || {};
  const item = map[notifLinkedEl.value];
  if (!item) return;
  notifTitleEl.value = item.title;
  notifBodyEl.value = item.body;
  if (item.membersOnly) {
    notifMembersOnlyEl.checked = true;
    notifAudienceEl.value = "DICE_MEMBERS";
    updateNotificationReach();
  }
});

notifAudienceEl.addEventListener("change", () => {
  if (notifAudienceEl.value === "DICE_MEMBERS") {
    notifMembersOnlyEl.checked = true;
  }
  updateNotificationReach();
});

document.getElementById("notif-clear-interests-btn").addEventListener("click", () => {
  selectedNotifInterests.clear();
  renderNotificationInterests();
  updateNotificationReach();
});

document.getElementById("notif-reset-btn").addEventListener("click", () => {
  document.getElementById("notif-form").reset();
  selectedNotifInterests.clear();
  renderNotificationInterests();
  populateLinkedNotificationItems();
  updateNotificationReach();
});

document.getElementById("notif-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(notifAlertEl);
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;

  const title = notifTitleEl.value.trim();
  const body = notifBodyEl.value.trim();
  if (!title || !body) return;

  const audience = notifAudienceEl.value;
  const membersOnly = notifMembersOnlyEl.checked || audience === "DICE_MEMBERS";
  const interests = Array.from(selectedNotifInterests);

  const payload = {
    title,
    body,
    type: notifTypeEl.value,
    target_id: notifLinkedEl.value || "",
    priority: notifPriorityEl.value,
    target_audience: audience,
    target_interests: interests,
    is_members_only: membersOnly,
    delivery_status: "DELIVERED",
    recipient_count: lastEstimatedReach,
    sent_by: currentAdmin.id || null,
    sent_by_email: currentAdmin.email || "",
    timestamp_label: "Just now",
    delivered_at: new Date().toISOString(),
  };

  const { error } = await sb.from("notifications").insert(payload);
  if (error) {
    showAlert(notifAlertEl, `Dispatch failed: ${error.message} (Ensure 013_notifications_workflow.sql is applied)`, true);
    return;
  }

  showAlert(notifAlertEl, `Notification "${title}" dispatched to ~${lastEstimatedReach} student(s).`, false);
  document.getElementById("notif-form").reset();
  selectedNotifInterests.clear();
  renderNotificationInterests();
  populateLinkedNotificationItems();
  updateNotificationReach();
  await fetchNotifications();
});

document.getElementById("refresh-notifs-btn").addEventListener("click", fetchNotifications);

document.querySelectorAll("#notif-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#notif-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    notifFilter = pill.dataset.filter;
    renderNotificationLogs();
  });
});

// ============================================================================
// ANALYTICS
// ============================================================================

const analyticsAlertEl = document.getElementById("analytics-alert");

function renderMetricBar(label, valueText, pct, fillClass = "") {
  const clamped = Math.max(0, Math.min(100, Math.round(pct || 0)));
  return `
    <div class="metric-row">
      <div class="metric-head">
        <strong>${escapeHtml(label)}</strong>
        <span class="mono muted" style="font-size:12px;">${escapeHtml(valueText)}</span>
      </div>
      <div class="metric-track">
        <div class="metric-fill ${fillClass}" style="width:${clamped}%;"></div>
      </div>
    </div>
  `;
}

async function fetchAnalytics() {
  const sb = window.diceSupabase;
  if (!sb) return;
  clearAlert(analyticsAlertEl);

  const [
    { data: regs, error: regsErr },
    { data: bookmarks, error: bmErr },
    { data: reminders },
    { data: savedOpps },
    { data: feedbacks },
    { data: profiles },
    { data: diceMembers },
    { data: ideas },
  ] = await Promise.all([
    sb.from("event_registrations").select("event_id"),
    sb.from("event_bookmarks").select("event_id"),
    sb.from("event_reminders").select("event_id"),
    sb.from("saved_opportunities").select("opportunity_id"),
    sb.from("event_feedbacks").select("event_id, rating, comment, created_at").order("created_at", { ascending: false }),
    sb.from("profiles").select("id, residence_type, interests"),
    sb.from("dice_members").select("email"),
    sb.from("idea_submissions").select("id, status"),
  ]);

  if (regsErr || bmErr) {
    showAlert(analyticsAlertEl, `Some analytics queries failed: ${(regsErr || bmErr).message}`, true);
  }

  const regList = regs || [];
  const bmList = bookmarks || [];
  const remList = reminders || [];
  const oppSaveList = savedOpps || [];
  const fbList = feedbacks || [];
  const profList = profiles || [];
  const memberList = diceMembers || [];
  const ideaList = ideas || [];

  // 1. Views KPIs
  const annViews = allAnnouncements.reduce((sum, a) => sum + Number(a.view_count || 0), 0);
  const evtViews = allEvents.reduce((sum, e) => sum + Number(e.view_count || 0), 0);
  const oppViews = allOpportunities.reduce((sum, o) => sum + Number(o.view_count || 0), 0);
  const totalViews = annViews + evtViews + oppViews;
  const totalEngagement = regList.length + bmList.length + remList.length + oppSaveList.length + fbList.length + ideaList.length;

  document.getElementById("an-kpi-ann-views").textContent = annViews;
  document.getElementById("an-kpi-evt-views").textContent = evtViews;
  document.getElementById("an-kpi-opp-views").textContent = oppViews;
  document.getElementById("an-kpi-saved-events").textContent = bmList.length;
  document.getElementById("an-kpi-engagement").textContent = totalEngagement;
  document.getElementById("an-total-views-badge").textContent = `${totalViews} Total Views`;
  document.getElementById("analytics-last-sync").textContent = `Synced ${new Date().toLocaleTimeString()}`;

  // Group counts
  const regByEvt = {};
  regList.forEach((r) => { regByEvt[r.event_id] = (regByEvt[r.event_id] || 0) + 1; });
  const bmByEvt = {};
  bmList.forEach((b) => { bmByEvt[b.event_id] = (bmByEvt[b.event_id] || 0) + 1; });
  const remByEvt = {};
  remList.forEach((r) => { remByEvt[r.event_id] = (remByEvt[r.event_id] || 0) + 1; });
  const saveByOpp = {};
  oppSaveList.forEach((s) => { saveByOpp[s.opportunity_id] = (saveByOpp[s.opportunity_id] || 0) + 1; });

  // 2. Most Popular Content
  const popularPool = [
    ...allAnnouncements.map((a) => ({
      type: "ANNOUNCEMENT",
      title: a.title,
      views: Number(a.view_count || 0),
      extra: a.is_pinned ? "Pinned" : (a.category || "Notice"),
      score: Number(a.view_count || 0) + (a.is_pinned ? 5 : 0),
    })),
    ...allEvents.map((ev) => {
      const r = regByEvt[ev.id] || 0;
      const b = bmByEvt[ev.id] || 0;
      const v = Number(ev.view_count || 0);
      return {
        type: "EVENT",
        title: ev.title,
        views: v,
        extra: `${r} reg · ${b} saved`,
        score: v + r * 3 + b * 2,
      };
    }),
    ...allOpportunities.map((o) => {
      const s = saveByOpp[o.id] || 0;
      const v = Number(o.view_count || 0);
      return {
        type: "OPPORTUNITY",
        title: o.title,
        views: v,
        extra: `${s} saved`,
        score: v + s * 2,
      };
    }),
  ].sort((a, b) => b.score - a.score).slice(0, 6);

  const popularEl = document.getElementById("an-popular-content");
  if (popularPool.length === 0) {
    popularEl.innerHTML = `<div class="muted" style="font-size:13px;">No content available yet.</div>`;
  } else {
    const maxScore = Math.max(1, popularPool[0].score);
    popularEl.innerHTML = popularPool
      .map((item) => `
        <div class="list-item">
          <div class="list-item-head">
            <div>
              <strong>${escapeHtml(item.title)}</strong>
              <div class="btn-row" style="margin-top:4px;gap:6px;">
                <span class="tag">${escapeHtml(item.type)}</span>
                <span class="mono muted" style="font-size:11px;">${escapeHtml(item.extra)}</span>
              </div>
            </div>
            <span class="mono" style="font-size:12px;font-weight:700;">${item.views} views</span>
          </div>
          <div class="metric-track" style="margin-top:8px;">
            <div class="metric-fill" style="width:${Math.round((item.score / maxScore) * 100)}%;"></div>
          </div>
        </div>
      `)
      .join("");
  }

  // 3. Views Breakdown
  const viewsEl = document.getElementById("an-views-breakdown");
  const safeTotal = Math.max(1, totalViews);
  const topAnn = [...allAnnouncements].sort((a, b) => (b.view_count || 0) - (a.view_count || 0))[0];
  const topEvt = [...allEvents].sort((a, b) => (b.view_count || 0) - (a.view_count || 0))[0];
  const topOpp = [...allOpportunities].sort((a, b) => (b.view_count || 0) - (a.view_count || 0))[0];
  viewsEl.innerHTML =
    renderMetricBar("Announcements", `${annViews} views (${Math.round((annViews / safeTotal) * 100)}%)`, (annViews / safeTotal) * 100) +
    renderMetricBar("Events", `${evtViews} views (${Math.round((evtViews / safeTotal) * 100)}%)`, (evtViews / safeTotal) * 100, "gold") +
    renderMetricBar("Opportunities", `${oppViews} views (${Math.round((oppViews / safeTotal) * 100)}%)`, (oppViews / safeTotal) * 100, "charcoal") +
    `<div class="stack" style="margin-top:12px;">
      <div class="mono muted" style="font-size:11px;">Top Announcement: ${escapeHtml(topAnn ? `${topAnn.title} (${topAnn.view_count || 0})` : "—")}</div>
      <div class="mono muted" style="font-size:11px;">Top Event: ${escapeHtml(topEvt ? `${topEvt.title} (${topEvt.view_count || 0})` : "—")}</div>
      <div class="mono muted" style="font-size:11px;">Top Opportunity: ${escapeHtml(topOpp ? `${topOpp.title} (${topOpp.view_count || 0})` : "—")}</div>
    </div>`;

  // 4. Saved Events
  document.getElementById("an-saved-events-badge").textContent = `${bmList.length} Saved · ${remList.length} Reminders`;
  const savedEvtsEl = document.getElementById("an-saved-events-list");
  const eventMap = Object.fromEntries(allEvents.map((e) => [e.id, e]));
  const savedRanking = Object.keys({ ...bmByEvt, ...regByEvt, ...remByEvt })
    .map((id) => ({
      id,
      title: eventMap[id]?.title || id,
      bookmarks: bmByEvt[id] || 0,
      regs: regByEvt[id] || 0,
      reminders: remByEvt[id] || 0,
    }))
    .sort((a, b) => b.bookmarks + b.regs - (a.bookmarks + a.regs))
    .slice(0, 6);

  if (savedRanking.length === 0) {
    savedEvtsEl.innerHTML = `<div class="muted" style="font-size:13px;">No saved events or registrations recorded yet.</div>`;
  } else {
    savedEvtsEl.innerHTML = savedRanking
      .map((item) => `
        <div class="list-item">
          <div class="list-item-head">
            <strong>${escapeHtml(item.title)}</strong>
            <span class="tag">${item.bookmarks} saved</span>
          </div>
          <div class="mono muted" style="font-size:11px;margin-top:4px;">
            Registrations: ${item.regs} · Reminders: ${item.reminders}
          </div>
        </div>
      `)
      .join("");
  }

  // 5. Student Engagement
  const totalStudents = profList.length;
  const hostellers = profList.filter((p) => (p.residence_type || "").toUpperCase() === "HOSTELLER").length;
  const dayScholars = profList.filter((p) => (p.residence_type || "").toUpperCase() === "DAY_SCHOLAR").length;
  const interestCounts = {};
  profList.forEach((p) => {
    (p.interests || []).forEach((tag) => {
      interestCounts[tag] = (interestCounts[tag] || 0) + 1;
    });
  });
  const topInterests = Object.entries(interestCounts).sort((a, b) => b[1] - a[1]).slice(0, 4);

  document.getElementById("an-students-badge").textContent = `${totalStudents} Students · ${memberList.length} DICE Members`;
  const stuEngEl = document.getElementById("an-student-engagement");
  stuEngEl.innerHTML =
    renderMetricBar("Event Registrations", `${regList.length}`, Math.min(100, regList.length * 10)) +
    renderMetricBar("Saved Opportunities", `${oppSaveList.length}`, Math.min(100, oppSaveList.length * 10), "gold") +
    renderMetricBar("IdeaBox Submissions", `${ideaList.length}`, Math.min(100, ideaList.length * 10), "charcoal") +
    `<div class="mono muted" style="font-size:11px;margin-top:10px;">
      Hostellers: ${hostellers} · Day Scholars: ${dayScholars} · DICE Members: ${memberList.length}
    </div>` +
    (topInterests.length > 0
      ? `<div class="btn-row" style="margin-top:8px;gap:6px;">${topInterests
          .map(([tag, cnt]) => `<span class="tag">${escapeHtml(tag)} (${cnt})</span>`)
          .join("")}</div>`
      : "");

  // 6. Event Feedback Summaries
  document.getElementById("an-feedback-badge").textContent = `${fbList.length} Review${fbList.length === 1 ? "" : "s"}`;
  const fbSummaryEl = document.getElementById("an-feedback-summaries");
  if (fbList.length === 0) {
    fbSummaryEl.innerHTML = `<div class="muted" style="font-size:13px;">No student event feedback submitted yet.</div>`;
  } else {
    const avgOverall = (fbList.reduce((s, f) => s + Number(f.rating || 0), 0) / fbList.length).toFixed(1);
    const fbByEvt = {};
    fbList.forEach((f) => {
      if (!fbByEvt[f.event_id]) fbByEvt[f.event_id] = { sum: 0, count: 0 };
      fbByEvt[f.event_id].sum += Number(f.rating || 0);
      fbByEvt[f.event_id].count += 1;
    });
    const evtRows = Object.entries(fbByEvt)
      .map(([eid, stats]) => {
        const avg = (stats.sum / stats.count).toFixed(1);
        return renderMetricBar(eventMap[eid]?.title || eid, `${avg} ★ (${stats.count})`, (Number(avg) / 5) * 100, "gold");
      })
      .join("");
    const recentComments = fbList
      .filter((f) => f.comment && f.comment.trim())
      .slice(0, 3)
      .map((f) => `<div class="list-item"><div class="mono muted" style="font-size:11px;">${escapeHtml(eventMap[f.event_id]?.title || f.event_id)} · ${f.rating} ★</div><div style="font-size:12px;margin-top:3px;">"${escapeHtml(f.comment)}"</div></div>`)
      .join("");

    fbSummaryEl.innerHTML = `
      <div class="list-item" style="background:var(--secondary);">
        <div class="list-item-head">
          <strong>Overall Average Rating</strong>
          <span class="tag role-super">${avgOverall} / 5.0 ★</span>
        </div>
      </div>
      ${evtRows}
      ${recentComments}
    `;
  }

  // 7. Notification Delivery Statistics
  const totalNotifs = allNotifications.length;
  const totalReach = allNotifications.reduce((s, n) => s + Number(n.recipient_count || 0), 0);
  const totalReads = allNotifications.reduce((s, n) => s + Number(notifReadCounts[n.id] || n.read_count || 0), 0);
  const readRate = totalReach > 0 ? Math.round((totalReads / totalReach) * 100) : 0;
  document.getElementById("an-notif-badge").textContent = `${readRate}% Read Rate`;

  const byType = { ANNOUNCEMENT: 0, EVENT: 0, OPPORTUNITY: 0, GENERAL: 0 };
  const byPrio = { URGENT: 0, HIGH: 0, NORMAL: 0, LOW: 0 };
  allNotifications.forEach((n) => {
    const t = (n.type || "ANNOUNCEMENT").toUpperCase();
    const p = (n.priority || "NORMAL").toUpperCase();
    byType[t] = (byType[t] || 0) + 1;
    byPrio[p] = (byPrio[p] || 0) + 1;
  });

  const safeNotifs = Math.max(1, totalNotifs);
  document.getElementById("an-notif-stats").innerHTML =
    `<div class="mono muted" style="font-size:12px;margin-bottom:8px;">
      Dispatched: <strong>${totalNotifs}</strong> · Cumulative Reach: <strong>${totalReach}</strong> · Read Receipts: <strong>${totalReads}</strong>
    </div>` +
    renderMetricBar("Announcement Alerts", `${byType.ANNOUNCEMENT || 0}`, ((byType.ANNOUNCEMENT || 0) / safeNotifs) * 100) +
    renderMetricBar("Event Alerts", `${byType.EVENT || 0}`, ((byType.EVENT || 0) / safeNotifs) * 100, "gold") +
    renderMetricBar("Opportunity Alerts", `${byType.OPPORTUNITY || 0}`, ((byType.OPPORTUNITY || 0) / safeNotifs) * 100, "charcoal") +
    `<div class="btn-row" style="margin-top:10px;gap:6px;">
      <span class="tag priority-urgent">Urgent: ${byPrio.URGENT || 0}</span>
      <span class="tag priority-high">High: ${byPrio.HIGH || 0}</span>
      <span class="tag">Normal: ${byPrio.NORMAL || 0}</span>
      <span class="tag priority-low">Low: ${byPrio.LOW || 0}</span>
    </div>`;
}

document.getElementById("refresh-analytics-btn").addEventListener("click", async () => {
  await Promise.all([fetchAnnouncements(), fetchEvents(), fetchOpportunities(), fetchNotifications()]);
  await fetchAnalytics();
});

// ============================================================================
// DICE MEMBER APPROVING SYSTEM
// ============================================================================

let allMemberApps = [];
let allRegisteredStudents = [];
let profileEmailByUserId = {};
let memberAppFilter = "PENDING";
let memberRosterFilter = "ALL";
let memberSearchQuery = "";

const membersAlertEl = document.getElementById("members-alert");
const memberAppsListEl = document.getElementById("member-apps-list");
const memberAppsBadgeEl = document.getElementById("member-apps-badge");
const diceMembersListEl = document.getElementById("dice-members-list");
const diceMembersBadgeEl = document.getElementById("dice-members-count-badge");

async function fetchDiceMemberSystem() {
  const sb = window.diceSupabase;
  if (!sb) return;
  clearAlert(membersAlertEl);

  const [{ data: apps, error: appsErr }, { data: roster, error: rosterErr }, { data: profiles, error: profErr }] = await Promise.all([
    sb.from("dice_applications").select("*").order("updated_at", { ascending: false }),
    sb.rpc("get_registered_students"),
    sb.from("profiles").select("id, email, full_name, roll_number, department, semester, residence_type"),
  ]);

  if (appsErr) {
    showAlert(membersAlertEl, `Failed to load applications: ${appsErr.message}`, true);
  }

  profileEmailByUserId = {};
  (profiles || []).forEach((p) => {
    if (p.id && p.email) profileEmailByUserId[p.id] = p.email;
  });

  if (!rosterErr && Array.isArray(roster)) {
    allRegisteredStudents = roster;
  } else {
    if (rosterErr) {
      showAlert(membersAlertEl, `Roster RPC note: ${rosterErr.message} (Run 016_clean_dice_members_roster.sql in Supabase SQL Editor)`, true);
    }
    if (profErr) {
      showAlert(membersAlertEl, `Failed to load profiles: ${profErr.message}`, true);
    }
    // Fallback if 016_clean_dice_members_roster.sql hasn't been run yet
    const { data: members } = await sb.from("dice_members").select("*").order("created_at", { ascending: false });
    const memberByEmail = Object.fromEntries((members || []).map((m) => [(m.email || "").toLowerCase(), m]));
    const seen = new Set();
    const combined = (profiles || []).map((p) => {
      const email = (p.email || "").toLowerCase();
      if (email) seen.add(email);
      const dm = memberByEmail[email];
      return {
        user_id: p.id,
        email,
        full_name: p.full_name || "",
        roll_number: p.roll_number || "",
        branch: p.department || "",
        semester: p.semester || "",
        residence_type: p.residence_type || "",
        is_dice_member: !!dm,
        dice_role: dm?.role || "",
        dice_track: dm?.track || "",
        added_by: dm?.added_by || "",
      };
    });
    (members || []).forEach((m) => {
      const email = (m.email || "").toLowerCase();
      if (!seen.has(email)) {
        combined.push({
          user_id: email,
          email,
          full_name: "",
          roll_number: "",
          branch: "",
          semester: "",
          residence_type: "",
          is_dice_member: true,
          dice_role: m.role || "Member",
          dice_track: m.track || "General",
          added_by: m.added_by || "",
        });
      }
    });
    allRegisteredStudents = combined;
  }

  allMemberApps = (apps || []).filter((a) => (a.status || "NOT_APPLIED") !== "NOT_APPLIED");

  renderMemberApplications();
  renderDiceMembersRoster();
}

function renderMemberApplications() {
  const pendingCount = allMemberApps.filter((a) => (a.status || "PENDING").toUpperCase() === "PENDING").length;
  memberAppsBadgeEl.textContent = `${pendingCount} Pending`;

  const filtered = allMemberApps.filter((a) => {
    if (memberAppFilter === "ALL") return true;
    return (a.status || "PENDING").toUpperCase() === memberAppFilter;
  });

  if (filtered.length === 0) {
    memberAppsListEl.innerHTML = `<div class="muted" style="font-size:13px;">No ${memberAppFilter === "ALL" ? "" : memberAppFilter.toLowerCase() + " "}applications found.</div>`;
    return;
  }

  memberAppsListEl.innerHTML = filtered
    .map((app) => {
      const status = (app.status || "PENDING").toUpperCase();
      const email = profileEmailByUserId[app.user_id] || "Email lookup via auth";
      const statusTag =
        status === "ACCEPTED"
          ? "role-super"
          : status === "REJECTED"
          ? "priority-urgent"
          : "priority-high";

      return `
        <div class="list-item">
          <div class="list-item-head">
            <div>
              <strong>${escapeHtml(app.full_name || "Unnamed Applicant")}</strong>
              <div class="mono muted" style="font-size:11px;margin-top:2px;">
                ${escapeHtml(email)} · Roll: ${escapeHtml(app.roll_number || "—")} · ${escapeHtml(app.branch_semester || "—")}
              </div>
            </div>
            <span class="tag ${statusTag}">${escapeHtml(status)}</span>
          </div>

          <div class="btn-row" style="margin:6px 0;gap:6px;">
            <span class="tag">${escapeHtml(app.track || "General")}</span>
          </div>
          <p style="font-size:13px;margin:6px 0 10px;">${escapeHtml(app.pitch || "No pitch provided.")}</p>

          <div class="form" style="gap:8px;padding-top:8px;border-top:1px solid var(--border);">
            <div class="row-2">
              <label>
                Assign Role
                <select id="app-role-${escapeHtml(app.user_id)}">
                  <option value="Member">Member</option>
                  <option value="Lead">Lead</option>
                  <option value="Core Team">Core Team</option>
                </select>
              </label>
              <label>
                WhatsApp Group Invite URL (optional)
                <input id="app-wa-${escapeHtml(app.user_id)}" type="url" value="${escapeHtml(app.whatsapp_invite_url || "")}" placeholder="https://chat.whatsapp.com/..." />
              </label>
            </div>
            <label>
              Reviewer Note (optional)
              <input id="app-note-${escapeHtml(app.user_id)}" type="text" value="${escapeHtml(app.reviewer_note || "")}" placeholder="Welcome note or revision feedback..." />
            </label>
            <div class="btn-row">
              <button type="button" class="btn-primary" onclick="reviewDiceApplication('${escapeHtml(app.user_id)}', 'ACCEPTED', '${escapeHtml(app.track || "General")}')">Approve &amp; Grant Access</button>
              <button type="button" class="btn-secondary" onclick="reviewDiceApplication('${escapeHtml(app.user_id)}', 'REJECTED', '${escapeHtml(app.track || "General")}')">Needs Revision</button>
            </div>
          </div>
        </div>
      `;
    })
    .join("");
}

window.reviewDiceApplication = async function (userId, status, track) {
  clearAlert(membersAlertEl);
  const roleEl = document.getElementById(`app-role-${userId}`);
  const waEl = document.getElementById(`app-wa-${userId}`);
  const noteEl = document.getElementById(`app-note-${userId}`);

  const { data: resolvedEmail, error } = await window.diceSupabase.rpc("approve_dice_application", {
    p_user_id: userId,
    p_status: status,
    p_role: roleEl ? roleEl.value : "Member",
    p_track: track || "General",
    p_whatsapp_url: waEl ? waEl.value.trim() : "",
    p_reviewer_note: noteEl ? noteEl.value.trim() : "",
  });

  if (error) {
    showAlert(membersAlertEl, `Review failed: ${error.message} (Run 015_dice_member_approval.sql first)`, true);
    return;
  }

  const label = status === "ACCEPTED" ? "Approved & added to dice_members" : "Marked as Needs Revision";
  showAlert(membersAlertEl, `${label}${resolvedEmail ? ` (${resolvedEmail})` : ""}.`, false);
  await fetchDiceMemberSystem();
};

function getFilteredRegisteredStudents() {
  const q = memberSearchQuery.trim().toLowerCase();
  return allRegisteredStudents.filter((s) => {
    if (memberRosterFilter === "MEMBERS" && !s.is_dice_member) return false;
    if (memberRosterFilter === "STUDENTS" && s.is_dice_member) return false;
    if (!q) return true;
    return (
      (s.email || "").toLowerCase().includes(q) ||
      (s.full_name || "").toLowerCase().includes(q) ||
      (s.roll_number || "").toLowerCase().includes(q) ||
      (s.branch || "").toLowerCase().includes(q) ||
      (s.dice_role || "").toLowerCase().includes(q) ||
      (s.dice_track || "").toLowerCase().includes(q)
    );
  });
}

function renderDiceMembersRoster() {
  const filtered = getFilteredRegisteredStudents();
  const memberCount = allRegisteredStudents.filter((s) => s.is_dice_member).length;
  diceMembersBadgeEl.textContent = `${allRegisteredStudents.length} Registered · ${memberCount} DICE Member${memberCount === 1 ? "" : "s"}`;

  if (filtered.length === 0) {
    diceMembersListEl.innerHTML = `<div class="muted" style="font-size:13px;">No registered students match your filter.</div>`;
    return;
  }

  const roleOptions = ["Member", "Team Lead", "Core Team", "Mentor", "Faculty"];
  const isSuperAdmin = currentAdmin?.role === "SUPER_ADMIN";
  diceMembersListEl.innerHTML = filtered
    .map((s) => {
      const safeKey = escapeHtml(s.email || s.user_id).replace(/[^a-zA-Z0-9_-]/g, "_");
      const currentRole = s.dice_role || "Member";
      const currentTrack = s.dice_track || "General";
      const metaParts = [
        s.roll_number ? `Roll: ${s.roll_number}` : "",
        s.branch || "",
        s.semester ? `Sem ${s.semester}` : "",
        s.residence_type || "",
      ].filter(Boolean);

      return `
        <div class="list-item" style="${s.is_suspended ? "border-color:rgba(200,30,30,0.45);background:rgba(200,30,30,0.03);" : ""}">
          <div class="list-item-head">
            <div>
              <strong>${escapeHtml(s.full_name || s.email || "Unnamed Student")}</strong>
              <div class="mono muted" style="font-size:11px;margin-top:2px;">
                ${escapeHtml(s.email || "No email")} ${metaParts.length ? `· ${escapeHtml(metaParts.join(" · "))}` : ""}
              </div>
              ${s.is_suspended && s.suspension_reason ? `<div class="mono" style="font-size:11px;color:var(--primary);margin-top:3px;">Suspended: ${escapeHtml(s.suspension_reason)}</div>` : ""}
            </div>
            <div class="btn-row" style="gap:5px;">
              ${s.is_verified ? `<span class="tag accepted">Verified</span>` : `<span class="tag priority-low">Unverified</span>`}
              ${s.is_suspended ? `<span class="tag priority-urgent">Suspended</span>` : ""}
              ${
                s.is_dice_member
                  ? `<span class="tag role-super">DICE Member</span><span class="tag">${escapeHtml(currentRole)}</span>`
                  : `<span class="tag">Student</span>`
              }
            </div>
          </div>

          <div class="form" style="margin-top:8px;padding-top:8px;border-top:1px solid var(--border);gap:8px;">
            <div class="row-2">
              <label>
                Assign Role
                <select id="stu-role-${safeKey}">
                  ${roleOptions
                    .map((r) => `<option value="${escapeHtml(r)}" ${r === currentRole ? "selected" : ""}>${escapeHtml(r)}</option>`)
                    .join("")}
                </select>
              </label>
              <label>
                Track / Group
                <input id="stu-track-${safeKey}" type="text" value="${escapeHtml(currentTrack)}" placeholder="General" />
              </label>
            </div>
            <div class="btn-row">
              <button type="button" class="btn-primary btn-sm" onclick="assignStudentDiceRole('${escapeHtml(s.email)}', '${safeKey}')">
                ${s.is_dice_member ? "Update Role / Tag" : "Grant DICE Member Tag"}
              </button>
              ${
                s.is_dice_member
                  ? `<button type="button" class="btn-danger btn-sm" onclick="revokeDiceMember('${escapeHtml(s.email)}')">Revoke Tag</button>`
                  : ""
              }
              <button type="button" class="btn-secondary btn-sm" onclick="toggleStudentVerified('${escapeHtml(s.user_id)}', ${!s.is_verified})">${s.is_verified ? "Unverify" : "Verify"}</button>
              <button type="button" class="btn-secondary btn-sm" onclick="openStudentEditModal('${escapeHtml(s.user_id)}')">Edit Profile</button>
              <button type="button" class="btn-secondary btn-sm" onclick="openStudentActivityModal('${escapeHtml(s.user_id)}')">Inspect</button>
              <button type="button" class="btn-secondary btn-sm" onclick="openStudentDmModal('${escapeHtml(s.user_id)}')">Message</button>
              <button type="button" class="${s.is_suspended ? "btn-secondary" : "btn-danger"} btn-sm" onclick="toggleStudentSuspension('${escapeHtml(s.user_id)}', ${!s.is_suspended})">${s.is_suspended ? "Reactivate" : "Suspend"}</button>
              ${isSuperAdmin ? `<button type="button" class="btn-danger btn-sm" onclick="deleteStudentAccount('${escapeHtml(s.user_id)}', '${escapeHtml(s.email)}')">Delete User</button>` : ""}
            </div>
          </div>
        </div>
      `;
    })
    .join("");
}

window.toggleStudentVerified = async function (userId, nextVerified) {
  clearAlert(membersAlertEl);
  const { error } = await window.diceSupabase.rpc("admin_set_student_verified", {
    p_user_id: userId,
    p_verified: nextVerified,
  });
  if (error) {
    showAlert(membersAlertEl, `Verification update failed: ${error.message} (Run 018_user_controls.sql)`, true);
    return;
  }
  showAlert(membersAlertEl, `Student marked as ${nextVerified ? "Verified" : "Unverified"}.`, false);
  logAdminAction(nextVerified ? "VERIFY_STUDENT" : "UNVERIFY_STUDENT", "STUDENT", userId, `Set verified = ${nextVerified}`);
  await fetchDiceMemberSystem();
};

window.toggleStudentSuspension = async function (userId, nextSuspended) {
  clearAlert(membersAlertEl);
  let reason = "";
  if (nextSuspended) {
    const input = window.prompt("Optional suspension reason (shown to the student):", "Policy violation / Pending review");
    if (input === null) return;
    reason = input.trim();
  }
  const { error } = await window.diceSupabase.rpc("admin_set_student_suspension", {
    p_user_id: userId,
    p_suspended: nextSuspended,
    p_reason: reason,
  });
  if (error) {
    showAlert(membersAlertEl, `Suspension update failed: ${error.message} (Run 018_user_controls.sql)`, true);
    return;
  }
  showAlert(membersAlertEl, nextSuspended ? "Student account suspended." : "Student account reactivated.", false);
  logAdminAction(nextSuspended ? "SUSPEND_STUDENT" : "REACTIVATE_STUDENT", "STUDENT", userId, reason || (nextSuspended ? "Suspended" : "Reactivated"));
  await fetchDiceMemberSystem();
};

window.deleteStudentAccount = async function (userId, email) {
  clearAlert(membersAlertEl);
  if (!window.confirm(`Permanently delete user account "${email}"? This removes their auth account, profile, and submissions.`)) {
    return;
  }
  const { error } = await window.diceSupabase.rpc("admin_delete_student", { p_user_id: userId });
  if (error) {
    showAlert(membersAlertEl, `Delete failed: ${error.message}`, true);
    return;
  }
  showAlert(membersAlertEl, `User account ${email} permanently deleted.`, false);
  logAdminAction("DELETE_STUDENT", "STUDENT", userId, `Deleted user account ${email}`);
  await fetchDiceMemberSystem();
};

window.openStudentEditModal = function (userId) {
  const s = allRegisteredStudents.find((x) => x.user_id === userId);
  if (!s) return;
  document.getElementById("se-user-id").value = s.user_id;
  document.getElementById("se-email-label").textContent = s.email || "";
  document.getElementById("se-full-name").value = s.full_name || "";
  document.getElementById("se-roll").value = s.roll_number || "";
  document.getElementById("se-dept").value = s.branch || "CSE";
  document.getElementById("se-year").value = s.academic_year || "2nd Year";
  document.getElementById("se-semester").value = s.semester || "";
  document.getElementById("se-residence").value = s.residence_type || "";
  document.getElementById("student-edit-modal").classList.remove("hidden");
};

window.openStudentActivityModal = async function (userId) {
  const s = allRegisteredStudents.find((x) => x.user_id === userId);
  if (!s) return;
  document.getElementById("sa-student-name").textContent = s.full_name || s.email || "Student Activity";
  document.getElementById("sa-student-meta").textContent = `${s.email || ""} · Roll: ${s.roll_number || "—"} · ${s.branch || "—"}`;
  const bodyEl = document.getElementById("sa-activity-body");
  bodyEl.innerHTML = `<div class="muted" style="font-size:13px;">Loading activity...</div>`;
  document.getElementById("student-activity-modal").classList.remove("hidden");

  const { data, error } = await window.diceSupabase.rpc("get_student_activity", { p_user_id: userId });
  if (error) {
    bodyEl.innerHTML = `<div class="alert error">${escapeHtml(error.message)} (Run 018_user_controls.sql)</div>`;
    return;
  }

  const interests = Array.isArray(s.interests) && s.interests.length
    ? s.interests.map((i) => `<span class="tag">${escapeHtml(i)}</span>`).join("")
    : `<span class="muted" style="font-size:12px;">None selected</span>`;
  const listSection = (label, arr, formatter) => `
    <div class="list-item">
      <div class="list-item-head"><strong>${escapeHtml(label)}</strong><span class="tag">${(arr || []).length}</span></div>
      ${(arr || []).length ? `<div class="stack" style="margin-top:6px;">${arr.map(formatter).join("")}</div>` : `<div class="muted" style="font-size:12px;margin-top:4px;">None</div>`}
    </div>
  `;

  bodyEl.innerHTML = `
    <div class="list-item">
      <strong>Interests</strong>
      <div class="btn-row" style="margin-top:6px;gap:6px;">${interests}</div>
    </div>
    ${listSection("Registered Events", data.registered_events, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)}</div>`)}
    ${listSection("Bookmarked Events", data.bookmarked_events, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)}</div>`)}
    ${listSection("Saved Opportunities", data.saved_opportunities, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)}</div>`)}
    ${listSection("Project Applications", data.project_applications, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)}</div>`)}
    ${listSection("IdeaBox Submissions", data.idea_submissions, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)} <span class="tag">${escapeHtml(x.status)}</span></div>`)}
    ${listSection("Event Feedbacks", data.event_feedbacks, (x) => `<div style="font-size:12px;">• ${escapeHtml(x.title)} (${x.rating} ★) ${x.comment ? `— "${escapeHtml(x.comment)}"` : ""}</div>`)}
  `;
};

window.openStudentDmModal = function (userId) {
  const s = allRegisteredStudents.find((x) => x.user_id === userId);
  if (!s) return;
  document.getElementById("sdm-user-id").value = s.user_id;
  document.getElementById("sdm-target-label").textContent = `Recipient: ${s.full_name || "Student"} (${s.email})`;
  document.getElementById("student-dm-form").reset();
  document.getElementById("sdm-user-id").value = s.user_id;
  document.getElementById("student-dm-modal").classList.remove("hidden");
};

function downloadCsv(filename, headers, rows) {
  const escapeCsv = (val) => `"${String(val ?? "").replace(/"/g, '""')}"`;
  const lines = [headers.map(escapeCsv).join(","), ...rows.map((r) => r.map(escapeCsv).join(","))];
  const blob = new Blob([lines.join("\n")], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

window.exportEventRegistrantsCsv = async function (eventId, eventTitle) {
  const sb = window.diceSupabase;
  if (!sb) return;
  const { data: regs, error } = await sb
    .from("event_registrations")
    .select("user_id, created_at")
    .eq("event_id", eventId);

  if (error) {
    window.alert(`Export failed: ${error.message}`);
    return;
  }
  const studentMap = Object.fromEntries(allRegisteredStudents.map((s) => [s.user_id, s]));
  const rows = (regs || []).map((r) => {
    const s = studentMap[r.user_id] || {};
    return [
      s.full_name || "",
      s.email || r.user_id,
      s.roll_number || "",
      s.branch || "",
      s.semester || "",
      s.residence_type || "",
      r.created_at ? new Date(r.created_at).toISOString() : "",
    ];
  });
  const slug = (eventTitle || eventId).toLowerCase().replace(/[^a-z0-9]+/g, "-").slice(0, 40);
  downloadCsv(`registrants-${slug}.csv`, ["Name", "Email", "Roll Number", "Department", "Semester", "Residence", "Registered At"], rows);
};

window.assignStudentDiceRole = async function (email, safeKey) {
  clearAlert(membersAlertEl);
  if (!email) {
    showAlert(membersAlertEl, "Cannot assign role: student email is missing.", true);
    return;
  }
  const roleEl = document.getElementById(`stu-role-${safeKey}`);
  const trackEl = document.getElementById(`stu-track-${safeKey}`);
  const role = roleEl ? roleEl.value : "Member";
  const track = (trackEl ? trackEl.value.trim() : "") || "General";

  const { error } = await window.diceSupabase.from("dice_members").upsert({
    email: email.toLowerCase(),
    role,
    track,
    added_by: currentAdmin?.email || "Admin",
  }, { onConflict: "email" });

  if (error) {
    showAlert(membersAlertEl, `Failed to assign role: ${error.message}`, true);
    return;
  }

  showAlert(membersAlertEl, `Assigned "${role}" (${track}) & DICE Member tag to ${email}.`, false);
  logAdminAction("GRANT_MEMBER_ROLE", "MEMBER", email, `Assigned ${role} (${track})`);
  await fetchDiceMemberSystem();
};

window.revokeDiceMember = async function (email) {
  clearAlert(membersAlertEl);
  const { error } = await window.diceSupabase.from("dice_members").delete().eq("email", email);
  if (error) {
    showAlert(membersAlertEl, `Revoke failed: ${error.message}`, true);
    return;
  }
  showAlert(membersAlertEl, `Revoked DICE Member access for ${email}.`, false);
  logAdminAction("REVOKE_MEMBER", "MEMBER", email, "Revoked DICE Member tag");
  await fetchDiceMemberSystem();
};

document.getElementById("add-dice-member-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(membersAlertEl);
  const email = document.getElementById("dm-email").value.trim().toLowerCase();
  const role = document.getElementById("dm-role").value;
  const track = document.getElementById("dm-track").value;
  if (!email) return;

  const { error } = await window.diceSupabase.from("dice_members").upsert({
    email,
    role,
    track,
    added_by: currentAdmin?.email || "Admin",
  }, { onConflict: "email" });

  if (error) {
    showAlert(membersAlertEl, `Failed to add member: ${error.message}`, true);
    return;
  }

  showAlert(membersAlertEl, `${email} added to DICE Members (${role} · ${track}).`, false);
  document.getElementById("add-dice-member-form").reset();
  await fetchDiceMemberSystem();
});

document.getElementById("dm-search-input").addEventListener("input", (e) => {
  memberSearchQuery = e.target.value;
  renderDiceMembersRoster();
});

document.getElementById("refresh-members-btn").addEventListener("click", fetchDiceMemberSystem);

document.querySelectorAll("#member-app-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#member-app-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    memberAppFilter = pill.dataset.filter;
    renderMemberApplications();
  });
});

document.querySelectorAll("#dm-roster-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#dm-roster-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    memberRosterFilter = pill.dataset.filter;
    renderDiceMembersRoster();
  });
});

// ============================================================================
// OPEN PROJECTS MANAGEMENT
// ============================================================================

let allProjects = [];
let projectAppCounts = {};

const projectsAlertEl = document.getElementById("projects-alert");
const prjListEl = document.getElementById("prj-list");
const prjCountBadgeEl = document.getElementById("prj-count-badge");

async function fetchProjects() {
  const sb = window.diceSupabase;
  if (!sb) return;
  clearAlert(projectsAlertEl);

  const [{ data: prjs, error }, { data: apps }] = await Promise.all([
    sb.from("projects").select("*").order("id", { ascending: true }),
    sb.from("project_applications").select("project_id"),
  ]);

  if (error) {
    showAlert(projectsAlertEl, `Failed to load projects: ${error.message}`, true);
    return;
  }

  projectAppCounts = {};
  (apps || []).forEach((a) => {
    projectAppCounts[a.project_id] = (projectAppCounts[a.project_id] || 0) + 1;
  });

  allProjects = prjs || [];
  renderProjectsList();
}

function renderProjectsList() {
  prjCountBadgeEl.textContent = `${allProjects.length} Project${allProjects.length === 1 ? "" : "s"}`;
  if (allProjects.length === 0) {
    prjListEl.innerHTML = `<div class="muted" style="font-size:13px;">No open projects yet. Add one on the left.</div>`;
    return;
  }

  prjListEl.innerHTML = allProjects
    .map((p) => {
      const stack = Array.isArray(p.tech_stack) ? p.tech_stack : [];
      const apps = projectAppCounts[p.id] || 0;
      return `
        <div class="list-item">
          <div class="list-item-head">
            <div>
              <strong>${escapeHtml(p.title)}</strong>
              <div class="btn-row" style="margin-top:4px;gap:6px;">
                <span class="tag">${escapeHtml(p.domain || "Track")}</span>
                <span class="tag ${p.is_open_for_applications ? "role-super" : "priority-low"}">${p.is_open_for_applications ? "OPEN" : "CLOSED"}</span>
                <span class="mono muted" style="font-size:11px;">Lead: ${escapeHtml(p.lead_name || "DICE Lab")} · ${apps} applicant${apps === 1 ? "" : "s"}</span>
              </div>
            </div>
            <div class="btn-row" style="gap:6px;flex-shrink:0;">
              <button type="button" class="btn-secondary btn-sm" onclick="editProject('${escapeHtml(p.id)}')">Edit</button>
              <button type="button" class="btn-secondary btn-sm" onclick="toggleProjectOpen('${escapeHtml(p.id)}', ${!p.is_open_for_applications})">${p.is_open_for_applications ? "Close" : "Reopen"}</button>
              <button type="button" class="btn-danger btn-sm" onclick="deleteProject('${escapeHtml(p.id)}')">Delete</button>
            </div>
          </div>
          <p style="font-size:13px;color:var(--muted-foreground);margin:6px 0;">${escapeHtml(p.description || "")}</p>
          ${stack.length ? `<div class="btn-row" style="gap:6px;margin-top:4px;">${stack.map((s) => `<span class="tag">${escapeHtml(s)}</span>`).join("")}</div>` : ""}
        </div>
      `;
    })
    .join("");
}

function resetProjectForm() {
  document.getElementById("prj-form").reset();
  document.getElementById("prj-id").value = "";
  document.getElementById("prj-open").checked = true;
  document.getElementById("prj-form-eyebrow").textContent = "New Build Track";
  document.getElementById("prj-edit-badge").textContent = "Create";
  document.getElementById("prj-form-heading").textContent = "Add Open Project";
}

window.editProject = function (id) {
  const p = allProjects.find((x) => x.id === id);
  if (!p) return;
  document.getElementById("prj-id").value = p.id;
  document.getElementById("prj-domain").value = p.domain || "";
  document.getElementById("prj-lead").value = p.lead_name || "";
  document.getElementById("prj-title").value = p.title || "";
  document.getElementById("prj-desc").value = p.description || "";
  document.getElementById("prj-tech").value = Array.isArray(p.tech_stack) ? p.tech_stack.join(", ") : "";
  document.getElementById("prj-apply-url").value = p.apply_url || "https://forms.gle/7LFZi1KhxaTjqkPX8";
  document.getElementById("prj-open").checked = p.is_open_for_applications !== false;
  document.getElementById("prj-form-eyebrow").textContent = "Editing Track";
  document.getElementById("prj-edit-badge").textContent = p.id;
  document.getElementById("prj-form-heading").textContent = "Edit Open Project";
};

window.toggleProjectOpen = async function (id, nextOpen) {
  clearAlert(projectsAlertEl);
  const { error } = await window.diceSupabase.from("projects").update({ is_open_for_applications: nextOpen }).eq("id", id);
  if (error) {
    showAlert(projectsAlertEl, `Status update failed: ${error.message}`, true);
    return;
  }
  showAlert(projectsAlertEl, `Project ${nextOpen ? "reopened" : "closed"} for applications.`, false);
  await fetchProjects();
};

window.deleteProject = async function (id) {
  clearAlert(projectsAlertEl);
  const { error } = await window.diceSupabase.from("projects").delete().eq("id", id);
  if (error) {
    showAlert(projectsAlertEl, `Delete failed: ${error.message}`, true);
    return;
  }
  showAlert(projectsAlertEl, "Project deleted.", false);
  resetProjectForm();
  await fetchProjects();
};

document.getElementById("prj-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(projectsAlertEl);
  const sb = window.diceSupabase;
  if (!sb) return;

  const existingId = document.getElementById("prj-id").value.trim();
  const payload = {
    domain: document.getElementById("prj-domain").value.trim(),
    lead_name: document.getElementById("prj-lead").value.trim(),
    title: document.getElementById("prj-title").value.trim(),
    description: document.getElementById("prj-desc").value.trim(),
    tech_stack: document.getElementById("prj-tech").value
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean),
    apply_url: document.getElementById("prj-apply-url").value.trim() || "https://forms.gle/7LFZi1KhxaTjqkPX8",
    is_open_for_applications: document.getElementById("prj-open").checked,
  };

  let error;
  if (existingId) {
    ({ error } = await sb.from("projects").update(payload).eq("id", existingId));
  } else {
    ({ error } = await sb.from("projects").insert(payload));
  }

  if (error) {
    showAlert(projectsAlertEl, `Save failed: ${error.message} (Ensure 017_projects_workflow.sql is applied)`, true);
    return;
  }

  showAlert(projectsAlertEl, `Open Project "${payload.title}" saved.`, false);
  logAdminAction(existingId ? "UPDATE_PROJECT" : "CREATE_PROJECT", "PROJECT", existingId || payload.domain, payload.title);
  resetProjectForm();
  await fetchProjects();
});

document.getElementById("prj-reset-btn").addEventListener("click", resetProjectForm);
document.getElementById("refresh-projects-btn").addEventListener("click", fetchProjects);

// Student Control Modals & CSV Export
document.getElementById("export-students-csv-btn").addEventListener("click", () => {
  const rows = getFilteredRegisteredStudents().map((s) => [
    s.full_name || "",
    s.email || "",
    s.roll_number || "",
    s.branch || "",
    s.academic_year || "",
    s.semester || "",
    s.residence_type || "",
    s.is_verified ? "Yes" : "No",
    s.is_suspended ? "Yes" : "No",
    s.is_dice_member ? "Yes" : "No",
    s.dice_role || "",
    s.dice_track || "",
  ]);
  downloadCsv(
    `dice-students-${memberRosterFilter.toLowerCase()}.csv`,
    ["Name", "Email", "Roll Number", "Department", "Academic Year", "Semester", "Residence", "Verified", "Suspended", "DICE Member", "Role", "Track"],
    rows
  );
});

document.getElementById("student-edit-close").addEventListener("click", () => {
  document.getElementById("student-edit-modal").classList.add("hidden");
});
document.getElementById("student-activity-close").addEventListener("click", () => {
  document.getElementById("student-activity-modal").classList.add("hidden");
});
document.getElementById("student-dm-close").addEventListener("click", () => {
  document.getElementById("student-dm-modal").classList.add("hidden");
});

document.getElementById("student-edit-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(membersAlertEl);
  const { error } = await window.diceSupabase.rpc("admin_update_student", {
    p_user_id: document.getElementById("se-user-id").value,
    p_full_name: document.getElementById("se-full-name").value.trim(),
    p_roll_number: document.getElementById("se-roll").value.trim(),
    p_department: document.getElementById("se-dept").value,
    p_academic_year: document.getElementById("se-year").value,
    p_semester: document.getElementById("se-semester").value.trim(),
    p_residence_type: document.getElementById("se-residence").value,
  });
  document.getElementById("student-edit-modal").classList.add("hidden");
  if (error) {
    showAlert(membersAlertEl, `Profile update failed: ${error.message} (Run 018_user_controls.sql)`, true);
    return;
  }
  showAlert(membersAlertEl, "Student profile updated.", false);
  logAdminAction("EDIT_STUDENT_PROFILE", "STUDENT", document.getElementById("se-user-id").value, `Updated ${document.getElementById("se-full-name").value.trim()}`);
  await fetchDiceMemberSystem();
});

document.getElementById("student-dm-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(membersAlertEl);
  const { error } = await window.diceSupabase.from("notifications").insert({
    title: document.getElementById("sdm-title").value.trim(),
    body: document.getElementById("sdm-body").value.trim(),
    type: "GENERAL",
    priority: document.getElementById("sdm-priority").value,
    target_audience: "DIRECT",
    target_user_id: document.getElementById("sdm-user-id").value,
    is_members_only: false,
    delivery_status: "DELIVERED",
    recipient_count: 1,
    sent_by: currentAdmin?.id || null,
    sent_by_email: currentAdmin?.email || "",
    timestamp_label: "Just now",
    delivered_at: new Date().toISOString(),
  });
  document.getElementById("student-dm-modal").classList.add("hidden");
  if (error) {
    showAlert(membersAlertEl, `Direct message failed: ${error.message} (Run 018_user_controls.sql)`, true);
    return;
  }
  showAlert(membersAlertEl, `Notification sent to student.`, false);
  logAdminAction("DIRECT_MESSAGE", "NOTIFICATION", document.getElementById("sdm-user-id").value, `Sent direct alert: ${document.getElementById("sdm-title").value.trim()}`);
  await fetchNotifications();
});

// ============================================================================
// ADMIN AUDIT LOG & APP REMOTE CONFIG
// ============================================================================

let allAuditLogs = [];
let auditFilter = "ALL";

const configAlertEl = document.getElementById("config-alert");
const auditAlertEl = document.getElementById("audit-alert");
const auditListEl = document.getElementById("audit-log-list");
const auditCountBadgeEl = document.getElementById("audit-count-badge");

async function logAdminAction(action, entityType, entityId = "", summary = "") {
  const sb = window.diceSupabase;
  if (!sb || !currentAdmin) return;
  try {
    await sb.from("admin_audit_logs").insert({
      admin_email: currentAdmin.email || "",
      admin_role: currentAdmin.role || "",
      action,
      entity_type: entityType,
      entity_id: String(entityId || ""),
      summary: String(summary || ""),
    });
    if (currentAdmin.role === "SUPER_ADMIN") {
      fetchAuditLogs();
    }
  } catch {
    // Non-blocking audit logging
  }
}

async function fetchAppConfig() {
  const sb = window.diceSupabase;
  if (!sb) return;
  clearAlert(configAlertEl);
  const { data, error } = await sb.from("app_config").select("*").eq("id", "default").maybeSingle();
  if (error) {
    showAlert(configAlertEl, `Failed to load App Config: ${error.message} (Run 020_audit_log_and_remote_config.sql)`, true);
    return;
  }
  if (!data) return;

  document.getElementById("cfg-maintenance-mode").checked = !!data.maintenance_mode;
  document.getElementById("cfg-maintenance-msg").value = data.maintenance_message || "";
  document.getElementById("cfg-banner-enabled").checked = !!data.banner_enabled;
  document.getElementById("cfg-banner-text").value = data.banner_text || "";
  document.getElementById("cfg-min-version").value = data.min_app_version_code || 1;
  document.getElementById("cfg-lab-timings").value = data.lab_timings || "";
  document.getElementById("cfg-lab-location").value = data.lab_location || "";
  document.getElementById("cfg-contact-email").value = data.contact_email || "";
  document.getElementById("cfg-community-url").value = data.community_url || "";
  document.getElementById("cfg-enable-ideabox").checked = data.enable_ideabox !== false;
  document.getElementById("cfg-enable-apply").checked = data.enable_apply_dice !== false;
  document.getElementById("cfg-enable-projects").checked = data.enable_open_projects !== false;
  document.getElementById("cfg-updated-label").textContent = data.updated_by
    ? `Updated by ${data.updated_by}`
    : "Synced";
}

document.getElementById("app-config-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  clearAlert(configAlertEl);
  const sb = window.diceSupabase;
  if (!sb) return;

  const payload = {
    id: "default",
    maintenance_mode: document.getElementById("cfg-maintenance-mode").checked,
    maintenance_message: document.getElementById("cfg-maintenance-msg").value.trim(),
    banner_enabled: document.getElementById("cfg-banner-enabled").checked,
    banner_text: document.getElementById("cfg-banner-text").value.trim(),
    min_app_version_code: Math.max(1, Number(document.getElementById("cfg-min-version").value || 1)),
    lab_timings: document.getElementById("cfg-lab-timings").value.trim(),
    lab_location: document.getElementById("cfg-lab-location").value.trim(),
    contact_email: document.getElementById("cfg-contact-email").value.trim(),
    community_url: document.getElementById("cfg-community-url").value.trim(),
    enable_ideabox: document.getElementById("cfg-enable-ideabox").checked,
    enable_apply_dice: document.getElementById("cfg-enable-apply").checked,
    enable_open_projects: document.getElementById("cfg-enable-projects").checked,
    updated_by: currentAdmin?.email || "",
    updated_at: new Date().toISOString(),
  };

  const { error } = await sb.from("app_config").upsert(payload, { onConflict: "id" });
  if (error) {
    showAlert(configAlertEl, `Failed to save App Config: ${error.message}`, true);
    return;
  }

  showAlert(configAlertEl, "App Remote Config saved & live for all student devices.", false);
  await logAdminAction(
    "UPDATE_CONFIG",
    "CONFIG",
    "default",
    `Maintenance: ${payload.maintenance_mode ? "ON" : "OFF"} · Banner: ${payload.banner_enabled ? "ON" : "OFF"}`
  );
  await fetchAppConfig();
});

document.getElementById("refresh-config-btn").addEventListener("click", fetchAppConfig);

async function fetchAuditLogs() {
  const sb = window.diceSupabase;
  if (!sb || currentAdmin?.role !== "SUPER_ADMIN") return;
  clearAlert(auditAlertEl);

  const { data, error } = await sb
    .from("admin_audit_logs")
    .select("*")
    .order("created_at", { ascending: false })
    .limit(150);

  if (error) {
    showAlert(auditAlertEl, `Failed to load audit logs: ${error.message} (Run 020_audit_log_and_remote_config.sql)`, true);
    return;
  }

  allAuditLogs = data || [];
  renderAuditLogs();
}

function renderAuditLogs() {
  const filtered = allAuditLogs.filter((l) => auditFilter === "ALL" || (l.entity_type || "").toUpperCase() === auditFilter);
  auditCountBadgeEl.textContent = `${filtered.length} Event${filtered.length === 1 ? "" : "s"}`;

  if (filtered.length === 0) {
    auditListEl.innerHTML = `<div class="muted" style="font-size:13px;">No audit log entries match this filter.</div>`;
    return;
  }

  auditListEl.innerHTML = filtered
    .map((l) => `
      <div class="list-item">
        <div class="list-item-head">
          <div>
            <strong>${escapeHtml(l.action)}</strong>
            <span class="tag" style="margin-left:6px;">${escapeHtml(l.entity_type)}</span>
            ${l.entity_id ? `<span class="mono muted" style="font-size:11px;margin-left:6px;">${escapeHtml(l.entity_id)}</span>` : ""}
          </div>
          <span class="mono muted" style="font-size:11px;">${l.created_at ? new Date(l.created_at).toLocaleString() : "—"}</span>
        </div>
        ${l.summary ? `<p style="font-size:13px;margin:5px 0;">${escapeHtml(l.summary)}</p>` : ""}
        <div class="mono muted" style="font-size:11px;">
          Actor: ${escapeHtml(l.admin_email)} (${escapeHtml(l.admin_role || "ADMIN")})
        </div>
      </div>
    `)
    .join("");
}

document.getElementById("refresh-audit-btn").addEventListener("click", fetchAuditLogs);

document.getElementById("export-audit-csv-btn").addEventListener("click", () => {
  const rows = allAuditLogs.map((l) => [
    l.created_at ? new Date(l.created_at).toISOString() : "",
    l.admin_email || "",
    l.admin_role || "",
    l.action || "",
    l.entity_type || "",
    l.entity_id || "",
    l.summary || "",
  ]);
  downloadCsv("dice-admin-audit-log.csv", ["Timestamp", "Admin Email", "Role", "Action", "Entity Type", "Entity ID", "Summary"], rows);
});

document.querySelectorAll("#audit-filter-bar .filter-pill").forEach((pill) => {
  pill.addEventListener("click", () => {
    document.querySelectorAll("#audit-filter-bar .filter-pill").forEach((p) => p.classList.remove("active"));
    pill.classList.add("active");
    auditFilter = pill.dataset.filter;
    renderAuditLogs();
  });
});

// Boot
loadAndVerifyAdminSession();
