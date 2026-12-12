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
  await fetchAdminDirectory();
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

  document.getElementById("kpi-role").textContent = meta.label.toUpperCase();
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
  document.getElementById("kpi-total-admins").textContent = adminDirectory.length;
  document.getElementById("kpi-super-admins").textContent = adminDirectory.filter((a) => a.role === "SUPER_ADMIN" && a.is_active).length;
  document.getElementById("admin-count-badge").textContent = `${adminDirectory.length} Admin${adminDirectory.length === 1 ? "" : "s"}`;
  renderAdminDirectory();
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

// Boot
loadAndVerifyAdminSession();
