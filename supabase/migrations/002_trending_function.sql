-- =============================================================
-- Migration 002: Trending score recalculation function
--
-- Called by the recalculate-trending Edge Function (or directly).
-- =============================================================

create or replace function recalculate_trending_scores()
returns void language plpgsql as $$
declare
    max_age_days  constant numeric := 90;   -- older than this = no recency boost
    decay_factor  constant numeric := 0.01; -- how fast recency decays per day
begin
    update poses
    set trending_score = (
        -- views contribution
        (views_count * 0.4) +
        -- saves contribution
        (saves_count * 0.3) +
        -- camera usage contribution
        (usage_count * 0.2) +
        -- recency boost: 1.0 for brand-new, ~0 at max_age_days
        (
            greatest(
                0,
                1.0 - (extract(epoch from (now() - created_at)) / 86400.0) * decay_factor
            ) * 0.1
        )
    );
end;
$$;

-- Convenience: call it once immediately so existing rows get a score
select recalculate_trending_scores();
