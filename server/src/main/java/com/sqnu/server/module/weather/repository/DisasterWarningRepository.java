package com.sqnu.server.module.weather.repository;

import com.sqnu.server.module.weather.entity.DisasterWarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 灾害预警数据访问层
 */
@Repository
public interface DisasterWarningRepository extends JpaRepository<DisasterWarning, Long>, JpaSpecificationExecutor<DisasterWarning> {

    /**
     * 根据预警类型查询
     */
    List<DisasterWarning> findByWarningType(String warningType);

    /**
     * 查询当前时间处于预警开始和结束时间之间的活跃预警
     */
    List<DisasterWarning> findByStartTimeBeforeAndEndTimeAfter(LocalDateTime now1, LocalDateTime now2);
}
