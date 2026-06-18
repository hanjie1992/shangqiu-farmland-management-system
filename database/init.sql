-- ============================================================
-- 商丘市农业农村局智能农田管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0
-- 端口: 3306
-- 字符集: utf8mb4
-- ============================================================

-- 创建数据库
DROP DATABASE IF EXISTS farmland_mgmt;
CREATE DATABASE farmland_mgmt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE farmland_mgmt;

-- ============================================================
-- 一、系统管理模块
-- ============================================================

-- 1.1 组织机构表
DROP TABLE IF EXISTS sys_org;
CREATE TABLE sys_org (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '组织ID',
    name VARCHAR(100) NOT NULL COMMENT '组织名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父组织ID',
    org_type VARCHAR(20) NOT NULL COMMENT '组织类型(市局/县局/乡镇站/村)',
    district_code VARCHAR(20) COMMENT '行政区划代码',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '地址',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_district_code (district_code)
) ENGINE=InnoDB COMMENT='组织机构表';

-- 1.2 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    avatar VARCHAR(200) COMMENT '头像路径',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT DEFAULT 0 COMMENT '性别(0未知 1男 2女)',
    org_id BIGINT COMMENT '所属组织ID',
    position VARCHAR(50) COMMENT '职务',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_username (username),
    INDEX idx_org_id (org_id)
) ENGINE=InnoDB COMMENT='系统用户表';

-- 1.3 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    data_scope VARCHAR(20) DEFAULT 'SELF' COMMENT '数据权限范围(ALL/ORG/ORG_AND_CHILD/SELF)',
    status TINYINT DEFAULT 1 COMMENT '状态',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB COMMENT='系统角色表';

-- 1.4 菜单权限表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    type VARCHAR(10) NOT NULL COMMENT '类型(M目录 C菜单 B按钮)',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    permission VARCHAR(200) COMMENT '权限标识',
    sort_order INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB COMMENT='菜单权限表';

-- 1.5 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- 1.6 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- 1.7 操作日志表
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '操作模块',
    operation VARCHAR(50) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip VARCHAR(50) COMMENT '操作IP',
    location VARCHAR(100) COMMENT '操作地点',
    duration BIGINT COMMENT '耗时(毫秒)',
    status TINYINT DEFAULT 1 COMMENT '操作状态(0失败 1成功)',
    error_msg VARCHAR(2000) COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_module (module)
) ENGINE=InnoDB COMMENT='操作日志表';

-- 1.8 数据字典表
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '字典ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父字典ID',
    dict_type VARCHAR(50) COMMENT '字典类型',
    dict_label VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value VARCHAR(100) NOT NULL COMMENT '字典值',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_dict_type (dict_type)
) ENGINE=InnoDB COMMENT='数据字典表';

-- ============================================================
-- 二、农田管理模块
-- ============================================================

-- 2.1 地块信息表
DROP TABLE IF EXISTS farmland_plot;
CREATE TABLE farmland_plot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '地块ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '地块编号',
    name VARCHAR(100) NOT NULL COMMENT '地块名称',
    area DECIMAL(10,2) COMMENT '面积(亩)',
    ownership VARCHAR(20) COMMENT '权属(集体/国有)',
    land_type VARCHAR(20) COMMENT '地类(水田/水浇地/旱地)',
    soil_type VARCHAR(50) COMMENT '土壤类型',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    boundary_coords TEXT COMMENT '边界坐标(JSON)',
    address VARCHAR(200) COMMENT '所在地',
    district_code VARCHAR(20) COMMENT '行政区划代码',
    org_id BIGINT COMMENT '管辖组织ID',
    current_crop VARCHAR(50) COMMENT '当前种植作物',
    quality_grade INT COMMENT '耕地质量等级(1-10)',
    is_high_standard TINYINT DEFAULT 0 COMMENT '是否高标准农田',
    irrigation_type VARCHAR(50) COMMENT '灌溉方式',
    drainage_condition VARCHAR(50) COMMENT '排涝条件',
    status TINYINT DEFAULT 1 COMMENT '状态',
    description TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_code (code),
    INDEX idx_district_code (district_code),
    INDEX idx_org_id (org_id)
) ENGINE=InnoDB COMMENT='地块信息表';

-- 2.2 土壤采样表
DROP TABLE IF EXISTS soil_sample;
CREATE TABLE soil_sample (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '采样ID',
    plot_id BIGINT NOT NULL COMMENT '地块ID',
    sample_code VARCHAR(50) COMMENT '采样编号',
    sample_date DATE COMMENT '采样日期',
    sample_depth VARCHAR(20) COMMENT '采样深度(cm)',
    organic_matter DECIMAL(8,3) COMMENT '有机质(g/kg)',
    total_n DECIMAL(8,3) COMMENT '全氮(g/kg)',
    available_p DECIMAL(8,3) COMMENT '有效磷(mg/kg)',
    available_k DECIMAL(8,3) COMMENT '速效钾(mg/kg)',
    ph DECIMAL(4,2) COMMENT 'pH值',
    salt_content DECIMAL(8,3) COMMENT '含盐量(g/kg)',
    bulk_density DECIMAL(8,3) COMMENT '容重(g/cm³)',
    trace_elements JSON COMMENT '微量元素(JSON)',
    heavy_metals JSON COMMENT '重金属检测(JSON)',
    tester VARCHAR(50) COMMENT '采样人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plot_id (plot_id),
    INDEX idx_sample_date (sample_date),
    FOREIGN KEY (plot_id) REFERENCES farmland_plot(id)
) ENGINE=InnoDB COMMENT='土壤采样表';

-- 2.3 土壤墒情表
DROP TABLE IF EXISTS soil_moisture;
CREATE TABLE soil_moisture (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    plot_id BIGINT NOT NULL COMMENT '地块ID',
    record_time DATETIME COMMENT '记录时间',
    depth_10cm DECIMAL(5,2) COMMENT '10cm深度含水率(%)',
    depth_20cm DECIMAL(5,2) COMMENT '20cm深度含水率(%)',
    depth_40cm DECIMAL(5,2) COMMENT '40cm深度含水率(%)',
    temperature DECIMAL(5,2) COMMENT '土壤温度(℃)',
    device_id VARCHAR(50) COMMENT '监测设备ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plot_time (plot_id, record_time),
    FOREIGN KEY (plot_id) REFERENCES farmland_plot(id)
) ENGINE=InnoDB COMMENT='土壤墒情表';

-- ============================================================
-- 三、肥料管理模块（核心模块）
-- ============================================================

