CREATE TABLE applications (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    job_id       BIGINT       NOT NULL,
    candidate_id BIGINT       NOT NULL,
    resume_path  VARCHAR(255) NOT NULL,
    cover_letter TEXT         NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',
    applied_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
    ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_applications_job_candidate UNIQUE (job_id, candidate_id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id)
    REFERENCES jobs (id),
    CONSTRAINT fk_applications_candidate FOREIGN KEY (candidate_id)
    REFERENCES candidate_profiles (id),
    CONSTRAINT chk_applications_status
    CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'REJECTED', 'HIRED', 'WITHDRAWN')),
    INDEX idx_applications_candidate (candidate_id, applied_at),
    INDEX idx_applications_job_status (job_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE saved_jobs (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    candidate_id BIGINT      NOT NULL,
    job_id       BIGINT      NOT NULL,
    created_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_saved_jobs_candidate_job UNIQUE (candidate_id, job_id),
    CONSTRAINT fk_saved_jobs_candidate FOREIGN KEY (candidate_id)
    REFERENCES candidate_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_jobs_job FOREIGN KEY (job_id)
    REFERENCES jobs (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;