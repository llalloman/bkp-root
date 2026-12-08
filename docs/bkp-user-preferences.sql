-- Explicit additive migration. Review and apply through the approved deployment process.
-- Never run automatically on a shared or production database.
CREATE TABLE bkp_user_preferences (
    company_code INTEGER NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    commercial_notifications BOOLEAN NOT NULL DEFAULT FALSE,
    daily_summary BOOLEAN NOT NULL DEFAULT FALSE,
    inventory_alerts BOOLEAN NOT NULL DEFAULT FALSE,
    version INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (company_code, user_id),
    CONSTRAINT ck_bkp_user_preferences_version CHECK (version >= 0)
);