-- 3.1 肥料产品表
DROP TABLE IF EXISTS fertilizer_product;
CREATE TABLE fertilizer_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '产品ID',
    seq_no INT COMMENT '序号',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    product_name VARCHAR(200) NOT NULL COMMENT '产品通用名称',
    product_form VARCHAR(50) COMMENT '产品形态(粉剂/颗粒/液体/水剂)',
    n_pct DECIMAL(6,3) COMMENT '总氮百分比(%)',
    p2o5_pct DECIMAL(6,3) COMMENT 'P2O5百分比(%)',
    k2o_pct DECIMAL(6,3) COMMENT 'K2O百分比(%)',
    total_inorganic_pct DECIMAL(6,3) COMMENT '总无机养分百分比(%)',
    organic_matter_pct DECIMAL(6,3) COMMENT '有机质百分比(%)',
    chlorine_status VARCHAR(20) COMMENT '含氯情况(含氯/不含氯/未知)',
    reg_no VARCHAR(100) COMMENT '正式登记证号',
    issue_date DATE COMMENT '发证日期',
    valid_until DATE COMMENT '有效期',
    province VARCHAR(50) COMMENT '省份',
    category_label VARCHAR(50) COMMENT '分类标签',
    cluster_label INT COMMENT 'K-Means聚类标签(0-3)',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_company (company_name),
    INDEX idx_product_name (product_name),
    INDEX idx_reg_no (reg_no),
    INDEX idx_category (category_label),
    INDEX idx_cluster (cluster_label),
    FULLTEXT INDEX ft_product (company_name, product_name)
) ENGINE=InnoDB COMMENT='肥料产品表';

-- 3.2 肥料原料成分表
DROP TABLE IF EXISTS fertilizer_ingredient;
CREATE TABLE fertilizer_ingredient (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    seq_no INT COMMENT '序号',
    ingredient_name VARCHAR(200) NOT NULL COMMENT '原料名称',
    percentage DECIMAL(6,3) COMMENT '百分比(%)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    FOREIGN KEY (product_id) REFERENCES fertilizer_product(id)
) ENGINE=InnoDB COMMENT='肥料原料成分表';

-- 3.3 肥料企业表
DROP TABLE IF EXISTS fertilizer_company;
CREATE TABLE fertilizer_company (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '企业ID',
    name VARCHAR(200) NOT NULL UNIQUE COMMENT '企业名称',
    product_count INT DEFAULT 0 COMMENT '产品数量',
    province VARCHAR(50) COMMENT '所属省份',
    address VARCHAR(300) COMMENT '企业地址',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    business_scope VARCHAR(500) COMMENT '经营范围',
    established_date DATE COMMENT '成立日期',
    avg_n_pct DECIMAL(6,3) COMMENT '平均含氮量',
    avg_p_pct DECIMAL(6,3) COMMENT '平均含磷量',
    avg_k_pct DECIMAL(6,3) COMMENT '平均含钾量',
    main_categories VARCHAR(200) COMMENT '主要产品类型',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_province (province)
) ENGINE=InnoDB COMMENT='肥料企业表';

-- 3.4 企业相似度表
DROP TABLE IF EXISTS fertilizer_similarity;
CREATE TABLE fertilizer_similarity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    company_a_id BIGINT NOT NULL COMMENT '企业A ID',
    company_b_id BIGINT NOT NULL COMMENT '企业B ID',
    company_a_name VARCHAR(200) COMMENT '企业A名称',
    company_b_name VARCHAR(200) COMMENT '企业B名称',
    jaccard_coefficient DECIMAL(6,4) COMMENT 'Jaccard相似系数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_company_pair (company_a_id, company_b_id),
    INDEX idx_coefficient (jaccard_coefficient DESC)
) ENGINE=InnoDB COMMENT='企业相似度矩阵表';

-- 3.5 施肥推荐记录表
DROP TABLE IF EXISTS fertilizer_recommendation;
CREATE TABLE fertilizer_recommendation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '推荐ID',
    farmland_id BIGINT COMMENT '地块ID',
    crop_type VARCHAR(50) COMMENT '目标作物',
    target_yield DECIMAL(8,2) COMMENT '目标产量(kg/亩)',
    soil_n DECIMAL(6,3) COMMENT '土壤全氮(g/kg)',
    soil_p DECIMAL(6,3) COMMENT '土壤有效磷(mg/kg)',
    soil_k DECIMAL(6,3) COMMENT '土壤速效钾(mg/kg)',
    soil_organic DECIMAL(6,3) COMMENT '土壤有机质(g/kg)',
    recommended_products JSON COMMENT '推荐肥料方案(JSON)',
    base_fertilizer VARCHAR(500) COMMENT '基肥建议',
    top_dressing VARCHAR(500) COMMENT '追肥建议',
    total_cost DECIMAL(10,2) COMMENT '预估总成本(元)',
    ai_model_version VARCHAR(20) COMMENT 'AI模型版本',
    user_id BIGINT COMMENT '创建用户',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_farmland (farmland_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB COMMENT='施肥推荐记录表';

-- ============================================================
-- 四、农作物管理模块
-- ============================================================

-- 4.1 作物品种表
DROP TABLE IF EXISTS crop_variety;
CREATE TABLE crop_variety (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '品种ID',
    name VARCHAR(100) NOT NULL COMMENT '品种名称',
    category VARCHAR(50) NOT NULL COMMENT '作物分类(小麦/玉米/大豆/花生/棉花/其他)',
    growth_period INT COMMENT '生育期(天)',
    yield_potential DECIMAL(8,2) COMMENT '理论产量潜力(kg/亩)',
    disease_resistance VARCHAR(200) COMMENT '抗病性描述',
    suitable_region VARCHAR(200) COMMENT '适宜种植区域',
    main_features TEXT COMMENT '主要特征特性',
    breeding_unit VARCHAR(200) COMMENT '育种单位',
    approved_year VARCHAR(10) COMMENT '审定年份',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category)
) ENGINE=InnoDB COMMENT='作物品种表';

