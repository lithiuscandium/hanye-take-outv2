USE hanye_take_out;

SET @stmt = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'user'
          AND COLUMN_NAME = 'password'
    ),
    'SELECT 1',
    'ALTER TABLE user ADD COLUMN password VARCHAR(128) NULL COMMENT ''H5登录密码(SHA-256)'''
);
PREPARE s_u1 FROM @stmt;
EXECUTE s_u1;
DEALLOCATE PREPARE s_u1;

SET @stmt = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'rider'
          AND COLUMN_NAME = 'password'
    ),
    'SELECT 1',
    'ALTER TABLE rider ADD COLUMN password VARCHAR(128) NULL COMMENT ''H5登录密码(SHA-256)'''
);
PREPARE s_r1 FROM @stmt;
EXECUTE s_r1;
DEALLOCATE PREPARE s_r1;

UPDATE user
SET password = SHA2('123456', 256)
WHERE (password IS NULL OR password = '')
  AND phone IS NOT NULL
  AND phone <> '';

UPDATE rider
SET password = IF(bind_code IS NULL OR bind_code = '', SHA2('123456', 256), SHA2(bind_code, 256))
WHERE password IS NULL OR password = '';
