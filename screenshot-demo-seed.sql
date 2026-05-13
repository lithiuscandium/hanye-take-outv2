USE hanye_take_out;

START TRANSACTION;

DELETE FROM dispatch_track_point WHERE order_id BETWEEN 93000 AND 93100;
DELETE FROM dispatch_task WHERE order_id BETWEEN 93000 AND 93100;
DELETE FROM order_detail WHERE order_id BETWEEN 93000 AND 93100;
DELETE FROM orders WHERE id BETWEEN 93000 AND 93100;
DELETE FROM cart WHERE user_id BETWEEN 9100 AND 9199;
DELETE FROM address_book WHERE id BETWEEN 9100 AND 9199 OR user_id BETWEEN 9100 AND 9199;
DELETE FROM `user` WHERE id BETWEEN 9100 AND 9199;
DELETE FROM rider WHERE id BETWEEN 9200 AND 9299;
DELETE FROM setmeal_dish WHERE setmeal_id BETWEEN 9200 AND 9299 OR dish_id BETWEEN 9100 AND 9199;
DELETE FROM dish_flavor WHERE dish_id BETWEEN 9100 AND 9199;
DELETE FROM setmeal WHERE id BETWEEN 9200 AND 9299;
DELETE FROM dish WHERE id BETWEEN 9100 AND 9199;
DELETE FROM category WHERE id BETWEEN 9100 AND 9199;

INSERT INTO category (id, name, type, sort, status, create_user, update_user, create_time, update_time) VALUES
(9101, '热销套餐', 1, 1, 1, 6, 6, NOW(), NOW()),
(9102, '校园主食', 1, 2, 1, 6, 6, NOW(), NOW()),
(9103, '饮品小食', 1, 3, 1, 6, 6, NOW(), NOW()),
(9104, '截图套餐', 2, 21, 1, 6, 6, NOW(), NOW());

INSERT INTO dish (id, name, pic, detail, price, status, category_id, create_user, update_user, create_time, update_time) VALUES
(9101, '招牌鸡腿饭', '/static/images/swp1.png', '现烤鸡腿配青菜和米饭，适合午晚餐截图展示', 26.00, 1, 9101, 6, 6, NOW(), NOW()),
(9102, '黑椒牛肉饭', '/static/images/swp2.png', '黑椒牛肉、煎蛋和时蔬组合', 32.00, 1, 9101, 6, 6, NOW(), NOW()),
(9103, '番茄肥牛面', '/static/images/swp3.png', '酸甜番茄汤底，肥牛分量充足', 29.00, 1, 9102, 6, 6, NOW(), NOW()),
(9104, '香辣鸡排饭', '/static/images/swp1.png', '香辣鸡排搭配玉米和卤蛋', 24.00, 1, 9102, 6, 6, NOW(), NOW()),
(9105, '柠檬冰茶', '/static/images/swp2.png', '清爽解腻，适合套餐搭配', 8.00, 1, 9103, 6, 6, NOW(), NOW()),
(9106, '红豆双皮奶', '/static/images/swp3.png', '饭后甜品，红豆绵密', 12.00, 1, 9103, 6, 6, NOW(), NOW());

INSERT INTO dish_flavor (name, list, dish_id) VALUES
('辣度', '["不辣","微辣","中辣"]', 9102),
('主食份量', '["标准","加饭"]', 9102),
('温度', '["常温","少冰","正常冰"]', 9105);

INSERT INTO setmeal (id, name, pic, detail, price, status, category_id, create_user, update_user, create_time, update_time) VALUES
(9201, '午间能量套餐', '/static/images/swp1.png', '招牌鸡腿饭 + 柠檬冰茶，适合订单确认页展示', 36.00, 1, 9104, 6, 6, NOW(), NOW()),
(9202, '双人学习套餐', '/static/images/swp2.png', '黑椒牛肉饭 + 番茄肥牛面 + 双皮奶', 68.00, 1, 9104, 6, 6, NOW(), NOW());

INSERT INTO setmeal_dish (name, price, copies, dish_id, setmeal_id) VALUES
('招牌鸡腿饭', 26.00, 1, 9101, 9201),
('柠檬冰茶', 8.00, 1, 9105, 9201),
('黑椒牛肉饭', 32.00, 1, 9102, 9202),
('番茄肥牛面', 29.00, 1, 9103, 9202),
('红豆双皮奶', 12.00, 1, 9106, 9202);

