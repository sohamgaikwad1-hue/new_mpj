DROP DATABASE IF EXISTS campus_navigation_booking;
CREATE DATABASE campus_navigation_booking;
USE campus_navigation_booking;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN','FACULTY','STUDENT') NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE facilities (
    facility_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    building VARCHAR(50) NOT NULL,
    floor_no INT NOT NULL,
    room_no VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    amenities VARCHAR(255),
    is_bookable BOOLEAN DEFAULT TRUE
);

CREATE TABLE time_slots (
    slot_id INT PRIMARY KEY AUTO_INCREMENT,
    slot_name VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    display_order INT NOT NULL
);

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    facility_id INT NOT NULL,
    slot_id INT NOT NULL,
    booking_date DATE NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    priority_type ENUM('EXAMINATION','FACULTY_LECTURE','CLUB_ACTIVITY','STUDENT_PRACTICE') NOT NULL,
    priority_level INT NOT NULL,
    status ENUM('CONFIRMED','REJECTED','MOVED','CANCELLED') NOT NULL,
    resolution_note VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (facility_id) REFERENCES facilities(facility_id),
    FOREIGN KEY (slot_id) REFERENCES time_slots(slot_id),
    INDEX idx_booking_conflict (facility_id, booking_date, slot_id, status)
);

INSERT INTO users (name, username, password, role, email) VALUES
('System Administrator', 'admin', 'admin123', 'ADMIN', 'admin@mitwpu.edu.in'),
('Dr. Meera Sharma', 'faculty', 'faculty123', 'FACULTY', 'meera@mitwpu.edu.in'),
('Soham Student', 'student', 'student123', 'STUDENT', 'student@mitwpu.edu.in'),
('Coding Club Secretary', 'club', 'club123', 'STUDENT', 'club@mitwpu.edu.in');

INSERT INTO facilities (name, type, building, floor_no, room_no, capacity, amenities, is_bookable) VALUES
('Aryabhatta Computer Lab', 'Laboratory', 'Academic Block A', 2, 'A-204', 60, 'Projector, LAN, 60 PCs, AC', TRUE),
('Einstein Seminar Hall', 'Seminar Hall', 'Academic Block B', 1, 'B-101', 120, 'Stage, Sound System, Projector', TRUE),
('Newton Classroom', 'Classroom', 'Academic Block A', 3, 'A-305', 80, 'Smart Board, Projector', TRUE),
('Central Library', 'Library', 'Knowledge Centre', 0, 'KC-001', 200, 'Reading Area, Digital Catalogue', FALSE),
('Robotics Lab', 'Laboratory', 'Innovation Centre', 1, 'IC-102', 40, 'Robotics Kits, Workbenches, 3D Printer', TRUE),
('Indoor Sports Arena', 'Sports Facility', 'Sports Complex', 0, 'SC-001', 150, 'Badminton Courts, Seating', TRUE);

INSERT INTO time_slots (slot_name, start_time, end_time, display_order) VALUES
('08:00 AM - 10:00 AM', '08:00:00', '10:00:00', 1),
('10:00 AM - 12:00 PM', '10:00:00', '12:00:00', 2),
('12:00 PM - 02:00 PM', '12:00:00', '14:00:00', 3),
('02:00 PM - 04:00 PM', '14:00:00', '16:00:00', 4),
('04:00 PM - 06:00 PM', '16:00:00', '18:00:00', 5);

INSERT INTO bookings (user_id, facility_id, slot_id, booking_date, purpose, priority_type, priority_level, status, resolution_note)
VALUES (3, 1, 2, CURDATE(), 'Java lab practice', 'STUDENT_PRACTICE', 1, 'CONFIRMED', 'Sample confirmed booking');
