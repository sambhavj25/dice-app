-- ============================================================================
-- DICE Mobile App - DICE Member Approving System (015_dice_member_approval.sql)
-- Adds review metadata to dice_applications and atomic approve_dice_application RPC.
-- ============================================================================

alter table public.dice_applications
  add column if not exists reviewer_note text not null default '',
  add column if not exists reviewed_by uuid references auth.users(id) on delete set null,
  add column if not exists reviewed_at timestamptz;

create or replace function public.approve_dice_application(
  p_user_id uuid,
  p_status text,
  p_role text default 'Member',
  p_track text default 'General',
  p_whatsapp_url text default '',
  p_reviewer_note text default ''
)
returns text
language plpgsql
security definer
set search_path = public
as $$
declare
  v_email text;
  v_admin_email text := coalesce(auth.jwt() ->> 'email', 'Admin');
  v_status text := upper(coalesce(p_status, 'PENDING'));
begin
  if not public.is_admin() then
    raise exception 'Admin access required';
  end if;

  if v_status not in ('PENDING', 'ACCEPTED', 'REJECTED') then
    raise exception 'Invalid status: %', v_status;
  end if;

  -- Look up email from profiles first, then auth.users
  select lower(trim(email)) into v_email
  from public.profiles
  where id = p_user_id;

  if v_email is null or v_email = '' then
    select lower(trim(email)) into v_email
    from auth.users
    where id = p_user_id;
  end if;

  update public.dice_applications
  set
    status = v_status,
    whatsapp_invite_url = coalesce(p_whatsapp_url, ''),
    reviewer_note = coalesce(p_reviewer_note, ''),
    reviewed_by = auth.uid(),
    reviewed_at = now(),
    updated_at = now()
  where user_id = p_user_id;

  if v_status = 'ACCEPTED' and v_email is not null and v_email <> '' then
    insert into public.dice_members (email, role, track, added_by)
    values (
      v_email,
      coalesce(nullif(trim(p_role), ''), 'Member'),
      coalesce(nullif(trim(p_track), ''), 'General'),
      v_admin_email
    )
    on conflict (email) do update set
      role = excluded.role,
      track = excluded.track,
      added_by = excluded.added_by;
  elsif v_status = 'REJECTED' and v_email is not null and v_email <> '' then
    delete from public.dice_members where lower(email) = v_email;
  end if;

  return coalesce(v_email, '');
end;
$$;

grant execute on function public.approve_dice_application(uuid, text, text, text, text, text) to authenticated;
