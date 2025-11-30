package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blog.entity.Report;
import com.example.blog.mapper.ReportMapper;
import com.example.blog.service.ReportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    @Transactional
    public Report createReport(Report report, List<MultipartFile> images) {
        // 设置初始状态和创建时间
        report.setStatus("pending");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        
        // 保存报告
        save(report);
        return report;
    }

    @Override
    @Transactional
    public Report updateReport(Report report, List<MultipartFile> images) {
        // 获取原有报告
        Report existingReport = getById(report.getId());
        if (existingReport == null) {
            throw new RuntimeException("报告不存在");
        }
        
        // 更新报告
        report.setUpdatedAt(LocalDateTime.now());
        updateById(report);
        return report;
    }

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!extension.matches("\\.(jpg|jpeg|png)$")) {
            throw new RuntimeException("只支持jpg、jpeg、png格式的图片");
        }

        // 验证文件大小
        if (file.getSize() > 20 * 1024 * 1024) {
            throw new RuntimeException("图片大小不能超过20MB");
        }

        try {
            // 生成新的文件名
            String filename = UUID.randomUUID().toString() + extension;
            File dest = new File(uploadPath + filename);
            
            // 确保目录存在
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            
            // 保存文件
            file.transferTo(dest);
            
            // 返回文件访问路径
            return filename;
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
    }

    @Override
    public Page<Report> getReportPage(Integer pageNum, Integer pageSize, String type, String status) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Report::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Report::getStatus, status);
        }
        
        // 按创建时间倒序排序
        wrapper.orderByDesc(Report::getCreatedAt);
        
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Report getReportById(Long id) {
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }
        return report;
    }

    @Override
    @Transactional
    public boolean deleteReport(Long id) {
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }

        // 删除关联的图片文件
        if (report.getImages() != null && !report.getImages().isEmpty()) {
            String[] imageUrls = report.getImages().split(",");
            for (String imageUrl : imageUrls) {
                File file = new File(uploadPath + imageUrl);
                if (file.exists()) {
                    file.delete();
                }
            }
        }

        return removeById(id);
    }

    @Override
    @Transactional
    public boolean updateReportStatus(Long id, String status, String rejectReason, String updatedBy) {
        // 获取原有报告
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }

        // 验证状态值
        if (!isValidStatus(status)) {
            throw new RuntimeException("无效的状态值");
        }

        // 更新报告状态
        Report updateReport = new Report();
        updateReport.setId(id);
        updateReport.setStatus(status);
        updateReport.setUpdatedAt(LocalDateTime.now());
        updateReport.setUpdatedBy(updatedBy);

        // 如果是驳回状态，保存驳回原因
        if ("rejected".equals(status)) {
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new RuntimeException("驳回状态必须提供驳回原因");
            }
            // 这里可以添加保存驳回原因的逻辑，比如保存到另一个表或者扩展字段
        }

        return updateById(updateReport);
    }

    // 验证状态值是否有效
    private boolean isValidStatus(String status) {
        return status != null && status.matches("^(pending|processing|resolved|rejected|closed)$");
    }
} 