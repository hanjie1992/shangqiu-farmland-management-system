package com.sqnu.server.module.crop.service;

import com.sqnu.server.module.crop.dto.CropGrowthRecordDTO;
import com.sqnu.server.module.crop.entity.CropGrowthRecord;
import com.sqnu.server.module.crop.repository.CropGrowthRecordRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 作物生长记录服务层
 */
@Service
@RequiredArgsConstructor
public class CropGrowthRecordService {

    private final CropGrowthRecordRepository cropGrowthRecordRepository;

    /**
     * 分页查询作物生长记录
     *
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @param planId 种植计划ID（可选）
     * @return 分页结果
     */
    public Page<CropGrowthRecord> page(int page, int size, Long planId) {
        Specification<CropGrowthRecord> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (planId != null) {
                predicates.add(criteriaBuilder.equal(root.get("planId"), planId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return cropGrowthRecordRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询生长记录详情
     */
    public CropGrowthRecord getById(Long id) {
        return cropGrowthRecordRepository.findById(id).orElse(null);
    }

    /**
     * 新增作物生长记录
     */
    @Transactional
    public CropGrowthRecord create(CropGrowthRecordDTO dto) {
        CropGrowthRecord record = new CropGrowthRecord();
        copyFromDTO(record, dto);
        return cropGrowthRecordRepository.save(record);
    }

    /**
     * 更新作物生长记录
     */
    @Transactional
    public CropGrowthRecord update(Long id, CropGrowthRecordDTO dto) {
        CropGrowthRecord record = getById(id);
        if (record == null) {
            return null;
        }
        copyFromDTO(record, dto);
        return cropGrowthRecordRepository.save(record);
    }

    /**
     * 删除作物生长记录
     */
    @Transactional
    public void delete(Long id) {
        cropGrowthRecordRepository.deleteById(id);
    }

    /**
     * 获取作物生长曲线数据（用于图表展示株高/NDVI随时间的变化）
     *
     * @param planId 种植计划ID
     * @return 包含记录日期、株高、NDVI的时间序列数据
     */
    public List<Map<String, Object>> getGrowthChart(Long planId) {
        List<CropGrowthRecord> records = cropGrowthRecordRepository.findByPlanIdOrderByRecordDate(planId);
        records.sort(Comparator.comparing(CropGrowthRecord::getRecordDate));
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (CropGrowthRecord record : records) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", record.getRecordDate());
            point.put("growthStage", record.getGrowthStage());
            point.put("height", record.getHeight());
            point.put("ndvi", record.getNdvi());
            point.put("density", record.getDensity());
            chartData.add(point);
        }
        return chartData;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(CropGrowthRecord record, CropGrowthRecordDTO dto) {
        record.setPlanId(dto.getPlanId());
        record.setGrowthStage(dto.getGrowthStage());
        record.setRecordDate(dto.getRecordDate());
        record.setHeight(dto.getHeight());
        record.setLeafAge(dto.getLeafAge());
        record.setDensity(dto.getDensity());
        record.setNdvi(dto.getNdvi());
        record.setPestSituation(dto.getPestSituation());
        record.setPhotoUrl(dto.getPhotoUrl());
        record.setWeatherSummary(dto.getWeatherSummary());
        record.setRecorder(dto.getRecorder());
    }
}
