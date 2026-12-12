-- Add residence_type ('Day Scholar' or 'Hosteller') to existing public.profiles table
alter table public.profiles
    add column if not exists residence_type text not null default '';
