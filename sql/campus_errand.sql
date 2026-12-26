-- =============================================================
-- 校园跑腿服务系统 数据库脚本
-- 数据库：campus_errand    字符集：utf8mb4    引擎：InnoDB
-- 执行方式：mysql -u root -p < campus_errand.sql
-- 说明：演示账号（admin / runner01 / 2024001，密码 123456）与任务分类
--       由后端 DataInitializer 首次启动时自动写入，脚本中不写死密码哈希
-- =============================================================

DROP DATABASE IF EXISTS campus_errand;
CREATE DATABASE campus_errand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_errand;

-- 1. 用户表 ---------------------------------------------------
CREATE TABLE sys_user (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    account       VARCHAR(32)   NOT NULL COMMENT '登录账号（学号/工号）',
    password      VARCHAR(100)  NOT NULL COMMENT 'BCrypt 加密密码',
    real_name     VARCHAR(32)   NOT NULL COMMENT '真实姓名',
    phone         VARCHAR(20)            DEFAULT NULL COMMENT '手机号',
    role          VARCHAR(16)   NOT NULL DEFAULT 'student' COMMENT '角色：student/runner/admin',
    avatar        VARCHAR(255)           DEFAULT NULL COMMENT '头像地址',
    credit_score  INT           NOT NULL DEFAULT 90 COMMENT '信用分 0-100',
    balance       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '可用余额',
    frozen_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1 正常 0 停用',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_account (account),
    KEY idx_role (role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 2. 任务分类表 -------------------------------------------------
CREATE TABLE task_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(32)  NOT NULL COMMENT '分类名称',
    base_price  DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '参考价',
    price_unit  VARCHAR(16)  NOT NULL DEFAULT '次' COMMENT '计价单位',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_status_sort (status, sort_order)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务分类表';

-- 3. 跑腿任务表（同时作为订单主表） ------------------------------
CREATE TABLE errand_task (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    task_no       VARCHAR(32)   NOT NULL COMMENT '任务编号 TK+日期+序号',
    user_id       BIGINT        NOT NULL COMMENT '发布人',
    runner_id     BIGINT                 DEFAULT NULL COMMENT '接单人',
    category_id   BIGINT        NOT NULL COMMENT '分类',
    title         VARCHAR(64)   NOT NULL COMMENT '标题',
    description   VARCHAR(500)           DEFAULT NULL COMMENT '任务说明',
    pickup_addr   VARCHAR(128)  NOT NULL COMMENT '取件地点',
    receive_addr  VARCHAR(128)  NOT NULL COMMENT '送达地点',
    pickup_lat    DECIMAL(10,7)          DEFAULT NULL COMMENT '取件地点纬度',
    pickup_lng    DECIMAL(10,7)          DEFAULT NULL COMMENT '取件地点经度',
    reward        DECIMAL(10,2) NOT NULL COMMENT '悬赏金额',
    deadline      DATETIME      NOT NULL COMMENT '送达截止时间',
    contact_phone VARCHAR(20)   NOT NULL COMMENT '联系电话',
    images        VARCHAR(500)           DEFAULT NULL COMMENT '任务图片，多张逗号分隔',
    proof_image   VARCHAR(255)           DEFAULT NULL COMMENT '送达凭证图片',
    status        VARCHAR(16)   NOT NULL DEFAULT 'pending'
                  COMMENT 'pending/accepted/delivering/finished/cancelled/expired',
    accept_time   DATETIME               DEFAULT NULL COMMENT '接单时间',
    finish_time   DATETIME               DEFAULT NULL COMMENT '完成时间',
    cancel_reason VARCHAR(200)           DEFAULT NULL COMMENT '取消原因',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_no (task_no),
    KEY idx_user_status (user_id, status),
    KEY idx_runner_status (runner_id, status),
    KEY idx_status_deadline (status, deadline),
    KEY idx_category (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '跑腿任务表';

-- 4. 跑腿员认证表 -----------------------------------------------
CREATE TABLE runner_cert (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL COMMENT '申请人',
    real_name     VARCHAR(32)  NOT NULL COMMENT '真实姓名',
    student_no    VARCHAR(32)  NOT NULL COMMENT '学号',
    id_card_no    VARCHAR(32)  NOT NULL COMMENT '身份证号（展示时脱敏）',
    id_card_front VARCHAR(255) NOT NULL COMMENT '证件正面',
    id_card_back  VARCHAR(255) NOT NULL COMMENT '证件反面',
    audit_status  VARCHAR(16)  NOT NULL DEFAULT 'pending' COMMENT 'pending/passed/rejected',
    audit_remark  VARCHAR(200)          DEFAULT NULL COMMENT '审核意见',
    audit_time    DATETIME              DEFAULT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user (user_id),
    KEY idx_audit_status (audit_status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '跑腿员认证表';

-- 5. 钱包流水表（只追加，不修改） --------------------------------
CREATE TABLE wallet_record (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    user_id         BIGINT        NOT NULL,
    type            VARCHAR(16)   NOT NULL COMMENT 'recharge/pay/income/commission/withdraw/refund',
    amount          DECIMAL(10,2) NOT NULL COMMENT '变动金额，负数表示支出',
    balance         DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    related_task_id BIGINT                 DEFAULT NULL COMMENT '关联任务',
    remark          VARCHAR(120)           DEFAULT NULL,
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, create_time),
    KEY idx_task (related_task_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '钱包流水表';

-- 6. 评价表 -----------------------------------------------------
CREATE TABLE task_review (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    task_id       BIGINT       NOT NULL COMMENT '订单',
    from_user_id  BIGINT       NOT NULL COMMENT '评价人',
    to_user_id    BIGINT       NOT NULL COMMENT '被评价人',
    score         DECIMAL(2,1) NOT NULL COMMENT '1.0-5.0',
    content       VARCHAR(200)          DEFAULT NULL,
    reply         VARCHAR(200)          DEFAULT NULL COMMENT '被评价人回复',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_from (task_id, from_user_id),
    KEY idx_to_user (to_user_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '评价表';

-- 7. 操作日志表 -------------------------------------------------
CREATE TABLE sys_oper_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT                DEFAULT NULL,
    username    VARCHAR(32)           DEFAULT NULL,
    ip          VARCHAR(64)           DEFAULT NULL,
    operation   VARCHAR(64)           DEFAULT NULL,
    method      VARCHAR(16)           DEFAULT NULL,
    params      VARCHAR(500)          DEFAULT NULL,
    cost_time   BIGINT                DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

-- 8. AI 客服会话表 ----------------------------------------------
CREATE TABLE ai_session (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    session_id  VARCHAR(40)  NOT NULL COMMENT '会话编号',
    user_id     BIGINT       NOT NULL,
    role        VARCHAR(16)  NOT NULL DEFAULT 'assistant',
    question    VARCHAR(500)          DEFAULT NULL COMMENT '用户提问',
    answer      TEXT                  COMMENT '模型回答',
    tokens      INT                   DEFAULT 0 COMMENT '估算 token 数',
    cost_ms     BIGINT                DEFAULT 0 COMMENT '接口耗时(毫秒)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_session (session_id, create_time),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI 客服会话表';
