package com.sqnu.server.module.irrigation.service;

import com.sqnu.server.module.irrigation.dto.IrrigationWellDTO;
import com.sqnu.server.module.irrigation.entity.IrrigationWell;
import com.sqnu.server.module.irrigation.repository.IrrigationWellRepository;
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
 * 灌溉机井服务层
 */
@Service
@RequiredArgsConstructor
public class IrrigationWellService {

    private final IrrigationWellRepository irrigationWellRepository;

    /**
     * 分页查询灌溉机井
     *
     * @param page          页码（从1开始）
     * @param size          每页条数
     * @param waterSourceId 水源ID（可选）
     * @return 分页结果
     */
    public Page<IrrigationWell> page(int page, int size, Long waterSourceId) {
        Specification<IrrigationWell> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (waterSourceId != null) {
                predicates.add(criteriaBuilder.equal(root.get("waterSourceId"), waterSourceId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return irrigationWellRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询机井详情
     */
    public IrrigationWell getById(Long id) {
        return irrigationWellRepository.findById(id).orElse(null);
    }

    /**
     * 新增灌溉机井
     */
    @Transactional
    public IrrigationWell create(IrrigationWellDTO dto) {
        IrrigationWell well = new IrrigationWell();
        copyFromDTO(well, dto);
        return irrigationWellRepository.save(well);
    }

    /**
     * 更新灌溉机井
     */
    @Transactional
    public IrrigationWell update(Long id, IrrigationWellDTO dto) {
        IrrigationWell well = getById(id);
        if (well == null) {
            return null;
        }
        copyFromDTO(well, dto);
        return irrigationWellRepository.save(well);
    }

    /**
     * 删除灌溉机井
     */
    @Transactional
    public void delete(Long id) {
        irrigationWellRepository.deleteById(id);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(IrrigationWell well, IrrigationWellDTO dto) {
        well.setWaterSourceId(dto.getWaterSourceId());
        well.setCode(dto.getCode());
        well.setDepth(dto.getDepth());
        well.setWaterOutput(dto.getWaterOutput());
        well.setPumpPower(dto.getPumpPower());
        well.setIrrigationArea(dto.getIrrigationArea());
        well.setConstructionYear(dto.getConstructionYear());
        well.setLastMaintenance(dto.getLastMaintenance());
        well.setStatus(dto.getStatus());
    }
}
