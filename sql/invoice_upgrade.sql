-- =============================================
-- 发票管理模块升级脚本
-- 添加 OCR 识别所需字段
-- =============================================

USE `oa_system`;

-- 使用存储过程安全添加列
DELIMITER //

DROP PROCEDURE IF EXISTS add_column_if_not_exists //
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 发票代码
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='invoice_code') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `invoice_code` varchar(50) DEFAULT NULL COMMENT '发票代码' AFTER `invoice_no`;
    END IF;

    -- 税额
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='tax_amount') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `tax_amount` decimal(12,2) DEFAULT 0 COMMENT '税额' AFTER `amount`;
    END IF;

    -- 价税合计
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='total_amount') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `total_amount` decimal(12,2) DEFAULT 0 COMMENT '价税合计' AFTER `tax_amount`;
    END IF;

    -- 销方名称
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='seller_name') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `seller_name` varchar(200) DEFAULT NULL COMMENT '销方名称' AFTER `invoice_date`;
    END IF;

    -- 销方税号
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='seller_tax_no') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `seller_tax_no` varchar(50) DEFAULT NULL COMMENT '销方税号' AFTER `seller_name`;
    END IF;

    -- 销方地址电话
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='seller_address') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `seller_address` varchar(200) DEFAULT NULL COMMENT '销方地址电话' AFTER `seller_tax_no`;
    END IF;

    -- 销方开户行及账号
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='seller_bank') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `seller_bank` varchar(200) DEFAULT NULL COMMENT '销方开户行及账号' AFTER `seller_address`;
    END IF;

    -- 购方名称
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='buyer_name') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `buyer_name` varchar(200) DEFAULT NULL COMMENT '购方名称' AFTER `seller_bank`;
    END IF;

    -- 购方税号
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='buyer_tax_no') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `buyer_tax_no` varchar(50) DEFAULT NULL COMMENT '购方税号' AFTER `buyer_name`;
    END IF;

    -- 购方地址电话
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='buyer_address') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `buyer_address` varchar(200) DEFAULT NULL COMMENT '购方地址电话' AFTER `buyer_tax_no`;
    END IF;

    -- 购方开户行及账号
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='buyer_bank') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `buyer_bank` varchar(200) DEFAULT NULL COMMENT '购方开户行及账号' AFTER `buyer_address`;
    END IF;

    -- 校验码
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='check_code') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `check_code` varchar(50) DEFAULT NULL COMMENT '校验码' AFTER `buyer_bank`;
    END IF;

    -- 省份
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='province') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `province` varchar(50) DEFAULT NULL COMMENT '省份' AFTER `check_code`;
    END IF;

    -- 城市
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='city') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `city` varchar(50) DEFAULT NULL COMMENT '城市' AFTER `province`;
    END IF;

    -- 发票PDF文件路径
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='file_path') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `file_path` varchar(500) DEFAULT NULL COMMENT '发票PDF文件路径' AFTER `attachment`;
    END IF;

    -- OCR状态
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='ocr_status') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `ocr_status` tinyint(1) DEFAULT 0 COMMENT 'OCR状态：0未识别 1识别成功 2识别失败' AFTER `file_path`;
    END IF;

    -- OCR识别时间
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='ocr_time') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `ocr_time` datetime DEFAULT NULL COMMENT 'OCR识别时间' AFTER `ocr_status`;
    END IF;

    -- OCR错误信息
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='ocr_error') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `ocr_error` varchar(500) DEFAULT NULL COMMENT 'OCR错误信息' AFTER `ocr_time`;
    END IF;

    -- 上传人姓名
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='upload_by_name') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `upload_by_name` varchar(50) DEFAULT NULL COMMENT '上传人姓名' AFTER `upload_by`;
    END IF;

    -- 审核人姓名
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema='oa_system' AND table_name='oa_invoice' AND column_name='audit_by_name') THEN
        ALTER TABLE `oa_invoice` ADD COLUMN `audit_by_name` varchar(50) DEFAULT NULL COMMENT '审核人姓名' AFTER `audit_by`;
    END IF;

END //

DELIMITER ;

-- 执行存储过程
CALL add_column_if_not_exists();

-- 删除存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- 添加索引（忽略错误）
-- 使用存储过程安全添加索引
DELIMITER //

DROP PROCEDURE IF EXISTS add_index_if_not_exists //
CREATE PROCEDURE add_index_if_not_exists()
BEGIN
    -- 发票代码索引
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema='oa_system' AND table_name='oa_invoice' AND index_name='idx_invoice_code') THEN
        ALTER TABLE `oa_invoice` ADD INDEX `idx_invoice_code` (`invoice_code`);
    END IF;

    -- 销方税号索引
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema='oa_system' AND table_name='oa_invoice' AND index_name='idx_seller_tax_no') THEN
        ALTER TABLE `oa_invoice` ADD INDEX `idx_seller_tax_no` (`seller_tax_no`);
    END IF;

    -- 购方税号索引
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema='oa_system' AND table_name='oa_invoice' AND index_name='idx_buyer_tax_no') THEN
        ALTER TABLE `oa_invoice` ADD INDEX `idx_buyer_tax_no` (`buyer_tax_no`);
    END IF;

    -- 上传人索引
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema='oa_system' AND table_name='oa_invoice' AND index_name='idx_upload_by') THEN
        ALTER TABLE `oa_invoice` ADD INDEX `idx_upload_by` (`upload_by`);
    END IF;

END //

DELIMITER ;

CALL add_index_if_not_exists();
DROP PROCEDURE IF EXISTS add_index_if_not_exists;

-- 完成提示
SELECT '发票管理模块数据库升级完成！' AS message;