INSERT INTO `user` (id, name, openid, phone, gender, id_number, pic, create_time, password) VALUES
(9101, '截图用户小寒', 'h5_demo_user_9101', '18100005001', 1, NULL, '/static/images/user_default.png', CURDATE() - INTERVAL 2 DAY + INTERVAL 9 HOUR, SHA2('123456', 256)),
(9102, '南区同学陈晨', 'h5_demo_user_9102', '18100005003', 0, NULL, '/static/images/user_default.png', CURDATE() - INTERVAL 5 DAY + INTERVAL 11 HOUR, SHA2('123456', 256)),
(9103, '北区同学林舟', 'h5_demo_user_9103', '18100005004', 1, NULL, '/static/images/user_default.png', CURDATE() - INTERVAL 1 DAY + INTERVAL 15 HOUR, SHA2('123456', 256)),
(9104, '东区同学许诺', 'h5_demo_user_9104', '18100005005', 0, NULL, '/static/images/user_default.png', CURDATE() - INTERVAL 6 DAY + INTERVAL 12 HOUR, SHA2('123456', 256));

INSERT INTO rider (id, name, phone, status, max_load, speed_mps, current_node_id, create_time, update_time, wx_openid, bind_code, password) VALUES
(9201, '截图骑手阿澈', '18100005002', 1, 3, 4.80, 7, NOW(), NOW(), 'h5_demo_rider_9201', 'RIDER9201', SHA2('123456', 256)),
(9202, '截图骑手小南', '18100005006', 1, 2, 4.20, 5, NOW(), NOW(), 'h5_demo_rider_9202', 'RIDER9202', SHA2('123456', 256)),
(9203, '截图骑手阿北', '18100005007', 1, 2, 3.90, 10, NOW(), NOW(), 'h5_demo_rider_9203', 'RIDER9203', SHA2('123456', 256)),
(9204, '截图骑手休息中', '18100005008', 0, 2, 4.00, 11, NOW(), NOW(), 'h5_demo_rider_9204', 'RIDER9204', SHA2('123456', 256));

INSERT INTO address_book
(id, user_id, consignee, gender, phone, province_code, province_name, city_code, city_name, district_code, district_name, detail, label, is_default, campus_node_id, is_public) VALUES
(9101, 9101, '截图用户小寒', 1, '18100005001', '440000', '广东省', '440100', '广州市', '440106', '番禺区', '南区1号宿舍 3栋 506', '学校', 1, 2, 0),
(9102, 9102, '陈晨', 0, '18100005003', '440000', '广东省', '440100', '广州市', '440106', '番禺区', '北区1号宿舍 2栋 301', '学校', 1, 4, 0),
(9103, 9103, '林舟', 1, '18100005004', '440000', '广东省', '440100', '广州市', '440106', '番禺区', '东区生活区 快递柜旁', '学校', 1, 12, 0),
(9104, 9104, '许诺', 0, '18100005005', '440000', '广东省', '440100', '广州市', '440106', '番禺区', '北区2号宿舍 A座 608', '学校', 1, 11, 0);

INSERT INTO cart (id, name, pic, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time) VALUES
(9101, '招牌鸡腿饭', '/static/images/swp1.png', 9101, 9101, NULL, '普通', 2, 26.00, NOW()),
(9102, '柠檬冰茶', '/static/images/swp2.png', 9101, 9105, NULL, '少冰', 1, 8.00, NOW()),
(9103, '午间能量套餐', '/static/images/swp1.png', 9101, NULL, 9201, NULL, 1, 36.00, NOW());

