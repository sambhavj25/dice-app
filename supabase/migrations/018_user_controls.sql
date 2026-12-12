-- ============================================================================
-- DICE Mobile App - Full Admin User Controls (018_user_controls.sql)
-- 1. Suspension columns on profiles
-- 2. Direct user targeting on notifications (target_user_id)
-- 3. Updated get_registered_students() with verification, suspension & academic fields
-- 4. RPCs: admin_update_student, admin_set_student_verified,
--          admin_set_student_suspension, admin_delete_student, get_student_activity
-- ============================================================================

alter table public.profiles
  add column if not exists is_suspended boolean not null default false,
  add column if not exists suspension_reason text not null default '';

alter table public.notifications
  add column if not exists target_user_id uuid references auth.users(id) on delete cascade;

create index if not exists idx_notifications_target_user on public.notifications(target_user_id);

-- Respect target_user_id for 1-to-1 admin direct messages
drop policy if exists "Read notifications" on public.notifications;
create policy "Read notifications" on public.notifications
  for select using (
    public.is_admin()
    or (
      target_user_id is not null and auth.uid() = target_user_id
    )
    or (
      target_user_id is null
      and (
        (not is_members_only and target_audience <> 'DICE_MEMBERS')
        or public.is_dice_member()
      )
    )
  );

drop function if exists public.get_registered_students();
create or replace function public.get_registered_students()
returns table (
  user_id uuid,
  email text,
  full_name text,
  roll_number text,
  branch text,
  academic_year text,
  semester text,
  residence_type text,
  interests text[],
  is_verified boolean,
  is_suspended boolean,
  suspension_reason text,
  is_dice_member boolean,
  dice_role text,
  dice_track text,
  added_by text,
  registered_at timestamptz
)
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;

  return query
  select
    u.id as user_id,
    lower(coalesce(nullif(trim(p.email), ''), u.email::text, '')) as email,
    coalesce(p.full_name, '') as full_name,
    coalesce(p.roll_number, '') as roll_number,
    coalesce(p.department, '') as branch,
    coalesce(p.academic_year, '') as academic_year,
    coalesce(p.semester, '') as semester,
    coalesce(p.residence_type, '') as residence_type,
    coalesce(p.interests, '{}') as interests,
    coalesce(p.is_verified, false) as is_verified,
    coalesce(p.is_suspended, false) as is_suspended,
    coalesce(p.suspension_reason, '') as suspension_reason,
    (dm.email is not null) as is_dice_member,
    coalesce(dm.role, '') as dice_role,
    coalesce(dm.track, '') as dice_track,
    coalesce(dm.added_by, '') as added_by,
    u.created_at as registered_at
  from auth.users u
  left join public.profiles p on p.id = u.id
  left join public.dice_members dm on lower(dm.email) = lower(coalesce(nullif(trim(p.email), ''), u.email::text, ''))
  order by (dm.email is not null) desc, u.created_at desc;
end;
$$;

grant execute on function public.get_registered_students() to authenticated;

-- Toggle verified badge
create or replace function public.admin_set_student_verified(
  p_user_id uuid,
  p_verified boolean
)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;
  update public.profiles
  set is_verified = coalesce(p_verified, false), updated_at = now()
  where id = p_user_id;
end;
$$;

grant execute on function public.admin_set_student_verified(uuid, boolean) to authenticated;

-- Admin override to edit student profile details
create or replace function public.admin_update_student(
  p_user_id uuid,
  p_full_name text,
  p_roll_number text,
  p_department text,
  p_academic_year text,
  p_semester text,
  p_residence_type text
)
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_email text;
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;

  select lower(email::text) into v_email from auth.users where id = p_user_id;
  if v_email is null then
    raise exception 'User not found';
  end if;

  insert into public.profiles (id, email, full_name, roll_number, department, academic_year, semester, residence_type, updated_at)
  values (
    p_user_id,
    v_email,
    coalesce(trim(p_full_name), ''),
    coalesce(trim(p_roll_number), ''),
    coalesce(nullif(trim(p_department), ''), 'CSE'),
    coalesce(nullif(trim(p_academic_year), ''), '2nd Year'),
    coalesce(nullif(trim(p_semester), ''), '4th Semester'),
    coalesce(trim(p_residence_type), ''),
    now()
  )
  on conflict (id) do update set
    full_name = excluded.full_name,
    roll_number = excluded.roll_number,
    department = excluded.department,
    academic_year = excluded.academic_year,
    semester = excluded.semester,
    residence_type = excluded.residence_type,
    updated_at = now();
