-- Migration V3: Add company and department to designation and enforce uniqueness per company+department+name

-- Drop single-column unique index on designation_name (name may vary; adjust if necessary)
ALTER TABLE designation DROP INDEX designation_name;

-- Add company_id and department_id columns
ALTER TABLE designation
  ADD COLUMN company_id BIGINT,
  ADD COLUMN department_id BIGINT;

-- Add foreign key constraints
ALTER TABLE designation
  ADD CONSTRAINT fk_designation_company FOREIGN KEY (company_id) REFERENCES company(id),
  ADD CONSTRAINT fk_designation_department FOREIGN KEY (department_id) REFERENCES department(id);

-- Create composite unique index to ensure a designation name is unique per company+department
CREATE UNIQUE INDEX uk_designation_company_department_name ON designation(company_id, department_id, designation_name);
