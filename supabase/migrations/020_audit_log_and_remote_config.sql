-- ============================================================================
-- DICE Mobile App - Admin Audit Log & App Remote Config (020_audit_log_and_remote_config.sql)
-- ============================================================================

-- 1. Admin Audit Logs
create table if not exists public.admin_audit_logs (
  id uuid primary key default gen_random_uuid(),
  admin_email text not null,
  admin_role text not null default '',
  action text not null,
  entity_type text not null,
  entity_id text not null default '',
  summary text not null default '',
  created_at timestamptz not null default now()
);

create index if not exists idx_admin_audit_logs_created_at on public.admin_audit_logs(created_at desc);

alter table public.admin_audit_logs enable row level security;
grant select, insert on public.admin_audit_logs to authenticated;

drop policy if exists "Admins insert audit logs" on public.admin_audit_logs;
create policy "Admins insert audit logs" on public.admin_audit_logs
  for insert to authenticated
  with check (public.is_admin());

drop policy if exists "Super admins read audit logs" on public.admin_audit_logs;
create policy "Super admins read audit logs" on public.admin_audit_logs
  for select to authenticated
  using (public.is_super_admin());

-- 2. App Remote Config & Maintenance Mode
create table if not exists public.app_config (
  id text primary key default 'default',
  maintenance_mode boolean not null default false,
  maintenance_message text not null default 'DICE App is currently undergoing scheduled lab maintenance. Please check back shortly.',
  banner_enabled boolean not null default false,
  banner_text text not null default '',
  min_app_version_code integer not null default 1,
  lab_timings text not null default 'Mon–Fri · 9:00 AM – 5:00 PM',
  lab_location text not null default 'DICE Innovation Lab, Chitkara University',
  contact_email text not null default 'dice@chitkara.edu.in',
  community_url text not null default 'https://sehjalsaxena.github.io/dice-website/',
  enable_ideabox boolean not null default true,
  enable_apply_dice boolean not null default true,
  enable_open_projects boolean not null default true,
  updated_by text not null default '',
  updated_at timestamptz not null default now()
);

alter table public.app_config enable row level security;
grant select on public.app_config to anon, authenticated;
grant insert, update on public.app_config to authenticated;

drop policy if exists "Anyone can read app_config" on public.app_config;
create policy "Anyone can read app_config" on public.app_config
  for select using (true);

drop policy if exists "Admins manage app_config" on public.app_config;
create policy "Admins manage app_config" on public.app_config
  for all to authenticated
  using (public.is_admin())
  with check (public.is_admin());

insert into public.app_config (id)
values ('default')
on conflict (id) do nothing;
