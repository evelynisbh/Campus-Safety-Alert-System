package com.example.blog.service;

import com.example.blog.entity.CrimeData;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface CrimeDataService {
    
    Page<CrimeData> getCrimeData(int current, int size, String type, String dateFrom, String dateTo);
    
    List<Map<String, Object>> getCrimesByType();
    
    List<Map<String, Object>> getCrimesByDate();
    
    List<Map<String, Object>> getCrimesByHour();
    
    List<CrimeData> getMapMarkers(int limit);
    
    List<CrimeData> searchCrimes(String keyword);
}