-- 4.2 种植计划表
DROP TABLE IF EXISTS planting_plan;
CREATE TABLE planting_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '计划ID',
    plot_id BIGINT NOT NULL COMMENT '地块ID',
    variety_id BIGINT COMMENT '品种ID',
    plan_year INT NOT NULL COMMENT '种植年份',
    season VARCHAR(20) COMMENT '种植季节(春播/夏播/秋播/冬播)',
    planned_area DECIMAL(10,2) COMMENT '计划面积(亩)',
    actual_area DECIMAL(10,2) COMMENT '实际面积(亩)',
    sowing_date DATE COMMENT '播种日期',
    expected_harvest_date DATE COMMENT '预计收获日期',
    actual_harvest_date DATE COMMENT '实际收获日期',
    planned_yield DECIMAL(8,2) COMMENT '计划产量(kg/亩)',
    actual_yield DECIMAL(8,2) COMMENT '实际产量(kg/亩)',
    responsible_person VARCHAR(50) COMMENT '负责人',
    status VARCHAR(20) DEFAULT 'PLANNED' COMMENT '状态(PLANNED/IN_PROGRESS/HARVESTED/CANCELLED)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plot (plot_id),
    INDEX idx_year (plan_year),
    FOREIGN KEY (plot_id) REFERENCES farmland_plot(id)
) ENGINE=InnoDB COMMENT='种植计划表';

-- 4.3 作物生长记录表
DROP TABLE IF EXISTS crop_growth_record;
CREATE TABLE crop_growth_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    plan_id BIGINT NOT NULL COMMENT '种植计划ID',
    growth_stage VARCHAR(30) COMMENT '生长阶段(播种/出苗/分蘖/拔节/抽穗/灌浆/成熟)',
    record_date DATE COMMENT '记录日期',
    height DECIMAL(6,2) COMMENT '株高(cm)',
    leaf_age DECIMAL(4,2) COMMENT '叶龄',
    density INT COMMENT '密度(株/亩)',
    ndvi DECIMAL(5,3) COMMENT 'NDVI值',
    pest_situation VARCHAR(500) COMMENT '病虫害情况',
    photo_url VARCHAR(500) COMMENT '照片路径',
    weather_summary VARCHAR(300) COMMENT '天气概况',
    recorder VARCHAR(50) COMMENT '记录人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plan (plan_id),
    FOREIGN KEY (plan_id) REFERENCES planting_plan(id)
) ENGINE=InnoDB COMMENT='作物生长记录表';

-- ============================================================
-- 五、病虫害防治模块
-- ============================================================

-- 5.1 病虫害知识库
DROP TABLE IF EXISTS pest_disease_dict;
CREATE TABLE pest_disease_dict (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    name VARCHAR(100) NOT NULL COMMENT '病虫害名称',
    category VARCHAR(20) NOT NULL COMMENT '类型(病害/虫害/草害)',
    scientific_name VARCHAR(200) COMMENT '学名',
    target_crops VARCHAR(200) COMMENT '危害作物',
    symptoms TEXT COMMENT '症状描述',
    occurrence_rule TEXT COMMENT '发生规律',
    prevention_methods TEXT COMMENT '防治方法',
    recommended_pesticides VARCHAR(500) COMMENT '推荐农药',
    image_url VARCHAR(500) COMMENT '示例图片路径',
    severity_level VARCHAR(10) COMMENT '危害等级(HIGH/MEDIUM/LOW)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_category (category)
) ENGINE=InnoDB COMMENT='病虫害知识库';

-- 5.2 病虫害监测记录表
DROP TABLE IF EXISTS pest_monitor_record;
CREATE TABLE pest_monitor_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    plot_id BIGINT COMMENT '地块ID',
    pest_id BIGINT COMMENT '病虫害ID',
    severity VARCHAR(10) COMMENT '严重程度(MILD/MODERATE/SEVERE)',
    affected_area DECIMAL(8,2) COMMENT '影响面积(亩)',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    photo_url VARCHAR(500) COMMENT '照片路径',
    description TEXT COMMENT '描述',
    report_date DATE COMMENT '上报日期',
    reporter VARCHAR(50) COMMENT '上报人',
    is_verified TINYINT DEFAULT 0 COMMENT '是否专家确认',
    verified_by VARCHAR(50) COMMENT '确认人',
    control_measures VARCHAR(500) COMMENT '防治措施',
    control_effect VARCHAR(20) COMMENT '防治效果(EXCELLENT/GOOD/FAIR/POOR)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plot (plot_id),
    INDEX idx_pest (pest_id),
    INDEX idx_report_date (report_date)
) ENGINE=InnoDB COMMENT='病虫害监测记录表';

-- 5.3 农药使用台账表
DROP TABLE IF EXISTS pesticide_usage;
CREATE TABLE pesticide_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    plot_id BIGINT COMMENT '地块ID',
    plan_id BIGINT COMMENT '种植计划ID',
    pesticide_name VARCHAR(200) NOT NULL COMMENT '农药名称',
    pesticide_type VARCHAR(50) COMMENT '农药类型(杀虫剂/杀菌剂/除草剂/其他)',
    active_ingredient VARCHAR(200) COMMENT '有效成分',
    dosage DECIMAL(8,2) COMMENT '用量(g或ml/亩)',
    dilution_ratio VARCHAR(20) COMMENT '稀释倍数',
    application_date DATE COMMENT '施用日期',
    application_method VARCHAR(50) COMMENT '施用方法(喷雾/撒施/灌根/拌种)',
    target_pest VARCHAR(200) COMMENT '防治对象',
    safety_interval INT COMMENT '安全间隔期(天)',
    operator_name VARCHAR(50) COMMENT '操作人',
    weather_condition VARCHAR(100) COMMENT '天气状况',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plot (plot_id),
    INDEX idx_application_date (application_date)
) ENGINE=InnoDB COMMENT='农药使用台账表';

-- ============================================================
-- 六、灌溉管理模块
-- ============================================================

-- 6.1 水源信息表
DROP TABLE IF EXISTS water_source;
CREATE TABLE water_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '水源ID',
    code VARCHAR(50) NOT NULL COMMENT '水源编号',
    name VARCHAR(100) NOT NULL COMMENT '水源名称',
    source_type VARCHAR(20) NOT NULL COMMENT '水源类型(机井/河流/水库/引黄/坑塘)',
    total_capacity DECIMAL(12,2) COMMENT '总容量(立方米)',
    current_capacity DECIMAL(12,2) COMMENT '当前容量(立方米)',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    org_id BIGINT COMMENT '管辖组织ID',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1使用中 2维护中)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_source_type (source_type)
) ENGINE=InnoDB COMMENT='水源信息表';

