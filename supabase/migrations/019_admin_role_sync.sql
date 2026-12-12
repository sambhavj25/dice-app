-- ============================================================================
-- DICE Admin Dashboard - Admin Role Permissions Sync (019_admin_role_sync.sql)
-- ============================================================================

update public.admin_users
set role = 'CONTENT_ADMIN'
where lower(email) <> 'sehjal0090.becse26@chitkara.edu.in'
  and role = 'SUPER_ADMIN';

insert into public.admin_users (email, full_name, role, is_active, added_by)
values ('sehjal0090.becse26@chitkara.edu.in', 'Sehjal Saxena', 'SUPER_ADMIN', true, 'System')
on conflict (email) do update set
  role = 'SUPER_ADMIN',
  is_active = true;
