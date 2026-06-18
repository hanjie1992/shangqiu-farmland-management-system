package com.sqnu.server.module.ai.repository;

import com.sqnu.server.module.ai.entity.AiDiagnosisRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI诊断记录数据访问层
 */
@Repository
public interface AiDiagnosisRecordRepository extends JpaRepository<AiDiagnosisRecord, Long>, JpaSpecificationExecutor<AiDiagnosisRecord> {

    /**
     * 根据用户ID按创建时间倒序查询诊断记录
     */
    List<AiDiagnosisRecord> findByUserIdOrderByCreateTimeDesc(Long userId);
}
