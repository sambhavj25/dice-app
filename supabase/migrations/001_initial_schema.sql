-- =============================================================================
-- DICE App - Initial Supabase Schema, RLS Policies, Triggers & Storage Buckets
-- =============================================================================

-- 1. Extensions
create extension if not exists "pgcrypto";

-- 2. Auth & Domain Enforcement (@chitkara.edu.in only)
create or replace function public.enforce_chitkara_email()
returns trigger
language plpgsql
security definer
as $$
begin
    if new.email is null or lower(new.email) !~ '^[^@\s]+@chitkara\.edu\.in$' then
        raise exception 'Only @chitkara.edu.in email addresses are allowed.';
    end if;
    return new;
end;
$$;

drop trigger if exists trg_enforce_chitkara_email on auth.users;
create trigger trg_enforce_chitkara_email
    before insert or update of email on auth.users
    for each row execute function public.enforce_chitkara_email();

-- 3. Core Tables
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    email text not null unique,
    full_name text not null default '',
    roll_number text not null default '',
    department text not null default 'CSE' check (department in ('CSE', 'CSE-AIML', 'CSE-AIFT', 'ECE', 'ME')),
    academic_year text not null default '2nd Year',
    semester text not null default '4th Semester',
    campus text not null default 'Rajpura (Punjab)',
    club text not null default 'DICE · CUIET',
    residence_type text not null default '',
    interests text[] not null default '{}',
    is_verified boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.dice_members (
    email text primary key,
    role text not null default 'Member',
    track text not null default 'General',
    added_by text,
    created_at timestamptz not null default now()
);

create table if not exists public.announcements (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    summary text not null default '',
    body text not null default '',
    category text not null default 'GENERAL',
    priority text not null default 'NORMAL',
    published_at text not null default to_char(now(), 'DD Mon YYYY'),
    author text not null default 'DICE Core',
    is_pinned boolean not null default false,
    is_archived boolean not null default false,
    is_members_only boolean not null default false,
    poster_url text,
    created_at timestamptz not null default now()
);

create table if not exists public.events (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    description text not null default '',
    category text not null default 'WORKSHOP',
    status text not null default 'UPCOMING',
    date_label text not null default '',
    time_label text not null default '',
    venue text not null default '',
    organizer text not null default 'DICE',
    registration_deadline text not null default '',
    registration_url text not null default '',
    is_featured boolean not null default false,
    is_members_only boolean not null default false,
    poster_url text,
    highlights text[] not null default '{}',
    outcomes text[] not null default '{}',
    gallery_urls text[] not null default '{}',
    created_at timestamptz not null default now()
);

create table if not exists public.projects (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    domain text not null default '',
    lead_name text not null default '',
    description text not null default '',
    tech_stack text[] not null default '{}',
    is_open_for_applications boolean not null default true,
    created_at timestamptz not null default now()
);

create table if not exists public.opportunities (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    organization text not null default '',
    category text not null default 'HACKATHON',
    domain text not null default '',
    eligibility text not null default '',
    deadline_label text not null default '',
    expires_at_millis bigint not null default 0,
    apply_url text not null default '',
    description text not null default '',
    created_at timestamptz not null default now()
);

create table if not exists public.achievements (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    category text not null default 'HACKATHON',
    date_label text not null default '',
    team_or_winner text not null default '',
    description text not null default '',
    is_featured boolean not null default false,
    media_urls text[] not null default '{}',
    created_at timestamptz not null default now()
);

create table if not exists public.notifications (
    id text primary key default gen_random_uuid()::text,
    title text not null,
    body text not null default '',
    type text not null default 'ANNOUNCEMENT',
    target_id text not null default '',
    timestamp_label text not null default 'Just now',
    is_members_only boolean not null default false,
    created_at timestamptz not null default now()
);

-- 4. Per-User State & Submissions
create table if not exists public.event_registrations (
    user_id uuid not null references auth.users(id) on delete cascade,
    event_id text not null references public.events(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, event_id)
);

create table if not exists public.event_bookmarks (
    user_id uuid not null references auth.users(id) on delete cascade,
    event_id text not null references public.events(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, event_id)
);

create table if not exists public.event_reminders (
    user_id uuid not null references auth.users(id) on delete cascade,
    event_id text not null references public.events(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, event_id)
);

create table if not exists public.event_feedbacks (
    user_id uuid not null references auth.users(id) on delete cascade,
    event_id text not null references public.events(id) on delete cascade,
    rating int not null check (rating between 1 and 5),
    comment text not null default '',
    created_at timestamptz not null default now(),
    primary key (user_id, event_id)
);

