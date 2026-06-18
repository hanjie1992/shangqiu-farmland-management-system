package com.sqnu.server.module.irrigation.service;

import com.sqnu.server.module.irrigation.dto.IrrigationRecordDTO;
import com.sqnu.server.module.irrigation.entity.IrrigationRecord;
import com.sqnu.server.module.irrigation.repository.IrrigationRecordRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * 灌溉记录服务层
 */
@Service
@RequiredArgsConstructor
public class IrrigationRecordService {

    private final IrrigationRecordRepository irrigationRecordRepository;

    /**
     * 分页查询灌溉记录
     *
     * @param page      页码（从1开始）
     * @param size      每页条数
     * @param plotId    地块ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 分页结果
     */
    public Page<IrrigationRecord> page(int page, int size, Long plotId, LocalDate startDate, LocalDate endDate) {
        Specification<IrrigationRecord> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("irrigationDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("irrigationDate"), endDate));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return irrigationRecordRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询灌溉记录详情
     */
    public IrrigationRecord getById(Long id) {
        return irrigationRecordRepository.findById(id).orElse(null);
    }

    /**
     * 新增灌溉记录
     */
    @Transactional
    public IrrigationRecord create(IrrigationRecordDTO dto) {
        IrrigationRecord record = new IrrigationRecord();
        copyFromDTO(record, dto);
        return irrigationRecordRepository.save(record);
    }

    /**
     * 更新灌溉记录
     */
    @Transactional
    public IrrigationRecord update(Long id, IrrigationRecordDTO dto) {
        IrrigationRecord record = getById(id);
        if (record == null) {
            return null;
        }
        copyFromDTO(record, dto);
        return irrigationRecordRepository.save(record);
    }

    /**
     * 删除灌溉记录
     */
    @Transactional
    public void delete(Long id) {
        irrigationRecordRepository.deleteById(id);
    }

    /**
     * 获取用水量统计（按月份汇总指定年份的灌溉用水量）
     *
     * @param year 统计年份
     * @return 每月用水量统计列表
     */
    public List<Map<String, Object>> getWaterUsageStats(Integer year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        List<IrrigationRecord> records = irrigationRecordRepository.findByIrrigationDateBetween(startDate, endDate);

        // 初始化12个月的统计
        Map<Integer, BigDecimal> monthlyVolume = new LinkedHashMap<>();
        Map<Integer, Long> monthlyCount = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) {
            monthlyVolume.put(m, BigDecimal.ZERO);
            monthlyCount.put(m, 0L);
        }

        // 汇总各月数据
        for (IrrigationRecord record : records) {
            if (record.getIrrigationDate() != null) {
                int month = record.getIrrigationDate().getMonthValue();
                BigDecimal volume = record.getWaterVolume() != null ? record.getWaterVolume() : BigDecimal.ZERO;
                monthlyVolume.merge(month, volume, BigDecimal::add);
                monthlyCount.merge(month, 1L, Long::sum);
            }
        }

        List<Map<String, Object>> stats = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", m);
            item.put("waterVolume", monthlyVolume.get(m));
            item.put("recordCount", monthlyCount.get(m));
            stats.add(item);
        }
        return stats;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(IrrigationRecord record, IrrigationRecordDTO dto) {
        record.setPlotId(dto.getPlotId());
        record.setWellId(dto.getWellId());
        record.setIrrigationDate(dto.getIrrigationDate());
        record.setWaterVolume(dto.getWaterVolume());
        record.setIrrigationMethod(dto.getIrrigationMethod());
        record.setDurationHours(dto.getDurationHours());
        record.setOperator(dto.getOperator());
    }
}
