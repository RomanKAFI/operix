-- Создаём базовые роли
INSERT INTO roles (name)
VALUES ('ADMIN'), ('USER')
    ON CONFLICT (name) DO NOTHING;

-- Создаём тестового админа
INSERT INTO users (email, password)
VALUES ('admin@operix.local', 'admin123')
    ON CONFLICT (email) DO NOTHING;

-- Назначаем админу роль ADMIN
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = 'admin@operix.local'
  AND r.name = 'ADMIN';
