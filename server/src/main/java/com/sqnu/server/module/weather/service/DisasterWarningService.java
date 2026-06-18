package com.sqnu.server.module.weather.service;

import com.sqnu.server.module.weather.dto.DisasterWarningDTO;
import com.sqnu.server.module.weather.entity.DisasterWarning;
import com.sqnu.server.module.weather.repository.DisasterWarningRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 灾害预警服务层
 */
@Service
@RequiredArgsConstructor
public class DisasterWarningService {

    private final DisasterWarningRepository disasterWarningRepository;

    /**
     * 分页查询灾害预警
     *
     * @param page        页码（从1开始）
     * @param size        每页条数
     * @param warningType 预警类型（可选）
     * @return 分页结果
     */
    public Page<DisasterWarning> page(int page, int size, String warningType) {
        Specification<DisasterWarning> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(warningType)) {
                predicates.add(criteriaBuilder.equal(root.get("warningType"), warningType));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return disasterWarningRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询灾害预警详情
     */
    public DisasterWarning getById(Long id) {
        return disasterWarningRepository.findById(id).orElse(null);
    }

    /**
     * 新增灾害预警
     */
    @Transactional
    public DisasterWarning create(DisasterWarningDTO dto) {
        DisasterWarning warning = new DisasterWarning();
        copyFromDTO(warning, dto);
        return disasterWarningRepository.save(warning);
    }

    /**
     * 更新灾害预警
     */
    @Transactional
    public DisasterWarning update(Long id, DisasterWarningDTO dto) {
        DisasterWarning warning = getById(id);
        if (warning == null) {
            return null;
        }
        copyFromDTO(warning, dto);
        return disasterWarningRepository.save(warning);
    }

    /**
     * 删除灾害预警
     */
    @Transactional
    public void delete(Long id) {
        disasterWarningRepository.deleteById(id);
    }

    /**
     * 获取当前活跃的预警信息（当前时间在预警开始和结束时间之间）
     *
     * @return 活跃预警列表
     */
    public List<DisasterWarning> getActiveWarnings() {
        LocalDateTime now = LocalDateTime.now();
        return disasterWarningRepository.findByStartTimeBeforeAndEndTimeAfter(now, now);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(DisasterWarning warning, DisasterWarningDTO dto) {
        warning.setWarningType(dto.getWarningType());
        warning.setWarningLevel(dto.getWarningLevel());
        warning.setTitle(dto.getTitle());
        warning.setContent(dto.getContent());
        warning.setAffectedAreas(dto.getAffectedAreas());
        warning.setWarningTime(dto.getWarningTime());
        warning.setStartTime(dto.getStartTime());
        warning.setEndTime(dto.getEndTime());
        warning.setSuggestedActions(dto.getSuggestedActions());
        warning.setIsSent(dto.getIsSent());
    }
}