-- 6.2 机井信息表
DROP TABLE IF EXISTS irrigation_well;
CREATE TABLE irrigation_well (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '机井ID',
    water_source_id BIGINT COMMENT '水源ID',
    code VARCHAR(50) NOT NULL COMMENT '机井编号',
    depth DECIMAL(8,2) COMMENT '井深(米)',
    water_output DECIMAL(8,2) COMMENT '出水量(m³/h)',
    pump_power DECIMAL(8,2) COMMENT '水泵功率(kW)',
    irrigation_area DECIMAL(8,2) COMMENT '可灌溉面积(亩)',
    construction_year VARCHAR(10) COMMENT '建设年份',
    last_maintenance DATE COMMENT '最近维护日期',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态(NORMAL/MAINTENANCE/ABANDONED)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (water_source_id) REFERENCES water_source(id)
) ENGINE=InnoDB COMMENT='机井信息表';

-- 6.3 灌溉记录表
DROP TABLE IF EXISTS irrigation_record;
CREATE TABLE irrigation_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    plot_id BIGINT COMMENT '地块ID',
    well_id BIGINT COMMENT '机井ID',
    irrigation_date DATE COMMENT '灌溉日期',
    water_volume DECIMAL(8,2) COMMENT '用水量(m³)',
    irrigation_method VARCHAR(30) COMMENT '灌溉方式(漫灌/喷灌/滴灌/渗灌)',
    duration_hours DECIMAL(4,1) COMMENT '灌溉时长(小时)',
    operator VARCHAR(50) COMMENT '操作人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plot (plot_id),
    INDEX idx_date (irrigation_date)
) ENGINE=InnoDB COMMENT='灌溉记录表';

-- ============================================================
-- 七、气象与环境监测模块
-- ============================================================

-- 7.1 气象数据表
DROP TABLE IF EXISTS weather_data;
CREATE TABLE weather_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    record_date DATE NOT NULL COMMENT '日期',
    record_time TIME COMMENT '时间',
    temperature DECIMAL(5,2) COMMENT '温度(℃)',
    max_temperature DECIMAL(5,2) COMMENT '最高温度(℃)',
    min_temperature DECIMAL(5,2) COMMENT '最低温度(℃)',
    humidity DECIMAL(5,2) COMMENT '湿度(%)',
    precipitation DECIMAL(6,2) COMMENT '降水量(mm)',
    wind_speed DECIMAL(5,2) COMMENT '风速(m/s)',
    wind_direction VARCHAR(10) COMMENT '风向',
    sunshine_hours DECIMAL(4,1) COMMENT '日照时长(小时)',
    pressure DECIMAL(7,2) COMMENT '气压(hPa)',
    data_source VARCHAR(50) COMMENT '数据来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_date (record_date)
) ENGINE=InnoDB COMMENT='气象数据表';

-- 7.2 灾害预警表
DROP TABLE IF EXISTS disaster_warning;
CREATE TABLE disaster_warning (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预警ID',
    warning_type VARCHAR(30) NOT NULL COMMENT '预警类型(干旱/洪涝/霜冻/干热风/冰雹/大风)',
    warning_level VARCHAR(10) NOT NULL COMMENT '预警等级(RED/ORANGE/YELLOW/BLUE)',
    title VARCHAR(200) NOT NULL COMMENT '预警标题',
    content TEXT COMMENT '预警内容',
    affected_areas VARCHAR(500) COMMENT '影响区域',
    warning_time DATETIME COMMENT '预警时间',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    suggested_actions TEXT COMMENT '建议措施',
    is_sent TINYINT DEFAULT 0 COMMENT '是否已推送',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_warning_time (warning_time),
    INDEX idx_warning_type (warning_type)
) ENGINE=InnoDB COMMENT='灾害预警表';

-- ============================================================
-- 八、AI智能助手模块
-- ============================================================

-- 8.1 AI对话记录表
DROP TABLE IF EXISTS ai_conversation;
CREATE TABLE ai_conversation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '对话ID',
    user_id BIGINT COMMENT '用户ID',
    session_id VARCHAR(100) COMMENT '会话ID',
    question TEXT NOT NULL COMMENT '用户问题',
    answer TEXT COMMENT 'AI回答',
    model VARCHAR(50) DEFAULT 'deepseek' COMMENT 'AI模型',
    tokens_used INT COMMENT '消耗Token数',
    rating TINYINT COMMENT '用户评分(1-5)',
    category VARCHAR(30) COMMENT '问题分类(农技/施肥/病虫害/政策/其他)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_session (session_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB COMMENT='AI对话记录表';

-- 8.2 AI知识库表
DROP TABLE IF EXISTS ai_knowledge_base;
CREATE TABLE ai_knowledge_base (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '知识ID',
    title VARCHAR(200) NOT NULL COMMENT '知识标题',
    content TEXT NOT NULL COMMENT '知识内容',
    category VARCHAR(30) COMMENT '分类(政策法规/种植技术/施肥技术/植保技术/土壤知识)',
    source VARCHAR(200) COMMENT '来源',
    keywords VARCHAR(500) COMMENT '关键词',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FULLTEXT INDEX ft_knowledge (title, content, keywords)
) ENGINE=InnoDB COMMENT='AI知识库表';

-- 8.3 AI诊断记录表
DROP TABLE IF EXISTS ai_diagnosis_record;
CREATE TABLE ai_diagnosis_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '诊断ID',
    user_id BIGINT COMMENT '用户ID',
    plot_id BIGINT COMMENT '地块ID',
    image_url VARCHAR(500) COMMENT '上传图片路径',
    diagnosis_result VARCHAR(200) COMMENT '诊断结果',
    confidence DECIMAL(5,2) COMMENT '置信度(%)',
    suggested_treatment TEXT COMMENT '建议治疗方案',
    is_confirmed TINYINT DEFAULT 0 COMMENT '是否专家确认',
    confirmed_by VARCHAR(50) COMMENT '确认专家',
    confirmed_result VARCHAR(200) COMMENT '专家确认结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id)
) ENGINE=InnoDB COMMENT='AI诊断记录表';

-- ============================================================
-- 九、数据大屏模块
-- ============================================================

-- 9.1 报表模板表
DROP TABLE IF EXISTS report_template;
CREATE TABLE report_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type VARCHAR(30) COMMENT '模板类型(FARMLAND/FERTILIZER/CROP/PEST/COMPREHENSIVE)',
    description VARCHAR(300) COMMENT '模板描述',
    query_sql TEXT COMMENT '查询SQL',
    template_params JSON COMMENT '模板参数(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='报表模板表';

-- 9.2 报表生成记录表
DROP TABLE IF EXISTS report_record;
CREATE TABLE report_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报表ID',
    template_id BIGINT COMMENT '模板ID',
    report_name VARCHAR(200) NOT NULL COMMENT '报表名称',
    report_type VARCHAR(30) COMMENT '报表类型',
    params JSON COMMENT '生成参数',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_type VARCHAR(10) COMMENT '文件类型(EXCEL/PDF/WORD)',
    generate_time DATETIME COMMENT '生成时间',
    creator_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_template (template_id)
) ENGINE=InnoDB COMMENT='报表生成记录表';

