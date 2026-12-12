-- =============================================================================
-- DICE Admin Web Dashboard - Read-Only Engagement Analytics Access for Admins
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

grant select on
    public.profiles,
    public.event_registrations,
    public.event_bookmarks,
    public.saved_opportunities
to authenticated;

drop policy if exists "Admins view profiles analytics" on public.profiles;
create policy "Admins view profiles analytics" on public.profiles
    for select to authenticated using (public.is_admin());

drop policy if exists "Admins view event_registrations analytics" on public.event_registrations;
create policy "Admins view event_registrations analytics" on public.event_registrations
    for select to authenticated using (public.is_admin());

drop policy if exists "Admins view event_bookmarks analytics" on public.event_bookmarks;
create policy "Admins view event_bookmarks analytics" on public.event_bookmarks
    for select to authenticated using (public.is_admin());

drop policy if exists "Admins view saved_opportunities analytics" on public.saved_opportunities;
create policy "Admins view saved_opportunities analytics" on public.saved_opportunities
    for select to authenticated using (public.is_admin());
