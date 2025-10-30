-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME
);

-- Performers table
CREATE TABLE performers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    biography TEXT NOT NULL
);

-- Events table
CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    summary TEXT NOT NULL,
    description TEXT NOT NULL,
    start_date_time DATETIME NOT NULL,
    end_date_time DATETIME NOT NULL,
    created_by_user BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by_user BIGINT,
    updated_at DATETIME,
    FOREIGN KEY (created_by_user) REFERENCES users(id),
    FOREIGN KEY (updated_by_user) REFERENCES users(id)
);

-- Event - Performer Many-to-Many
CREATE TABLE event_performers (
    event_id BIGINT NOT NULL,
    performer_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, performer_id),
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (performer_id) REFERENCES performers(id)
);