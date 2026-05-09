-- =============================================================
-- Migration 003: Increment helper functions
--
-- Called from Android via Supabase RPC when the user:
--   - opens a pose detail  -> increment_views
--   - saves/favorites       -> increment_saves
--   - taps "Try this pose"  -> increment_usage
-- =============================================================

create or replace function increment_views(pose_id uuid)
returns void language plpgsql security definer as $$
begin
    update poses
    set views_count = views_count + 1
    where id = pose_id;
end;
$$;

create or replace function increment_saves(pose_id uuid)
returns void language plpgsql security definer as $$
begin
    update poses
    set saves_count = saves_count + 1
    where id = pose_id;
end;
$$;

create or replace function increment_usage(pose_id uuid)
returns void language plpgsql security definer as $$
begin
    update poses
    set usage_count = usage_count + 1
    where id = pose_id;
end;
$$;
