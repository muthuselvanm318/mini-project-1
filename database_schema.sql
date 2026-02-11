-- College Community App Database Schema
-- MySQL Database Setup Script

-- Create database
CREATE DATABASE IF NOT EXISTS college_community_db;
USE college_community_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    roll_number VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role ENUM('STUDENT', 'TEACHER', 'ADMIN') NOT NULL,
    department ENUM('CSE', 'ECE', 'EI', 'MECHANICAL', 'CIVIL', 'CHEMICAL', 'OTHER') NOT NULL,
    year VARCHAR(10),
    section VARCHAR(10),
    batch VARCHAR(20),
    class_name VARCHAR(50),
    contribution_score INT DEFAULT 0,
    has_certification BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Questions table
CREATE TABLE IF NOT EXISTS questions (
    id VARCHAR(100) PRIMARY KEY,
    content TEXT NOT NULL,
    asked_by VARCHAR(50) NOT NULL,
    department ENUM('CSE', 'ECE', 'EI', 'MECHANICAL', 'CIVIL', 'CHEMICAL', 'OTHER') NOT NULL,
    posted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_reported BOOLEAN DEFAULT FALSE,
    image_path TEXT,
    FOREIGN KEY (asked_by) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Question tags table (many-to-many relationship)
CREATE TABLE IF NOT EXISTS question_tags (
    question_id VARCHAR(100),
    tag VARCHAR(50),
    PRIMARY KEY (question_id, tag),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- Users who liked questions (for one-like-per-question restriction)
CREATE TABLE IF NOT EXISTS question_likes (
    question_id VARCHAR(100),
    user_roll_number VARCHAR(50),
    PRIMARY KEY (question_id, user_roll_number),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_roll_number) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Answers table
CREATE TABLE IF NOT EXISTS answers (
    id VARCHAR(100) PRIMARY KEY,
    question_id VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    answered_by VARCHAR(50) NOT NULL,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    likes INT DEFAULT 0,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (answered_by) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Answer likes table (many-to-many relationship)
CREATE TABLE IF NOT EXISTS answer_likes (
    answer_id VARCHAR(100),
    user_roll_number VARCHAR(50),
    PRIMARY KEY (answer_id, user_roll_number),
    FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
    FOREIGN KEY (user_roll_number) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Complaints table
CREATE TABLE IF NOT EXISTS complaints (
    id VARCHAR(100) PRIMARY KEY,
    reported_user VARCHAR(50) NOT NULL,
    reported_by VARCHAR(50) NOT NULL,
    reason TEXT NOT NULL,
    reported_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (reported_user) REFERENCES users(roll_number) ON DELETE CASCADE,
    FOREIGN KEY (reported_by) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Certifications table
CREATE TABLE IF NOT EXISTS certifications (
    id VARCHAR(100) PRIMARY KEY,
    recipient_roll_number VARCHAR(50) NOT NULL,
    `rank` INT NOT NULL,
    issued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    certificate_text TEXT,
    FOREIGN KEY (recipient_roll_number) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Circulars table
CREATE TABLE IF NOT EXISTS circulars (
    id VARCHAR(100) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    posted_by VARCHAR(50) NOT NULL,
    scope ENUM('DEPARTMENT', 'INSTITUTION') NOT NULL,
    department ENUM('CSE', 'ECE', 'EI', 'MECHANICAL', 'CIVIL', 'CHEMICAL', 'OTHER'),
    posted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    image_path TEXT,
    FOREIGN KEY (posted_by) REFERENCES users(roll_number) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_questions_department ON questions(department);
CREATE INDEX idx_questions_posted_at ON questions(posted_at);
CREATE INDEX idx_answers_question_id ON answers(question_id);
CREATE INDEX idx_circulars_scope ON circulars(scope);
CREATE INDEX idx_circulars_department ON circulars(department);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_department ON users(department);
