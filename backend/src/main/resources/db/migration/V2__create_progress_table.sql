CREATE TABLE lms.lms_progress
(
    student_id BIGINT NOT NULL,
    codelab_id BIGINT NOT NULL,
    progress   VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

    PRIMARY KEY (student_id, codelab_id),

    FOREIGN KEY (student_id) REFERENCES lms.lms_students(user_id),
    FOREIGN KEY (codelab_id) REFERENCES lms.lms_codelabs(id),

    CHECK (progress IN (
                        'NOT_STARTED',
                        'BUSY',
                        'FEEDBACK_NEEDED',
                        'STUCK',
                        'TESTING',
                        'REFACTORING',
                        'DONE'
        ))
);