-- ============================================================
-- 十、文件管理表
-- ============================================================

DROP TABLE IF EXISTS sys_file;
CREATE TABLE sys_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文件ID',
    original_name VARCHAR(300) NOT NULL COMMENT '原始文件名',
    storage_name VARCHAR(300) NOT NULL COMMENT '存储文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型(MIME)',
    file_ext VARCHAR(20) COMMENT '文件扩展名',
    module VARCHAR(30) COMMENT '所属模块',
    biz_id BIGINT COMMENT '业务ID',
    upload_user VARCHAR(50) COMMENT '上传人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_module_biz (module, biz_id)
) ENGINE=InnoDB COMMENT='文件管理表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 组织机构
INSERT INTO sys_org (id, name, parent_id, org_type, district_code, leader, phone, address, sort_order) VALUES
(1, '商丘市农业农村局', 0, '市局', '411400', '张局长', '0370-3288888', '商丘市府前路1号', 0),
(2, '梁园区农业农村局', 1, '县局', '411402', '李局长', '0370-2288101', '梁园区锦绣路66号', 1),
(3, '睢阳区农业农村局', 1, '县局', '411403', '王局长', '0370-3288202', '睢阳区雪苑路1号', 2),
(4, '民权县农业农村局', 1, '县局', '411421', '赵局长', '0370-8588103', '民权县秋水东路56号', 3),
(5, '睢县农业农村局', 1, '县局', '411422', '刘局长', '0370-8168104', '睢县凤城大道中段', 4),
(6, '宁陵县农业农村局', 1, '县局', '411423', '陈局长', '0370-7858105', '宁陵县永乐北路88号', 5),
(7, '柘城县农业农村局', 1, '县局', '411424', '杨局长', '0370-7268106', '柘城县未来大道99号', 6),
(8, '虞城县农业农村局', 1, '县局', '411425', '黄局长', '0370-4208107', '虞城县嵩山路168号', 7),
(9, '夏邑县农业农村局', 1, '县局', '411426', '周局长', '0370-6258108', '夏邑县和谐大道55号', 8),
(10, '永城市农业农村局', 1, '县局', '411481', '吴局长', '0370-5168109', '永城市东方大道18号', 9);

-- 角色
INSERT INTO sys_role (id, name, code, description, data_scope, sort_order) VALUES
(1, '超级管理员', 'ADMIN', '系统超级管理员，拥有所有权限', 'ALL', 0),
(2, '市局领导', 'CITY_LEADER', '市局领导，查看全市数据', 'ALL', 1),
(3, '县局管理员', 'COUNTY_ADMIN', '县局管理员，管理本县数据', 'ORG_AND_CHILD', 2),
(4, '农技人员', 'TECHNICIAN', '农业技术人员', 'ORG', 3),
(5, '巡查员', 'INSPECTOR', '田间巡查人员', 'SELF', 4),
(6, '普通用户', 'USER', '普通查询用户', 'SELF', 5);

-- 用户 (密码均为123456，BCrypt加密)
INSERT INTO sys_user (id, username, password, real_name, email, phone, org_id, position, status) VALUES
(1, 'admin', '$2b$12$5hF.ceu65e8.sNq9Z/5l5eqORJzq950BUdL1AfcVmVUdTKTUIvuwS', '系统管理员', 'admin@shangqiu.gov.cn', '13837000001', 1, '系统管理员', 1),
(2, 'zhangju', '$2b$12$5hF.ceu65e8.sNq9Z/5l5eqORJzq950BUdL1AfcVmVUdTKTUIvuwS', '张局长', 'zhangju@shangqiu.gov.cn', '13837000002', 1, '局长', 1),
(3, 'likezhang', '$2b$12$5hF.ceu65e8.sNq9Z/5l5eqORJzq950BUdL1AfcVmVUdTKTUIvuwS', '李科长', 'likezhang@shangqiu.gov.cn', '13837000003', 2, '农技科科长', 1),
(4, 'wangji', '$2b$12$5hF.ceu65e8.sNq9Z/5l5eqORJzq950BUdL1AfcVmVUdTKTUIvuwS', '王技术员', 'wangji@shangqiu.gov.cn', '13837000004', 2, '农技员', 1),
(5, 'zhaoxuncha', '$2b$12$5hF.ceu65e8.sNq9Z/5l5eqORJzq950BUdL1AfcVmVUdTKTUIvuwS', '赵巡查', 'zhaoxuncha@shangqiu.gov.cn', '13837000005', 3, '田间巡查员', 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5);

