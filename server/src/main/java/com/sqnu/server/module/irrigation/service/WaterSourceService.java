package com.sqnu.server.module.irrigation.service;

import com.sqnu.server.module.irrigation.dto.WaterSourceDTO;
import com.sqnu.server.module.irrigation.entity.WaterSource;
import com.sqnu.server.module.irrigation.repository.WaterSourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 水源服务层
 */
@Service
@RequiredArgsConstructor
public class WaterSourceService {

    private final WaterSourceRepository waterSourceRepository;

    /**
     * 分页查询水源
     *
     * @param page 页码（从1开始）
     * @param size 每页条数
     * @return 分页结果
     */
    public Page<WaterSource> page(int page, int size) {
        return waterSourceRepository.findAll(PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询水源详情
     */
    public WaterSource getById(Long id) {
        return waterSourceRepository.findById(id).orElse(null);
    }

    /**
     * 新增水源
     */
    @Transactional
    public WaterSource create(WaterSourceDTO dto) {
        WaterSource source = new WaterSource();
        copyFromDTO(source, dto);
        return waterSourceRepository.save(source);
    }

    /**
     * 更新水源
     */
    @Transactional
    public WaterSource update(Long id, WaterSourceDTO dto) {
        WaterSource source = getById(id);
        if (source == null) {
            return null;
        }
        copyFromDTO(source, dto);
        return waterSourceRepository.save(source);
    }

    /**
     * 删除水源
     */
    @Transactional
    public void delete(Long id) {
        waterSourceRepository.deleteById(id);
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(WaterSource source, WaterSourceDTO dto) {
        source.setCode(dto.getCode());
        source.setName(dto.getName());
        source.setSourceType(dto.getSourceType());
        source.setTotalCapacity(dto.getTotalCapacity());
        source.setCurrentCapacity(dto.getCurrentCapacity());
        source.setLongitude(dto.getLongitude());
        source.setLatitude(dto.getLatitude());
        source.setOrgId(dto.getOrgId());
        source.setStatus(dto.getStatus());
    }
}
