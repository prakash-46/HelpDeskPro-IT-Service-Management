USE helpdesk_pro;

INSERT IGNORE INTO roles (role_name) VALUES
('ADMIN'),
('TECHNICIAN'),
('EMPLOYEE');

INSERT IGNORE INTO departments (department_name) VALUES
('IT'),
('HR'),
('Finance'),
('Sales'),
('Operations');

INSERT IGNORE INTO categories (category_name) VALUES
('Hardware'),
('Software'),
('Network'),
('Access & Security'),
('Email & Collaboration'),
('Printer & Peripherals');

INSERT IGNORE INTO priorities (priority_name) VALUES
('CRITICAL'),
('HIGH'),
('MEDIUM'),
('LOW');

INSERT IGNORE INTO sla_rules (priority_id, response_minutes, resolution_minutes)
SELECT priority_id, 15, 240  FROM priorities WHERE priority_name = 'CRITICAL'
UNION ALL
SELECT priority_id, 30, 480  FROM priorities WHERE priority_name = 'HIGH'
UNION ALL
SELECT priority_id, 120, 1440 FROM priorities WHERE priority_name = 'MEDIUM'
UNION ALL
SELECT priority_id, 240, 2880 FROM priorities WHERE priority_name = 'LOW';