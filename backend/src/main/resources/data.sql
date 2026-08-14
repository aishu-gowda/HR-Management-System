-- Insert Users (Note: These are BCrypt hashes - passwords are admin123, hr123, emp123)
INSERT INTO users (username, password, email, role) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@hrm.com', 'ADMIN'),
('hr', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'hr@hrm.com', 'HR'),
('employee', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'employee@hrm.com', 'EMPLOYEE');

-- Insert Salary Structures
INSERT INTO salary_structures (name, basic_salary, hra, special_allowance, pf_deduction, esi_deduction, professional_tax, created_at, updated_at) VALUES 
('Junior Developer', 20000.00, 8000.00, 7000.00, 2400.00, 0.00, 200.00, NOW(), NOW()),
('Senior Developer', 35000.00, 14000.00, 11000.00, 4200.00, 0.00, 200.00, NOW(), NOW()),
('Team Lead', 50000.00, 20000.00, 15000.00, 6000.00, 0.00, 200.00, NOW(), NOW()),
('Manager', 70000.00, 28000.00, 22000.00, 8400.00, 0.00, 200.00, NOW(), NOW());

-- Insert Leave Balances
INSERT INTO leave_balances (casual_leave_total, casual_leave_used, sick_leave_total, sick_leave_used, earned_leave_total, earned_leave_used, year, created_at, updated_at) VALUES 
(12, 0, 12, 0, 15, 0, 2026, CURDATE(), CURDATE()),
(12, 0, 12, 0, 15, 0, 2026, CURDATE(), CURDATE()),
(12, 0, 12, 0, 15, 0, 2026, CURDATE(), CURDATE()),
(12, 0, 12, 0, 15, 0, 2026, CURDATE(), CURDATE()),
(12, 0, 12, 0, 15, 0, 2026, CURDATE(), CURDATE());

-- Insert Employees (salary_structure_id and leave_balance_id reference the auto-generated IDs)
INSERT INTO employees (employee_id, first_name, last_name, email, department, designation, date_of_joining, phone_number, salary_structure_id, leave_balance_id) VALUES 
('EMP001', 'John', 'Doe', 'john.doe@company.com', 'IT', 'Junior Developer', '2024-01-15', '9876543210', 1, 1),
('EMP002', 'Jane', 'Smith', 'jane.smith@company.com', 'IT', 'Senior Developer', '2023-06-01', '9876543211', 2, 2),
('EMP003', 'Mike', 'Johnson', 'mike.johnson@company.com', 'IT', 'Team Lead', '2022-03-10', '9876543212', 3, 3),
('EMP004', 'Sarah', 'Williams', 'sarah.williams@company.com', 'HR', 'Manager', '2021-08-20', '9876543213', 4, 4),
('EMP005', 'David', 'Brown', 'david.brown@company.com', 'IT', 'Junior Developer', '2024-02-01', '9876543214', 1, 5);

-- Update employees with user associations (user_id refers to the users table ID)
-- Admin and HR users (IDs 1,2) are associated with Sarah Williams (Manager, employee ID=4)
-- Employee user (ID=3) is associated with John Doe (Junior Developer, employee ID=1)
UPDATE employees SET user_id = 1 WHERE id = 4;
UPDATE employees SET user_id = 2 WHERE id = 4;
UPDATE employees SET user_id = 3 WHERE id = 1;