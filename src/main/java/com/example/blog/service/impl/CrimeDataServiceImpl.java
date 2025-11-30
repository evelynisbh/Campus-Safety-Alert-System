package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.CrimeData;
import com.example.blog.mapper.CrimeDataMapper;
import com.example.blog.service.CrimeDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CrimeDataServiceImpl implements CrimeDataService {

    @Autowired
    private CrimeDataMapper crimeDataMapper;
    
    @Override
    public Page<CrimeData> getCrimeData(int current, int size, String type, String dateFrom, String dateTo) {
        Page<CrimeData> page = new Page<>(current, size);
        LambdaQueryWrapper<CrimeData> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(type)) {
            queryWrapper.eq(CrimeData::getUcrGeneral, type);
        }
        
        if (StringUtils.hasText(dateFrom)) {
            queryWrapper.ge(CrimeData::getDispatchDate, dateFrom);
        }
        
        if (StringUtils.hasText(dateTo)) {
            queryWrapper.le(CrimeData::getDispatchDate, dateTo);
        }
        
        return crimeDataMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public List<Map<String, Object>> getCrimesByType() {
        return crimeDataMapper.countByType();
    }
    
    @Override
    public List<Map<String, Object>> getCrimesByDate() {
        return crimeDataMapper.countByDate();
    }
    
    @Override
    public List<Map<String, Object>> getCrimesByHour() {
        return crimeDataMapper.countByHour();
    }
    
    @Override
    public List<CrimeData> getMapMarkers(int limit) {
        return crimeDataMapper.findWithCoordinates(limit);
    }
    
    @Override
    public List<CrimeData> searchCrimes(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Collections.emptyList();
        }
        return crimeDataMapper.searchByKeyword(keyword);
    }
}