USE helpdesk_pro;

DROP PROCEDURE IF EXISTS add_specialty_col;
DELIMITER //
CREATE PROCEDURE add_specialty_col()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = 'helpdesk_pro'
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'specialty_category_id'
    ) THEN
        ALTER TABLE users
            ADD COLUMN specialty_category_id INT NULL AFTER department_id,
            ADD CONSTRAINT fk_users_specialty
                FOREIGN KEY (specialty_category_id) REFERENCES categories(category_id)
                ON DELETE SET NULL;
    END IF;
END //
DELIMITER ;
CALL add_specialty_col();
DROP PROCEDURE add_specialty_col;