

-- 插入分类数据
INSERT INTO category (name) VALUES 
('数码产品'),
('图书'),
('运动器材'),
('交通工具');

-- 插入用户数据 (密码: 123456, 不加密)
INSERT INTO user (password_hash, nickname, phone, email, role, avatar_url) VALUES 
('123456', '用户1', '13800138001', 'user1@example.com', 'USER', 'https://example.com/avatar/user1.jpg'),
('123456', '用户2', '13800138002', 'user2@example.com', 'USER', 'https://example.com/avatar/user2.jpg')
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  nickname = VALUES(nickname),
  email = VALUES(email),
  role = VALUES(role),
  avatar_url = VALUES(avatar_url);

-- 插入商品数据
INSERT INTO item (title, description, price, original_price, category_id, status, view_count, like_count, user_id) VALUES 
('全新 MacBook Pro 14寸', '2023款 MacBook Pro，M3芯片，16GB内存，512GB SSD', 15999.00, 17999.00, 1, 'APPROVED', 0, 0, 2),
('iPhone 15 Pro', '128GB，原色钛金属，99新', 7999.00, 8999.00, 1, 'APPROVED', 0, 0, 2),
('考研英语词汇书', '恋练有词，几乎全新，有少量笔记', 30.00, 69.00, 2, 'APPROVED', 0, 0, 1),
('篮球', '斯伯丁篮球，使用3个月，8成新', 80.00, 169.00, 3, 'APPROVED', 0, 0, 1),
('自行车', '捷安特公路车，2024年购买，95新', 2500.00, 3298.00, 4, 'APPROVED', 0, 0, 2),
('机械键盘', 'Cherry MX Red轴，RGB背光，几乎全新', 350.00, 599.00, 1, 'APPROVED', 0, 0, 1);







