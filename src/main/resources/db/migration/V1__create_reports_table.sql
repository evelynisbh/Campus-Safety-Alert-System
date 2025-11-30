CREATE TABLE reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(20) NOT NULL COMMENT '事件类型：security-安全隐患, dispute-矛盾纠纷, accident-意外事故, theft-财物失窃, other-其他事件',
    location VARCHAR(255) NOT NULL COMMENT '事件地点',
    event_time DATETIME NOT NULL COMMENT '事件发生时间',
    description TEXT NOT NULL COMMENT '事件描述',
    images TEXT COMMENT '现场图片，多个图片URL用逗号分隔',
    contact VARCHAR(20) NOT NULL COMMENT '联系方式',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '处理状态：pending-待处理, processing-处理中, resolved-已解决, closed-已关闭',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_event_time (event_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事件上报表'; 