-- 菜单
INSERT INTO sys_menu (id, parent_id, name, type, path, component, icon, permission, sort_order) VALUES
-- 一级菜单
(1, 0, '系统首页', 'C', '/dashboard', 'dashboard/index', 'DataBoard', 'dashboard:view', 1),
(2, 0, '农田管理', 'M', '/farmland', NULL, 'Crop', NULL, 2),
(3, 0, '肥料管理', 'M', '/fertilizer', NULL, 'Stamp', NULL, 3),
(4, 0, '作物管理', 'M', '/crop', NULL, 'Orange', NULL, 4),
(5, 0, '病虫害防治', 'M', '/pest', NULL, 'Warning', NULL, 5),
(6, 0, '灌溉管理', 'M', '/irrigation', NULL, 'Dish', NULL, 6),
(7, 0, '气象监测', 'M', '/weather', NULL, 'Cloudy', NULL, 7),
(8, 0, 'AI智能助手', 'M', '/ai', NULL, 'Cpu', NULL, 8),
(9, 0, '数据大屏', 'C', '/dashboard/screen', 'dashboard/screen', 'Monitor', 'screen:view', 9),
(10, 0, '系统管理', 'M', '/system', NULL, 'Setting', NULL, 10),
-- 农田管理子菜单
(21, 2, '地块管理', 'C', '/farmland/plot', 'farmland/plot/index', 'Grid', 'farmland:plot:list', 1),
(22, 2, '土壤信息', 'C', '/farmland/soil', 'farmland/soil/index', 'TrendCharts', 'farmland:soil:list', 2),
(23, 2, '质量等级', 'C', '/farmland/quality', 'farmland/quality/index', 'Medal', 'farmland:quality:list', 3),
-- 肥料管理子菜单
(31, 3, '产品管理', 'C', '/fertilizer/product', 'fertilizer/product/index', 'Box', 'fertilizer:product:list', 1),
(32, 3, '养分分析', 'C', '/fertilizer/nutrient', 'fertilizer/nutrient/index', 'PieChart', 'fertilizer:nutrient:list', 2),
(33, 3, '企业画像', 'C', '/fertilizer/company', 'fertilizer/company/index', 'OfficeBuilding', 'fertilizer:company:list', 3),
(34, 3, '趋势分析', 'C', '/fertilizer/trend', 'fertilizer/trend/index', 'DataLine', 'fertilizer:trend:list', 4),
(35, 3, '施肥推荐', 'C', '/fertilizer/recommend', 'fertilizer/recommend/index', 'MagicStick', 'fertilizer:recommend:list', 5),
-- 作物管理子菜单
(41, 4, '品种管理', 'C', '/crop/variety', 'crop/variety/index', 'Collection', 'crop:variety:list', 1),
(42, 4, '种植计划', 'C', '/crop/plan', 'crop/plan/index', 'Calendar', 'crop:plan:list', 2),
(43, 4, '生长监测', 'C', '/crop/growth', 'crop/growth/index', 'TrendCharts', 'crop:growth:list', 3),
-- 病虫害子菜单
(51, 5, '知识库', 'C', '/pest/knowledge', 'pest/knowledge/index', 'Reading', 'pest:knowledge:list', 1),
(52, 5, '监测记录', 'C', '/pest/monitor', 'pest/monitor/index', 'WarningFilled', 'pest:monitor:list', 2),
(53, 5, '农药台账', 'C', '/pest/pesticide', 'pest/pesticide/index', 'Notebook', 'pest:pesticide:list', 3),
-- 灌溉管理子菜单
(61, 6, '水源管理', 'C', '/irrigation/source', 'irrigation/source/index', 'Watermelon', 'irrigation:source:list', 1),
(62, 6, '机井管理', 'C', '/irrigation/well', 'irrigation/well/index', 'Aim', 'irrigation:well:list', 2),
(63, 6, '灌溉记录', 'C', '/irrigation/record', 'irrigation/record/index', 'List', 'irrigation:record:list', 3),
-- 气象监测子菜单
(71, 7, '气象数据', 'C', '/weather/data', 'weather/data/index', 'Sunny', 'weather:data:list', 1),
(72, 7, '灾害预警', 'C', '/weather/warning', 'weather/warning/index', 'Bell', 'weather:warning:list', 2),
-- AI智能助手子菜单
(81, 8, '农技问答', 'C', '/ai/chat', 'ai/chat/index', 'ChatDotRound', 'ai:chat:use', 1),
(82, 8, '病虫害诊断', 'C', '/ai/diagnosis', 'ai/diagnosis/index', 'Camera', 'ai:diagnosis:use', 2),
(83, 8, '智能报告', 'C', '/ai/report', 'ai/report/index', 'Document', 'ai:report:use', 3),
(84, 8, '知识库管理', 'C', '/ai/knowledge', 'ai/knowledge/index', 'CollectionTag', 'ai:knowledge:manage', 4),
-- 系统管理子菜单
(101, 10, '用户管理', 'C', '/system/user', 'system/user/index', 'User', 'system:user:list', 1),
(102, 10, '角色管理', 'C', '/system/role', 'system/role/index', 'UserFilled', 'system:role:list', 2),
(103, 10, '菜单管理', 'C', '/system/menu', 'system/menu/index', 'Menu', 'system:menu:list', 3),
(104, 10, '组织管理', 'C', '/system/org', 'system/org/index', 'OfficeBuilding', 'system:org:list', 4),
(105, 10, '操作日志', 'C', '/system/log', 'system/log/index', 'Tickets', 'system:log:list', 5),
(106, 10, '数据字典', 'C', '/system/dict', 'system/dict/index', 'Notebook', 'system:dict:list', 6);

-- 为管理员角色分配所有菜单权限
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 数据字典
INSERT INTO sys_dict (dict_type, dict_label, dict_value, sort_order) VALUES
('land_type', '水田', 'PADDY', 1),
('land_type', '水浇地', 'IRRIGATED', 2),
('land_type', '旱地', 'DRY', 3),
('soil_type', '潮土', 'CHAO_SOIL', 1),
('soil_type', '褐土', 'CINNAMON_SOIL', 2),
('soil_type', '砂姜黑土', 'SHAJIANG_BLACK', 3),
('soil_type', '盐碱土', 'SALINE_ALKALI', 4),
('crop_category', '小麦', 'WHEAT', 1),
('crop_category', '玉米', 'CORN', 2),
('crop_category', '大豆', 'SOYBEAN', 3),
('crop_category', '花生', 'PEANUT', 4),
('crop_category', '棉花', 'COTTON', 5),
('fertilizer_form', '粉剂', 'POWDER', 1),
('fertilizer_form', '颗粒', 'GRANULAR', 2),
('fertilizer_form', '液体', 'LIQUID', 3),
('fertilizer_form', '水剂', 'AQUEOUS', 4);

-- 地块测试数据
INSERT INTO farmland_plot (code, name, area, ownership, land_type, soil_type, longitude, latitude, address, district_code, org_id, current_crop, quality_grade, is_high_standard, irrigation_type) VALUES
('SQ-001', '梁园区李庄乡张楼村东地块', 156.50, '集体', '水浇地', '潮土', 115.6543, 34.4321, '商丘市梁园区李庄乡张楼村', '411402', 2, '小麦', 4, 1, '喷灌'),
('SQ-002', '梁园区李庄乡张楼村西地块', 203.20, '集体', '水浇地', '潮土', 115.6501, 34.4315, '商丘市梁园区李庄乡张楼村', '411402', 2, '小麦', 3, 1, '滴灌'),
('SQ-003', '梁园区谢集镇尚楼村南地块', 320.00, '集体', '旱地', '褐土', 115.5821, 34.3890, '商丘市梁园区谢集镇尚楼村', '411402', 2, '玉米', 5, 0, '漫灌'),
('SQ-004', '睢阳区坞墙镇李油坊村地块', 185.80, '集体', '水浇地', '砂姜黑土', 115.5342, 34.3210, '商丘市睢阳区坞墙镇李油坊村', '411403', 3, '大豆', 5, 1, '喷灌'),
('SQ-005', '睢阳区毛堌堆镇胡小庙村地块', 245.60, '集体', '水浇地', '潮土', 115.5123, 34.2987, '商丘市睢阳区毛堌堆镇胡小庙村', '411403', 3, '小麦', 4, 1, '滴灌'),
('SQ-006', '民权县花园乡赵洪坡村地块', 432.10, '集体', '旱地', '盐碱土', 115.1345, 34.6543, '商丘市民权县花园乡赵洪坡村', '411421', 4, '花生', 6, 0, '漫灌'),
('SQ-007', '民权县野岗镇孟庄村地块', 298.30, '集体', '水浇地', '潮土', 115.2011, 34.6301, '商丘市民权县野岗镇孟庄村', '411421', 4, '玉米', 5, 1, '喷灌');

