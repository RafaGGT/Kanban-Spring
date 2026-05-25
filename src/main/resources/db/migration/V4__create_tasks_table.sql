CREATE TABLE tasks (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       title VARCHAR(200) NOT NULL,
                       description TEXT,
                       position INT,
                       created_at DATETIME,

                       column_id BIGINT,
                       assigned_user_id BIGINT,

                       CONSTRAINT fk_task_column
                           FOREIGN KEY (column_id)
                               REFERENCES board_columns(id),

                       CONSTRAINT fk_task_user
                           FOREIGN KEY (assigned_user_id)
                               REFERENCES users(id)
);