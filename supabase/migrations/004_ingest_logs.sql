-- =============================================================
-- Migration 004: Ingest run logs
-- Referenced by the ingest-poses Edge Function (run_id + per-pose errors).
-- =============================================================

-- ---- ingest_runs: one row per scheduled ingest job run --------

create table ingest_runs (
    id              uuid primary key default gen_random_uuid(),
    source          text not null default 'pexels',
    status          text not null default 'running',  -- running | completed | failed
    fetched_count   int  not null default 0,
    accepted_count  int  not null default 0,
    skipped_count   int  not null default 0,
    failed_count    int  not null default 0,
    started_at      timestamptz not null default now(),
    completed_at    timestamptz,
    error_message   text
);

-- ---- ingest_errors: one row per pose that failed during a run -

create table ingest_errors (
    id               uuid primary key default gen_random_uuid(),
    run_id           uuid references ingest_runs(id) on delete cascade,
    source_photo_id  text,
    stage            text not null,   -- fetch | enrich | upsert
    error_message    text not null,
    created_at       timestamptz not null default now()
);

create index ingest_errors_run_id_idx on ingest_errors (run_id);

-- ---- Row-level security ----------------------------------------
-- poses table (public read, service role manages writes)
alter table poses enable row level security;

create policy "Public read poses"
    on poses for select
    using (true);

-- ingest tables are internal — service role bypasses RLS anyway
alter table ingest_runs   enable row level security;
alter table ingest_errors enable row level security;

create policy "No public access ingest_runs"
    on ingest_runs using (false);

create policy "No public access ingest_errors"
    on ingest_errors using (false);
