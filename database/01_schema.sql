-- MySQL 8, utf8mb4. Select a NEW, empty demo database before running this file.
-- Derived from the Java entities and SQL mappings. No production DDL was supplied.
-- Run once. Existing table names are errors; do not continue on error.

CREATE TABLE parking_lot (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  park_uuid VARCHAR(64) UNIQUE,
  name VARCHAR(160) NOT NULL,
  park_type VARCHAR(64),
  province_name VARCHAR(80),
  city_name VARCHAR(80),
  area_name VARCHAR(80),
  address VARCHAR(300) NOT NULL,
  longitude DOUBLE,
  latitude DOUBLE,
  total INT NOT NULL,
  left_num INT NOT NULL,
  price DECIMAL(10,2),
  price_unit VARCHAR(32),
  price_desc VARCHAR(500),
  is_destine VARCHAR(16),
  reserve_price DECIMAL(10,2),
  region_id BIGINT,
  timezone_id VARCHAR(64),
  postcode VARCHAR(20),
  country VARCHAR(64),
  update_time DATETIME,
  park_status VARCHAR(32),
  payment VARCHAR(128),
  distance DOUBLE,
  dial VARCHAR(32),
  opening_times VARCHAR(160),
  height DOUBLE,
  CONSTRAINT chk_lot_spaces CHECK (total >= 0 AND left_num BETWEEN 0 AND total)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE parking (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parking_lot_id BIGINT NOT NULL,
  `time` DATETIME NOT NULL,
  capacity INT NOT NULL,
  INDEX idx_parking_lot_time (parking_lot_id, `time`),
  INDEX idx_parking_time (`time`),
  CONSTRAINT fk_parking_lot FOREIGN KEY (parking_lot_id) REFERENCES parking_lot(id),
  CONSTRAINT chk_parking_capacity CHECK (capacity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Repeated forecast runs may yield more than one row for the same lot and ds.
CREATE TABLE parking_prediction (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parking_lot_id BIGINT NOT NULL,
  ds DATETIME NOT NULL,
  yhat DOUBLE NOT NULL,
  yhat_lower DOUBLE NOT NULL,
  yhat_upper DOUBLE NOT NULL,
  probability DOUBLE NULL,
  UNIQUE INDEX idx_prediction_lot_ds (parking_lot_id, ds),
  CONSTRAINT fk_prediction_lot FOREIGN KEY (parking_lot_id) REFERENCES parking_lot(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE parking_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parking_lot_id BIGINT NOT NULL,
  license_plate VARCHAR(32),
  entry_time DATETIME NOT NULL,
  exit_time DATETIME,
  total_cost DECIMAL(12,2),
  payment_status TINYINT NOT NULL DEFAULT 0,
  last_update DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_record_lot_active (parking_lot_id, is_deleted),
  INDEX idx_record_active_entry (is_deleted, entry_time),
  CONSTRAINT fk_record_lot FOREIGN KEY (parking_lot_id) REFERENCES parking_lot(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `user` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE,
  sex INT,
  address VARCHAR(300),
  password VARCHAR(255) NOT NULL,
  phone VARCHAR(32),
  type INT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  phone VARCHAR(32),
  sex INT,
  create_time DATETIME(6),
  update_time DATETIME(6),
  create_user BIGINT,
  update_user BIGINT,
  is_deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  message TEXT NOT NULL,
  INDEX idx_feedback_user (user_id),
  CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES `user`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE announcement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  image_url TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE car_life_articles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  image_url TEXT,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_article_created (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_feature_icon (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  icon_path TEXT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
