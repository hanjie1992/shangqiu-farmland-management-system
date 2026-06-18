package com.sqnu.server.module.pest.service;

import com.sqnu.server.module.pest.dto.PestMonitorRecordDTO;
import com.sqnu.server.module.pest.entity.PestMonitorRecord;
import com.sqnu.server.module.pest.repository.PestMonitorRecordRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * 病虫害监测记录服务层
 */
@Service
@RequiredArgsConstructor
public class PestMonitorService {

    private final PestMonitorRecordRepository pestMonitorRecordRepository;

    /**
     * 分页查询病虫害监测记录
     *
     * @param page      页码（从1开始）
     * @param size      每页条数
     * @param plotId    地块ID（可选）
     * @param pestId    病虫害ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 分页结果
     */
    public Page<PestMonitorRecord> page(int page, int size, Long plotId, Long pestId,
                                         LocalDate startDate, LocalDate endDate) {
        Specification<PestMonitorRecord> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            if (pestId != null) {
                predicates.add(criteriaBuilder.equal(root.get("pestId"), pestId));
            }
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("reportDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("reportDate"), endDate));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return pestMonitorRecordRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询监测记录详情
     */
    public PestMonitorRecord getById(Long id) {
        return pestMonitorRecordRepository.findById(id).orElse(null);
    }

    /**
     * 新增病虫害监测记录
     */
    @Transactional
    public PestMonitorRecord create(PestMonitorRecordDTO dto) {
        PestMonitorRecord record = new PestMonitorRecord();
        copyFromDTO(record, dto);
        return pestMonitorRecordRepository.save(record);
    }

    /**
     * 更新病虫害监测记录
     */
    @Transactional
    public PestMonitorRecord update(Long id, PestMonitorRecordDTO dto) {
        PestMonitorRecord record = getById(id);
        if (record == null) {
            return null;
        }
        copyFromDTO(record, dto);
        return pestMonitorRecordRepository.save(record);
    }

    /**
     * 删除病虫害监测记录
     */
    @Transactional
    public void delete(Long id) {
        pestMonitorRecordRepository.deleteById(id);
    }

    /**
     * 获取地图展示数据（有病虫害记录的地点信息）
     *
     * @return 地图数据列表
     */
    public List<Map<String, Object>> getMapData() {
        List<PestMonitorRecord> records = pestMonitorRecordRepository.findAll();
        List<Map<String, Object>> mapDataList = new ArrayList<>();
        for (PestMonitorRecord record : records) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("id", record.getId());
            point.put("plotId", record.getPlotId());
            point.put("pestId", record.getPestId());
            point.put("severity", record.getSeverity());
            point.put("affectedArea", record.getAffectedArea());
            point.put("longitude", record.getLongitude());
            point.put("latitude", record.getLatitude());
            point.put("reportDate", record.getReportDate());
            point.put("isVerified", record.getIsVerified());
            mapDataList.add(point);
        }
        return mapDataList;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(PestMonitorRecord record, PestMonitorRecordDTO dto) {
        record.setPlotId(dto.getPlotId());
        record.setPestId(dto.getPestId());
        record.setSeverity(dto.getSeverity());
        record.setAffectedArea(dto.getAffectedArea());
        record.setLongitude(dto.getLongitude());
        record.setLatitude(dto.getLatitude());
        record.setPhotoUrl(dto.getPhotoUrl());
        record.setDescription(dto.getDescription());
        record.setReportDate(dto.getReportDate());
        record.setReporter(dto.getReporter());
        record.setIsVerified(dto.getIsVerified());
        record.setVerifiedBy(dto.getVerifiedBy());
        record.setControlMeasures(dto.getControlMeasures());
        record.setControlEffect(dto.getControlEffect());
    }
}