INSERT INTO orders
(id, number, status, user_id, address_book_id, order_time, checkout_time, pay_method, pay_status, amount, remark, phone, address, user_name, consignee, cancel_reason, rejection_reason, cancel_time, estimated_delivery_time, delivery_status, delivery_time, pack_amount, tableware_number, tableware_status) VALUES
(93001, 'HY202605050001', 2, 9102, 9102, CURDATE() + INTERVAL 9 HOUR + INTERVAL 8 MINUTE, CURDATE() + INTERVAL 9 HOUR + INTERVAL 9 MINUTE, 1, 1, 42.00, '少油少盐，送到宿舍门口', '18100005003', '北区1号宿舍 2栋 301', '南区同学陈晨', '陈晨', NULL, NULL, NULL, CURDATE() + INTERVAL 10 HOUR, 1, NULL, 2, 0, 1),
(93002, 'HY202605050002', 3, 9103, 9103, CURDATE() + INTERVAL 9 HOUR + INTERVAL 15 MINUTE, CURDATE() + INTERVAL 9 HOUR + INTERVAL 16 MINUTE, 1, 1, 69.00, '麻烦带两套餐具', '18100005004', '东区生活区 快递柜旁', '北区同学林舟', '林舟', NULL, NULL, NULL, CURDATE() + INTERVAL 10 HOUR + INTERVAL 10 MINUTE, 1, NULL, 3, 2, 0),
(93003, 'HY202605050003', 4, 9101, 9101, NOW() - INTERVAL 18 MINUTE, NOW() - INTERVAL 17 MINUTE, 1, 1, 106.00, '放宿管处，到了电话联系', '18100005001', '南区1号宿舍 3栋 506', '截图用户小寒', '截图用户小寒', NULL, NULL, NULL, NOW() + INTERVAL 35 MINUTE, 1, NULL, 4, 0, 1),
(93004, 'HY202605050004', 5, 9101, 9101, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 2 MINUTE, 1, 1, 74.00, '米饭多一点', '18100005001', '南区1号宿舍 3栋 506', '截图用户小寒', '截图用户小寒', NULL, NULL, NULL, CURDATE() - INTERVAL 1 DAY + INTERVAL 13 HOUR, 1, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 45 MINUTE, 3, 1, 0),
(93005, 'HY202605050005', 6, 9103, 9103, CURDATE() + INTERVAL 8 HOUR + INTERVAL 30 MINUTE, NULL, 1, 2, 32.00, '临时改课取消', '18100005004', '东区生活区 快递柜旁', '北区同学林舟', '林舟', '客户电话取消', NULL, CURDATE() + INTERVAL 8 HOUR + INTERVAL 45 MINUTE, CURDATE() + INTERVAL 9 HOUR + INTERVAL 30 MINUTE, 1, NULL, 1, -1, 0),
(93006, 'HY202605050006', 1, 9104, 9104, CURDATE() + INTERVAL 10 HOUR + INTERVAL 5 MINUTE, NULL, 1, 0, 38.00, '待支付演示订单', '18100005005', '北区2号宿舍 A座 608', '东区同学许诺', '许诺', NULL, NULL, NULL, CURDATE() + INTERVAL 11 HOUR, 1, NULL, 2, 0, 1),
(93007, 'HY202605050007', 2, 9101, 9101, CURDATE() + INTERVAL 10 HOUR + INTERVAL 20 MINUTE, CURDATE() + INTERVAL 10 HOUR + INTERVAL 21 MINUTE, 1, 1, 58.00, '请尽快送达', '18100005001', '南区1号宿舍 3栋 506', '截图用户小寒', '截图用户小寒', NULL, NULL, NULL, CURDATE() + INTERVAL 11 HOUR + INTERVAL 10 MINUTE, 1, NULL, 2, 0, 1),
(93008, 'HY202605050008', 5, 9102, 9102, CURDATE() - INTERVAL 2 DAY + INTERVAL 18 HOUR, CURDATE() - INTERVAL 2 DAY + INTERVAL 18 HOUR + INTERVAL 1 MINUTE, 1, 1, 96.00, '运营统计演示', '18100005003', '北区1号宿舍 2栋 301', '南区同学陈晨', '陈晨', NULL, NULL, NULL, CURDATE() - INTERVAL 2 DAY + INTERVAL 19 HOUR, 1, CURDATE() - INTERVAL 2 DAY + INTERVAL 18 HOUR + INTERVAL 38 MINUTE, 4, 0, 1),
(93009, 'HY202605050009', 5, 9104, 9104, CURDATE() - INTERVAL 3 DAY + INTERVAL 11 HOUR, CURDATE() - INTERVAL 3 DAY + INTERVAL 11 HOUR + INTERVAL 2 MINUTE, 1, 1, 52.00, '运营统计演示', '18100005005', '北区2号宿舍 A座 608', '东区同学许诺', '许诺', NULL, NULL, NULL, CURDATE() - INTERVAL 3 DAY + INTERVAL 12 HOUR, 1, CURDATE() - INTERVAL 3 DAY + INTERVAL 11 HOUR + INTERVAL 41 MINUTE, 2, 0, 1),
(93010, 'HY202605050010', 5, 9103, 9103, CURDATE() - INTERVAL 4 DAY + INTERVAL 13 HOUR, CURDATE() - INTERVAL 4 DAY + INTERVAL 13 HOUR + INTERVAL 1 MINUTE, 1, 1, 68.00, '运营统计演示', '18100005004', '东区生活区 快递柜旁', '北区同学林舟', '林舟', NULL, NULL, NULL, CURDATE() - INTERVAL 4 DAY + INTERVAL 14 HOUR, 1, CURDATE() - INTERVAL 4 DAY + INTERVAL 13 HOUR + INTERVAL 52 MINUTE, 3, 0, 1),
(93011, 'HY202605050011', 5, 9101, 9101, CURDATE() - INTERVAL 5 DAY + INTERVAL 17 HOUR, CURDATE() - INTERVAL 5 DAY + INTERVAL 17 HOUR + INTERVAL 2 MINUTE, 1, 1, 84.00, '运营统计演示', '18100005001', '南区1号宿舍 3栋 506', '截图用户小寒', '截图用户小寒', NULL, NULL, NULL, CURDATE() - INTERVAL 5 DAY + INTERVAL 18 HOUR, 1, CURDATE() - INTERVAL 5 DAY + INTERVAL 17 HOUR + INTERVAL 48 MINUTE, 4, 0, 1),
(93012, 'HY202605050012', 5, 9102, 9102, CURDATE() - INTERVAL 6 DAY + INTERVAL 12 HOUR, CURDATE() - INTERVAL 6 DAY + INTERVAL 12 HOUR + INTERVAL 2 MINUTE, 1, 1, 44.00, '运营统计演示', '18100005003', '北区1号宿舍 2栋 301', '南区同学陈晨', '陈晨', NULL, NULL, NULL, CURDATE() - INTERVAL 6 DAY + INTERVAL 13 HOUR, 1, CURDATE() - INTERVAL 6 DAY + INTERVAL 12 HOUR + INTERVAL 35 MINUTE, 2, 0, 1),
(93013, 'HY202605050013', 5, 9104, 9104, CURDATE() - INTERVAL 7 DAY + INTERVAL 19 HOUR, CURDATE() - INTERVAL 7 DAY + INTERVAL 19 HOUR + INTERVAL 1 MINUTE, 1, 1, 118.00, '近7日统计边界订单', '18100005005', '北区2号宿舍 A座 608', '东区同学许诺', '许诺', NULL, NULL, NULL, CURDATE() - INTERVAL 7 DAY + INTERVAL 20 HOUR, 1, CURDATE() - INTERVAL 7 DAY + INTERVAL 19 HOUR + INTERVAL 55 MINUTE, 5, 0, 1),
(93014, 'HY202605050014', 2, 9104, 9104, CURDATE() + INTERVAL 11 HOUR + INTERVAL 2 MINUTE, CURDATE() + INTERVAL 11 HOUR + INTERVAL 3 MINUTE, 1, 1, 88.00, '后台待接单列表补充', '18100005005', '北区2号宿舍 A座 608', '东区同学许诺', '许诺', NULL, NULL, NULL, CURDATE() + INTERVAL 12 HOUR, 1, NULL, 3, 0, 1);

