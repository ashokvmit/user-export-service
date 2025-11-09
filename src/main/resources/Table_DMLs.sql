use users;
INSERT INTO users (first_name, last_name, email, phone_number, gender, date_of_birth, created_by)
VALUES
('Ashok', 'Selvaraj', 'ashok.selvaraj@example.com', '+91-9876543210', 'MALE', '1990-05-12', 'SYSTEM'),
('Priya', 'Kumar', 'priya.kumar@example.com', '+91-9812345678', 'FEMALE', '1992-08-24', 'SYSTEM'),
('Ravi', 'Iyer', 'ravi.iyer@example.com', '+91-9823456789', 'MALE', '1988-02-17', 'SYSTEM'),
('Ananya', 'Menon', 'ananya.menon@example.com', '+91-9799999999', 'FEMALE', '1995-12-03', 'SYSTEM'),
('Karthik', 'Raj', 'karthik.raj@example.com', '+91-9123456789', 'MALE', '1987-09-10', 'SYSTEM');


INSERT INTO user_profiles (user_id, bio, occupation, nationality, created_by)
VALUES
(1, 'Software engineer passionate about cloud and distributed systems.', 'Software Engineer', 'Indian', 'SYSTEM'),
(2, 'Loves designing and painting. Works as a UX designer.', 'UX Designer', 'Indian', 'SYSTEM'),
(3, 'Full-stack developer and open-source contributor.', 'Developer', 'Indian', 'SYSTEM'),
(4, 'Digital marketer with a keen interest in social media analytics.', 'Digital Marketer', 'Indian', 'SYSTEM'),
(5, 'Senior architect specialized in microservices and Kafka.', 'Technical Architect', 'Indian', 'SYSTEM');


INSERT INTO addresses (user_id, address_type, street, city, state, postal_code, country, is_primary, created_by)
VALUES
(1, 'HOME', '123 MG Road', 'Bangalore', 'Karnataka', '560001', 'India', TRUE, 'SYSTEM'),
(1, 'WORK', 'Tech Park, Whitefield', 'Bangalore', 'Karnataka', '560066', 'India', FALSE, 'SYSTEM'),

(2, 'HOME', '45 Anna Nagar', 'Chennai', 'Tamil Nadu', '600040', 'India', TRUE, 'SYSTEM'),
(2, 'WORK', 'Creative Studio, T Nagar', 'Chennai', 'Tamil Nadu', '600017', 'India', FALSE, 'SYSTEM'),

(3, 'HOME', '78 FC Road', 'Pune', 'Maharashtra', '411005', 'India', TRUE, 'SYSTEM'),

(4, 'HOME', '21 Salt Lake', 'Kolkata', 'West Bengal', '700064', 'India', TRUE, 'SYSTEM'),
(4, 'WORK', 'Digital Space, Sector 5', 'Kolkata', 'West Bengal', '700091', 'India', FALSE, 'SYSTEM'),

(5, 'HOME', '9 Residency Road', 'Hyderabad', 'Telangana', '500001', 'India', TRUE, 'SYSTEM');