-- 土壤采样测试数据
INSERT INTO soil_sample (plot_id, sample_code, sample_date, sample_depth, organic_matter, total_n, available_p, available_k, ph, tester) VALUES
(1, 'TR202401-001', '2024-03-15', '0-20', 18.520, 1.120, 25.300, 156.800, 7.20, '王技术员'),
(1, 'TR202401-002', '2024-03-15', '20-40', 15.340, 0.950, 18.600, 132.500, 7.35, '王技术员'),
(2, 'TR202401-003', '2024-03-16', '0-20', 20.100, 1.280, 32.100, 178.200, 6.85, '王技术员'),
(3, 'TR202401-004', '2024-03-17', '0-20', 14.680, 0.890, 15.700, 110.300, 7.50, '王技术员'),
(4, 'TR202401-005', '2024-03-18', '0-20', 16.230, 1.050, 22.400, 145.600, 7.10, '王技术员'),
(5, 'TR202401-006', '2024-03-19', '0-20', 19.870, 1.210, 28.900, 168.400, 6.95, '王技术员');

-- 肥料产品测试数据
INSERT INTO fertilizer_product (seq_no, company_name, product_name, product_form, n_pct, p2o5_pct, k2o_pct, total_inorganic_pct, organic_matter_pct, chlorine_status, reg_no, issue_date, valid_until, province, category_label, cluster_label) VALUES
(1, '河南心连心化肥有限公司', '复混肥料', '颗粒', 0.150, 0.150, 0.150, 0.450, NULL, '不含氯', 'NY1101-2020-0001', '2020-06-15', '2025-06-14', '河南省', '6', 2),
(2, '河南心连心化肥有限公司', '复混肥料', '颗粒', 0.180, 0.120, 0.100, 0.400, NULL, '不含氯', 'NY1101-2020-0002', '2020-08-20', '2025-08-19', '河南省', '5', 1),
(3, '史丹利化肥股份有限公司', '复混肥料', '颗粒', 0.170, 0.170, 0.170, 0.510, NULL, '含氯(低氯)', 'NY1102-2021-0001', '2021-03-10', '2026-03-09', '河南省', '7', 3),
(4, '史丹利化肥股份有限公司', '复混肥料', '颗粒', 0.200, 0.100, 0.100, 0.400, NULL, '不含氯', 'NY1102-2021-0002', '2021-05-18', '2026-05-17', '河南省', '5', 1),
(5, '金正大生态工程集团股份有限公司', '复混肥料', '颗粒', 0.160, 0.160, 0.160, 0.480, NULL, '含氯(低氯)', 'NY1103-2022-0001', '2022-01-10', '2027-01-09', '河南省', '6', 2),
(6, '金正大生态工程集团股份有限公司', '有机肥料', '粉剂', 0.025, 0.015, 0.010, 0.050, 0.450, '不含氯', 'NY1103-2022-0009', '2022-06-20', '2027-06-19', '河南省', '(5,5)', 0),
(7, '安徽六国化工股份有限公司', '复混肥料', '颗粒', 0.220, 0.080, 0.100, 0.400, NULL, '含氯(中氯)', 'AH1201-2020-0001', '2020-04-08', '2025-04-07', '安徽省', '5', 1),
(8, '安徽六国化工股份有限公司', '有机肥料', '粉剂', 0.030, 0.020, 0.010, 0.060, 0.520, '不含氯', 'AH1201-2020-0002', '2020-09-12', '2025-09-11', '安徽省', '(6,6)', 0),
(9, '山东农大肥业科技有限公司', '复混肥料', '颗粒', 0.250, 0.100, 0.150, 0.500, NULL, '含氯(低氯)', 'SD1401-2021-0001', '2021-07-25', '2026-07-24', '山东省', '7', 3),
(10, '山东农大肥业科技有限公司', '有机肥料', '粉剂', 0.020, 0.015, 0.015, 0.050, 0.480, '不含氯', 'SD1401-2021-0002', '2021-10-15', '2026-10-14', '山东省', '(5,5)', 0),
(11, '湖北新洋丰肥业股份有限公司', '复混肥料', '颗粒', 0.140, 0.160, 0.150, 0.450, NULL, '不含氯', 'HB1701-2021-0001', '2021-09-01', '2026-08-31', '湖北省', '6', 2),
(12, '湖北新洋丰肥业股份有限公司', '有机-无机复混肥料', '颗粒', 0.100, 0.060, 0.040, 0.200, 0.300, '不含氯', 'HB1701-2021-0003', '2021-12-01', '2026-11-30', '湖北省', NULL, 0);

-- 肥料原料测试数据
INSERT INTO fertilizer_ingredient (product_id, seq_no, ingredient_name, percentage) VALUES
(1, 1, '尿素', 35.500),
(1, 2, '磷酸一铵', 32.000),
(1, 3, '氯化钾', 25.000),
(1, 4, '填充料', 7.500),
(2, 1, '尿素', 42.000),
(2, 2, '磷酸二铵', 26.000),
(2, 3, '硫酸钾', 20.000),
(2, 4, '填充料', 12.000),
(3, 1, '尿素', 37.000),
(3, 2, '磷酸一铵', 37.000),
(3, 3, '氯化钾', 20.000),
(3, 4, '填充料', 6.000),
(6, 1, '腐植酸', 45.000),
(6, 2, '菜籽粕', 30.000),
(6, 3, '草木灰', 15.000),
(6, 4, '骨粉', 10.000);

