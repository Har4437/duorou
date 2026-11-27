CREATE TABLE IF NOT EXISTS recipes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  openid VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(20) NOT NULL,
  prep_minutes SMALLINT NULL,
  ingredients TEXT NOT NULL,
  steps TEXT NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  tags_json TEXT NOT NULL,
  cover_file_id VARCHAR(1024) NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'active',
  revision INT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_recipes_owner_status_updated (openid, status, updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE recipes
  MODIFY openid VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL;

CREATE TABLE IF NOT EXISTS daily_menus (
  id BIGINT NOT NULL AUTO_INCREMENT,
  openid VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  menu_date DATE NOT NULL,
  meal_type VARCHAR(12) NOT NULL,
  items_json LONGTEXT NOT NULL,
  revision INT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_daily_menu_owner_date_meal (openid, menu_date, meal_type),
  KEY idx_daily_menus_owner_date (openid, menu_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE daily_menus
  MODIFY openid VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL;
