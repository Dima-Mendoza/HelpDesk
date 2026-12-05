SELECT version();
SELECT current_database(), current_user;
SELECT * FROM departments;
SELECT * FROM users ORDER BY id;
SELECT * FROM categories ORDER BY id;
SELECT * FROM tickets ORDER BY id DESC;
SELECT * FROM ticket_comments ORDER BY ticket_id, id;
SELECT * FROM ticket_status_history ORDER BY ticket_id, id;
SELECT t.id, t.title, t.status, t.priority, customer.name AS customer,
       assignee.name AS assignee, c.name AS category
FROM tickets t
JOIN users customer ON customer.id = t.customer_id
LEFT JOIN users assignee ON assignee.id = t.assignee_id
LEFT JOIN categories c ON c.id = t.category_id
ORDER BY t.id;
SELECT status, COUNT(*) FROM tickets GROUP BY status ORDER BY status;
SELECT c.name, COUNT(t.id) AS ticket_count FROM categories c
LEFT JOIN tickets t ON t.category_id = c.id GROUP BY c.id, c.name ORDER BY ticket_count DESC;
SELECT u.name, COUNT(t.id) FILTER (WHERE t.status IN ('NEW','IN_PROGRESS')) AS active_tickets
FROM users u LEFT JOIN tickets t ON t.assignee_id = u.id
WHERE u.role = 'SUPPORT_AGENT' GROUP BY u.id,u.name ORDER BY active_tickets DESC;