end;
$$;

grant execute on function public.admin_update_student(uuid, text, text, text, text, text, text) to authenticated;

-- Suspend / reactivate student account
create or replace function public.admin_set_student_suspension(
  p_user_id uuid,
  p_suspended boolean,
  p_reason text default ''
)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;
  update public.profiles
  set
    is_suspended = coalesce(p_suspended, false),
    suspension_reason = case when coalesce(p_suspended, false) then coalesce(trim(p_reason), '') else '' end,
    updated_at = now()
  where id = p_user_id;
end;
$$;

grant execute on function public.admin_set_student_suspension(uuid, boolean, text) to authenticated;

-- Permanently delete user account (Super Admin only)
create or replace function public.admin_delete_student(
  p_user_id uuid
)
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_role text;
begin
  select role into v_role
  from public.admin_users
  where lower(email) = lower(coalesce(auth.jwt() ->> 'email', ''))
    and is_active = true;

  if v_role <> 'SUPER_ADMIN' then
    raise exception 'Super Admin access required to delete user accounts';
  end if;

  if p_user_id = auth.uid() then
    raise exception 'Cannot delete your own active account';
  end if;

  delete from auth.users where id = p_user_id;
end;
$$;

grant execute on function public.admin_delete_student(uuid) to authenticated;

-- Per-student activity inspector
create or replace function public.get_student_activity(p_user_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_result jsonb;
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;

  select jsonb_build_object(
    'registered_events', coalesce((
      select jsonb_agg(jsonb_build_object('event_id', er.event_id, 'title', coalesce(e.title, er.event_id), 'created_at', er.created_at))
      from public.event_registrations er
      left join public.events e on e.id = er.event_id
      where er.user_id = p_user_id
    ), '[]'::jsonb),
    'bookmarked_events', coalesce((
      select jsonb_agg(jsonb_build_object('event_id', eb.event_id, 'title', coalesce(e.title, eb.event_id)))
      from public.event_bookmarks eb
      left join public.events e on e.id = eb.event_id
      where eb.user_id = p_user_id
    ), '[]'::jsonb),
    'saved_opportunities', coalesce((
      select jsonb_agg(jsonb_build_object('opportunity_id', so.opportunity_id, 'title', coalesce(o.title, so.opportunity_id)))
      from public.saved_opportunities so
      left join public.opportunities o on o.id = so.opportunity_id
      where so.user_id = p_user_id
    ), '[]'::jsonb),
    'project_applications', coalesce((
      select jsonb_agg(jsonb_build_object('project_id', pa.project_id, 'title', coalesce(pr.title, pa.project_id), 'created_at', pa.created_at))
      from public.project_applications pa
      left join public.projects pr on pr.id = pa.project_id
      where pa.user_id = p_user_id
    ), '[]'::jsonb),
    'idea_submissions', coalesce((
      select jsonb_agg(jsonb_build_object('id', i.id, 'title', i.title, 'status', i.status, 'category', i.category, 'submitted_at', i.submitted_at))
      from public.idea_submissions i
      where i.user_id = p_user_id
    ), '[]'::jsonb),
    'event_feedbacks', coalesce((
      select jsonb_agg(jsonb_build_object('event_id', ef.event_id, 'title', coalesce(e.title, ef.event_id), 'rating', ef.rating, 'comment', ef.comment))
      from public.event_feedbacks ef
      left join public.events e on e.id = ef.event_id
      where ef.user_id = p_user_id
    ), '[]'::jsonb)
  ) into v_result;

  return v_result;
end;
$$;

grant execute on function public.get_student_activity(uuid) to authenticated;
