package com.example.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.Result;
import com.example.blog.entity.CrimeData;
import com.example.blog.service.CrimeDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crime")
@CrossOrigin(origins = "http://localhost:3001", allowCredentials = "true")
public class CrimeDataController {

    @Autowired
    private CrimeDataService crimeDataService;
    
    @GetMapping("/data")
    public Result<Page<CrimeData>> getCrimeData(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        Page<CrimeData> page = crimeDataService.getCrimeData(current, size, type, dateFrom, dateTo);
        return Result.success(page);
    }
    
    @GetMapping("/stats/type")
    public Result<List<Map<String, Object>>> getCrimesByType() {
        List<Map<String, Object>> stats = crimeDataService.getCrimesByType();
        return Result.success(stats);
    }
    
    @GetMapping("/stats/date")
    public Result<List<Map<String, Object>>> getCrimesByDate() {
        List<Map<String, Object>> stats = crimeDataService.getCrimesByDate();
        return Result.success(stats);
    }
    
    @GetMapping("/stats/hour")
    public Result<List<Map<String, Object>>> getCrimesByHour() {
        List<Map<String, Object>> stats = crimeDataService.getCrimesByHour();
        return Result.success(stats);
    }
    
    @GetMapping("/map")
    public Result<List<CrimeData>> getMapMarkers(
            @RequestParam(defaultValue = "1000") Integer limit) {
        List<CrimeData> markers = crimeDataService.getMapMarkers(limit);
        return Result.success(markers);
    }
    
    @GetMapping("/search")
    public Result<List<CrimeData>> searchCrimes(
            @RequestParam String keyword) {
        List<CrimeData> results = crimeDataService.searchCrimes(keyword);
        return Result.success(results);
    }
}