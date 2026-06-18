package com.sqnu.server.module.pest.service;

import com.sqnu.server.module.pest.dto.PestDiseaseDictDTO;
import com.sqnu.server.module.pest.entity.PestDiseaseDict;
import com.sqnu.server.module.pest.repository.PestDiseaseDictRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 病虫害知识库服务层
 */
@Service
@RequiredArgsConstructor
public class PestKnowledgeService {

    private final PestDiseaseDictRepository pestDiseaseDictRepository;

    /**
     * 分页查询病虫害知识库
     *
     * @param page     页码（从1开始）
     * @param size     每页条数
     * @param keyword  搜索关键词（匹配名称或学名）
     * @param category 分类筛选
     * @return 分页结果
     */
    public Page<PestDiseaseDict> page(int page, int size, String keyword, String category) {
        Specification<PestDiseaseDict> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                Predicate nameLike = criteriaBuilder.like(root.get("name"), "%" + keyword + "%");
                Predicate sciNameLike = criteriaBuilder.like(root.get("scientificName"), "%" + keyword + "%");
                predicates.add(criteriaBuilder.or(nameLike, sciNameLike));
            }
            if (StringUtils.hasText(category)) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return pestDiseaseDictRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询病虫害知识详情
     */
    public PestDiseaseDict getById(Long id) {
        return pestDiseaseDictRepository.findById(id).orElse(null);
    }

    /**
     * 新增病虫害知识
     */
    @Transactional
    public PestDiseaseDict create(PestDiseaseDictDTO dto) {
        PestDiseaseDict dict = new PestDiseaseDict();
        copyFromDTO(dict, dto);
        return pestDiseaseDictRepository.save(dict);
    }

    /**
     * 更新病虫害知识
     */
    @Transactional
    public PestDiseaseDict update(Long id, PestDiseaseDictDTO dto) {
        PestDiseaseDict dict = getById(id);
        if (dict == null) {
            return null;
        }
        copyFromDTO(dict, dto);
        return pestDiseaseDictRepository.save(dict);
    }

    /**
     * 删除病虫害知识
     */
    @Transactional
    public void delete(Long id) {
        pestDiseaseDictRepository.deleteById(id);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(PestDiseaseDict dict, PestDiseaseDictDTO dto) {
        dict.setName(dto.getName());
        dict.setCategory(dto.getCategory());
        dict.setScientificName(dto.getScientificName());
        dict.setTargetCrops(dto.getTargetCrops());
        dict.setSymptoms(dto.getSymptoms());
        dict.setOccurrenceRule(dto.getOccurrenceRule());
        dict.setPreventionMethods(dto.getPreventionMethods());
        dict.setRecommendedPesticides(dto.getRecommendedPesticides());
        dict.setImageUrl(dto.getImageUrl());
        dict.setSeverityLevel(dto.getSeverityLevel());
    }
}
