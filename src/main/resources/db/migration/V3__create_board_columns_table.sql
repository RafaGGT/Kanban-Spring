CREATE TABLE board_columns (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               name VARCHAR(100) NOT NULL,
                               position INT NOT NULL,
                               board_id BIGINT NOT NULL,

                               CONSTRAINT fk_column_board
                                   FOREIGN KEY (board_id)
                                       REFERENCES boards(id)
);