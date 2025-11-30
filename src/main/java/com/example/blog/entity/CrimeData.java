package com.example.blog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("my_data_table")
public class CrimeData {
    private String theGeom;
    private String cartodbId;
    private String theGeomWebmercator;
    private String objectid;
    private String dcDist;
    private String psa;
    private String dispatchDateTime;
    private String dispatchDate;
    private String dispatchTime;
    private String hour;
    private String dcKey;
    private String locationBlock;
    private String ucrGeneral;
    private String textGeneralCode;
    private String pointX;
    private String pointY;
    private String lat;
    private String lng;
}