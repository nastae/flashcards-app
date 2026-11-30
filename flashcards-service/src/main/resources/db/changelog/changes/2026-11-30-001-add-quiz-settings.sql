-- changeset Aurimas:2026-11-30-001-add-quiz-settings
ALTER TABLE quiz_sessions
    ADD COLUMN study_direction VARCHAR(30),
    ADD COLUMN question_limit INTEGER;

UPDATE quiz_sessions
SET study_direction = 'NATIVE_TO_LEARNING'
WHERE study_direction IS NULL;

ALTER TABLE quiz_sessions
    ALTER COLUMN study_direction SET NOT NULL;

ALTER TABLE quiz_sessions
    ADD CONSTRAINT chk_quiz_question_limit
    CHECK (question_limit IS NULL OR question_limit > 0);