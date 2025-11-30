package com.example.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reports")
public class Report {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String type;        // 事件类型
    private String location;    // 事件地点
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime eventTime;  // 事件发生时间
    private String description; // 事件描述
    private String images;      // 现场图片URL，多个用逗号分隔
    private String contact;     // 联系方式
    private String status;      // 处理状态
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;  // 创建时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;  // 更新时间
    private String createdBy;   // 创建人
    private String updatedBy;   // 更新人
} 