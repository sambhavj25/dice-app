-- =============================================================================
-- DICE Admin Web Dashboard - Achievements Verification & Media Storage
-- Run in Supabase Dashboard -> SQL Editor
-- =============================================================================

alter table public.achievements
    add column if not exists verification_status text not null default 'VERIFIED'
        check (verification_status in ('PENDING_VERIFICATION', 'VERIFIED')),
    add column if not exists verified_by text,
    add column if not exists verified_at timestamptz;

-- Students only see VERIFIED achievements; Admins see all (including PENDING_VERIFICATION)
drop policy if exists "Read achievements" on public.achievements;
create policy "Read achievements" on public.achievements
    for select using (
        public.is_admin()
        or verification_status = 'VERIFIED'
    );

-- Ensure achievements-media bucket exists & admins can upload/delete media
insert into storage.buckets (id, name, public)
values ('achievements-media', 'achievements-media', true)
on conflict (id) do nothing;

drop policy if exists "Public read achievements media" on storage.objects;
create policy "Public read achievements media" on storage.objects
    for select using (bucket_id = 'achievements-media');

drop policy if exists "Admins upload achievements media" on storage.objects;
create policy "Admins upload achievements media" on storage.objects
    for insert to authenticated
    with check (bucket_id = 'achievements-media' and public.is_admin());

drop policy if exists "Admins update achievements media" on storage.objects;
create policy "Admins update achievements media" on storage.objects
    for update to authenticated
    using (bucket_id = 'achievements-media' and public.is_admin());

drop policy if exists "Admins delete achievements media" on storage.objects;
create policy "Admins delete achievements media" on storage.objects
    for delete to authenticated
    using (bucket_id = 'achievements-media' and public.is_admin());
