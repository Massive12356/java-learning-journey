-- Run this once in MySQL Workbench if meal_logs does not yet have image_path.
-- Mealwise stores the photo file on disk and keeps only the file path in MySQL.

USE mealwise_db;

ALTER TABLE meal_logs
    ADD COLUMN image_path VARCHAR(500) NULL AFTER notes;
