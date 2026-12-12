-- ============================================================================
-- DICE Mobile App - Notification Management Workflow (013_notifications_workflow.sql)
-- Adds priority, audience/interest targeting, delivery tracking, and reach RPC.
-- ============================================================================

alter table public.notifications
  add column if not exists priority text not null default 'NORMAL',
  add column if not exists target_audience text not null default 'ALL',
  add column if not exists target_interests text[] not null default '{}',
  add column if not exists delivery_status text not null default 'DELIVERED',
  add column if not exists recipient_count integer not null default 0,
  add column if not exists read_count integer not null default 0,
  add column if not exists sent_by uuid references auth.users(id) on delete set null,
  add column if not exists sent_by_email text not null default '',
  add column if not exists delivered_at timestamptz not null default now();

-- Update student read policy to respect DICE_MEMBERS audience as well as is_members_only
drop policy if exists "Read notifications" on public.notifications;
create policy "Read notifications" on public.notifications
  for select using (
    (not is_members_only and target_audience <> 'DICE_MEMBERS')
    or public.is_dice_member()
    or public.is_admin()
  );

-- Allow admins to read read_notifications for delivery/read analytics
drop policy if exists "Admins read notification receipts" on public.read_notifications;
create policy "Admins read notification receipts" on public.read_notifications
  for select to authenticated
  using (public.is_admin());

-- RPC to estimate target student reach before dispatching a notification
create or replace function public.estimate_notification_reach(
  p_audience text default 'ALL',
  p_interests text[] default '{}'
)
returns integer
language plpgsql
security definer
set search_path = public
as $$
declare
  v_count integer := 0;
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;

  if p_audience = 'DICE_MEMBERS' then
    select count(*)::integer into v_count from public.dice_members;
  elsif p_audience = 'NON_MEMBERS' then
    select count(*)::integer into v_count
    from public.profiles p
    where not exists (
      select 1 from public.dice_members dm
      where lower(dm.email) = lower(p.email)
    );
  elsif p_audience = 'HOSTELLER' then
    select count(*)::integer into v_count
    from public.profiles
    where upper(coalesce(residence_type, '')) = 'HOSTELLER';
  elsif p_audience = 'DAY_SCHOLAR' then
    select count(*)::integer into v_count
    from public.profiles
    where upper(coalesce(residence_type, '')) = 'DAY_SCHOLAR';
  elsif p_audience = 'INTERESTS' then
    if coalesce(array_length(p_interests, 1), 0) = 0 then
      select count(*)::integer into v_count from public.profiles;
    else
      select count(*)::integer into v_count
      from public.profiles
      where interests && p_interests;
    end if;
  else
    select count(*)::integer into v_count from public.profiles;
  end if;

  -- Also filter by interests when combined with a group audience
  if p_audience <> 'INTERESTS' and p_audience <> 'DICE_MEMBERS' and coalesce(array_length(p_interests, 1), 0) > 0 then
    select count(*)::integer into v_count
    from public.profiles p
    where (
      p_audience = 'ALL'
      or (p_audience = 'NON_MEMBERS' and not exists (select 1 from public.dice_members dm where lower(dm.email) = lower(p.email)))
      or (p_audience = 'HOSTELLER' and upper(coalesce(p.residence_type, '')) = 'HOSTELLER')
      or (p_audience = 'DAY_SCHOLAR' and upper(coalesce(p.residence_type, '')) = 'DAY_SCHOLAR')
    )
    and p.interests && p_interests;
  end if;

  return coalesce(v_count, 0);
end;
$$;

grant execute on function public.estimate_notification_reach(text, text[]) to authenticated;
