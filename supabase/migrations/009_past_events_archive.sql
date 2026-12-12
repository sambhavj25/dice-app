-- =============================================================================
-- DICE Admin Web Dashboard - Past Events Archive Visibility
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.events
    add column if not exists is_archive_visible boolean not null default true;

drop policy if exists "Read events" on public.events;
create policy "Read events" on public.events
    for select using (
        public.is_admin()
        or (
            (publish_status = 'PUBLISHED' or (publish_status = 'SCHEDULED' and scheduled_at is not null and scheduled_at <= now()))
            and (status <> 'PAST' or is_archive_visible = true)
            and (not is_members_only or public.is_dice_member())
        )
    );
