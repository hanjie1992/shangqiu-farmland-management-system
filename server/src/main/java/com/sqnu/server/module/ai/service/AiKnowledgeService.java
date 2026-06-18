package com.sqnu.server.module.ai.service;

import com.sqnu.server.module.ai.dto.AiKnowledgeBaseDTO;
import com.sqnu.server.module.ai.entity.AiKnowledgeBase;
import com.sqnu.server.module.ai.repository.AiKnowledgeBaseRepository;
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
 * AI知识库服务层
 */
@Service
@RequiredArgsConstructor
public class AiKnowledgeService {

    private final AiKnowledgeBaseRepository aiKnowledgeBaseRepository;

    /**
     * 分页查询AI知识库
     *
     * @param page     页码（从1开始）
     * @param size     每页条数
     * @param keyword  搜索关键词（全文搜索title/content/keywords）
     * @param category 知识分类筛选
     * @return 分页结果
     */
    public Page<AiKnowledgeBase> page(int page, int size, String keyword, String category) {
        Specification<AiKnowledgeBase> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // 仅查询启用状态
            predicates.add(criteriaBuilder.equal(root.get("status"), 1));
            // 全文搜索：标题、内容、关键词
            if (StringUtils.hasText(keyword)) {
                Predicate titleLike = criteriaBuilder.like(root.get("title"), "%" + keyword + "%");
                Predicate contentLike = criteriaBuilder.like(root.get("content"), "%" + keyword + "%");
                Predicate keywordsLike = criteriaBuilder.like(root.get("keywords"), "%" + keyword + "%");
                predicates.add(criteriaBuilder.or(titleLike, contentLike, keywordsLike));
            }
            // 分类筛选
            if (StringUtils.hasText(category)) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return aiKnowledgeBaseRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询知识详情
     */
    public AiKnowledgeBase getById(Long id) {
        return aiKnowledgeBaseRepository.findById(id).orElse(null);
    }

    /**
     * 新增AI知识
     */
    @Transactional
    public AiKnowledgeBase create(AiKnowledgeBaseDTO dto) {
        AiKnowledgeBase knowledge = new AiKnowledgeBase();
        copyFromDTO(knowledge, dto);
        return aiKnowledgeBaseRepository.save(knowledge);
    }

    /**
     * 更新AI知识
     */
    @Transactional
    public AiKnowledgeBase update(Long id, AiKnowledgeBaseDTO dto) {
        AiKnowledgeBase knowledge = getById(id);
        if (knowledge == null) {
            return null;
        }
        copyFromDTO(knowledge, dto);
        return aiKnowledgeBaseRepository.save(knowledge);
    }

    /**
     * 删除AI知识
     */
    @Transactional
    public void delete(Long id) {
        aiKnowledgeBaseRepository.deleteById(id);
    }

    /**
     * 增加浏览次数
     *
     * @param id 知识ID
     */
    @Transactional
    public void incrementViewCount(Long id) {
        AiKnowledgeBase knowledge = getById(id);
        if (knowledge != null) {
            knowledge.setViewCount(knowledge.getViewCount() + 1);
            aiKnowledgeBaseRepository.save(knowledge);
        }
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(AiKnowledgeBase knowledge, AiKnowledgeBaseDTO dto) {
        knowledge.setTitle(dto.getTitle());
        knowledge.setContent(dto.getContent());
        knowledge.setCategory(dto.getCategory());
        knowledge.setSource(dto.getSource());
        knowledge.setKeywords(dto.getKeywords());
        knowledge.setViewCount(dto.getViewCount());
        knowledge.setStatus(dto.getStatus());
    }
}
