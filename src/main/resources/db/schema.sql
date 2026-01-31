-- ============================================================
-- classicsage-platform schema.sql
-- 四大名著智能可视化推演平台 - 数据库结构
-- 字符集: utf8mb4 (兼容 emoji 和生僻字)
-- 引擎: InnoDB
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 数据库（在创建用户后执行 CREATE DATABASE，此处仅为参考）
-- CREATE DATABASE IF NOT EXISTS classicsage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE classicsage;

-- ------------------------------------------------------------
-- 1. 书籍表 t_book
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_book` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '主键',
    `code`        VARCHAR(16)  NOT NULL                 COMMENT '编码: SHUI/HONG/SAN/XI/DIY',
    `name`        VARCHAR(64)  NOT NULL                 COMMENT '名称',
    `author`      VARCHAR(64)  DEFAULT NULL             COMMENT '作者',
    `description` VARCHAR(1024) DEFAULT NULL            COMMENT '简介',
    `sort_order`  INT          NOT NULL DEFAULT 0       COMMENT '排序',
    `enabled`     TINYINT      NOT NULL DEFAULT 1       COMMENT '是否启用',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0       COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_book_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '书籍表';

-- ------------------------------------------------------------
-- 2. 人物表 t_person  (替代 Neo4j Person 节点主存)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_person` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`      VARCHAR(16)  NOT NULL              COMMENT '书籍编码',
    `name`           VARCHAR(64)  NOT NULL              COMMENT '人物姓名',
    `category`       VARCHAR(64)  DEFAULT NULL          COMMENT '阵营',
    `category_index` INT          DEFAULT 0             COMMENT '阵营序号',
    `profile_html`   TEXT         DEFAULT NULL          COMMENT '人物简介(HTML)',
    `introduction`   TEXT         DEFAULT NULL          COMMENT '人物简介(纯文本)',
    `image_url`      VARCHAR(512) DEFAULT NULL          COMMENT '图片URL',
    `diy_uuid`       VARCHAR(64)  DEFAULT NULL          COMMENT 'DIY图谱UUID',
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_book_name` (`book_code`, `name`, `diy_uuid`),
    KEY `idx_book_code` (`book_code`),
    KEY `idx_diy_uuid` (`diy_uuid`),
    KEY `idx_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '人物表';

-- ------------------------------------------------------------
-- 3. 关系表 t_relation  (替代 Neo4j RELATION 边主存)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_relation` (
    `id`                 BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`          VARCHAR(16)  NOT NULL,
    `source_id`          BIGINT       NOT NULL          COMMENT '源人物ID',
    `source_name`        VARCHAR(64)  NOT NULL          COMMENT '源人物名(冗余)',
    `target_id`          BIGINT       NOT NULL          COMMENT '目标人物ID',
    `target_name`        VARCHAR(64)  NOT NULL          COMMENT '目标人物名(冗余)',
    `relation_type`      VARCHAR(32)  NOT NULL          COMMENT '关系类型(标准化)',
    `relation_original`  VARCHAR(32)  DEFAULT NULL      COMMENT '原始关系文本',
    `diy_uuid`           VARCHAR(64)  DEFAULT NULL      COMMENT 'DIY图谱UUID',
    `created_at`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`            TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_book_source_name` (`book_code`, `source_name`),
    KEY `idx_book_target_name` (`book_code`, `target_name`),
    KEY `idx_book_relation_type` (`book_code`, `relation_type`),
    KEY `idx_diy_uuid` (`diy_uuid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '关系表';

-- ------------------------------------------------------------
-- 4. 阵营字典表 t_category
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_category` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`   VARCHAR(16)  NOT NULL,
    `name`        VARCHAR(64)  NOT NULL              COMMENT '阵营名',
    `index_no`    INT          NOT NULL DEFAULT 0    COMMENT '序号',
    `description` VARCHAR(255) DEFAULT NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_book_category` (`book_code`, `name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '阵营字典';

-- ------------------------------------------------------------
-- 5. 关系同义词字典 t_relation_synonym
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_relation_synonym` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`  VARCHAR(16)  DEFAULT NULL          COMMENT 'NULL=全局通用',
    `synonym`    VARCHAR(32)  NOT NULL              COMMENT '同义词',
    `standard`   VARCHAR(32)  NOT NULL              COMMENT '标准词',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_synonym` (`synonym`),
    KEY `idx_book_code` (`book_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '关系同义词';

-- ------------------------------------------------------------
-- 6. 章节表 t_chapter
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_chapter` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`  VARCHAR(16)  NOT NULL,
    `chapter_no` INT          NOT NULL              COMMENT '章节序号',
    `title`      VARCHAR(255) NOT NULL              COMMENT '章节标题',
    `summary`    TEXT         DEFAULT NULL          COMMENT '章节摘要',
    `content`    LONGTEXT     DEFAULT NULL          COMMENT '章节正文',
    `characters` VARCHAR(2048) DEFAULT NULL         COMMENT '出场人物(逗号分隔)',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_book_chapter` (`book_code`, `chapter_no`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '章节';

-- ------------------------------------------------------------
-- 7. DIY 图谱元数据 t_diy_book
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_diy_book` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT,
    `uuid`             VARCHAR(64)  NOT NULL          COMMENT '业务唯一ID',
    `book_name`        VARCHAR(255) NOT NULL          COMMENT '书名',
    `source_type`      VARCHAR(16)  NOT NULL          COMMENT 'LOCAL/NETWORK/UPLOAD',
    `status`           VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `person_count`     INT          NOT NULL DEFAULT 0,
    `relation_count`   INT          NOT NULL DEFAULT 0,
    `triples_content`  LONGTEXT     DEFAULT NULL      COMMENT '原始三元组',
    `error_message`    VARCHAR(2048) DEFAULT NULL,
    `owner_key`        VARCHAR(64)  DEFAULT NULL,
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_uuid` (`uuid`),
    KEY `idx_book_name` (`book_name`),
    KEY `idx_owner_key` (`owner_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'DIY 图谱元数据';

-- ------------------------------------------------------------
-- 8. RAG 文本分块 t_rag_chunk
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_rag_chunk` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `owner_key`   VARCHAR(64)  NOT NULL          COMMENT '归属(DIY uuid 或 书籍编码)',
    `chunk_index` INT          NOT NULL,
    `content`     TEXT         NOT NULL,
    `source`      VARCHAR(255) DEFAULT NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_owner_key` (`owner_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'RAG 文本块';

-- ------------------------------------------------------------
-- 9. RAG 词汇表 t_rag_vocabulary
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_rag_vocabulary` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `owner_key`      VARCHAR(64)  NOT NULL,
    `term`           VARCHAR(64)  NOT NULL,
    `term_index`     INT          NOT NULL,
    `doc_frequency`  INT          NOT NULL DEFAULT 0,
    `idf`            DOUBLE       NOT NULL DEFAULT 0,
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_owner_term` (`owner_key`, `term`),
    KEY `idx_owner_idx` (`owner_key`, `term_index`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'RAG 词汇表';

-- ------------------------------------------------------------
-- 10. KGQA 问答历史 t_kgqa_history
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_kgqa_history` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`      VARCHAR(16)  NOT NULL,
    `question`       VARCHAR(512) NOT NULL,
    `generated_sql`  TEXT         DEFAULT NULL,
    `hit_count`      INT          NOT NULL DEFAULT 0,
    `provider`       VARCHAR(16)  DEFAULT NULL,
    `elapsed_ms`     BIGINT       DEFAULT NULL,
    `success`        TINYINT      NOT NULL DEFAULT 0,
    `error_message`  VARCHAR(1024) DEFAULT NULL,
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_book_code` (`book_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'KGQA 问答历史';

-- ------------------------------------------------------------
-- 11. Multi-Agent 分析记录 t_agent_analysis
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_agent_analysis` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT,
    `uuid`             VARCHAR(64)  NOT NULL,
    `owner_key`        VARCHAR(64)  DEFAULT NULL,
    `question`         VARCHAR(512) NOT NULL,
    `reader_output`    TEXT         DEFAULT NULL,
    `extractor_output` TEXT         DEFAULT NULL,
    `reasoner_output`  TEXT         DEFAULT NULL,
    `writer_output`    TEXT         DEFAULT NULL,
    `elapsed_ms`       BIGINT       DEFAULT NULL,
    `status`           VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_uuid` (`uuid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Multi-Agent 分析';

-- ------------------------------------------------------------
-- 12. 报告 t_report
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_report` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `uuid`            VARCHAR(64)  NOT NULL,
    `owner_key`       VARCHAR(64)  DEFAULT NULL,
    `title`           VARCHAR(255) DEFAULT NULL,
    `report_type`     VARCHAR(32)  DEFAULT NULL,
    `content_md`      LONGTEXT     DEFAULT NULL,
    `ai_analysis`     LONGTEXT     DEFAULT NULL,
    `stats_snapshot`  TEXT         DEFAULT NULL,
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_uuid` (`uuid`),
    KEY `idx_owner_key` (`owner_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '报告';

-- ------------------------------------------------------------
-- 13. Text2SQL 调用日志 t_text2sql_log
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `t_text2sql_log` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `book_code`      VARCHAR(16)  DEFAULT NULL,
    `question`       VARCHAR(512) NOT NULL,
    `generated_sql`  TEXT         DEFAULT NULL,
    `sql_valid`      TINYINT      NOT NULL DEFAULT 0,
    `result_rows`    INT          DEFAULT NULL,
    `elapsed_ms`     BIGINT       DEFAULT NULL,
    `error_message`  VARCHAR(1024) DEFAULT NULL,
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_book_code` (`book_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Text2SQL 日志';

SET FOREIGN_KEY_CHECKS = 1;
