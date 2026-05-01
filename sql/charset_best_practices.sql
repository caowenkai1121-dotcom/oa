-- =============================================
-- OA 系统 SQL 脚本字符集规范
-- 创建时间：2026-04-02
-- 说明：执行任何 SQL 脚本必须遵循此规范，避免乱码
-- =============================================

-- =============================================
-- 一、执行 SQL 脚本的正确方式
-- =============================================

-- 方式1：命令行执行 SQL 文件（推荐）
-- 必须添加 --default-character-set=utf8mb4 参数
-- 示例：
-- docker exec mysql8 mysql -uroot -p123456 oa_system --default-character-set=utf8mb4 < script.sql

-- 方式2：命令行直接执行 SQL
-- 示例：
-- docker exec mysql8 mysql -uroot -p123456 oa_system --default-character-set=utf8mb4 -e "INSERT INTO ..."

-- 方式3：连接后执行
-- 示例：
-- docker exec -it mysql8 mysql -uroot -p123456 oa_system --default-character-set=utf8mb4
-- 然后执行：source /path/to/script.sql

-- =============================================
-- 二、错误示例（会导致乱码）
-- =============================================

-- 错误：缺少字符集参数
-- docker exec mysql8 mysql -uroot -p123456 oa_system < script.sql  -- 错误！

-- 错误：使用错误的字符集
-- docker exec mysql8 mysql -uroot -p123456 oa_system --default-character-set=latin1 < script.sql  -- 错误！

-- =============================================
-- 三、SQL 文件头部规范
-- =============================================

-- 每个 SQL 文件开头应包含以下声明：
/*
-- =============================================
-- 文件名：xxx.sql
-- 字符集：UTF-8
-- 数据库：oa_system
-- 创建时间：YYYY-MM-DD
-- 说明：xxx
-- =============================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET collation_connection = 'utf8mb4_unicode_ci';

USE `oa_system`;

-- 后续 SQL 语句...
*/

-- =============================================
-- 四、Java 应用连接规范
-- =============================================

-- JDBC URL 必须包含字符集参数：
-- jdbc:mysql://127.0.0.1:3306/oa_system?useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci

-- =============================================
-- 五、表创建规范
-- =============================================

-- 创建表时必须指定字符集：
/*
CREATE TABLE `example` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(100) NOT NULL COMMENT '名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='示例表';
*/

-- =============================================
-- 六、乱码修复方法
-- =============================================

-- 如果已经出现乱码，需要：
-- 1. 确定正确的原始数据
-- 2. 使用正确的字符集连接更新数据
-- 示例：
-- docker exec mysql8 mysql -uroot -p123456 oa_system --default-character-set=utf8mb4 -e "UPDATE table SET field = '正确中文' WHERE id = 1;"

-- =============================================
-- 七、验证字符集
-- =============================================

-- 查看数据库字符集设置
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';

-- 查看表的字符集
SELECT TABLE_NAME, TABLE_COLLATION
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'oa_system';

-- 查看列的字符集
SELECT TABLE_NAME, COLUMN_NAME, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'oa_system' AND CHARACTER_SET_NAME IS NOT NULL;

-- =============================================
-- 完成
-- =============================================
SELECT '字符集规范加载完成' AS message;
