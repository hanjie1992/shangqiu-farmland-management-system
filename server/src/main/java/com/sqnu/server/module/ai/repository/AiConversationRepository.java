package com.sqnu.server.module.ai.repository;

import com.sqnu.server.module.ai.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI对话记录数据访问层
 */
@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long>, JpaSpecificationExecutor<AiConversation> {

    /**
     * 根据用户ID按创建时间倒序查询对话记录
     */
    List<AiConversation> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 根据会话ID查询对话记录
     */
    List<AiConversation> findBySessionId(String sessionId);
}