create table if not exists public.saved_opportunities (
    user_id uuid not null references auth.users(id) on delete cascade,
    opportunity_id text not null references public.opportunities(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, opportunity_id)
);

create table if not exists public.project_applications (
    user_id uuid not null references auth.users(id) on delete cascade,
    project_id text not null references public.projects(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, project_id)
);

create table if not exists public.dice_applications (
    user_id uuid primary key references auth.users(id) on delete cascade,
    full_name text not null default '',
    roll_number text not null default '',
    branch_semester text not null default '',
    track text not null default '',
    pitch text not null default '',
    status text not null default 'NOT_APPLIED',
    whatsapp_invite_url text not null default '',
    updated_at timestamptz not null default now()
);

create table if not exists public.idea_submissions (
    id text primary key default gen_random_uuid()::text,
    user_id uuid not null references auth.users(id) on delete cascade,
    title text not null,
    description text not null default '',
    category text not null default 'PRODUCT',
    status text not null default 'UNDER_REVIEW',
    reviewer_note text not null default '',
    submitted_at timestamptz not null default now()
);

create table if not exists public.read_announcements (
    user_id uuid not null references auth.users(id) on delete cascade,
    announcement_id text not null references public.announcements(id) on delete cascade,
    primary key (user_id, announcement_id)
);

create table if not exists public.read_notifications (
    user_id uuid not null references auth.users(id) on delete cascade,
    notification_id text not null references public.notifications(id) on delete cascade,
    primary key (user_id, notification_id)
);

create table if not exists public.notification_preferences (
    user_id uuid primary key references auth.users(id) on delete cascade,
    push_enabled boolean not null default true,
    new_announcements boolean not null default true,
    new_events boolean not null default true,
    opportunity_deadlines boolean not null default true,
    event_reminders boolean not null default true,
    cancellation_and_venue_alerts boolean not null default true
);

-- 5. Helper function for DICE member allowlist
create or replace function public.is_dice_member()
returns boolean
language sql
stable
security definer
as $$
    select exists (
        select 1
        from public.dice_members
        where lower(email) = lower(coalesce(auth.jwt() ->> 'email', ''))
    );
$$;

-- 6. Row Level Security (RLS)
alter table public.profiles enable row level security;
alter table public.dice_members enable row level security;
alter table public.announcements enable row level security;
alter table public.events enable row level security;
alter table public.projects enable row level security;
alter table public.opportunities enable row level security;
alter table public.achievements enable row level security;
alter table public.notifications enable row level security;
alter table public.event_registrations enable row level security;
alter table public.event_bookmarks enable row level security;
alter table public.event_reminders enable row level security;
alter table public.event_feedbacks enable row level security;
alter table public.saved_opportunities enable row level security;
alter table public.project_applications enable row level security;
alter table public.dice_applications enable row level security;
alter table public.idea_submissions enable row level security;
alter table public.read_announcements enable row level security;
alter table public.read_notifications enable row level security;
alter table public.notification_preferences enable row level security;

-- Public / Member-gated feeds
create policy "Read announcements" on public.announcements
    for select using (not is_members_only or public.is_dice_member());

create policy "Read events" on public.events
    for select using (not is_members_only or public.is_dice_member());

create policy "Read projects" on public.projects
    for select using (true);

create policy "Read opportunities" on public.opportunities
    for select using (true);

create policy "Read achievements" on public.achievements
    for select using (true);

create policy "Read notifications" on public.notifications
    for select using (not is_members_only or public.is_dice_member());

-- DICE Members allowlist: user can check their own email
create policy "Read own dice_members row" on public.dice_members
    for select to authenticated
    using (lower(email) = lower(coalesce(auth.jwt() ->> 'email', '')));

-- Profiles: own row only
create policy "Manage own profile" on public.profiles
    for all to authenticated
    using (auth.uid() = id)
    with check (auth.uid() = id);

-- Per-user tables: own rows only
create policy "Manage own event_registrations" on public.event_registrations
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own event_bookmarks" on public.event_bookmarks
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own event_reminders" on public.event_reminders
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own event_feedbacks" on public.event_feedbacks
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own saved_opportunities" on public.saved_opportunities
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own project_applications" on public.project_applications
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own dice_applications" on public.dice_applications
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own idea_submissions" on public.idea_submissions
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own read_announcements" on public.read_announcements
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own read_notifications" on public.read_notifications
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Manage own notification_preferences" on public.notification_preferences
    for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- 7. Storage Buckets (public read)
insert into storage.buckets (id, name, public)
values
    ('event-media', 'event-media', true),
    ('achievements-media', 'achievements-media', true),
    ('announcement-posters', 'announcement-posters', true),
    ('community-assets', 'community-assets', true)
on conflict (id) do nothing;
