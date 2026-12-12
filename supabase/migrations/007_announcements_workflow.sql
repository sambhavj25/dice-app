-- =============================================================================
-- DICE Admin Web Dashboard - Announcements Workflow (Drafts, Scheduling, Posters)
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.announcements
    add column if not exists status text not null default 'PUBLISHED'
        check (status in ('DRAFT', 'SCHEDULED', 'PUBLISHED')),
    add column if not exists scheduled_at timestamptz,
    add column if not exists notify_on_publish boolean not null default true;

-- Students only see PUBLISHED announcements (or SCHEDULED once scheduled_at has arrived);
-- Admins see all (including DRAFT and future SCHEDULED).
drop policy if exists "Read announcements" on public.announcements;
create policy "Read announcements" on public.announcements
    for select using (
        public.is_admin()
        or (
            (status = 'PUBLISHED' or (status = 'SCHEDULED' and scheduled_at is not null and scheduled_at <= now()))
            and (not is_members_only or public.is_dice_member())
        )
    );

-- Ensure announcement-posters bucket exists & admins can upload/delete posters
insert into storage.buckets (id, name, public)
values ('announcement-posters', 'announcement-posters', true)
on conflict (id) do nothing;

drop policy if exists "Public read announcement posters" on storage.objects;
create policy "Public read announcement posters" on storage.objects
    for select using (bucket_id = 'announcement-posters');

drop policy if exists "Admins upload announcement posters" on storage.objects;
create policy "Admins upload announcement posters" on storage.objects
    for insert to authenticated
    with check (bucket_id = 'announcement-posters' and public.is_admin());

drop policy if exists "Admins update announcement posters" on storage.objects;
create policy "Admins update announcement posters" on storage.objects
    for update to authenticated
    using (bucket_id = 'announcement-posters' and public.is_admin());

drop policy if exists "Admins delete announcement posters" on storage.objects;
create policy "Admins delete announcement posters" on storage.objects
    for delete to authenticated
    using (bucket_id = 'announcement-posters' and public.is_admin());
