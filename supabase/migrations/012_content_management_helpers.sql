-- =============================================================================
-- DICE Admin Web Dashboard - Content Management & Auto-Archive Helpers
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.opportunities
    add column if not exists is_archived boolean not null default false;

-- Update student read policy on opportunities to also exclude archived listings
drop policy if exists "Read opportunities" on public.opportunities;
create policy "Read opportunities" on public.opportunities
    for select using (
        public.is_admin()
        or (
            is_archived = false
            and (
                expires_at_millis = 0
                or expires_at_millis > (extract(epoch from now()) * 1000)::bigint
            )
        )
    );

-- RPC callable by Admins to publish due scheduled content & archive expired opportunities
create or replace function public.run_content_maintenance()
returns jsonb
language plpgsql
security definer
as $$
declare
    published_anns int := 0;
    published_evts int := 0;
    archived_opps int := 0;
begin
    if not public.is_admin() then
        raise exception 'Admin access required.';
    end if;

    update public.announcements
    set status = 'PUBLISHED', scheduled_at = null
    where status = 'SCHEDULED' and scheduled_at is not null and scheduled_at <= now();
    get diagnostics published_anns = row_count;

    update public.events
    set publish_status = 'PUBLISHED', scheduled_at = null
    where publish_status = 'SCHEDULED' and scheduled_at is not null and scheduled_at <= now();
    get diagnostics published_evts = row_count;

    update public.opportunities
    set is_archived = true, is_featured = false
    where is_archived = false
      and expires_at_millis > 0
      and expires_at_millis <= (extract(epoch from now()) * 1000)::bigint;
    get diagnostics archived_opps = row_count;

    return jsonb_build_object(
        'published_announcements', published_anns,
        'published_events', published_evts,
        'archived_opportunities', archived_opps
    );
end;
$$;

grant execute on function public.run_content_maintenance() to authenticated;
