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

-- ==================== 数据分析与可视化看板模块 ====================

-- 球员数据统计表
CREATE TABLE IF NOT EXISTS player_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '统计ID',
    player_id BIGINT NOT NULL COMMENT '球员ID',
    team_id BIGINT COMMENT '球队ID',
    season_id BIGINT COMMENT '赛季ID',
    games_played INT DEFAULT 0 COMMENT '出场次数',
    plate_appearances INT DEFAULT 0 COMMENT '打席数',
    at_bats INT DEFAULT 0 COMMENT '打数',
    hits INT DEFAULT 0 COMMENT '安打数',
    doubles INT DEFAULT 0 COMMENT '二垒打数',
    triples INT DEFAULT 0 COMMENT '三垒打数',
    home_runs INT DEFAULT 0 COMMENT '本垒打数',
    runs_batted_in INT DEFAULT 0 COMMENT '打点',
    runs INT DEFAULT 0 COMMENT '得分',
    stolen_bases INT DEFAULT 0 COMMENT '盗垒成功数',
    caught_stealing INT DEFAULT 0 COMMENT '盗垒失败数',
    bases_on_balls INT DEFAULT 0 COMMENT '四坏球数',
    strikeouts INT DEFAULT 0 COMMENT '三振数',
    batting_avg DECIMAL(5,3) DEFAULT 0.000 COMMENT '打击率',
    on_base_pct DECIMAL(5,3) DEFAULT 0.000 COMMENT '上垒率',
    slugging_pct DECIMAL(5,3) DEFAULT 0.000 COMMENT '长打率',
    ops DECIMAL(5,3) DEFAULT 0.000 COMMENT '攻击指数',
    innings_pitched DECIMAL(5,1) DEFAULT 0.0 COMMENT '投球局数',
    hits_allowed INT DEFAULT 0 COMMENT '被安打数',
    runs_allowed INT DEFAULT 0 COMMENT '自责分',
    earned_runs INT DEFAULT 0 COMMENT '自责分',
    home_runs_allowed INT DEFAULT 0 COMMENT '被本垒打数',
    bases_on_balls_pitched INT DEFAULT 0 COMMENT '四坏球数(投手)',
    strikeouts_pitched INT DEFAULT 0 COMMENT '三振数(投手)',
    era DECIMAL(5,2) DEFAULT 99.99 COMMENT '自责分率',
    whip DECIMAL(5,3) DEFAULT 0.000 COMMENT '每局被上垒率',
    wins INT DEFAULT 0 COMMENT '胜场数',
    losses INT DEFAULT 0 COMMENT '败场数',
    saves INT DEFAULT 0 COMMENT '救援成功数',
    stat_type TINYINT DEFAULT 0 COMMENT '统计类型 0:赛季 1:生涯',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_player_id (player_id),
    INDEX idx_team_id (team_id),
    INDEX idx_season_id (season_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球员数据统计表';

-- 球队数据统计表
CREATE TABLE IF NOT EXISTS team_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '统计ID',
    team_id BIGINT NOT NULL COMMENT '球队ID',
    season_id BIGINT COMMENT '赛季ID',
    games_played INT DEFAULT 0 COMMENT '比赛场数',
    wins INT DEFAULT 0 COMMENT '胜场数',
    losses INT DEFAULT 0 COMMENT '败场数',
    win_rate DECIMAL(5,3) DEFAULT 0.000 COMMENT '胜率',
    runs_scored INT DEFAULT 0 COMMENT '得分',
    runs_allowed INT DEFAULT 0 COMMENT '失分',
    run_difference INT DEFAULT 0 COMMENT '净胜分',
    hits INT DEFAULT 0 COMMENT '安打数',
    doubles INT DEFAULT 0 COMMENT '二垒打数',
    triples INT DEFAULT 0 COMMENT '三垒打数',
    home_runs INT DEFAULT 0 COMMENT '本垒打数',
    stolen_bases INT DEFAULT 0 COMMENT '盗垒数',
    batting_avg DECIMAL(5,3) DEFAULT 0.000 COMMENT '团队打击率',
    era DECIMAL(5,2) DEFAULT 99.99 COMMENT '团队自责分率',
    current_streak INT DEFAULT 0 COMMENT '当前连胜/连败数(正为连胜，负为连败)',
    last_10_games VARCHAR(20) COMMENT '最近10场比赛结果(如:WWLLW)',
    position_in_standings INT COMMENT '当前排名',
    games_behind DECIMAL(4,1) COMMENT '落后场次',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_team_id (team_id),
    INDEX idx_season_id (season_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球队数据统计表';

-- 比赛数据统计表（用于走势分析）
CREATE TABLE IF NOT EXISTS game_trend (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '趋势ID',
    schedule_id BIGINT NOT NULL COMMENT '赛程ID',
    season_id BIGINT COMMENT '赛季ID',
    competition_id BIGINT COMMENT '赛事ID',
    game_date DATE NOT NULL COMMENT '比赛日期',
    home_team_id BIGINT COMMENT '主队ID',
    away_team_id BIGINT COMMENT '客队ID',
    home_score INT DEFAULT 0 COMMENT '主队得分',
    away_score INT DEFAULT 0 COMMENT '客队得分',
    home_hits INT DEFAULT 0 COMMENT '主队安打',
    away_hits INT DEFAULT 0 COMMENT '客队安打',
    home_errors INT DEFAULT 0 COMMENT '主队失误',
    away_errors INT DEFAULT 0 COMMENT '客队失误',
    winning_team_id BIGINT COMMENT '胜队ID',
    losing_team_id BIGINT COMMENT '负队ID',
    is_home_win TINYINT COMMENT '主队是否获胜',
    run_difference INT COMMENT '分差',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_game_date (game_date),
    INDEX idx_season_id (season_id),
    INDEX idx_home_team_id (home_team_id),
    INDEX idx_away_team_id (away_team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛数据统计表';

-- 赛场热力图数据
CREATE TABLE IF NOT EXISTS heatmap_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '热力图ID',
    season_id BIGINT COMMENT '赛季ID',
    game_id BIGINT COMMENT '比赛ID',
    player_id BIGINT COMMENT '球员ID(可为空，统计球队整体)',
    team_id BIGINT COMMENT '球队ID',
    heatmap_type TINYINT NOT NULL COMMENT '热力图类型 0:击球位置 1:投球位置 2:防守位置 3:跑垒路径',
    x_coordinate DECIMAL(5,2) COMMENT 'X坐标',
    y_coordinate DECIMAL(5,2) COMMENT 'Y坐标',
    zone_number INT COMMENT '区域编号',
    count INT DEFAULT 1 COMMENT '该位置计数',
    result_type VARCHAR(50) COMMENT '结果类型(如:安打、出局、三振等)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_season_id (season_id),
    INDEX idx_team_id (team_id),
    INDEX idx_player_id (player_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='赛场热力图数据';

-- 数据报告表
CREATE TABLE IF NOT EXISTS data_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID',
    report_name VARCHAR(200) NOT NULL COMMENT '报告名称',
    report_type TINYINT NOT NULL COMMENT '报告类型 0:球队报告 1:球员报告 2:赛季报告 3:比赛报告',
    target_id BIGINT COMMENT '目标ID(球队ID/球员ID/赛季ID/比赛ID)',
    season_id BIGINT COMMENT '赛季ID',
    report_params TEXT COMMENT '报告参数(JSON格式)',
    report_data LONGTEXT COMMENT '报告数据(JSON格式)',
    generate_time DATETIME COMMENT '生成时间',
    generate_by BIGINT COMMENT '生成人ID',
    status TINYINT DEFAULT 0 COMMENT '状态 0:生成中 1:已完成 2:失败',
    file_path VARCHAR(500) COMMENT '报告文件路径(如PDF)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_report_type (report_type),
    INDEX idx_season_id (season_id),
    INDEX idx_generate_time (generate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据报告表';

-- ==================== 伤病与康复管理模块 ====================

-- 伤病记录表
CREATE TABLE IF NOT EXISTS injury_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '伤病ID',
    player_id BIGINT NOT NULL COMMENT '球员ID',
    team_id BIGINT COMMENT '球队ID',
    injury_type VARCHAR(100) NOT NULL COMMENT '伤病类型(如:肌肉拉伤、骨折、韧带撕裂等)',
    body_part VARCHAR(100) NOT NULL COMMENT '受伤部位(如:左肩、右肘、膝盖等)',
    severity TINYINT NOT NULL COMMENT '严重程度 1:轻微 2:中等 3:严重 4:赛季报销',
    injury_date DATE NOT NULL COMMENT '受伤日期',
    game_id BIGINT COMMENT '受伤时的比赛ID(可为空)',
    injury_cause TEXT COMMENT '受伤原因描述',
    initial_diagnosis TEXT COMMENT '初步诊断',
    expected_recovery_date DATE COMMENT '预计恢复日期',
    actual_recovery_date DATE COMMENT '实际恢复日期',
    current_status TINYINT DEFAULT 0 COMMENT '当前状态 0:缺阵 1:出战成疑 2:日常观察 3:已康复',
    availability_status TINYINT DEFAULT 0 COMMENT '出战状态 0:无法出战 1:出战成疑 2:可以出战',
    days_out INT COMMENT '缺阵天数',
    games_missed INT DEFAULT 0 COMMENT '缺席比赛数',
    doctor_name VARCHAR(100) COMMENT '主治医生',
    hospital VARCHAR(200) COMMENT '就诊医院',
    is_chronic TINYINT DEFAULT 0 COMMENT '是否慢性伤病 0:否 1:是',
    recurrence_count INT DEFAULT 0 COMMENT '复发次数',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_player_id (player_id),
    INDEX idx_team_id (team_id),
    INDEX idx_injury_date (injury_date),
    INDEX idx_current_status (current_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='伤病记录表';

-- 康复训练计划表
CREATE TABLE IF NOT EXISTS rehab_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '康复计划ID',
    injury_id BIGINT NOT NULL COMMENT '伤病记录ID',
    player_id BIGINT NOT NULL COMMENT '球员ID',
    plan_name VARCHAR(200) NOT NULL COMMENT '计划名称',
    plan_description TEXT COMMENT '计划描述',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE COMMENT '预计结束日期',
    actual_end_date DATE COMMENT '实际结束日期',
    current_phase INT DEFAULT 1 COMMENT '当前阶段(1:急性期 2:恢复期 3:功能期 4:回归期)',
    total_phases INT DEFAULT 4 COMMENT '总阶段数',
    status TINYINT DEFAULT 0 COMMENT '状态 0:进行中 1:已完成 2:已暂停 3:已取消',
    progress_percentage DECIMAL(5,2) DEFAULT 0.00 COMMENT '完成百分比',
    create_by BIGINT COMMENT '创建人ID(队医/教练)',
    assigned_therapist VARCHAR(100) COMMENT '指定康复师',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_injury_id (injury_id),
    INDEX idx_player_id (player_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复训练计划表';

-- 康复训练详情表
CREATE TABLE IF NOT EXISTS rehab_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '训练记录ID',
    rehab_plan_id BIGINT NOT NULL COMMENT '康复计划ID',
    player_id BIGINT NOT NULL COMMENT '球员ID',
    session_date DATE NOT NULL COMMENT '训练日期',
    session_phase INT COMMENT '所属阶段',
    session_type VARCHAR(100) COMMENT '训练类型(如:力量训练、灵活性训练、平衡训练等)',
    exercises TEXT COMMENT '训练内容(JSON格式: [{name:"...", sets:3, reps:12, duration:30}])',
    duration_minutes INT COMMENT '训练时长(分钟)',
    pain_level INT COMMENT '疼痛程度(1-10)',
    performance_rating INT COMMENT '表现评分(1-5)',
    notes TEXT COMMENT '训练备注',
    therapist_name VARCHAR(100) COMMENT '康复师姓名',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成 0:未完成 1:已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_rehab_plan_id (rehab_plan_id),
    INDEX idx_player_id (player_id),
    INDEX idx_session_date (session_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复训练详情表';

-- 伤病史记录表
CREATE TABLE IF NOT EXISTS injury_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '历史ID',
    player_id BIGINT NOT NULL COMMENT '球员ID',
    injury_type VARCHAR(100) COMMENT '伤病类型',
    body_part VARCHAR(100) COMMENT '受伤部位',
    injury_date DATE COMMENT '受伤日期',
    recovery_date DATE COMMENT '恢复日期',
    severity TINYINT COMMENT '严重程度',
    games_missed INT COMMENT '缺席比赛数',
    days_out INT COMMENT '缺阵天数',
    is_recurrence TINYINT DEFAULT 0 COMMENT '是否复发 0:否 1:是',
    related_injury_id BIGINT COMMENT '关联伤病ID',
    treatment_summary TEXT COMMENT '治疗总结',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_player_id (player_id),
    INDEX idx_injury_date (injury_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='伤病史记录表';

-- ==================== 视频回放与集锦管理模块 ====================

-- 视频分类表
CREATE TABLE IF NOT EXISTS video_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
    description VARCHAR(500) COMMENT '分类描述',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID(0为顶级分类)',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频分类表';

-- 视频主表
CREATE TABLE IF NOT EXISTS video (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '视频ID',
    video_title VARCHAR(200) NOT NULL COMMENT '视频标题',
    video_description TEXT COMMENT '视频描述',
    video_type TINYINT NOT NULL COMMENT '视频类型 0:完整比赛 1:精彩集锦 2:关键判罚 3:战术分析 4:球员特写',
    category_id BIGINT COMMENT '分类ID',
    schedule_id BIGINT COMMENT '关联赛程ID',
    season_id BIGINT COMMENT '赛季ID',
    competition_id BIGINT COMMENT '赛事ID',
    team_id BIGINT COMMENT '关联球队ID(可空)',
    player_id BIGINT COMMENT '关联球员ID(可空)',
    master_video_id BIGINT COMMENT '主视频ID(用于多角度视频关联，null表示主视频)',
    angle_type VARCHAR(50) COMMENT '角度类型(如:主视角、慢动作、俯视、球员视角、特写视角等)',
    video_url VARCHAR(500) NOT NULL COMMENT '视频URL',
    thumbnail_url VARCHAR(500) COMMENT '缩略图URL',
    duration INT COMMENT '视频时长(秒)',
    resolution VARCHAR(20) COMMENT '分辨率(如:1080p, 720p)',
    file_size BIGINT COMMENT '文件大小(字节)',
    view_count INT DEFAULT 0 COMMENT '观看次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    share_count INT DEFAULT 0 COMMENT '分享数',
    upload_by BIGINT COMMENT '上传人ID',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    status TINYINT DEFAULT 0 COMMENT '状态 0:待审核 1:已发布 2:已下架',
    is_featured TINYINT DEFAULT 0 COMMENT '是否精选 0:否 1:是',
    tags VARCHAR(500) COMMENT '标签(逗号分隔)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_schedule_id (schedule_id),
    INDEX idx_season_id (season_id),
    INDEX idx_video_type (video_type),
    INDEX idx_upload_time (upload_time),
    INDEX idx_master_video_id (master_video_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频主表';

-- 视频片段表（用于多角度回放和精彩片段）
CREATE TABLE IF NOT EXISTS video_clip (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '片段ID',
    video_id BIGINT NOT NULL COMMENT '主视频ID',
    clip_title VARCHAR(200) COMMENT '片段标题',
    clip_description TEXT COMMENT '片段描述',
    start_time INT COMMENT '开始时间(秒)',
    end_time INT COMMENT '结束时间(秒)',
    duration INT COMMENT '时长(秒)',
    clip_type TINYINT DEFAULT 0 COMMENT '片段类型 0:精彩瞬间 1:关键判罚 2:战术片段 3:多角度回放',
    angle_type VARCHAR(50) COMMENT '角度类型(如:主视角、慢动作、俯视、球员视角等)',
    thumbnail_url VARCHAR(500) COMMENT '片段缩略图',
    view_count INT DEFAULT 0 COMMENT '观看次数',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_video_id (video_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频片段表';

-- 视频播放记录表
CREATE TABLE IF NOT EXISTS video_play_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    video_id BIGINT NOT NULL COMMENT '视频ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    play_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '播放时间',
    watch_duration INT COMMENT '观看时长(秒)',
    last_position INT COMMENT '最后观看位置(秒)',
    is_completed TINYINT DEFAULT 0 COMMENT '是否看完 0:否 1:是',
    device_type VARCHAR(50) COMMENT '设备类型',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_video_id (video_id),
    INDEX idx_user_id (user_id),
    INDEX idx_play_time (play_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频播放记录表';

-- 视频点赞表
CREATE TABLE IF NOT EXISTS video_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞ID',
    video_id BIGINT NOT NULL COMMENT '视频ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    like_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_video_user (video_id, user_id),
    INDEX idx_video_id (video_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频点赞表';

-- 视频评论表
CREATE TABLE IF NOT EXISTS video_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    video_id BIGINT NOT NULL COMMENT '视频ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID(0为一级评论)',
    reply_to_user_id BIGINT COMMENT '回复用户ID',
    content TEXT NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 0:否 1:是',
    status TINYINT DEFAULT 0 COMMENT '状态 0:正常 1:已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_video_id (video_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频评论表';

-- 视频战术分析标记表
CREATE TABLE IF NOT EXISTS video_tactical_marker (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标记ID',
    video_id BIGINT NOT NULL COMMENT '视频ID',
    clip_id BIGINT COMMENT '片段ID(可为空)',
    user_id BIGINT COMMENT '创建人ID(教练/分析师)',
    marker_name VARCHAR(200) COMMENT '标记名称',
    marker_type VARCHAR(100) COMMENT '标记类型(如:进攻战术、防守战术、投球策略等)',
    timestamp_start INT COMMENT '开始时间(秒)',
    timestamp_end INT COMMENT '结束时间(秒)',
    x_coordinate DECIMAL(5,2) COMMENT '画面X坐标(用于画图标记)',
    y_coordinate DECIMAL(5,2) COMMENT '画面Y坐标(用于画图标记)',
    drawing_data TEXT COMMENT '画图数据(JSON格式: 线条、箭头、圆形等)',
    notes TEXT COMMENT '战术分析笔记',
    is_public TINYINT DEFAULT 0 COMMENT '是否公开 0:私有 1:公开',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    INDEX idx_video_id (video_id),
    INDEX idx_clip_id (clip_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频战术分析标记表';

-- 初始化视频分类数据
INSERT INTO video_category (category_name, category_code, description, parent_id, sort_order) VALUES 
('完整比赛', 'FULL_GAME', '完整比赛录像', 0, 1),
('精彩集锦', 'HIGHLIGHTS', '比赛精彩瞬间集锦', 0, 2),
('关键判罚', 'KEY_CALLS', '争议判罚和关键回合回放', 0, 3),
('战术分析', 'TACTICAL', '战术分析视频', 0, 4),
('球员特写', 'PLAYER', '球员个人精彩表现', 0, 5),
('进攻战术', 'OFFENSE', '进攻战术分析', 4, 1),
('防守战术', 'DEFENSE', '防守战术分析', 4, 2),
('投球策略', 'PITCHING', '投球策略分析', 4, 3);
