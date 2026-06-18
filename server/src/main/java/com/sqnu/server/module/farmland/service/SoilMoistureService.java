package com.sqnu.server.module.farmland.service;

import com.sqnu.server.module.farmland.dto.SoilMoistureDTO;
import com.sqnu.server.module.farmland.entity.SoilMoisture;
import com.sqnu.server.module.farmland.repository.SoilMoistureRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 土壤墒情记录服务层
 */
@Service
@RequiredArgsConstructor
public class SoilMoistureService {

    private final SoilMoistureRepository soilMoistureRepository;

    /**
     * 分页查询土壤墒情记录
     *
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @param plotId 关联地块ID
     * @return 分页结果
     */
    public Page<SoilMoisture> page(int page, int size, Long plotId) {
        Specification<SoilMoisture> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return soilMoistureRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 获取指定地块的最新墒情数据
     *
     * @param plotId 地块ID
     * @return 最新一条墒情记录
     */
    public SoilMoisture getLatest(Long plotId) {
        return soilMoistureRepository.findFirstByPlotIdOrderByRecordTimeDesc(plotId);
    }

    /**
     * 新增土壤墒情记录
     */
    @Transactional
    public SoilMoisture create(SoilMoistureDTO dto) {
        SoilMoisture moisture = new SoilMoisture();
        copyFromDTO(moisture, dto);
        return soilMoistureRepository.save(moisture);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(SoilMoisture moisture, SoilMoistureDTO dto) {
        moisture.setPlotId(dto.getPlotId());
        moisture.setRecordTime(dto.getRecordTime());
        moisture.setDepth10cm(dto.getDepth10cm());
        moisture.setDepth20cm(dto.getDepth20cm());
        moisture.setDepth40cm(dto.getDepth40cm());
        moisture.setTemperature(dto.getTemperature());
        moisture.setDeviceId(dto.getDeviceId());
    }
}
