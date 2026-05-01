-- 检查数据库字符集
SHOW CREATE DATABASE oa_system;

-- 检查关键表的字符集
SHOW CREATE TABLE sys_user;
SHOW CREATE TABLE oa_schedule;
SHOW CREATE TABLE oa_file;
SHOW CREATE TABLE oa_leave_apply;

-- 如果字符集不是 utf8mb4，执行以下修改
-- ALTER DATABASE oa_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 修改表的字符集（如果需要）
-- ALTER TABLE sys_user CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- ALTER TABLE oa_schedule CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- ALTER TABLE oa_file CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- ALTER TABLE oa_leave_apply CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
