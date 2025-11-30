package com.example.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Report;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ReportService extends IService<Report> {
    // 创建报告
    Report createReport(Report report, List<MultipartFile> images);
    
    // 更新报告
    Report updateReport(Report report, List<MultipartFile> images);
    
    // 上传单张图片
    String uploadImage(MultipartFile file);
    
    // 分页查询报告
    Page<Report> getReportPage(Integer pageNum, Integer pageSize, String type, String status);
    
    // 获取报告详情
    Report getReportById(Long id);
    
    // 删除报告
    boolean deleteReport(Long id);
    
    // 更新报告状态
    boolean updateReportStatus(Long id, String status, String rejectReason, String updatedBy);
} 