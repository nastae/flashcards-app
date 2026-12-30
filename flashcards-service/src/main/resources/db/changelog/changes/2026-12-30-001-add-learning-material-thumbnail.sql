-- changeset Aurimas:2026-12-30-001-add-learning-material-thumbnail
ALTER TABLE learning_materials
    ADD COLUMN thumbnail_url VARCHAR(2048);
