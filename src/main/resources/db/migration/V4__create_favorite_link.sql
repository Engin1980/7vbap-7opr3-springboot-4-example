CREATE TABLE favorite_link (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_id     BIGINT        NOT NULL,
    title       VARCHAR(255)  NOT NULL,
    url         VARCHAR(2048) NOT NULL,
    click_count BIGINT        NOT NULL DEFAULT 0,
    created_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_favorite_link_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Owner's list sorted by creation time (the default view); also serves the FK on user_id.
CREATE INDEX idx_favorite_link_user_created ON favorite_link (user_id, created_at);
