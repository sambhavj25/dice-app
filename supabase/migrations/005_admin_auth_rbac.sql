-- =============================================================================
-- DICE Admin Web Dashboard - Admin Authentication, Roles & Super Admin RBAC
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

-- 1. Admin Users & Roles Table
create table if not exists public.admin_users (
    email text primary key,
    full_name text not null default '',
    role text not null default 'CONTENT_ADMIN' check (role in ('SUPER_ADMIN', 'CONTENT_ADMIN', 'REVIEWER')),
    is_active boolean not null default true,
    added_by text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.admin_users enable row level security;
grant select, insert, update, delete on public.admin_users to authenticated;

-- 2. Role Helper Functions (SECURITY DEFINER so RLS checks work cleanly)
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
as $$
    select exists (
        select 1
        from public.admin_users
        where lower(email) = lower(coalesce(auth.jwt() ->> 'email', ''))
          and is_active = true
    );
$$;

create or replace function public.is_super_admin()
returns boolean
language sql
stable
security definer
as $$
    select exists (
        select 1
        from public.admin_users
        where lower(email) = lower(coalesce(auth.jwt() ->> 'email', ''))
          and is_active = true
          and role = 'SUPER_ADMIN'
    );
$$;

create or replace function public.current_admin_role()
returns text
language sql
stable
security definer
as $$
    select role
    from public.admin_users
    where lower(email) = lower(coalesce(auth.jwt() ->> 'email', ''))
      and is_active = true
    limit 1;
$$;

-- 3. RLS Policies for admin_users
drop policy if exists "Admins can view admin directory" on public.admin_users;
create policy "Admins can view admin directory" on public.admin_users
    for select to authenticated
    using (public.is_admin());

drop policy if exists "Super Admins can insert admins" on public.admin_users;
create policy "Super Admins can insert admins" on public.admin_users
    for insert to authenticated
    with check (public.is_super_admin());

drop policy if exists "Super Admins can update admins" on public.admin_users;
create policy "Super Admins can update admins" on public.admin_users
    for update to authenticated
    using (public.is_super_admin())
    with check (public.is_super_admin());

drop policy if exists "Super Admins can delete admins" on public.admin_users;
create policy "Super Admins can delete admins" on public.admin_users
    for delete to authenticated
    using (
        public.is_super_admin()
        and lower(email) <> lower(coalesce(auth.jwt() ->> 'email', ''))
    );

-- 4. Grant Admin Write Access Across App Tables (for Admin Dashboard operations)
grant insert, update, delete on
    public.announcements,
    public.events,
    public.projects,
    public.opportunities,
    public.achievements,
    public.notifications,
    public.dice_members
to authenticated;

grant select, update on
    public.dice_applications,
    public.idea_submissions,
    public.project_applications
to authenticated;

-- Admin RLS Policies on Content & Review Tables
drop policy if exists "Admins manage announcements" on public.announcements;
create policy "Admins manage announcements" on public.announcements
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage events" on public.events;
create policy "Admins manage events" on public.events
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage projects" on public.projects;
create policy "Admins manage projects" on public.projects
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage opportunities" on public.opportunities;
create policy "Admins manage opportunities" on public.opportunities
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage achievements" on public.achievements;
create policy "Admins manage achievements" on public.achievements
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage notifications" on public.notifications;
create policy "Admins manage notifications" on public.notifications
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins manage dice_members" on public.dice_members;
create policy "Admins manage dice_members" on public.dice_members
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins review dice_applications" on public.dice_applications;
create policy "Admins review dice_applications" on public.dice_applications
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins review idea_submissions" on public.idea_submissions;
create policy "Admins review idea_submissions" on public.idea_submissions
    for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists "Admins view project_applications" on public.project_applications;
create policy "Admins view project_applications" on public.project_applications
    for select to authenticated using (public.is_admin());

-- 5. Seed Initial Super Admin
insert into public.admin_users (email, full_name, role, is_active, added_by)
values ('sehjal0090.becse26@chitkara.edu.in', 'Sehjal Saxena', 'SUPER_ADMIN', true, 'Initial Seed')
on conflict (email) do nothing;
