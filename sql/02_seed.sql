BEGIN;
INSERT INTO departments(name, description) VALUES
('Первая линия', 'Приём обращений'),
('Сетевые инженеры', 'Wi-Fi и VPN'),
('Системные администраторы', 'Серверы и рабочие станции')
ON CONFLICT (name) DO NOTHING;
INSERT INTO categories(name, description, default_priority) VALUES
('Сеть', 'Wi-Fi, LAN, VPN', 'HIGH'),
('Программное обеспечение', 'Ошибки ПО', 'MEDIUM'),
('Оборудование', 'ПК и принтеры', 'MEDIUM'),
('Доступы', 'Учётные записи', 'HIGH')
ON CONFLICT (name) DO NOTHING;
INSERT INTO users(name,email,role,department_id) VALUES
('Анна Петрова','anna@example.org','CUSTOMER',NULL),
('Иван Соколов','ivan.support@example.org','SUPPORT_AGENT',(SELECT id FROM departments WHERE name='Первая линия')),
('Сергей Волков','sergey.net@example.org','SUPPORT_AGENT',(SELECT id FROM departments WHERE name='Сетевые инженеры')),
('Олег Админов','admin@example.org','ADMIN',(SELECT id FROM departments WHERE name='Системные администраторы'))
ON CONFLICT (email) DO NOTHING;
-- Начальная заявка создаётся SQL только при первом запуске seed.
INSERT INTO tickets(title,description,priority,customer_id,category_id)
SELECT 'Не работает Wi-Fi (SQL)', 'Интернет недоступен', 'HIGH', u.id, c.id
FROM users u CROSS JOIN categories c
WHERE u.email='anna@example.org' AND c.name='Сеть'
AND NOT EXISTS (SELECT 1 FROM tickets WHERE title='Не работает Wi-Fi (SQL)');
COMMIT;
