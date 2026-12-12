-- Grant table privileges to Supabase anon and authenticated roles
grant usage on schema public to anon, authenticated;

grant select on
    public.announcements,
    public.events,
    public.projects,
    public.opportunities,
    public.achievements,
    public.notifications
to anon, authenticated;

grant select on public.dice_members to authenticated;

grant select, insert, update, delete on
    public.profiles,
    public.event_registrations,
    public.event_bookmarks,
    public.event_reminders,
    public.event_feedbacks,
    public.saved_opportunities,
    public.project_applications,
    public.dice_applications,
    public.idea_submissions,
    public.read_announcements,
    public.read_notifications,
    public.notification_preferences
to authenticated;
