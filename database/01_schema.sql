-- UmU Studios database: tables only.
-- Run in phpMyAdmin: Import tab, choose this file, click Import.
-- Warning: this drops and recreates the umu_studios database.

DROP DATABASE IF EXISTS umu_studios;
CREATE DATABASE umu_studios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE umu_studios;

CREATE TABLE users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(60)  NOT NULL,
  handle        VARCHAR(40)  NOT NULL UNIQUE,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role          ENUM('READER','WRITER') NOT NULL DEFAULT 'READER',
  bio           VARCHAR(200) NULL,
  avatar_url    VARCHAR(255) NULL,
  joined_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE genres (
  id   INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(40) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE stories (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  author_id  BIGINT NOT NULL,
  title      VARCHAR(150) NOT NULL,
  type       ENUM('ORIGINAL','FANFIC') NOT NULL DEFAULT 'ORIGINAL',
  fandom     VARCHAR(120) NULL,
  synopsis   TEXT NOT NULL,
  cover_url  VARCHAR(255) NULL,
  views      BIGINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_story_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE story_genres (
  story_id BIGINT NOT NULL,
  genre_id INT    NOT NULL,
  PRIMARY KEY (story_id, genre_id),
  CONSTRAINT fk_sg_story FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE,
  CONSTRAINT fk_sg_genre FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE chapters (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  story_id     BIGINT NOT NULL,
  number       INT NOT NULL,
  title        VARCHAR(150) NOT NULL,
  body         LONGTEXT NOT NULL,
  status       ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
  published_at DATETIME NULL,
  updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_chapter_number (story_id, number),
  CONSTRAINT fk_chapter_story FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reviews (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  story_id   BIGINT NOT NULL,
  user_id    BIGINT NOT NULL,
  rating     TINYINT NULL,
  text       VARCHAR(1000) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_review (story_id, user_id),
  CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5),
  CONSTRAINT fk_review_story FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE,
  CONSTRAINT fk_review_user  FOREIGN KEY (user_id)  REFERENCES users(id)   ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE comments (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  chapter_id BIGINT NOT NULL,
  user_id    BIGINT NOT NULL,
  body       VARCHAR(1000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_comment_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_user    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE library (
  user_id           BIGINT NOT NULL,
  story_id          BIGINT NOT NULL,
  last_read_chapter INT NOT NULL DEFAULT 0,
  added_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, story_id),
  CONSTRAINT fk_lib_user  FOREIGN KEY (user_id)  REFERENCES users(id)   ON DELETE CASCADE,
  CONSTRAINT fk_lib_story FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notifications (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  story_id   BIGINT NOT NULL,
  chapter_id BIGINT NOT NULL,
  is_read    BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_note_user    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE,
  CONSTRAINT fk_note_story   FOREIGN KEY (story_id)   REFERENCES stories(id)  ON DELETE CASCADE,
  CONSTRAINT fk_note_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
) ENGINE=InnoDB;
