/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50723
 Source Host           : localhost:3306
 Source Schema         : campus_express_delivery

 Target Server Type    : MySQL
 Target Server Version : 50723
 File Encoding         : 65001

 Date: 06/04/2026 14:50:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `admin_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `admin_account` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '管理员账号',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`admin_id`) USING BTREE,
  UNIQUE INDEX `uk_admin_account`(`admin_account`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for authentication
-- ----------------------------
DROP TABLE IF EXISTS `authentication`;
CREATE TABLE `authentication`  (
  `auth_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '认证ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID，关联user表',
  `real_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '真实姓名',
  `id_card_front` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '身份证正面照',
  `id_card_back` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '身份证反面照',
  `student_card` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学生证照片',
  `card_type` tinyint(1) NULL DEFAULT NULL COMMENT '证件类型',
  `code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '证件号码',
  `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-通过，2-驳回',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审核备注（驳回原因）',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间（处理时间）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（提交时间）',
  PRIMARY KEY (`auth_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  CONSTRAINT `fk_auth_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '身份认证表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of authentication
-- ----------------------------
INSERT INTO `authentication` VALUES
  (1, 1, '张三', '/uploads/card/user001_front.jpg', '/uploads/card/user001_back.jpg', '/uploads/card/user001_student.jpg', 1, '2022010101', 1, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26'),
  (2, 2, '李四', '/uploads/card/user002_front.jpg', '/uploads/card/user002_back.jpg', '/uploads/card/user002_student.jpg', 1, '2022010102', 1, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26'),
  (3, 3, '王五', '/uploads/card/courier001_front.jpg', '/uploads/card/courier001_back.jpg', '/uploads/card/courier001_student.jpg', 1, '2022010103', 1, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26'),
  (4, 4, '赵六', '/uploads/card/courier002_front.jpg', '/uploads/card/courier002_back.jpg', '/uploads/card/courier002_student.jpg', 1, '2022010104', 1, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for chat_record
-- ----------------------------
DROP TABLE IF EXISTS `chat_record`;
CREATE TABLE `chat_record`  (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `sender_id` bigint(20) NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收者ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '消息内容',
  `msg_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '消息类型：0-文字，1-图片，2-位置',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_sender_id`(`sender_id`) USING BTREE,
  INDEX `idx_receiver_id`(`receiver_id`) USING BTREE,
  INDEX `idx_is_read`(`is_read`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_chat_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_record
-- ----------------------------
INSERT INTO `chat_record` VALUES (1, 2, 3, 2, '您好，我已经接单了，预计30分钟后去取件', 0, 1, '2026-04-03 17:57:26');
INSERT INTO `chat_record` VALUES (2, 2, 2, 3, '好的，麻烦你了', 0, 1, '2026-04-03 17:57:26');
INSERT INTO `chat_record` VALUES (3, 3, 4, 1, '同学，我已经取到快递了，正在配送', 0, 0, '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for dispute
-- ----------------------------
DROP TABLE IF EXISTS `dispute`;
CREATE TABLE `dispute`  (
  `dispute_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '纠纷ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID（申诉方）',
  `respondent_id` bigint(20) NOT NULL COMMENT '被申请人ID（被申诉方）',
  `dispute_type` tinyint(1) NOT NULL COMMENT '纠纷类型：1-物品损坏，2-报酬争议，3-未收到货，4-其他',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '申诉理由（详细说明）',
  `evidence` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '证据材料（图片URL，多个用逗号分隔）',
  `result` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理结果',
  `responsible_party` tinyint(1) NULL DEFAULT NULL COMMENT '责任方：0-申请人，1-被申请人，2-双方',
  `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '处理状态：0-待处理，1-已处理',
  `admin_id` bigint(20) NULL DEFAULT NULL COMMENT '处理人ID（关联管理员表）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `handle_time` datetime NULL DEFAULT NULL COMMENT '处理时间（仲裁时间）',
  PRIMARY KEY (`dispute_id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id`) USING BTREE,
  INDEX `idx_applicant_id`(`applicant_id`) USING BTREE,
  INDEX `idx_respondent_id`(`respondent_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_admin_id`(`admin_id`) USING BTREE,
  CONSTRAINT `fk_dispute_admin` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`admin_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_dispute_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_dispute_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_dispute_respondent` FOREIGN KEY (`respondent_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '纠纷信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dispute
-- ----------------------------

