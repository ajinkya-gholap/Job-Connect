CREATE TABLE jobs (
    id                   BIGINT           NOT NULL AUTO_INCREMENT,
    company_id           BIGINT           NOT NULL,
    recruiter_id         BIGINT           NOT NULL,
    title                VARCHAR(150)     NOT NULL,
    description          TEXT             NOT NULL,
    location             VARCHAR(150)     NOT NULL,
    work_mode            VARCHAR(20)      NOT NULL DEFAULT 'ONSITE',
    employment_type      VARCHAR(20)      NOT NULL,
    experience_min_years TINYINT UNSIGNED NOT NULL DEFAULT 0,
    experience_max_years TINYINT UNSIGNED NULL,
    salary_min           DECIMAL(12,2)    NULL,
    salary_max           DECIMAL(12,2)    NULL,
    salary_currency      CHAR(3)          NOT NULL DEFAULT 'INR',
    status               VARCHAR(20)      NOT NULL DEFAULT 'OPEN',
    application_deadline DATE             NULL,
    created_at           DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at           DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
    ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id)
    REFERENCES companies (id),
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id)
    REFERENCES recruiter_profiles (id),
    CONSTRAINT chk_jobs_work_mode
    CHECK (work_mode IN ('ONSITE', 'REMOTE', 'HYBRID')),
    CONSTRAINT chk_jobs_employment_type
    CHECK (employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'FREELANCE')),
    CONSTRAINT chk_jobs_status
    CHECK (status IN ('OPEN', 'CLOSED')),
    CONSTRAINT chk_jobs_salary
    CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_max >= salary_min),
    CONSTRAINT chk_jobs_experience
    CHECK (experience_max_years IS NULL OR experience_max_years >= experience_min_years),
    INDEX idx_jobs_status_created (status, created_at),
    INDEX idx_jobs_company (company_id),
    INDEX idx_jobs_recruiter (recruiter_id),
    INDEX idx_jobs_location (location),
    INDEX idx_jobs_employment_type (employment_type),
    INDEX idx_jobs_salary (salary_min, salary_max),
    FULLTEXT INDEX ftx_jobs_title_description (title, description)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;