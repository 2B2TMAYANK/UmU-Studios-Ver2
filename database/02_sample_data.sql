-- UmU Studios starting data: your writer account, one test reader, the genre list.
-- No novels, reviews or comments: you create those in the app.
-- Run in phpMyAdmin (Import tab) after 01_schema.sql.
USE umu_studios;

-- Logins:  writer  mayank@umu.local / umu12345    reader  reader@umu.local / reader12345
INSERT INTO users (name, handle, email, password_hash, role, bio) VALUES
('Mayank Tiwari', 'Mr_UmU', 'mayank@umu.local', '$2a$10$2iiaPW6Fv7dH7kct8ABkN.5XJ9QgkozDIkUIp0bA/sNpELh9IMc2a', 'WRITER', NULL),
('Test Reader', 'test_reader', 'reader@umu.local', '$2a$10$yFAnHbDInj.cK5VVaztMWuAviFoMh.44Ft1q.upHPDtZ5tSYi5sMi', 'READER', NULL);

INSERT INTO genres (name) VALUES
('Fantasy'),('Sci-fi'),('Romance'),('Action'),('Horror'),('History'),('Comedy'),('Mystery'),('Slice of life');
