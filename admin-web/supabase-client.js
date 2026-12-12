// Supabase configuration for DICE Admin Panel
// Reads from window.DICE_SUPABASE_CONFIG or browser-saved config in localStorage.
const SB_URL_STORAGE_KEY = "dice_admin_sb_url";
const SB_KEY_STORAGE_KEY = "dice_admin_sb_anon";

window.DICE_SUPABASE_CONFIG = {
  url: "https://YOUR_PROJECT_REF.supabase.co",
  anonKey: "YOUR_SUPABASE_ANON_KEY",
};

window.getDiceSupabaseConfig = () => {
  const storedUrl = (localStorage.getItem(SB_URL_STORAGE_KEY) || "").trim();
  const storedKey = (localStorage.getItem(SB_KEY_STORAGE_KEY) || "").trim();
  const url = storedUrl || window.DICE_SUPABASE_CONFIG.url;
  const anonKey = storedKey || window.DICE_SUPABASE_CONFIG.anonKey;
  const isConfigured =
    Boolean(url && anonKey) &&
    !url.includes("YOUR_PROJECT_REF") &&
    !anonKey.includes("YOUR_SUPABASE_ANON_KEY");
  return { url, anonKey, isConfigured };
};

window.setDiceSupabaseConfig = (url, anonKey) => {
  localStorage.setItem(SB_URL_STORAGE_KEY, (url || "").trim());
  localStorage.setItem(SB_KEY_STORAGE_KEY, (anonKey || "").trim());
  window.diceSupabase = window.initDiceSupabase();
  return window.diceSupabase;
};

window.initDiceSupabase = () => {
  const { url, anonKey, isConfigured } = window.getDiceSupabaseConfig();
  if (!window.supabase || !isConfigured) {
    return null;
  }
  return window.supabase.createClient(url, anonKey);
};

window.diceSupabase = window.initDiceSupabase();
