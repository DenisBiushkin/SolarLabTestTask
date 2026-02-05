drop table solarlab.birthday_person;

-- Схема
CREATE SCHEMA IF NOT EXISTS solarlab;

-- Таблица
CREATE TABLE solarlab.birthday_person (
      id BIGSERIAL PRIMARY KEY,
      first_name VARCHAR(70) NOT NULL,
      second_name VARCHAR(70) NOT NULL,
      birthdate DATE NOT NULL,
      phone VARCHAR(128),
      email VARCHAR(128),
      photo_path VARCHAR(128),
      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


--Эти данные не использовать,они неправильные!
--Тестовые данные (фото потом добавить)
INSERT INTO solarlab.birthday_person
(first_name, second_name, birthdate, phone, email, photo_path, created_at, updated_at)
VALUES
('Иван', 'Иванов', '1990-01-15', '+7 (912) 345-67-89', 'ivanov@example.com', '/photos/ivanov.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Мария', 'Петрова', '1985-02-20', '+7 (923) 456-78-90', 'petrova@example.com', '/photos/petrova.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Алексей', 'Сидоров',  '1992-03-10', '+7 (934) 567-89-01', 'sidorov@example.com', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Ольга', 'Смирнова',  '1988-04-05', '+7 (945) 678-90-12', 'smirnova@example.com', '/photos/smirnova.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Дмитрий', 'Кузнецов', '1995-05-25', NULL, 'kuznetsov@example.com', '/photos/kuznetsov.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Екатерина', 'Васильева', '1991-06-18', '+7 (967) 890-12-34', NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Людмила', 'Степанова',  '1991-04-17', NULL, 'stepanova@example.com', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Артем', 'Николаев', '1988-05-09', '+7 (967) 890-12-34', 'nikolaev@example.com', '/photos/nikolaev.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Елена', 'Орлова',  '1993-06-28', '+7 (978) 901-23-45', 'orlova@example.com', '/photos/orlova.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Игорь', 'Андреев', '1990-07-19', '+7 (989) 012-34-56', 'andreev@example.com', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Светлана', 'Макарова',  '1987-08-07', '+7 (990) 123-45-67', 'makarova@example.com', '/photos/makarova.jpg', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);