-- ----------------------------
-- 订单状态流转记录表
-- ----------------------------
DROP TABLE IF EXISTS `order_status_log`;
CREATE TABLE `order_status_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `from_status` tinyint(1) NULL DEFAULT NULL COMMENT '原状态：0-待接单，1-待取件，2-配送中，3-已送达，4-待评价，5-已完成，6-已取消，7-纠纷中',
  `to_status` tinyint(1) NOT NULL COMMENT '新状态',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_type` tinyint(1) NULL DEFAULT NULL COMMENT '操作人类型：0-用户(发布者)，1-代取员，2-管理员',
  `operator_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作人名称(冗余字段，方便查看)',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注说明',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_log_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单状态流转记录表' ROW_FORMAT = Dynamic;

-- 初始订单状态流转记录
INSERT INTO `order_status_log` (`order_id`, `from_status`, `to_status`, `operator_id`, `operator_type`, `operator_name`, `remark`, `create_time`) VALUES
(1, NULL, 0, 1, 0, '张三', '用户发布订单', '2026-04-03 17:57:26'),
(2, NULL, 0, 2, 0, '李四', '用户发布订单', '2026-04-03 17:57:26'),
(2, 0, 1, 3, 1, '王五代取', '代取员接单', '2026-04-03 17:57:26'),
(3, NULL, 0, 1, 0, '张三', '用户发布订单', '2026-04-03 17:57:26'),
(3, 0, 1, 4, 1, '赵六代取', '代取员接单', '2026-04-03 17:57:26'),
(3, 1, 2, 4, 1, '赵六代取', '取件完成，开始配送', '2026-04-03 17:57:26'),
(4, NULL, 0, 2, 0, '李四', '用户发布订单', '2026-04-03 15:57:26'),
(4, 0, 1, 3, 1, '王五代取', '代取员接单', '2026-04-03 17:57:26'),
(4, 1, 2, 3, 1, '王五代取', '取件完成，开始配送', '2026-04-03 17:57:26'),
(4, 2, 3, 3, 1, '王五代取', '配送完成，已送达', '2026-04-03 17:57:26'),
(4, 3, 4, 2, 0, '李四', '用户确认收货', '2026-04-03 17:57:26'),
(4, 4, 5, 2, 0, '李四', '用户完成评价', '2026-04-03 17:57:26');
