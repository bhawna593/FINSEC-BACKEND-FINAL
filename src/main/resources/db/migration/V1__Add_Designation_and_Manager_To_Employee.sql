-- Migration V1: Add Designation and Manager support to Employee
-- This migration adds the ability for employees to have a designation level
-- and a manager (supervisor) in the same company and department

-- Create designation table if not exists
CREATE TABLE IF NOT EXISTS designation (
  des_ig_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  designation_name VARCHAR(100) NOT NULL UNIQUE,
  level INT NOT NULL,
  CONSTRAINT designation_level_check CHECK (level > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Add new columns to employee table if they don't exist
-- Check if column exists before adding to avoid errors
ALTER TABLE employee ADD COLUMN IF NOT EXISTS designation_id BIGINT;
ALTER TABLE employee ADD COLUMN IF NOT EXISTS manager_id BIGINT;

-- Add foreign key constraints if they don't exist
ALTER TABLE employee 
  ADD CONSTRAINT IF NOT EXISTS fk_employee_designation 
  FOREIGN KEY (designation_id) REFERENCES designation(des_ig_id);

ALTER TABLE employee 
  ADD CONSTRAINT IF NOT EXISTS fk_employee_manager 
  FOREIGN KEY (manager_id) REFERENCES employee(user_id);

-- Add index on employee table for faster queries on eligible managers
CREATE INDEX IF NOT EXISTS idx_employee_company_department_designation 
  ON employee(company_id, department_id, designation_id);
