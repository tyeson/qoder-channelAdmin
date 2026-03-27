-- 默认管理员，密码为 admin123 的 BCrypt 加密
-- 先删除旧记录再插入，确保密码更新
DELETE FROM sys_user WHERE username = 'admin';
INSERT INTO sys_user (username, password, nickname, email, phone, status) 
VALUES ('admin', '$2a$10$mnBy0pVin6Wr68dbh.c0wOQluYx3gc1rNG0xsxW3fmXqRhkcjT2gq', '管理员', 'admin@example.com', '13800138000', 0);
