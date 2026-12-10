CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    name VARCHAR(255),
    role ENUM('ROLE_USER','ROLE_ADMIN') NOT NULL
);

CREATE TABLE IF NOT EXISTS place_type (
    type_code INT PRIMARY KEY,
    type_name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS planner (
    planner_no BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    planner_startday DATE NOT NULL,
    planner_endday DATE NOT NULL,
    planner_title VARCHAR(255) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS today_plan (
    today_plan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    planner_no BIGINT NOT NULL,
    today_no INT NOT NULL,
    today_type INT,
    start_at DATETIME(6),
    end_at DATETIME(6),
    place_name VARCHAR(255),
    place_ref VARCHAR(255),
    memo TEXT,
    budget_amount INT,
    CONSTRAINT uk_today_plan_planner_day UNIQUE (planner_no, today_no),
    FOREIGN KEY (planner_no) REFERENCES planner(planner_no),
    FOREIGN KEY (today_type) REFERENCES place_type(type_code)
);
