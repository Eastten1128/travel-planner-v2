-- Run once against the existing TravelPlanner MySQL schema before starting the new backend.
ALTER TABLE today_plan ADD COLUMN plan_date DATE;
UPDATE today_plan SET plan_date = DATE(COALESCE(start_at, end_at));

-- MySQL names this foreign key differently depending on how the schema was created.
SET @place_type_fk = (
    SELECT CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'today_plan'
      AND COLUMN_NAME = 'today_type'
      AND REFERENCED_TABLE_NAME = 'place_type'
);
SET @drop_fk = IF(@place_type_fk IS NULL, 'DO 0',
    CONCAT('ALTER TABLE today_plan DROP FOREIGN KEY `', REPLACE(@place_type_fk, '`', '``'), '`'));
PREPARE drop_fk FROM @drop_fk;
EXECUTE drop_fk;
DEALLOCATE PREPARE drop_fk;

ALTER TABLE today_plan DROP COLUMN start_at, DROP COLUMN end_at, DROP COLUMN today_type;
DROP TABLE place_type;
