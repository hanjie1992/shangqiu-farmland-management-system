package com.sqnu.server.module.crop.service;

import com.sqnu.server.module.crop.dto.PlantingPlanDTO;
import com.sqnu.server.module.crop.entity.PlantingPlan;
import com.sqnu.server.module.crop.repository.PlantingPlanRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * 种植计划服务层
 */
@Service
@RequiredArgsConstructor
public class PlantingPlanService {

    private final PlantingPlanRepository plantingPlanRepository;

    /**
     * 分页查询种植计划
     *
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @param plotId 地块ID（可选）
     * @param year   计划年份（可选）
     * @param status 状态筛选（可选）
     * @return 分页结果
     */
    public Page<PlantingPlan> page(int page, int size, Long plotId, Integer year, String status) {
        Specification<PlantingPlan> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            if (year != null) {
                predicates.add(criteriaBuilder.equal(root.get("planYear"), year));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return plantingPlanRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询种植计划详情
     */
    public PlantingPlan getById(Long id) {
        return plantingPlanRepository.findById(id).orElse(null);
    }

    /**
     * 新增种植计划
     */
    @Transactional
    public PlantingPlan create(PlantingPlanDTO dto) {
        PlantingPlan plan = new PlantingPlan();
        copyFromDTO(plan, dto);
        return plantingPlanRepository.save(plan);
    }

    /**
     * 更新种植计划
     */
    @Transactional
    public PlantingPlan update(Long id, PlantingPlanDTO dto) {
        PlantingPlan plan = getById(id);
        if (plan == null) {
            return null;
        }
        copyFromDTO(plan, dto);
        return plantingPlanRepository.save(plan);
    }

    /**
     * 删除种植计划
     */
    @Transactional
    public void delete(Long id) {
        plantingPlanRepository.deleteById(id);
    }

    /**
     * 获取种植面积统计（按作物类型汇总某年各作物的总种植面积）
     *
     * @param year 统计年份
     * @return 作物类型及总面积的统计列表
     */
    public List<Map<String, Object>> getAreaStats(Integer year) {
        List<PlantingPlan> plans = plantingPlanRepository.findByPlanYear(year);
        // 按状态分组汇总面积
        Map<String, BigDecimal> areaByCrop = new LinkedHashMap<>();
        for (PlantingPlan plan : plans) {
            String season = plan.getSeason() != null ? plan.getSeason() : "未知";
            BigDecimal area = plan.getPlannedArea() != null ? plan.getPlannedArea() : BigDecimal.ZERO;
            areaByCrop.merge(season, area, BigDecimal::add);
        }
        List<Map<String, Object>> stats = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : areaByCrop.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("season", entry.getKey());
            item.put("totalArea", entry.getValue());
            item.put("planCount", plans.stream().filter(p -> Objects.equals(p.getSeason(), entry.getKey())).count());
            stats.add(item);
        }
        return stats;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(PlantingPlan plan, PlantingPlanDTO dto) {
        plan.setPlotId(dto.getPlotId());
        plan.setVarietyId(dto.getVarietyId());
        plan.setPlanYear(dto.getPlanYear());
        plan.setSeason(dto.getSeason());
        plan.setPlannedArea(dto.getPlannedArea());
        plan.setActualArea(dto.getActualArea());
        plan.setSowingDate(dto.getSowingDate());
        plan.setExpectedHarvestDate(dto.getExpectedHarvestDate());
        plan.setActualHarvestDate(dto.getActualHarvestDate());
        plan.setPlannedYield(dto.getPlannedYield());
        plan.setActualYield(dto.getActualYield());
        plan.setResponsiblePerson(dto.getResponsiblePerson());
        plan.setStatus(dto.getStatus());
    }
}
