-- V5 created token_hash as CHAR(64). Hibernate expects VARCHAR for a String field,
-- so ddl-auto=validate would fail. A SHA-256 hex hash is plain ASCII, and ascii_bin
-- makes comparisons exact (case-sensitive, byte by byte).
ALTER TABLE refresh_tokens
    MODIFY token_hash VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL;
