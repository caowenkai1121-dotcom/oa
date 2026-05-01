-- =============================================
-- 审批类型表
-- =============================================

USE `oa_system`;

-- 审批类型表
DROP TABLE IF EXISTS `oa_approval_type`;
CREATE TABLE `oa_approval_type` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '类型ID',
  `type_name` VARCHAR(50) NOT NULL COMMENT '类型名称',
  `type_code` VARCHAR(50) NOT NULL COMMENT '类型编码：LEAVE/OVERTIME/TRAVEL/EXPENSE',
  `icon` VARCHAR(100) COMMENT '图标class',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批类型表';

-- 初始数据
INSERT INTO `oa_approval_type` (`id`, `type_name`, `type_code`, `icon`, `sort`, `status`) VALUES
(1, '请假申请', 'LEAVE', 'Calendar', 1, 1),
(2, '加班申请', 'OVERTIME', 'Clock', 2, 1),
(3, '出差申请', 'TRAVEL', 'Location', 3, 1),
(4, '报销申请', 'EXPENSE', 'Money', 4, 1);

SELECT '审批类型表创建完成！' AS message;
