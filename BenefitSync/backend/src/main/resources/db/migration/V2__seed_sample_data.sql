-- Sample data previously hard-coded in BenefitDataStore.

INSERT INTO benefit_plans (id, name, plan_type, monthly_cost, coverage_level, description) VALUES
    ('health-basic',    'Basic Health',    'HEALTH', 126.00, 'Employee only',     'Affordable preventive care and essential medical coverage.'),
    ('health-premium',  'Premium Health',  'HEALTH', 214.00, 'Employee + spouse', 'Lower deductibles, expanded provider access, and specialist coverage.'),
    ('health-family',   'Family Health',   'HEALTH', 338.00, 'Family',            'Comprehensive family coverage with strong prescription benefits.'),
    ('dental-standard', 'Standard Dental', 'DENTAL',  22.00, 'Routine care',      'Cleanings, basic exams, and standard dental coverage.'),
    ('dental-premium',  'Premium Dental',  'DENTAL',  41.00, 'Enhanced care',     'Orthodontia support and higher annual maximums.'),
    ('vision-basic',    'Basic Vision',    'VISION',   9.00, 'Annual exam',       'Annual exams and discounted lenses.'),
    ('vision-premium',  'Premium Vision',  'VISION',  18.00, 'Frames + lenses',   'Frame allowance, contacts, and premium lens options.');

INSERT INTO employees (id, first_name, last_name, department) VALUES
    ('emp-1001', 'Maya',   'Patel',   'Engineering'),
    ('emp-1002', 'Jordan', 'Lee',     'Operations'),
    ('emp-1003', 'Avery',  'Johnson', 'Finance'),
    ('emp-1004', 'Sofia',  'Garcia',  'People'),
    ('emp-1005', 'Noah',   'Kim',     'Sales');

-- The old in-memory store used "first of next month" at startup; a seed
-- migration runs once, so it uses a fixed date instead.
INSERT INTO enrollments (employee_id, health_plan_id, dental_plan_id, vision_plan_id, monthly_cost, effective_date) VALUES
    ('emp-1001', 'health-premium', 'dental-premium',  'vision-premium', 273.00, DATE '2027-01-01'),
    ('emp-1002', 'health-basic',   'dental-standard', 'vision-basic',   157.00, DATE '2027-01-01'),
    ('emp-1003', 'health-family',  'dental-premium',  'vision-basic',   388.00, DATE '2027-01-01'),
    ('emp-1004', 'health-premium', 'dental-standard', 'vision-premium', 254.00, DATE '2027-01-01');
