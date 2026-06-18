package com.sqnu.server.module.farmland.service;

import com.sqnu.server.module.farmland.dto.FarmlandPlotDTO;
import com.sqnu.server.module.farmland.entity.FarmlandPlot;
import com.sqnu.server.module.farmland.repository.FarmlandPlotRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 农田地块服务层
 */
@Service
@RequiredArgsConstructor
public class FarmlandPlotService {

    private final FarmlandPlotRepository farmlandPlotRepository;

    /**
     * 分页查询农田地块
     *
     * @param page         页码（从1开始）
     * @param size         每页条数
     * @param keyword      搜索关键词（匹配名称或编码）
     * @param landType     土地类型筛选
     * @param districtCode 行政区划筛选
     * @return 分页结果
     */
    public Page<FarmlandPlot> page(int page, int size, String keyword, String landType, String districtCode) {
        Specification<FarmlandPlot> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // 只查询未删除的记录
            predicates.add(criteriaBuilder.equal(root.get("deleted"), 0));
            // 关键词搜索：匹配名称或编码
            if (StringUtils.hasText(keyword)) {
                Predicate nameLike = criteriaBuilder.like(root.get("name"), "%" + keyword + "%");
                Predicate codeLike = criteriaBuilder.like(root.get("code"), "%" + keyword + "%");
                predicates.add(criteriaBuilder.or(nameLike, codeLike));
            }
            // 土地类型筛选
            if (StringUtils.hasText(landType)) {
                predicates.add(criteriaBuilder.equal(root.get("landType"), landType));
            }
            // 行政区划筛选
            if (StringUtils.hasText(districtCode)) {
                predicates.add(criteriaBuilder.equal(root.get("districtCode"), districtCode));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return farmlandPlotRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询地块详情
     */
    public FarmlandPlot getById(Long id) {
        return farmlandPlotRepository.findById(id)
                .filter(plot -> plot.getDeleted() == 0)
                .orElse(null);
    }

    /**
     * 新增农田地块
     */
    @Transactional
    public FarmlandPlot create(FarmlandPlotDTO dto) {
        FarmlandPlot plot = new FarmlandPlot();
        copyFromDTO(plot, dto);
        return farmlandPlotRepository.save(plot);
    }

    /**
     * 更新农田地块
     */
    @Transactional
    public FarmlandPlot update(Long id, FarmlandPlotDTO dto) {
        FarmlandPlot plot = getById(id);
        if (plot == null) {
            return null;
        }
        copyFromDTO(plot, dto);
        return farmlandPlotRepository.save(plot);
    }

    /**
     * 删除农田地块（逻辑删除）
     */
    @Transactional
    public void delete(Long id) {
        FarmlandPlot plot = farmlandPlotRepository.findById(id).orElse(null);
        if (plot != null) {
            plot.setDeleted(1);
            farmlandPlotRepository.save(plot);
        }
    }

    /**
     * 获取地图展示数据（返回GeoJSON风格的列表）
     */
    public List<Map<String, Object>> getMapData() {
        Specification<FarmlandPlot> spec = (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("deleted"), 0);
        List<FarmlandPlot> plots = farmlandPlotRepository.findAll(spec);
        List<Map<String, Object>> mapDataList = new ArrayList<>();
        for (FarmlandPlot plot : plots) {
            Map<String, Object> feature = new HashMap<>();
            feature.put("id", plot.getId());
            feature.put("name", plot.getName());
            feature.put("area", plot.getArea());
            feature.put("landType", plot.getLandType());
            feature.put("currentCrop", plot.getCurrentCrop());
            feature.put("longitude", plot.getLongitude());
            feature.put("latitude", plot.getLatitude());
            feature.put("boundaryCoords", plot.getBoundaryCoords());
            feature.put("qualityGrade", plot.getQualityGrade());
            mapDataList.add(feature);
        }
        return mapDataList;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(FarmlandPlot plot, FarmlandPlotDTO dto) {
        plot.setCode(dto.getCode());
        plot.setName(dto.getName());
        plot.setArea(dto.getArea());
        plot.setOwnership(dto.getOwnership());
        plot.setLandType(dto.getLandType());
        plot.setSoilType(dto.getSoilType());
        plot.setLongitude(dto.getLongitude());
        plot.setLatitude(dto.getLatitude());
        plot.setBoundaryCoords(dto.getBoundaryCoords());
        plot.setAddress(dto.getAddress());
        plot.setDistrictCode(dto.getDistrictCode());
        plot.setOrgId(dto.getOrgId());
        plot.setCurrentCrop(dto.getCurrentCrop());
        plot.setQualityGrade(dto.getQualityGrade());
        plot.setIsHighStandard(dto.getIsHighStandard());
        plot.setIrrigationType(dto.getIrrigationType());
        plot.setDrainageCondition(dto.getDrainageCondition());
        plot.setStatus(dto.getStatus());
        plot.setDescription(dto.getDescription());
    }
}
