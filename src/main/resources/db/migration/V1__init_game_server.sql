-- V1: 初始化游戏服务器配置表
CREATE TABLE IF NOT EXISTS game_server (
    id                BIGSERIAL PRIMARY KEY,
    server_code       VARCHAR(64)  NOT NULL,
    server_name       VARCHAR(128) NOT NULL,
    host              VARCHAR(128) NOT NULL,
    port              INTEGER      NOT NULL DEFAULT 27015,
    api_secret        VARCHAR(128) NOT NULL,
    status            SMALLINT     NOT NULL DEFAULT 1, -- 1=启用, 0=禁用
    max_players       INTEGER      NOT NULL DEFAULT 64,
    online_players    INTEGER      NOT NULL DEFAULT 0,
    last_heartbeat_at TIMESTAMPTZ,
    remark            VARCHAR(512),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted           SMALLINT     NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_game_server_code
    ON game_server (server_code)
    WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS idx_game_server_status
    ON game_server (status)
    WHERE deleted = 0;

COMMENT ON TABLE game_server IS 'CS2 游戏服务器配置表';
COMMENT ON COLUMN game_server.server_code IS '服务器唯一标识（插件端 X-Server-Code）';
COMMENT ON COLUMN game_server.api_secret IS '服务器通信密钥（插件端 X-Server-Secret）';
COMMENT ON COLUMN game_server.status IS '状态：1-启用，0-禁用';
