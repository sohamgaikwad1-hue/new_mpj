CREATE DATABASE campusdb;
USE campusdb;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100)
);

CREATE TABLE facilities (
    facility_id INT PRIMARY KEY AUTO_INCREMENT,
    facility_name VARCHAR(100),
    location VARCHAR(100)
);

CREATE TABLE reservations (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    facility_id INT,
    date DATE,
    time_slot VARCHAR(50),
    priority VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (facility_id) REFERENCES facilities(facility_id)
);

DROP TABLE reservations;
DROP TABLE users;
DROP TABLE facilities;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100)
);
CREATE TABLE facilities (
    facility_id INT PRIMARY KEY AUTO_INCREMENT,
    facility_name VARCHAR(100),
    location VARCHAR(100)
);
CREATE TABLE reservations (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    facility_id INT,
    date DATE,
    time_slot VARCHAR(50),
    priority VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (facility_id) REFERENCES facilities(facility_id)
);
INSERT INTO users (name, email)
VALUES 
('Ayman', 'ayman@email.com'),
('Rahul', 'rahul@email.com');
INSERT INTO facilities (facility_name, location)
VALUES 
('Football Ground', 'North Campus'),
('Auditorium', 'Main Block');
INSERT INTO reservations (user_id, facility_id, date, time_slot, priority)
VALUES 
(1, 1, '2026-04-02', '10:00-12:00', 'High'),
(2, 2, '2026-04-03', '02:00-04:00', 'Normal');

DROP DATABASE campusdb;
CREATE DATABASE campusdb;
USE campusdb;

CREATE TABLE floors (
    floor_id INT PRIMARY KEY AUTO_INCREMENT,
    floor_name VARCHAR(50)
);

CREATE TABLE rooms (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_name VARCHAR(10),
    room_type VARCHAR(20),
    floor_id INT,
    FOREIGN KEY (floor_id) REFERENCES floors(floor_id)
);

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    room_id INT,
    purpose VARCHAR(50),
    date DATE,
    time_slot VARCHAR(50),
    priority INT,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

INSERT INTO floors (floor_name)
VALUES 
('Ground Floor'),
('First Floor'),
('Second Floor'),
('Third Floor'),
('Fourth Floor'),
('Fifth Floor');

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', LPAD(n,3,'0')), 'Lecture Hall', 1
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', LPAD(25 + n,3,'0')), 'Lab', 1
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 100 + n), 'Lecture Hall', 2
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 125 + n), 'Lab', 2
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 200 + n), 'Lecture Hall', 3
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 225 + n), 'Lab', 3
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 300 + n), 'Lecture Hall', 4
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 325 + n), 'Lab', 4
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 400 + n), 'Lecture Hall', 5
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 425 + n), 'Lab', 5
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 500 + n), 'Lecture Hall', 6
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
    UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
    UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
) numbers;

INSERT INTO rooms (room_name, room_type, floor_id)
SELECT CONCAT('VY', 525 + n), 'Lab', 6
FROM (
    SELECT 1 n UNION SELECT 2 UNION SELECT 3 
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) numbers;

SELECT COUNT(*) FROM rooms;

SELECT COUNT(*) FROM rooms;

SELECT * FROM rooms LIMIT 20;

SELECT f.floor_name, r.room_name
FROM rooms r
JOIN floors f ON r.floor_id = f.floor_id
LIMIT 20;

SELECT r.room_name, f.floor_name, r.room_type
FROM rooms r
JOIN floors f ON r.floor_id = f.floor_id;

INSERT INTO bookings (room_id, purpose, date, time_slot, priority)
VALUES
-- Exams (highest priority)
(10, 'Exam', '2026-04-15', '09:00-11:00', 1),
(45, 'Exam', '2026-04-15', '11:30-01:30', 1),

-- Lectures / Lab sessions
(78, 'Lecture', '2026-04-16', '10:00-11:00', 2),
(120, 'Lab Session', '2026-04-16', '01:00-03:00', 2),

-- Extra / Guest lectures (lowest priority)
(150, 'Extra Lecture / Guest Lecture', '2026-04-17', '03:00-05:00', 3),
(180, 'Extra Lecture / Guest Lecture', '2026-04-17', '10:00-12:00', 3);

DELETE FROM bookings;

ALTER TABLE bookings AUTO_INCREMENT = 1;

INSERT INTO bookings (room_id, purpose, date, time_slot, priority)
VALUES
(1, 'Exam', '2026-04-10', '10:00-12:00', 1),
(2, 'Lecture', '2026-04-10', '12:00-02:00', 2),
(3, 'Extra Lecture / Guest Lecture', '2026-04-10', '02:00-04:00', 3),
(10, 'Exam', '2026-04-15', '09:00-11:00', 1),
(14, 'Exam', '2026-04-15', '11:30-01:30', 1),
(109, 'Lecture', '2026-04-16', '10:00-11:00', 2),
(213, 'Lab Session', '2026-04-16', '01:00-03:00', 2),
(305, 'Extra Lecture / Guest Lecture', '2026-04-17', '03:00-05:00', 3),
(329, 'Extra Lecture / Guest Lecture', '2026-04-17', '10:00-12:00', 3);

SELECT COUNT(*) FROM bookings;

DELETE FROM bookings;

SET SQL_SAFE_UPDATES = 0;

DELETE FROM bookings;

SELECT * FROM bookings;

ALTER TABLE bookings AUTO_INCREMENT = 1;

SELECT * FROM bookings;

INSERT INTO bookings (room_id, purpose, date, time_slot, priority) VALUES
(1, 'Exam', '2026-04-10', '10:00-12:00', 1),
(2, 'Lecture', '2026-04-10', '12:00-02:00', 2),
(3, 'Extra Lecture / Guest Lecture', '2026-04-10', '02:00-04:00', 3);

SELECT COUNT(*) FROM bookings;