INSERT INTO order_detail (name, pic, order_id, dish_id, setmeal_id, dish_flavor, number, amount) VALUES
('招牌鸡腿饭', '/static/images/swp1.png', 93001, 9101, NULL, '普通', 1, 26.00),
('柠檬冰茶', '/static/images/swp2.png', 93001, 9105, NULL, '少冰', 1, 8.00),
('双人学习套餐', '/static/images/swp2.png', 93002, NULL, 9202, NULL, 1, 68.00),
('招牌鸡腿饭', '/static/images/swp1.png', 93003, 9101, NULL, '普通', 2, 26.00),
('柠檬冰茶', '/static/images/swp2.png', 93003, 9105, NULL, '少冰', 1, 8.00),
('午间能量套餐', '/static/images/swp1.png', 93003, NULL, 9201, NULL, 1, 36.00),
('黑椒牛肉饭', '/static/images/swp2.png', 93004, 9102, NULL, '微辣,标准', 2, 32.00),
('红豆双皮奶', '/static/images/swp3.png', 93004, 9106, NULL, NULL, 1, 12.00),
('黑椒牛肉饭', '/static/images/swp2.png', 93005, 9102, NULL, '不辣,标准', 1, 32.00),
('番茄肥牛面', '/static/images/swp3.png', 93006, 9103, NULL, NULL, 1, 29.00),
('午间能量套餐', '/static/images/swp1.png', 93007, NULL, 9201, NULL, 1, 36.00),
('柠檬冰茶', '/static/images/swp2.png', 93007, 9105, NULL, '常温', 2, 8.00),
('招牌鸡腿饭', '/static/images/swp1.png', 93008, 9101, NULL, '普通', 2, 26.00),
('黑椒牛肉饭', '/static/images/swp2.png', 93008, 9102, NULL, '微辣,加饭', 1, 32.00),
('香辣鸡排饭', '/static/images/swp1.png', 93009, 9104, NULL, '普通', 2, 24.00),
('红豆双皮奶', '/static/images/swp3.png', 93009, 9106, NULL, NULL, 1, 12.00),
('双人学习套餐', '/static/images/swp2.png', 93010, NULL, 9202, NULL, 1, 68.00),
('招牌鸡腿饭', '/static/images/swp1.png', 93011, 9101, NULL, '普通', 3, 26.00),
('柠檬冰茶', '/static/images/swp2.png', 93011, 9105, NULL, '少冰', 2, 8.00),
('番茄肥牛面', '/static/images/swp3.png', 93012, 9103, NULL, NULL, 1, 29.00),
('柠檬冰茶', '/static/images/swp2.png', 93012, 9105, NULL, '正常冰', 1, 8.00),
('双人学习套餐', '/static/images/swp2.png', 93013, NULL, 9202, NULL, 1, 68.00),
('黑椒牛肉饭', '/static/images/swp2.png', 93013, 9102, NULL, '微辣,标准', 1, 32.00),
('红豆双皮奶', '/static/images/swp3.png', 93013, 9106, NULL, NULL, 1, 12.00),
('招牌鸡腿饭', '/static/images/swp1.png', 93014, 9101, NULL, '普通', 2, 26.00),
('红豆双皮奶', '/static/images/swp3.png', 93014, 9106, NULL, NULL, 2, 12.00);