-- 作物品种测试数据
INSERT INTO crop_variety (name, category, growth_period, yield_potential, disease_resistance, suitable_region, main_features, breeding_unit, approved_year) VALUES
('周麦36', '小麦', 232, 650.00, '抗条锈病、中抗赤霉病', '黄淮冬麦区南片', '半冬性中晚熟品种，分蘖力强，成穗率高', '周口市农业科学院', '2021'),
('百农4199', '小麦', 228, 620.00, '抗条锈病、叶锈病', '黄淮冬麦区南片', '半冬性中熟品种，株型紧凑，抗倒伏', '河南科技学院', '2020'),
('郑单958', '玉米', 105, 700.00, '中抗大斑病、南方锈病', '黄淮海夏玉米区', '紧凑型中晚熟品种，适应性广', '河南省农业科学院', '2000'),
('豫单9953', '玉米', 102, 680.00, '抗南方锈病、中抗茎腐病', '黄淮海夏玉米区', '紧凑型中早熟品种，耐密植', '河南农业大学', '2018'),
('周豆25', '大豆', 108, 280.00, '抗大豆花叶病毒', '黄淮海夏大豆区', '有限结荚习性，蛋白质含量高', '周口市农业科学院', '2019'),
('豫花37', '花生', 125, 380.00, '抗叶斑病、网斑病', '黄淮海花生区', '珍珠豆型，出油率高', '河南省农业科学院', '2021');

-- 种植计划测试数据
INSERT INTO planting_plan (plot_id, variety_id, plan_year, season, planned_area, actual_area, sowing_date, expected_harvest_date, status, responsible_person) VALUES
(1, 1, 2024, '秋播', 156.50, 156.50, '2024-10-15', '2025-06-05', 'IN_PROGRESS', '赵巡查'),
(2, 2, 2024, '秋播', 203.20, 203.20, '2024-10-18', '2025-06-08', 'IN_PROGRESS', '赵巡查'),
(3, 3, 2024, '夏播', 320.00, 310.00, '2024-06-05', '2024-09-20', 'HARVESTED', '赵巡查'),
(4, 5, 2024, '夏播', 185.80, 185.80, '2024-06-08', '2024-10-15', 'HARVESTED', '赵巡查'),
(5, 1, 2024, '秋播', 245.60, 245.60, '2024-10-20', '2025-06-10', 'IN_PROGRESS', '赵巡查'),
(6, 6, 2024, '春播', 432.10, 420.00, '2024-04-25', '2024-08-30', 'HARVESTED', '赵巡查'),
(7, 4, 2024, '夏播', 298.30, 298.30, '2024-06-02', '2024-09-15', 'HARVESTED', '赵巡查');

-- 病虫害知识库测试数据
INSERT INTO pest_disease_dict (name, category, scientific_name, target_crops, symptoms, occurrence_rule, prevention_methods, recommended_pesticides, severity_level) VALUES
('小麦赤霉病', '病害', 'Fusarium graminearum', '小麦', '穗部出现粉红色霉层，籽粒干瘪，严重时整穗枯白', '抽穗扬花期遇连阴雨天气易发生，温度15-28℃适宜发病', '选用抗病品种，适时播种避开扬花期多雨，合理施肥', '戊唑醇、氰烯菌酯、咪鲜胺', 'HIGH'),
('小麦条锈病', '病害', 'Puccinia striiformis', '小麦', '叶片上出现鲜黄色条状锈斑，排列整齐呈虚线状', '春季气温回升、多雨多雾时易流行', '选用抗病品种，药剂拌种，早期发现及时防治', '三唑酮、烯唑醇、丙环唑', 'HIGH'),
('玉米螟', '虫害', 'Ostrinia furnacalis', '玉米', '幼虫钻蛀茎秆和果穗，造成茎折和穗腐', '一年发生2-3代，6月中下旬为一代幼虫盛期', '处理秸秆消灭越冬虫源，释放赤眼蜂生物防治', '氯虫苯甲酰胺、甲氨基阿维菌素苯甲酸盐', 'MEDIUM'),
('棉铃虫', '虫害', 'Helicoverpa armigera', '棉花/玉米/大豆', '幼虫蛀食花蕾、棉铃，造成落花落铃', '一年发生4-5代，6-9月危害严重', '种植转基因抗虫棉，诱杀成虫，合理轮作', '甲氨基阿维菌素苯甲酸盐、茚虫威', 'HIGH'),
('花生叶斑病', '病害', 'Cercospora arachidicola', '花生', '叶片出现褐色圆形斑点，严重时叶片脱落', '高温多湿季节发生严重，7-9月为发病高峰', '选用抗病品种，合理轮作，增施有机肥', '苯醚甲环唑、吡唑醚菌酯', 'MEDIUM'),
('小麦蚜虫', '虫害', 'Sitobion avenae', '小麦', '聚集在叶片和穗部吸食汁液，导致叶片发黄、籽粒不饱满', '春季气温回升后迅速繁殖，穗期危害严重', '保护天敌(瓢虫、草蛉)，合理施药', '吡虫啉、啶虫脒、高效氯氟氰菊酯', 'MEDIUM');

-- AI知识库测试数据
INSERT INTO ai_knowledge_base (title, content, category, source, keywords) VALUES
('商丘市冬小麦施肥技术指导意见', '根据测土配方施肥成果，商丘市小麦施肥应遵循"减氮、稳磷、补钾、增微"的原则。基肥：每亩施用尿素15-20公斤，磷酸二铵10-15公斤，硫酸钾5-8公斤。追肥：返青期每亩追施尿素5-8公斤。有机肥：每亩增施腐熟有机肥2000-3000公斤。', '施肥技术', '商丘市农业农村局', '小麦,施肥,测土配方,商丘'),
('小麦赤霉病综合防控技术', '小麦赤霉病是商丘市小麦生产的主要病害之一。防控策略：1.选用抗病品种（如周麦36、百农4199）；2.适时播种，避免抽穗扬花期与多雨时段重合；3.药剂防治：扬花初期施药，推荐戊唑醇悬浮剂或氰烯菌酯乳油；4.收获后及时晾晒，防止毒素积累。', '植保技术', '商丘市植保站', '赤霉病,防控,小麦,农药'),
('商丘市2024年高标准农田建设标准', '2024年商丘市高标准农田建设标准：田块平整，集中连片；灌溉保证率达到75%以上；排水标准达到10年一遇；田间道路通达度100%；耕地质量等级提升到4等以上；土壤有机质含量不低于15g/kg。每亩投资标准不低于3000元。', '政策法规', '商丘市农业农村局', '高标准农田,建设标准,2024');

-- 角色菜单权限分配（市局领导角色）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 2), (2, 21), (2, 22), (2, 23),
(2, 3), (2, 31), (2, 32), (2, 33), (2, 34), (2, 35),
(2, 4), (2, 41), (2, 42), (2, 43),
(2, 5), (2, 51), (2, 52), (2, 53),
(2, 6), (2, 61), (2, 62), (2, 63),
(2, 7), (2, 71), (2, 72),
(2, 8), (2, 81), (2, 82), (2, 83), (2, 84),
(2, 9);
