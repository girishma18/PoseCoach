-- =============================================================
-- Migration 001: Core poses table
-- Run once on a fresh Supabase project.
-- =============================================================

-- ---- Enum types -----------------------------------------------

create type people_type_val as enum (
    'solo_female', 'solo_male', 'couple', 'friends', 'family', 'group'
);

create type outfit_val as enum (
    'saree', 'lehenga', 'kurta', 'western', 'casual', 'formal', 'ethnic_fusion'
);

create type location_val as enum (
    'indoor', 'outdoor', 'nature', 'urban', 'beach', 'wedding_stage', 'studio'
);

create type style_val as enum (
    'candid', 'elegant', 'romantic', 'fun', 'bold', 'aesthetic', 'traditional'
);

create type camera_angle_val as enum (
    'front', 'side', 'back', 'over_shoulder', 'sitting', 'walking'
);

create type complexity_val as enum ('easy', 'medium', 'hard');

create type mood_val as enum ('confident', 'soft', 'playful', 'serious');

create type gender_focus_val as enum ('female', 'male', 'unisex');

create type occasion_val as enum (
    'wedding', 'casual', 'travel', 'festival', 'party'
);

create type camera_distance_val as enum ('close', 'medium', 'full_body');

create type camera_height_val as enum (
    'eye_level', 'slightly_low', 'slightly_high'
);

create type camera_tilt_val as enum ('straight', 'slight_tilt');

create type framing_val as enum ('center', 'rule_of_thirds');

create type lighting_type_val as enum (
    'natural_light', 'backlight', 'soft_light'
);

create type ingest_source_val as enum ('pexels', 'unsplash', 'manual');

-- ---- Main poses table -----------------------------------------

create table poses (
    -- Identity
    id                  uuid primary key default gen_random_uuid(),
    name                text not null,
    image_url           text not null,

    -- Source metadata (for dedup + attribution)
    source              ingest_source_val not null default 'manual',
    source_photo_id     text,          -- provider's own photo id (for dedup)
    source_photographer text,          -- photographer credit string
    source_license      text,          -- e.g. "Pexels License"

    -- Ingest flag — true when added by automated pipeline
    is_auto_ingested    boolean not null default false,

    -- Categorisation (arrays of enums stored as text[] for flexibility)
    people_type         text[] not null default '{}',
    outfit              text[] not null default '{}',
    location            text[] not null default '{}',
    style               text[] not null default '{}',
    camera_angle        text[] not null default '{}',

    -- Scalar metadata
    complexity          complexity_val not null default 'medium',
    mood                mood_val,
    gender_focus        gender_focus_val not null default 'unisex',
    occasion            occasion_val,

    -- Instruction payload (AI-generated or manually written)
    steps               text[] not null default '{}',  -- 3-5 elements
    micro_tips          text[] not null default '{}',
    common_mistakes     text[] not null default '{}',

    -- Camera guidance
    camera_distance     camera_distance_val,
    camera_height       camera_height_val,
    camera_tilt         camera_tilt_val,
    framing             framing_val,
    lighting_type       lighting_type_val,
    lighting_tip        text,

    -- Future AI support
    landmarks_template  jsonb,         -- null until MediaPipe phase

    -- Popularity / trending metrics
    views_count         bigint not null default 0,
    saves_count         bigint not null default 0,
    usage_count         bigint not null default 0,  -- "Try this pose" taps
    trending_score      numeric(12,4) not null default 0,

    -- Timestamps
    created_at          timestamptz not null default now(),
    updated_at          timestamptz not null default now()
);

-- Dedup: same photo from same source must not be inserted twice
create unique index poses_source_dedup
    on poses (source, source_photo_id)
    where source_photo_id is not null;

-- Fast trending feed
create index poses_trending_score_idx on poses (trending_score desc);

-- Fast GIN indexes for array category filters
create index poses_people_type_idx  on poses using gin (people_type);
create index poses_outfit_idx       on poses using gin (outfit);
create index poses_location_idx     on poses using gin (location);
create index poses_style_idx        on poses using gin (style);
create index poses_camera_angle_idx on poses using gin (camera_angle);

-- Latest first feed
create index poses_created_at_idx on poses (created_at desc);

-- ---- Ingest run log -------------------------------------------

create table ingest_runs (
    id              uuid primary key default gen_random_uuid(),
    started_at      timestamptz not null default now(),
    finished_at     timestamptz,
    source          ingest_source_val not null,
    fetched_count   int not null default 0,
    accepted_count  int not null default 0,
    skipped_count   int not null default 0,   -- duplicates
    failed_count    int not null default 0,
    error_detail    text,                      -- top-level failure message
    status          text not null default 'running' -- running | success | partial | failed
);

create table ingest_errors (
    id              uuid primary key default gen_random_uuid(),
    run_id          uuid references ingest_runs (id) on delete cascade,
    source_photo_id text,
    stage           text,  -- 'fetch' | 'ai_enrich' | 'upsert'
    error_message   text,
    created_at      timestamptz not null default now()
);

-- ---- Auto-update updated_at -----------------------------------

create or replace function touch_updated_at()
returns trigger language plpgsql as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

create trigger poses_touch_updated_at
    before update on poses
    for each row execute procedure touch_updated_at();

-- ---- Row Level Security ---------------------------------------
-- Public can read published poses.
-- Only service_role (used by Edge Functions) can write.

alter table poses enable row level security;

create policy "public read poses"
    on poses for select
    using (true);

create policy "service role write poses"
    on poses for all
    using (auth.role() = 'service_role');

alter table ingest_runs enable row level security;

create policy "service role manage ingest_runs"
    on ingest_runs for all
    using (auth.role() = 'service_role');

alter table ingest_errors enable row level security;

create policy "service role manage ingest_errors"
    on ingest_errors for all
    using (auth.role() = 'service_role');
