package com.sqnu.server.module.pest.service;

import com.sqnu.server.module.pest.dto.PesticideUsageDTO;
import com.sqnu.server.module.pest.entity.PesticideUsage;
import com.sqnu.server.module.pest.repository.PesticideUsageRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 农药使用记录服务层
 */
@Service
@RequiredArgsConstructor
public class PesticideUsageService {

    private final PesticideUsageRepository pesticideUsageRepository;

    /**
     * 分页查询农药使用记录
     *
     * @param page      页码（从1开始）
     * @param size      每页条数
     * @param plotId    地块ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 分页结果
     */
    public Page<PesticideUsage> page(int page, int size, Long plotId, LocalDate startDate, LocalDate endDate) {
        Specification<PesticideUsage> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("applicationDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("applicationDate"), endDate));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return pesticideUsageRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询农药使用记录详情
     */
    public PesticideUsage getById(Long id) {
        return pesticideUsageRepository.findById(id).orElse(null);
    }

    /**
     * 新增农药使用记录
     */
    @Transactional
    public PesticideUsage create(PesticideUsageDTO dto) {
        PesticideUsage usage = new PesticideUsage();
        copyFromDTO(usage, dto);
        return pesticideUsageRepository.save(usage);
    }

    /**
     * 更新农药使用记录
     */
    @Transactional
    public PesticideUsage update(Long id, PesticideUsageDTO dto) {
        PesticideUsage usage = getById(id);
        if (usage == null) {
            return null;
        }
        copyFromDTO(usage, dto);
        return pesticideUsageRepository.save(usage);
    }

    /**
     * 删除农药使用记录
     */
    @Transactional
    public void delete(Long id) {
        pesticideUsageRepository.deleteById(id);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(PesticideUsage usage, PesticideUsageDTO dto) {
        usage.setPlotId(dto.getPlotId());
        usage.setPlanId(dto.getPlanId());
        usage.setPesticideName(dto.getPesticideName());
        usage.setPesticideType(dto.getPesticideType());
        usage.setActiveIngredient(dto.getActiveIngredient());
        usage.setDosage(dto.getDosage());
        usage.setDilutionRatio(dto.getDilutionRatio());
        usage.setApplicationDate(dto.getApplicationDate());
        usage.setApplicationMethod(dto.getApplicationMethod());
        usage.setTargetPest(dto.getTargetPest());
        usage.setSafetyInterval(dto.getSafetyInterval());
        usage.setOperatorName(dto.getOperatorName());
        usage.setWeatherCondition(dto.getWeatherCondition());
    }
}
