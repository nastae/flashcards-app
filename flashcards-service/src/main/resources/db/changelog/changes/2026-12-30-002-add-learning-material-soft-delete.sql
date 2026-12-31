-- changeset Aurimas:2026-12-30-002-add-learning-material-soft-delete
ALTER TABLE learning_materials
    ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_lm_flashcards_learning_material_id
    ON learning_material_flashcards (learning_material_id);