-- ----------------------------
-- Table structure for earning
-- ----------------------------
DROP TABLE IF EXISTS `earning`;
CREATE TABLE `earning`  (
  `earning_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收益ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `courier_id` bigint(20) NOT NULL COMMENT '代取人ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '收益金额',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（订单结算时间）',
  PRIMARY KEY (`earning_id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id`) USING BTREE,
  INDEX `idx_courier_id`(`courier_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_earning_courier` FOREIGN KEY (`courier_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_earning_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收益信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of earning
-- ----------------------------
INSERT INTO `earning` VALUES (1, 4, 3, 4.00, '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for evaluation
-- ----------------------------
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation`  (
  `evaluation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `evaluator_id` bigint(20) NOT NULL COMMENT '评价人ID（打分方）',
  `evaluatee_id` bigint(20) NOT NULL COMMENT '被评价人ID（被打分方）',
  `star_rating` tinyint(1) NOT NULL COMMENT '星级评分：1-5星',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价内容',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价标签，JSON格式（如：[\"配送及时\",\"态度好\"]）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（评价时间）',
  PRIMARY KEY (`evaluation_id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id`) USING BTREE,
  INDEX `idx_evaluator_id`(`evaluator_id`) USING BTREE,
  INDEX `idx_evaluatee_id`(`evaluatee_id`) USING BTREE,
  INDEX `idx_star_rating`(`star_rating`) USING BTREE,
  CONSTRAINT `fk_eval_evaluatee` FOREIGN KEY (`evaluatee_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_eval_evaluator` FOREIGN KEY (`evaluator_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_eval_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评价信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation
-- ----------------------------
INSERT INTO `evaluation` VALUES (1, 4, 2, 3, 5, '配送很及时，态度很好！', '[\"配送及时\",\"态度好\"]', '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for order_info
-- ----------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info`  (
  `order_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `publisher_id` bigint(20) NOT NULL COMMENT '发布者ID（关联用户表）',
  `courier_id` bigint(20) NULL DEFAULT NULL COMMENT '代取人ID（关联用户表，待接单时为空）',
  `order_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '订单状态：0-待接单，1-待取件，2-配送中，3-已送达，4-待评价，5-已完成，6-已取消，7-纠纷中',
  `pickup_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '取件地址',
  `delivery_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '送达地址（配送目的地）',
  `package_count` int(11) NOT NULL DEFAULT 1 COMMENT '包裹数量',
  `pickup_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '取件码',
  `reward_amount` decimal(10, 2) NOT NULL COMMENT '报酬金额',
  `expect_time` datetime NULL DEFAULT NULL COMMENT '期望送达时间（用户要求的送达时间）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `pickup_voucher` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '取件凭证照片URL',
  `delivery_voucher` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '送达凭证照片URL',
  `accept_time` datetime NULL DEFAULT NULL COMMENT '接单时间',
  `pickup_time` datetime NULL DEFAULT NULL COMMENT '取件时间',
  `delivery_time` datetime NULL DEFAULT NULL COMMENT '送达时间',
  `confirm_time` datetime NULL DEFAULT NULL COMMENT '确认收货时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（下单时间）',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`) USING BTREE,
  INDEX `idx_publisher_id`(`publisher_id`) USING BTREE,
  INDEX `idx_courier_id`(`courier_id`) USING BTREE,
  INDEX `idx_order_status`(`order_status`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_order_courier` FOREIGN KEY (`courier_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_info
-- ----------------------------
INSERT INTO `order_info` VALUES (1, 1, NULL, 0, '菜鸟驿站（南门）', '1号宿舍楼', 1, '3-2-5014', 5.00, '2026-04-03 19:57:26', '请小心轻放', NULL, NULL, NULL, NULL, NULL, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `order_info` VALUES (2, 2, 3, 1, '顺丰快递点（北门）', '3号宿舍楼', 2, 'SF123456', 8.00, '2026-04-03 20:57:26', '两个包裹一起取', NULL, NULL, NULL, NULL, NULL, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `order_info` VALUES (3, 1, 4, 2, '京东快递柜', '5号宿舍楼', 1, 'JD789012', 3.00, '2026-04-03 18:57:26', '快递柜取件码已发', NULL, NULL, NULL, NULL, NULL, NULL, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `order_info` VALUES (4, 2, 3, 5, '中通快递点', '2号宿舍楼', 1, 'ZT345678', 4.00, '2026-04-03 16:57:26', '', NULL, NULL, NULL, NULL, NULL, NULL, '2026-04-03 15:57:26', '2026-04-03 17:57:26');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `account` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户账号（登录账号，唯一）',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密密码',
  `user_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '用户类型：0-普通用户，1-代取人',
  `nickname` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `auth_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '认证状态：0-未认证，1-待审核，2-已认证，3-驳回',
  `credit_score` int(11) NOT NULL DEFAULT 100 COMMENT '信誉分',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用，1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_account`(`account`) USING BTREE,
  INDEX `idx_user_type`(`user_type`) USING BTREE,
  INDEX `idx_auth_status`(`auth_status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'user001', 'e10adc3949ba59abbe56e057f20f883e', 0, '张三', '13800138001', NULL, 2, 100, 100.00, 1, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `user` VALUES (2, 'user002', 'e10adc3949ba59abbe56e057f20f883e', 0, '李四', '13800138002', NULL, 2, 100, 50.00, 1, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `user` VALUES (3, 'courier001', 'e10adc3949ba59abbe56e057f20f883e', 1, '王五代取', '13800138003', NULL, 2, 100, 0.00, 1, '2026-04-03 17:57:26', '2026-04-03 17:57:26');
INSERT INTO `user` VALUES (4, 'courier002', 'e10adc3949ba59abbe56e057f20f883e', 1, '赵六代取', '13800138004', NULL, 2, 100, 0.00, 1, '2026-04-03 17:57:26', '2026-04-03 17:57:26');

SET FOREIGN_KEY_CHECKS = 1;
