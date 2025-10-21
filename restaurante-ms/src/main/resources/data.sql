-- Solo se ejecuta si no hay usuarios en la tabla
INSERT INTO usuarios (nombre, apellido, username, password, rol, activo, fecha_creacion)
SELECT 'Admin', 'Sistema', 'admin', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ADMIN', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'admin');

-- Contraseña: admin123