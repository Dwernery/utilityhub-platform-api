-- Finance: accounts can carry an "import match", the text that finds the account's row
-- when balances are imported from a pasted Morgan Stanley Home page (web app only).
-- The schema isn't managed by the app (no ddl-auto, no migrations), so run this by hand,
-- once per database, BEFORE deploying the API that uses it:
--   psql -d <database> -f db/2026-12-12-finance-account-import-match.sql
-- Safe to re-run. It runs in one transaction: if anything fails, nothing changes.
--
-- Null means the account isn't imported. Typical values: the last four digits of a
-- Morgan Stanley account ("3034") or a row label ("Empower").

BEGIN;

ALTER TABLE accounts ADD COLUMN IF NOT EXISTS import_match varchar(50);

COMMIT;
