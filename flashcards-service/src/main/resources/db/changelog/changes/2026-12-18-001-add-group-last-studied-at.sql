-- changeset Aurimas:2026-12-18-001-add-group-last-studied-at
ALTER TABLE groups
    ADD COLUMN last_studied_at TIMESTAMP WITH TIME ZONE;