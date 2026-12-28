-- BaseEntityAuditingTest의 테스트 전용 엔티티 테이블
CREATE TABLE IF NOT EXISTS immutable_sample (
    id BINARY(16) NOT NULL PRIMARY KEY,
    created_at DATETIME(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS updatable_sample (
    id BINARY(16) NOT NULL PRIMARY KEY,
    name VARCHAR(255),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS soft_delete_sample (
    id BINARY(16) NOT NULL PRIMARY KEY,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6)
);
