-- changeset Aurimas:2026-12-18-002-add-group-is-public
ALTER TABLE groups
    ADD COLUMN is_public BOOLEAN NOT NULL DEFAULT FALSE;