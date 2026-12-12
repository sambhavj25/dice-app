-- =============================================================================
-- DICE Admin Web Dashboard - Opportunities Featuring & Automatic Expiry
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.opportunities
    add column if not exists is_featured boolean not null default false;

-- Students only see active (non-expired) opportunities;
-- Admins see all (including expired listings so they can renew or delete them).
drop policy if exists "Read opportunities" on public.opportunities;
create policy "Read opportunities" on public.opportunities
    for select using (
        public.is_admin()
        or expires_at_millis = 0
        or expires_at_millis > (extract(epoch from now()) * 1000)::bigint
    );
