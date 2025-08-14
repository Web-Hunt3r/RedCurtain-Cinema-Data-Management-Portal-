This document is for database environment clone between the members of NIT3003 Capstone Project 1.


NOTE: ****All the members are supposed to use the same variable names.****

Below are the SQL commands;


*Creation of DB
----------------------------------
CREATE DATABASE red_curtain_db;
USE red_curtain_db;
----------------------------------


*User Table
---------------------------------------------------
CREATE TABLE User (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    loyalty_points INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
---------------------------------------------------



*Movie Table
-----------------------------------------------------
CREATE TABLE Movie (
    movie_id INT AUTO_INCREMENT PRIMARY KEY,
    cinema_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    duration INT NOT NULL, -- in minutes
    rating DECIMAL(2,1),
    language VARCHAR(20),
    genre VARCHAR(50),
    date DATE,
    time TIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
----------------------------------------------------



*Showtime Table
--------------------------------------------------------
CREATE TABLE Showtime (
    showtime_id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT NOT NULL,
    cinema_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'Available',
    FOREIGN KEY (movie_id) REFERENCES Movie(movie_id)
        ON DELETE CASCADE
);
-------------------------------------------------------


*Ticket Table
---------------------------------------------------------------
CREATE TABLE Ticket (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    showtime_id INT NOT NULL,
    user_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    price DECIMAL(6,2) NOT NULL,
    qr_code VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Booked',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (showtime_id) REFERENCES Showtime(showtime_id)
        ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE
);
-----------------------------------------------------------------


*Payment Table
---------------------------------------------------------
CREATE TABLE Payment (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id INT NOT NULL,
    amount DECIMAL(8,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'Success',
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ticket_id) REFERENCES Ticket(ticket_id)
        ON DELETE CASCADE
);
----------------------------------------------------------


*Poll Table
-----------------------------------------------------
CREATE TABLE Poll (
    poll_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL, -- Admin/creator
    stars INT,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE
);
-----------------------------------------------------



*Vote Table
-----------------------------------------------------
CREATE TABLE Vote (
    vote_id INT AUTO_INCREMENT PRIMARY KEY,
    poll_id INT NOT NULL,
    user_id INT NOT NULL,
    selected BOOLEAN DEFAULT FALSE,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (poll_id) REFERENCES Poll(poll_id)
        ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE
);
-----------------------------------------------------


*Review Table
------------------------------------------------------
CREATE TABLE Review (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    stars INT CHECK (stars BETWEEN 1 AND 5),
    review_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES Movie(movie_id)
        ON DELETE CASCADE
);
-----------------------------------------------------


*Threads Table
--------------------------------------------------
CREATE TABLE Threads (
    thread_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    comment_text TEXT NOT NULL,
    time_comment DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE
);
--------------------------------------------------



*Rewards/Loyality
-------------------------------------------------
CREATE TABLE UserReward (
    user_reward_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    reward VARCHAR(100) NOT NULL,
    redeemed_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
        ON DELETE CASCADE
);
-------------------------------------------------








