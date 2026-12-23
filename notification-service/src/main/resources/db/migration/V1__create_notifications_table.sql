CREATE TABLE notifications (
    id                  BIGSERIAL  PRIMARY KEY,
    transfer_id         BIGINT     NOT NULL,
    account_id          BIGINT     NOT NULL,
    message             VARCHAR(255) NOT NULL,
    created_at          TIMESTAMP  NOT NULL,
    CONSTRAINT uk_transfer_account UNIQUE (transfer_id, account_id)
)