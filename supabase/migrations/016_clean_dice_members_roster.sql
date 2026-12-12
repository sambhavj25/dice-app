-- ============================================================================
-- DICE Mobile App - Clean Member Roles & Registered Students Roster
-- 1. Removes pre-seeded 'Admin Seed' rows from dice_members so only
--    admin-assigned roles and DICE Member tags exist.
-- 2. Adds get_registered_students() RPC for Super Admin / Content Admins
--    to view all registered users and assign roles or DICE Member tags.
-- ============================================================================

delete from public.dice_members
where added_by = 'Admin Seed';

create or replace function public.get_registered_students()
returns table (
  user_id uuid,
  email text,
  full_name text,
  roll_number text,
  branch text,
  semester text,
  residence_type text,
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
    coalesce(p.semester, '') as semester,
    coalesce(p.residence_type, '') as residence_type,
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
