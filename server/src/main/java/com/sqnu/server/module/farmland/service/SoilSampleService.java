package com.sqnu.server.module.farmland.service;

import com.sqnu.server.module.farmland.dto.SoilSampleDTO;
import com.sqnu.server.module.farmland.entity.SoilSample;
import com.sqnu.server.module.farmland.repository.SoilSampleRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 土壤采样记录服务层
 */
@Service
@RequiredArgsConstructor
public class SoilSampleService {

    private final SoilSampleRepository soilSampleRepository;

    /**
     * 分页查询土壤采样记录
     *
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @param plotId 关联地块ID
     * @return 分页结果
     */
    public Page<SoilSample> page(int page, int size, Long plotId) {
        Specification<SoilSample> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (plotId != null) {
                predicates.add(criteriaBuilder.equal(root.get("plotId"), plotId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return soilSampleRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询采样记录详情
     */
    public SoilSample getById(Long id) {
        return soilSampleRepository.findById(id).orElse(null);
    }

    /**
     * 新增土壤采样记录
     */
    @Transactional
    public SoilSample create(SoilSampleDTO dto) {
        SoilSample sample = new SoilSample();
        copyFromDTO(sample, dto);
        return soilSampleRepository.save(sample);
    }

    /**
     * 更新土壤采样记录
     */
    @Transactional
    public SoilSample update(Long id, SoilSampleDTO dto) {
        SoilSample sample = getById(id);
        if (sample == null) {
            return null;
        }
        copyFromDTO(sample, dto);
        return soilSampleRepository.save(sample);
    }

    /**
     * 删除土壤采样记录
     */
    @Transactional
    public void delete(Long id) {
        soilSampleRepository.deleteById(id);
    }

    /**
     * 获取土壤指标趋势数据（用于图表展示）
     *
     * @param plotId    地块ID
     * @param indicator 指标名称：organicMatter/totalN/availableP/availableK/ph/saltContent
     * @return 时间序列数据列表，每项包含日期和指标值
     */
    public List<Map<String, Object>> getTrendData(Long plotId, String indicator) {
        List<SoilSample> samples = soilSampleRepository.findByPlotIdOrderBySampleDateDesc(plotId);
        // 按采样日期升序排列
        samples.sort(Comparator.comparing(SoilSample::getSampleDate));
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (SoilSample sample : samples) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", sample.getSampleDate());
            point.put("sampleCode", sample.getSampleCode());
            // 根据指标名称获取对应的值
            Object value = getIndicatorValue(sample, indicator);
            point.put("value", value);
            trendData.add(point);
        }
        return trendData;
    }

    /**
     * 根据指标名称获取对应的值
     */
    private Object getIndicatorValue(SoilSample sample, String indicator) {
        return switch (indicator) {
            case "organicMatter" -> sample.getOrganicMatter();
            case "totalN" -> sample.getTotalN();
            case "availableP" -> sample.getAvailableP();
            case "availableK" -> sample.getAvailableK();
            case "ph" -> sample.getPh();
            case "saltContent" -> sample.getSaltContent();
            default -> null;
        };
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(SoilSample sample, SoilSampleDTO dto) {
        sample.setPlotId(dto.getPlotId());
        sample.setSampleCode(dto.getSampleCode());
        sample.setSampleDate(dto.getSampleDate());
        sample.setSampleDepth(dto.getSampleDepth());
        sample.setOrganicMatter(dto.getOrganicMatter());
        sample.setTotalN(dto.getTotalN());
        sample.setAvailableP(dto.getAvailableP());
        sample.setAvailableK(dto.getAvailableK());
        sample.setPh(dto.getPh());
        sample.setSaltContent(dto.getSaltContent());
        sample.setBulkDensity(dto.getBulkDensity());
        sample.setTraceElements(dto.getTraceElements());
        sample.setHeavyMetals(dto.getHeavyMetals());
        sample.setTester(dto.getTester());
    }
}
