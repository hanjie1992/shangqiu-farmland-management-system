package com.sqnu.server.module.crop.service;

import com.sqnu.server.module.crop.dto.CropVarietyDTO;
import com.sqnu.server.module.crop.entity.CropVariety;
import com.sqnu.server.module.crop.repository.CropVarietyRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 作物品种服务层
 */
@Service
@RequiredArgsConstructor
public class CropVarietyService {

    private final CropVarietyRepository cropVarietyRepository;

    /**
     * 分页查询作物品种
     *
     * @param page     页码（从1开始）
     * @param size     每页条数
     * @param keyword  搜索关键词（匹配品种名称）
     * @param category 品种分类筛选
     * @return 分页结果
     */
    public Page<CropVariety> page(int page, int size, String keyword, String category) {
        Specification<CropVariety> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                predicates.add(criteriaBuilder.like(root.get("name"), "%" + keyword + "%"));
            }
            if (StringUtils.hasText(category)) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return cropVarietyRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询品种详情
     */
    public CropVariety getById(Long id) {
        return cropVarietyRepository.findById(id).orElse(null);
    }

    /**
     * 新增作物品种
     */
    @Transactional
    public CropVariety create(CropVarietyDTO dto) {
        CropVariety variety = new CropVariety();
        copyFromDTO(variety, dto);
        return cropVarietyRepository.save(variety);
    }

    /**
     * 更新作物品种
     */
    @Transactional
    public CropVariety update(Long id, CropVarietyDTO dto) {
        CropVariety variety = getById(id);
        if (variety == null) {
            return null;
        }
        copyFromDTO(variety, dto);
        return cropVarietyRepository.save(variety);
    }

    /**
     * 删除作物品种
     */
    @Transactional
    public void delete(Long id) {
        cropVarietyRepository.deleteById(id);
    }

    /**
     * 获取品种分类统计（各分类下的品种数量）
     *
     * @return 分类统计列表，每项包含分类名称和数量
     */
    public List<Map<String, Object>> getCategoryStats() {
        List<CropVariety> allVarieties = cropVarietyRepository.findAll();
        Map<String, Long> categoryCount = new LinkedHashMap<>();
        for (CropVariety v : allVarieties) {
            String cat = v.getCategory() != null ? v.getCategory() : "未分类";
            categoryCount.merge(cat, 1L, Long::sum);
        }
        List<Map<String, Object>> stats = new ArrayList<>();
        for (Map.Entry<String, Long> entry : categoryCount.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", entry.getKey());
            item.put("count", entry.getValue());
            stats.add(item);
        }
        return stats;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(CropVariety variety, CropVarietyDTO dto) {
        variety.setName(dto.getName());
        variety.setCategory(dto.getCategory());
        variety.setGrowthPeriod(dto.getGrowthPeriod());
        variety.setYieldPotential(dto.getYieldPotential());
        variety.setDiseaseResistance(dto.getDiseaseResistance());
        variety.setSuitableRegion(dto.getSuitableRegion());
        variety.setMainFeatures(dto.getMainFeatures());
        variety.setBreedingUnit(dto.getBreedingUnit());
        variety.setApprovedYear(dto.getApprovedYear());
        variety.setStatus(dto.getStatus());
    }
}
