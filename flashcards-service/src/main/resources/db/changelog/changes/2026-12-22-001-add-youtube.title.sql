-- changeset Aurimas:2026-12-22-001-add-youtube-title
ALTER TABLE learning_materials
    ADD COLUMN title VARCHAR(500);

UPDATE learning_materials
    SET title = 'Untitled YouTube video'
    WHERE title IS NULL;

ALTER TABLE learning_materials
    ALTER COLUMN title SET NOT NULL;