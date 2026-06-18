package com.sqnu.server.module.weather.repository;

import com.sqnu.server.module.weather.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 气象数据访问层
 */
@Repository
public interface WeatherDataRepository extends JpaRepository<WeatherData, Long>, JpaSpecificationExecutor<WeatherData> {

    /**
     * 根据日期范围查询气象数据
     */
    List<WeatherData> findByRecordDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 获取最新一条记录
     */
    WeatherData findTopByOrderByRecordDateDesc();
}
