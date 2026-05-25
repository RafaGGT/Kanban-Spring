CREATE TABLE boards (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        owner_id BIGINT NOT NULL,

                        CONSTRAINT fk_board_owner
                            FOREIGN KEY (owner_id)
                                REFERENCES users(id)
);