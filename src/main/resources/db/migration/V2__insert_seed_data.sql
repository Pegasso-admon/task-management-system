INSERT INTO users (id, username, email, password, role, created_at, updated_at) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'admin', 'admin@taskmanagement.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'manager', 'manager@taskmanagement.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MANAGER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'developer', 'developer@taskmanagement.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO projects (id, name, description, status, owner_id, start_date, end_date, created_at, updated_at) VALUES
('d3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'E-Commerce Platform', 'Build a modern e-commerce platform with microservices architecture', 'ACTIVE', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', '2026-01-01 00:00:00', '2026-06-30 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('e4eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'Mobile App Development', 'Develop cross-platform mobile application for task management', 'DRAFT', 'b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', '2026-02-01 00:00:00', '2026-08-31 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO tasks (id, title, description, status, priority, project_id, assigned_to, due_date, created_at, updated_at) VALUES
('f5eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', 'Setup project infrastructure', 'Initialize project repository, CI/CD pipeline, and development environment', 'COMPLETED', 'HIGH', 'd3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', '2026-01-15 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('06eebc99-9c0b-4ef8-bb6d-6bb9bd380a77', 'Design database schema', 'Create ERD and design normalized database schema for e-commerce', 'IN_PROGRESS', 'HIGH', 'd3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', '2026-01-20 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('17eebc99-9c0b-4ef8-bb6d-6bb9bd380a88', 'Implement user authentication', 'Develop JWT-based authentication system with role-based access control', 'TODO', 'CRITICAL', 'd3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', '2026-01-25 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('28eebc99-9c0b-4ef8-bb6d-6bb9bd380a99', 'Create product catalog API', 'Build RESTful API for product management with CRUD operations', 'TODO', 'MEDIUM', 'd3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', NULL, '2026-02-10 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('39eebc99-9c0b-4ef8-bb6d-6bb9bd380aaa', 'Research UI framework', 'Evaluate React Native vs Flutter for mobile development', 'TODO', 'LOW', 'e4eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', '2026-02-05 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE tasks SET completed_at = CURRENT_TIMESTAMP WHERE status = 'COMPLETED';
