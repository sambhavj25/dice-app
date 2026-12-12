-- =============================================================================
-- DICE Admin Web Dashboard - Events Workflow, Poster Storage & Feedback Review
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.events
    add column if not exists publish_status text not null default 'PUBLISHED'
        check (publish_status in ('DRAFT', 'SCHEDULED', 'PUBLISHED')),
    add column if not exists scheduled_at timestamptz,
    add column if not exists status_note text not null default '';

-- Students only see PUBLISHED events (or SCHEDULED once scheduled_at has arrived);
-- Admins see all (including DRAFT and future SCHEDULED).
drop policy if exists "Read events" on public.events;
create policy "Read events" on public.events
    for select using (
        public.is_admin()
        or (
            (publish_status = 'PUBLISHED' or (publish_status = 'SCHEDULED' and scheduled_at is not null and scheduled_at <= now()))
            and (not is_members_only or public.is_dice_member())
        )
    );

-- Allow admins to read all student event feedbacks for review
grant select on public.event_feedbacks to authenticated;
drop policy if exists "Admins view event_feedbacks" on public.event_feedbacks;
create policy "Admins view event_feedbacks" on public.event_feedbacks
    for select to authenticated using (public.is_admin());

-- Ensure event-media bucket exists & admins can upload/delete posters
insert into storage.buckets (id, name, public)
values ('event-media', 'event-media', true)
on conflict (id) do nothing;

drop policy if exists "Public read event media" on storage.objects;
create policy "Public read event media" on storage.objects
    for select using (bucket_id = 'event-media');

drop policy if exists "Admins upload event media" on storage.objects;
create policy "Admins upload event media" on storage.objects
    for insert to authenticated
    with check (bucket_id = 'event-media' and public.is_admin());

drop policy if exists "Admins update event media" on storage.objects;
create policy "Admins update event media" on storage.objects
    for update to authenticated
    using (bucket_id = 'event-media' and public.is_admin());

drop policy if exists "Admins delete event media" on storage.objects;
create policy "Admins delete event media" on storage.objects
    for delete to authenticated
    using (bucket_id = 'event-media' and public.is_admin());
