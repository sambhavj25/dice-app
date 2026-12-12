-- ============================================================================
-- DICE Mobile App - Open Projects Management (017_projects_workflow.sql)
-- Adds apply_url to public.projects and ensures admin RLS for projects
-- and project_applications.
-- ============================================================================

alter table public.projects
  add column if not exists apply_url text not null default 'https://forms.gle/7LFZi1KhxaTjqkPX8';

grant select, insert, update, delete on public.projects to authenticated;
grant select on public.project_applications to authenticated;

drop policy if exists "Admins manage projects" on public.projects;
create policy "Admins manage projects" on public.projects
  for all to authenticated
  using (public.is_admin())
  with check (public.is_admin());

drop policy if exists "Admins view project_applications" on public.project_applications;
create policy "Admins view project_applications" on public.project_applications
  for select to authenticated
  using (public.is_admin());
