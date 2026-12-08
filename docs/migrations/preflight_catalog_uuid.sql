-- Read-only inventory for the planned enterprise, region and city UUID migration.
-- Run against the target schema before designing or applying a migration.
SELECT c.conrelid::regclass AS table_name,
       c.conname AS constraint_name,
       c.contype AS constraint_type,
       CASE WHEN c.contype = 'f' THEN c.confrelid::regclass END AS referenced_table,
       pg_get_constraintdef(c.oid) AS definition
FROM pg_constraint c
WHERE c.conrelid IN ('public.ssbkptempresa'::regclass,
                     'public.ssbkptregion'::regclass,
                     'public.ssbkptciudad'::regclass)
   OR (c.contype = 'f' AND c.confrelid IN ('public.ssbkptempresa'::regclass,
                                           'public.ssbkptregion'::regclass,
                                           'public.ssbkptciudad'::regclass))
ORDER BY table_name, constraint_name;

SELECT table_name, column_name, data_type, udt_name, is_nullable,
       column_default, is_identity, identity_generation
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN ('ssbkptpais', 'ssbkptempresa', 'ssbkptregion', 'ssbkptciudad',
                     'ssbkptformato', 'ssbkptrol', 'ssbkptestablecimiento')
ORDER BY table_name, ordinal_position;
