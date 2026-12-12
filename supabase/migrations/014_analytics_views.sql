-- ============================================================================
-- DICE Mobile App - Analytics & Content Views (014_analytics_views.sql)
-- Adds view_count columns, content_views tracking table, record_content_view RPC,
-- and ensures admin read policies for all engagement/analytics tables.
-- ============================================================================

alter table public.announcements
  add column if not exists view_count integer not null default 0;

alter table public.events
  add column if not exists view_count integer not null default 0;

alter table public.opportunities
  add column if not exists view_count integer not null default 0;

create table if not exists public.content_views (
  id uuid primary key default gen_random_uuid(),
  content_type text not null, -- ANNOUNCEMENT | EVENT | OPPORTUNITY
  content_id text not null,
  user_id uuid references auth.users(id) on delete set null,
  viewed_at timestamptz not null default now()
);

create index if not exists idx_content_views_type_id on public.content_views(content_type, content_id);
create index if not exists idx_content_views_viewed_at on public.content_views(viewed_at desc);

alter table public.content_views enable row level security;

grant select, insert on public.content_views to authenticated;
grant select on public.event_reminders, public.dice_members to authenticated;

drop policy if exists "Insert own content_views" on public.content_views;
create policy "Insert own content_views" on public.content_views
  for insert to authenticated
  with check (user_id is null or auth.uid() = user_id);

drop policy if exists "Admins view content_views" on public.content_views;
create policy "Admins view content_views" on public.content_views
  for select to authenticated
  using (public.is_admin());

drop policy if exists "Admins view event_reminders" on public.event_reminders;
create policy "Admins view event_reminders" on public.event_reminders
  for select to authenticated
  using (public.is_admin());

drop policy if exists "Admins view dice_members" on public.dice_members;
create policy "Admins view dice_members" on public.dice_members
  for select to authenticated
  using (public.is_admin());

-- RPC for Android app to record a content view and increment view_count atomically
create or replace function public.record_content_view(
  p_type text,
  p_id text
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_type text := upper(coalesce(p_type, ''));
begin
  if p_id is null or length(trim(p_id)) = 0 then
    return;
  end if;

  insert into public.content_views (content_type, content_id, user_id)
  values (v_type, p_id, auth.uid());

  if v_type = 'ANNOUNCEMENT' then
    update public.announcements set view_count = view_count + 1 where id = p_id;
  elsif v_type = 'EVENT' then
    update public.events set view_count = view_count + 1 where id = p_id;
  elsif v_type = 'OPPORTUNITY' then
    update public.opportunities set view_count = view_count + 1 where id = p_id;
  end if;
end;
$$;

grant execute on function public.record_content_view(text, text) to authenticated;
