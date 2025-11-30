package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.blog.entity.CrimeData;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface CrimeDataMapper extends BaseMapper<CrimeData> {

    @Select("SELECT ucr_general, COUNT(*) as count FROM my_data_table GROUP BY ucr_general")
    List<Map<String, Object>> countByType();

    @Select("SELECT dispatch_date, COUNT(*) as count FROM my_data_table GROUP BY dispatch_date ORDER BY dispatch_date")
    List<Map<String, Object>> countByDate();

    @Select("SELECT hour, COUNT(*) as count FROM my_data_table GROUP BY hour ORDER BY hour")
    List<Map<String, Object>> countByHour();

    @Select("SELECT * FROM my_data_table WHERE lat IS NOT NULL AND lng IS NOT NULL LIMIT #{limit}")
    List<CrimeData> findWithCoordinates(@Param("limit") int limit);
    
    @Select("SELECT * FROM my_data_table WHERE text_general_code LIKE CONCAT('%', #{keyword}, '%') OR location_block LIKE CONCAT('%', #{keyword}, '%')")
    List<CrimeData> searchByKeyword(@Param("keyword") String keyword);
}