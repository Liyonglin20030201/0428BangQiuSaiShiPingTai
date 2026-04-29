-- 创建数据库
CREATE DATABASE IF NOT EXISTS baseball_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE baseball_platform;

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    role_id BIGINT COMMENT '角色ID',
    role_code VARCHAR(50) COMMENT '角色编码',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_role_id (role_id),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 赛季表
CREATE TABLE IF NOT EXISTS season (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '赛季ID',
    season_name VARCHAR(100) NOT NULL COMMENT '赛季名称',
    season_year INT NOT NULL COMMENT '赛季年份',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status TINYINT DEFAULT 0 COMMENT '状态 0:未开始 1:进行中 2:已结束',
    description TEXT COMMENT '赛季描述',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_season_year (season_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='赛季表';

-- 赛事表
CREATE TABLE IF NOT EXISTS competition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '赛事ID',
    season_id BIGINT NOT NULL COMMENT '赛季ID',
    competition_name VARCHAR(100) NOT NULL COMMENT '赛事名称',
    competition_type VARCHAR(50) COMMENT '赛事类型（常规赛、季后赛等）',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    rules TEXT COMMENT '比赛规则',
    status TINYINT DEFAULT 0 COMMENT '状态 0:未开始 1:进行中 2:已结束',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_season_id (season_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='赛事表';

-- 球队表
CREATE TABLE IF NOT EXISTS team (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '球队ID',
    team_name VARCHAR(100) NOT NULL COMMENT '球队名称',
    team_logo VARCHAR(255) COMMENT '球队LOGO',
    city VARCHAR(50) COMMENT '所在城市',
    coach_id BIGINT COMMENT '主教练ID',
    description TEXT COMMENT '球队简介',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_coach_id (coach_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球队表';

-- 球员表
CREATE TABLE IF NOT EXISTS player (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '球员ID',
    user_id BIGINT COMMENT '关联用户ID',
    team_id BIGINT COMMENT '所属球队ID',
    player_number INT COMMENT '球衣号码',
    position VARCHAR(50) COMMENT '场上位置（投手、捕手、一垒手等）',
    batting_avg DECIMAL(5,3) COMMENT '打击率',
    era DECIMAL(5,2) COMMENT '自责分率（投手专用）',
    status TINYINT DEFAULT 1 COMMENT '状态 0:伤停 1:正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_user_id (user_id),
    INDEX idx_team_id (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球员表';

-- 场地表
CREATE TABLE IF NOT EXISTS venue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '场地ID',
    venue_name VARCHAR(100) NOT NULL COMMENT '场地名称',
    address VARCHAR(255) COMMENT '场地地址',
    capacity INT COMMENT '容纳人数',
    status TINYINT DEFAULT 1 COMMENT '状态 0:不可用 1:可用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地表';

-- 赛程表
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '赛程ID',
    competition_id BIGINT NOT NULL COMMENT '赛事ID',
    home_team_id BIGINT NOT NULL COMMENT '主场球队ID',
    away_team_id BIGINT NOT NULL COMMENT '客场球队ID',
    venue_id BIGINT COMMENT '比赛场地ID',
    game_date DATE NOT NULL COMMENT '比赛日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME COMMENT '结束时间',
    game_status TINYINT DEFAULT 0 COMMENT '比赛状态 0:未开始 1:进行中 2:已结束 3:延期 4:取消',
    round_number INT COMMENT '轮次',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_competition_id (competition_id),
    INDEX idx_home_team_id (home_team_id),
    INDEX idx_away_team_id (away_team_id),
    INDEX idx_game_date (game_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='赛程表';

-- 比赛比分表
CREATE TABLE IF NOT EXISTS game_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '比分ID',
    schedule_id BIGINT NOT NULL UNIQUE COMMENT '赛程ID',
    home_score INT DEFAULT 0 COMMENT '主队得分',
    away_score INT DEFAULT 0 COMMENT '客队得分',
    home_hits INT DEFAULT 0 COMMENT '主队安打数',
    away_hits INT DEFAULT 0 COMMENT '客队安打数',
    home_errors INT DEFAULT 0 COMMENT '主队失误数',
    away_errors INT DEFAULT 0 COMMENT '客队失误数',
    winning_pitcher VARCHAR(50) COMMENT '胜利投手',
    losing_pitcher VARCHAR(50) COMMENT '失败投手',
    save_pitcher VARCHAR(50) COMMENT '救援投手',
    umpire_id BIGINT COMMENT '主裁ID',
    actual_start_time DATETIME COMMENT '实际开始时间',
    actual_end_time DATETIME COMMENT '实际结束时间',
    remark TEXT COMMENT '备注',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_schedule_id (schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛比分表';

-- 比赛局分表
CREATE TABLE IF NOT EXISTS game_inning_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '局分ID',
    game_score_id BIGINT NOT NULL COMMENT '比分ID',
    inning_number INT NOT NULL COMMENT '局数（1-9，加时赛10+）',
    home_score INT DEFAULT 0 COMMENT '主队本局得分',
    away_score INT DEFAULT 0 COMMENT '客队本局得分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_game_score_id (game_score_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛局分表';

-- 赛事通知表
CREATE TABLE IF NOT EXISTS notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    notice_type TINYINT DEFAULT 0 COMMENT '通知类型 0:普通通知 1:重要通知',
    target_role VARCHAR(50) COMMENT '目标角色（为空表示全部）',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 0:否 1:是',
    publish_time DATETIME COMMENT '发布时间',
    status TINYINT DEFAULT 0 COMMENT '状态 0:草稿 1:已发布',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='赛事通知表';

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('教练', 'COACH', '球队教练，可以管理所属球队'),
('裁判', 'REFEREE', '比赛裁判，可以录入比分'),
('球员', 'PLAYER', '普通球员，可以查看赛事信息');

-- 初始化管理员账号（密码：admin123，使用BCrypt加密）
INSERT INTO sys_user (username, password, real_name, role_id, role_code, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '管理员', 1, 'ADMIN', 1);

-- 初始化测试场地数据
INSERT INTO venue (venue_name, address, capacity, status) VALUES 
('棒球场A', '北京市朝阳区棒球场A', 5000, 1),
('棒球场B', '北京市海淀区棒球场B', 8000, 1),
('棒球场C', '上海市浦东新区棒球场C', 10000, 1);
