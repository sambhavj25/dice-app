// Supabase configuration for DICE Admin Panel
// Replace with your Supabase Project URL and Anon Key (or Service Role key for local admin use)
window.DICE_SUPABASE_CONFIG = {
  url: "https://YOUR_PROJECT_REF.supabase.co",
  anonKey: "YOUR_SUPABASE_ANON_KEY",
};

window.diceSupabase = (() => {
  const { url, anonKey } = window.DICE_SUPABASE_CONFIG;
  if (!window.supabase || url.includes("YOUR_PROJECT_REF") || anonKey.includes("YOUR_SUPABASE_ANON_KEY")) {
    return null;
  }
  return window.supabase.createClient(url, anonKey);
})();