INSERT INTO dispatch_task
(order_id, rider_id, shop_node_id, dropoff_node_id, status, assign_score, eta_sec, route_node_ids, progress_index, assign_time, update_time) VALUES
(93001, 9202, 1, 4, 0, 145.00, 255, '[1,6,4]', 0, NOW() - INTERVAL 10 MINUTE, NOW() - INTERVAL 10 MINUTE),
(93002, 9201, 1, 12, 0, 158.00, 286, '[1,5,7,8,12]', 0, NOW() - INTERVAL 8 MINUTE, NOW() - INTERVAL 8 MINUTE),
(93003, 9201, 1, 2, 1, 126.00, 220, '[1,5,2]', 1, NOW() - INTERVAL 18 MINUTE, NOW() - INTERVAL 3 MINUTE),
(93004, 9203, 1, 2, 2, 132.00, 228, '[1,5,2]', 2, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 4 MINUTE, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 42 MINUTE),
(93005, 9202, 1, 12, 3, 160.00, 286, '[1,5,7,8,12]', 0, NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 90 MINUTE),
(93007, 9203, 1, 2, 0, 136.00, 230, '[1,5,2]', 0, NOW() - INTERVAL 6 MINUTE, NOW() - INTERVAL 6 MINUTE),
(93014, 9202, 1, 11, 0, 170.00, 266, '[1,5,7,11]', 0, NOW() - INTERVAL 4 MINUTE, NOW() - INTERVAL 4 MINUTE);

INSERT INTO dispatch_track_point (order_id, rider_id, node_id, report_time, create_time) VALUES
(93003, 9201, 1, NOW() - INTERVAL 18 MINUTE, NOW() - INTERVAL 18 MINUTE),
(93003, 9201, 5, NOW() - INTERVAL 10 MINUTE, NOW() - INTERVAL 10 MINUTE),
(93003, 9201, 2, NOW() - INTERVAL 1 MINUTE, NOW() - INTERVAL 1 MINUTE),
(93004, 9203, 1, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 5 MINUTE, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 5 MINUTE),
(93004, 9203, 5, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 22 MINUTE, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 22 MINUTE),
(93004, 9203, 2, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 43 MINUTE, CURDATE() - INTERVAL 1 DAY + INTERVAL 12 HOUR + INTERVAL 43 MINUTE);

UPDATE rider SET current_node_id = 2 WHERE id = 9201;
UPDATE rider SET current_node_id = 5 WHERE id = 9202;
UPDATE rider SET current_node_id = 10 WHERE id = 9203;
UPDATE employee SET password = MD5('123456'), status = 1 WHERE account = 'cyh';

COMMIT;
