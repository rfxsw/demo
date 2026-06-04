
DROP TABLE IF EXISTS system_parameter;
DROP TABLE IF EXISTS customer_mobile;
DROP TABLE IF EXISTS customer_info;
DROP TABLE IF EXISTS identity_discount;
DROP TABLE IF EXISTS call_rate;

CREATE TABLE call_rate (
    country_code VARCHAR(32) NOT NULL COMMENT '国家电话代码，如 +86、+1；其他国家统一使用 other_country',
    country_name VARCHAR(64) NOT NULL COMMENT '国家名称，如中国、美国、其他国家',
    rate_per_minute DECIMAL(10, 4) NOT NULL COMMENT '每分钟费率，单位：元/分钟',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (country_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通话费率表';

CREATE TABLE identity_discount (
    identity_id BIGINT NOT NULL COMMENT '身份ID',
    identity_name VARCHAR(64) NOT NULL COMMENT '身份名称',
    discount_rate DECIMAL(5, 4) NOT NULL DEFAULT 1.0000 COMMENT '折扣倍率，如0.9000表示九折，1.0000表示无折扣',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (identity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='身份折扣表';

CREATE TABLE customer_info (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '客户ID',
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    identity_id BIGINT NOT NULL COMMENT '身份ID',
    identity_name VARCHAR(64) NOT NULL COMMENT '身份名称',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_customer_identity_id (identity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户信息表';

CREATE TABLE customer_mobile (
    mobile VARCHAR(32) NOT NULL COMMENT '手机号码，不包含地区编码',
    country_code VARCHAR(32) NOT NULL COMMENT '手机号地区编码，如 +86、+1',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (mobile),
    KEY idx_customer_mobile_customer_id (customer_id),
    CONSTRAINT fk_customer_mobile_customer_id FOREIGN KEY (customer_id) REFERENCES customer_info (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户手机号表';

CREATE TABLE system_parameter (
    param_key VARCHAR(64) NOT NULL COMMENT '参数键',
    param_name VARCHAR(128) NOT NULL COMMENT '参数名称',
    param_value VARCHAR(255) NOT NULL COMMENT '参数值',
    value_type VARCHAR(32) NOT NULL COMMENT '参数值类型，如 time、decimal、string',
    description VARCHAR(255) DEFAULT NULL COMMENT '参数说明',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (param_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数表';

INSERT INTO call_rate (country_code, country_name, rate_per_minute) VALUES
('+86', '中国', 0.1000),
('+1', '美国', 0.0500),
('other_country', '其他国家', 0.5000);

INSERT INTO identity_discount (identity_id, identity_name, discount_rate) VALUES
(1, 'normal', 1.0000),
(2, 'vip', 0.9000);

INSERT INTO customer_info (name, identity_id, identity_name) VALUES
('张三', 1, 'normal'),
('李四', 2, 'vip'),
('美国被叫用户', 1, 'normal'),
('其他国家被叫用户', 1, 'normal');

INSERT INTO customer_mobile (mobile, country_code, customer_id) VALUES
('13800138000', '+86', 1),
('13700137000', '+86', 1),
('13900139000', '+86', 2),
('13600136000', '+1', 3),
('13500135000', '+999', 4);

INSERT INTO system_parameter (param_key, param_name, param_value, value_type, description) VALUES
('night_benefit_start_time', 'Night Benefit Start Time', '23:00', 'time', '夜间低谷福利时间开始'),
('night_benefit_end_time', 'Night Benefit End Time', '05:00', 'time', '夜间低谷福利时间结束，跨天'),
('night_benefit_fee_reduction', 'Night Benefit Fee Reduction', '0.02', 'decimal', '单位：元/分钟');
