package com.sqnu.server.module.system.service;

import com.sqnu.server.module.system.entity.SysOperationLog;
import com.sqnu.server.module.system.repository.SysOperationLogRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统操作日志业务层
 */
@Service
@RequiredArgsConstructor
public class SysOperationLogService {

    private final SysOperationLogRepository sysOperationLogRepository;

    /**
     * 分页查询操作日志
     */
    public Page<SysOperationLog> list(int page, int size, String keyword, String module,
                                       LocalDateTime startTime, LocalDateTime endTime) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Specification<SysOperationLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                Predicate p1 = cb.like(root.get("username"), "%" + keyword + "%");
                Predicate p2 = cb.like(root.get("operation"), "%" + keyword + "%");
                Predicate p3 = cb.like(root.get("requestUrl"), "%" + keyword + "%");
                predicates.add(cb.or(p1, p2, p3));
            }
            if (StringUtils.hasText(module)) {
                predicates.add(cb.equal(root.get("module"), module));
            }
            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createTime"), startTime));
            }
            if (endTime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createTime"), endTime));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return sysOperationLogRepository.findAll(spec, pageable);
    }

    /**
     * 保存操作日志
     */
    public void save(SysOperationLog log) {
        sysOperationLogRepository.save(log);
    }
}
