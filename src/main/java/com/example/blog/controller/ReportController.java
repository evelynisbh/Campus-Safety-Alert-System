package com.example.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Report;
import com.example.blog.service.ReportService;
import com.example.blog.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/reports")
public class ReportController {
    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @Autowired
    private ReportService reportService;

    // 创建事件上报
    @PostMapping
    public Result<Report> createReport(@RequestBody Report report) {
        logger.info("收到事件上报请求: {}", report);
        try {
            // 验证必填字段
            if (report.getType() == null || report.getType().trim().isEmpty()) {
                logger.warn("事件类型为空");
                return Result.error("事件类型不能为空");
            }
            if (report.getLocation() == null || report.getLocation().trim().isEmpty()) {
                logger.warn("事件地点为空");
                return Result.error("事件地点不能为空");
            }
            if (report.getEventTime() == null) {
                logger.warn("事件时间为空");
                return Result.error("事件时间不能为空");
            }
            if (report.getDescription() == null || report.getDescription().trim().isEmpty()) {
                logger.warn("事件描述为空");
                return Result.error("事件描述不能为空");
            }
            if (report.getContact() == null || report.getContact().trim().isEmpty()) {
                logger.warn("联系方式为空");
                return Result.error("联系方式不能为空");
            }

            // 设置默认状态
            report.setStatus("pending");
            logger.info("开始保存事件上报数据");
            
            Report savedReport = reportService.createReport(report, null);
            logger.info("事件上报保存成功: {}", savedReport);
            return Result.success(savedReport);
        } catch (Exception e) {
            logger.error("创建事件上报失败", e);
            return Result.error("创建事件上报失败: " + e.getMessage());
        }
    }

    // 上传图片
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("请选择要上传的图片");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 验证文件大小（5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过5MB");
            }
            
            String imageUrl = reportService.uploadImage(file);
            return Result.success(imageUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    // 更新事件上报
    @PutMapping("/{id}")
    public Result<Report> updateReport(
            @PathVariable Long id,
            @RequestBody Report report) {
        try {
            report.setId(id);
            Report updatedReport = reportService.updateReport(report, null);
            return Result.success(updatedReport);
        } catch (Exception e) {
            return Result.error("更新事件上报失败: " + e.getMessage());
        }
    }

    // 分页查询事件上报
    @GetMapping
    public Result<Page<Report>> getReportPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        try {
            Page<Report> page = reportService.getReportPage(pageNum, pageSize, type, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取事件列表失败: " + e.getMessage());
        }
    }

    // 获取事件详情
    @GetMapping("/{id}")
    public Result<Report> getReportById(@PathVariable Long id) {
        try {
            Report report = reportService.getReportById(id);
            return Result.success(report);
        } catch (Exception e) {
            return Result.error("获取事件详情失败: " + e.getMessage());
        }
    }

    // 删除事件上报
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteReport(@PathVariable Long id) {
        try {
            boolean success = reportService.deleteReport(id);
            return Result.success(success);
        } catch (Exception e) {
            return Result.error("删除事件上报失败: " + e.getMessage());
        }
    }

    // 更新事件状态
    @PatchMapping("/{id}/status")
    public Result<Boolean> updateReportStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        logger.info("收到更新事件状态请求: id={}, body={}", id, body);
        try {
            String status = body.get("status");
            String rejectReason = body.get("rejectReason");
            String updatedBy = body.get("updatedBy");

            if (status == null) {
                logger.warn("状态不能为空");
                return Result.error("状态不能为空");
            }

            // 验证状态值
            if (!isValidStatus(status)) {
                logger.warn("无效的状态值: {}", status);
                return Result.error("无效的状态值");
            }

            // 如果是驳回状态，必须提供驳回原因
            if ("rejected".equals(status) && (rejectReason == null || rejectReason.trim().isEmpty())) {
                logger.warn("驳回状态必须提供驳回原因");
                return Result.error("驳回状态必须提供驳回原因");
            }

            boolean success = reportService.updateReportStatus(id, status, rejectReason, updatedBy);
            logger.info("事件状态更新成功: id={}, status={}", id, status);
            return Result.success(success);
        } catch (Exception e) {
            logger.error("更新事件状态失败: id=" + id, e);
            return Result.error("更新事件状态失败: " + e.getMessage());
        }
    }

    // 验证状态值是否有效
    private boolean isValidStatus(String status) {
        return status != null && status.matches("^(pending|processing|resolved|rejected|closed)$");
    }
} 