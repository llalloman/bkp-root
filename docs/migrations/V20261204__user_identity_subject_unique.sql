-- Ejecutar después de revisar duplicados y confirmar que solo se usa un realm.
-- Los registros sin vínculo se permiten; cada subject vinculado debe ser único.
CREATE UNIQUE INDEX uk_user_identity_subject
    ON public.ssbkptusuario (identity_subject)
    WHERE identity_subject IS NOT NULL;
