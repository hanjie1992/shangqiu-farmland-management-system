package com.sqnu.server.module.ai.repository;

import com.sqnu.server.module.ai.entity.AiKnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI知识库数据访问层
 */
@Repository
public interface AiKnowledgeBaseRepository extends JpaRepository<AiKnowledgeBase, Long>, JpaSpecificationExecutor<AiKnowledgeBase> {

    /**
     * 根据分类查询知识
     */
    List<AiKnowledgeBase> findByCategory(String category);
}
