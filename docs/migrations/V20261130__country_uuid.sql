-- Country UUID migration (PostgreSQL, schema public).
-- Run once in a maintenance window before deploying the UUID-based application.
-- The old integer identifiers and child references are intentionally retained as
-- unique compatibility keys while the remaining catalog entities are migrated.
BEGIN;

DO $$
BEGIN
    IF to_regprocedure('gen_random_uuid()') IS NULL THEN
        RAISE EXCEPTION 'gen_random_uuid() is required; install/enable a supported PostgreSQL version first';
    END IF;
    IF EXISTS (
        SELECT 1 FROM public.ssbkptregion r
        LEFT JOIN public.ssbkptpais p ON p.sspecrpkcou = r.country_code
        WHERE p.sspecrpkcou IS NULL
    ) OR EXISTS (
        SELECT 1 FROM public.ssbkptciudad c
        LEFT JOIN public.ssbkptpais p ON p.sspecrpkcou = c."countryId"
        WHERE p.sspecrpkcou IS NULL
    ) OR EXISTS (
        SELECT 1 FROM public.ssbkptempresa e
        LEFT JOIN public.ssbkptpais p ON p.sspecrpkcou = e."countryId"
        WHERE p.sspecrpkcou IS NULL
    ) THEN
        RAISE EXCEPTION 'Country references contain orphan rows; repair them before migrating';
    END IF;
END $$;

-- Generate a stable UUID for every existing country and keep the integer key.
ALTER TABLE public.ssbkptpais ADD COLUMN country_uuid uuid;
UPDATE public.ssbkptpais SET country_uuid = gen_random_uuid() WHERE country_uuid IS NULL;
ALTER TABLE public.ssbkptpais ALTER COLUMN country_uuid SET NOT NULL;
ALTER TABLE public.ssbkptpais
    ADD CONSTRAINT uk_ssbkptpais_country_uuid UNIQUE (country_uuid);
ALTER TABLE public.ssbkptpais
    ADD CONSTRAINT uk_ssbkptpais_legacy_id UNIQUE (sspecrpkcou);

-- Add and backfill UUID relationships without discarding legacy integer FKs.
ALTER TABLE public.ssbkptregion ADD COLUMN country_uuid uuid;
UPDATE public.ssbkptregion r
SET country_uuid = p.country_uuid
FROM public.ssbkptpais p
WHERE p.sspecrpkcou = r.country_code;
ALTER TABLE public.ssbkptregion ALTER COLUMN country_uuid SET NOT NULL;

ALTER TABLE public.ssbkptciudad ADD COLUMN country_uuid uuid;
UPDATE public.ssbkptciudad c
SET country_uuid = p.country_uuid
FROM public.ssbkptpais p
WHERE p.sspecrpkcou = c."countryId";
ALTER TABLE public.ssbkptciudad ALTER COLUMN country_uuid SET NOT NULL;

ALTER TABLE public.ssbkptempresa ADD COLUMN country_uuid uuid;
UPDATE public.ssbkptempresa e
SET country_uuid = p.country_uuid
FROM public.ssbkptpais p
WHERE p.sspecrpkcou = e."countryId";
ALTER TABLE public.ssbkptempresa ALTER COLUMN country_uuid SET NOT NULL;

-- Save the original FK definitions and remove the constraints before changing
-- the PK. Recreating them while the old PK still exists can make PostgreSQL
-- bind them to its index again, preventing the PK from being dropped.
CREATE TEMP TABLE country_original_fks (
    child_table regclass NOT NULL,
    constraint_name name NOT NULL,
    definition text NOT NULL
) ON COMMIT DROP;

INSERT INTO country_original_fks (child_table, constraint_name, definition)
SELECT conrelid::regclass, conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE contype = 'f' AND confrelid = 'public.ssbkptpais'::regclass;

DO $$
DECLARE
    fk record;
BEGIN
    FOR fk IN SELECT * FROM country_original_fks LOOP
        EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', fk.child_table, fk.constraint_name);
    END LOOP;
END $$;

DO $$
DECLARE
    primary_key_name text;
BEGIN
    SELECT conname INTO primary_key_name
    FROM pg_constraint
    WHERE conrelid = 'public.ssbkptpais'::regclass AND contype = 'p';
    IF primary_key_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE public.ssbkptpais DROP CONSTRAINT %I', primary_key_name);
    END IF;
END $$;

ALTER TABLE public.ssbkptpais
    ADD CONSTRAINT pk_ssbkptpais_country_uuid PRIMARY KEY (country_uuid);

-- Restore the original constraints only after the old PK is gone. Their
-- original integer references now resolve to uk_ssbkptpais_legacy_id.
DO $$
DECLARE
    fk record;
BEGIN
    FOR fk IN SELECT * FROM country_original_fks LOOP
        EXECUTE format('ALTER TABLE %s ADD CONSTRAINT %I %s',
                       fk.child_table, fk.constraint_name, fk.definition);
    END LOOP;
END $$;

ALTER TABLE public.ssbkptregion
    ADD CONSTRAINT fk_ssbkptregion_country_uuid FOREIGN KEY (country_uuid)
    REFERENCES public.ssbkptpais (country_uuid);
ALTER TABLE public.ssbkptciudad
    ADD CONSTRAINT fk_ssbkptciudad_country_uuid FOREIGN KEY (country_uuid)
    REFERENCES public.ssbkptpais (country_uuid);
ALTER TABLE public.ssbkptempresa
    ADD CONSTRAINT fk_ssbkptempresa_country_uuid FOREIGN KEY (country_uuid)
    REFERENCES public.ssbkptpais (country_uuid);

CREATE INDEX ix_ssbkptregion_country_uuid ON public.ssbkptregion (country_uuid);
CREATE INDEX ix_ssbkptciudad_country_uuid ON public.ssbkptciudad (country_uuid);
CREATE INDEX ix_ssbkptempresa_country_uuid ON public.ssbkptempresa (country_uuid);

-- Match the corporate superclass: Boolean status and UTC instants.
ALTER TABLE public.ssbkptpais ALTER COLUMN status DROP DEFAULT;
ALTER TABLE public.ssbkptpais
    ALTER COLUMN status TYPE boolean USING (status <> 0);
ALTER TABLE public.ssbkptpais ALTER COLUMN status SET DEFAULT true;
ALTER TABLE public.ssbkptpais
    ALTER COLUMN created_date TYPE timestamp(3) with time zone
    USING (created_date AT TIME ZONE 'UTC');
ALTER TABLE public.ssbkptpais
    ALTER COLUMN last_modified_date TYPE timestamp(3) with time zone
    USING (last_modified_date AT TIME ZONE 'UTC');

COMMIT;
