CREATE TABLE flashcard_set_edit (
    set_id BIGINT NOT NULL REFERENCES flashcard_set (set_id) ON DELETE CASCADE,
    edit_id UUID NOT NULL,
    request_hash BYTEA NOT NULL,
    PRIMARY KEY (set_id, edit_id)
);
