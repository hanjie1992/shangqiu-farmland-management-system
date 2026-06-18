package com.sqnu.server.module.system.service;

import com.sqnu.server.common.exception.BusinessException;
import com.sqnu.server.module.system.dto.OrgDTO;
import com.sqnu.server.module.system.entity.SysOrg;
import com.sqnu.server.module.system.repository.SysOrgRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 系统组织机构业务层
 */
@Service
@RequiredArgsConstructor
public class SysOrgService {

    private final SysOrgRepository sysOrgRepository;

    /**
     * 获取组织树结构
     */
    public List<SysOrg> treeList() {
        List<SysOrg> allOrgs = sysOrgRepository.findAll();
        return buildTree(allOrgs, 0L);
    }

    /**
     * 创建组织
     */
    @Transactional
    public void create(OrgDTO dto) {
        SysOrg org = new SysOrg();
        org.setName(dto.getName());
        org.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        org.setOrgType(dto.getOrgType());
        org.setDistrictCode(dto.getDistrictCode());
        org.setLeader(dto.getLeader());
        org.setPhone(dto.getPhone());
        org.setAddress(dto.getAddress());
        org.setSortOrder(dto.getSortOrder());
        org.setStatus(dto.getStatus());
        sysOrgRepository.save(org);
    }

    /**
     * 更新组织
     */
    @Transactional
    public void update(Long id, OrgDTO dto) {
        SysOrg org = sysOrgRepository.findById(id)
                .orElseThrow(() -> new BusinessException("组织机构不存在"));

        if (StringUtils.hasText(dto.getName())) {
            org.setName(dto.getName());
        }
        if (dto.getParentId() != null) {
            org.setParentId(dto.getParentId());
        }
        if (dto.getOrgType() != null) {
            org.setOrgType(dto.getOrgType());
        }
        if (dto.getDistrictCode() != null) {
            org.setDistrictCode(dto.getDistrictCode());
        }
        if (dto.getLeader() != null) {
            org.setLeader(dto.getLeader());
        }
        if (dto.getPhone() != null) {
            org.setPhone(dto.getPhone());
        }
        if (dto.getAddress() != null) {
            org.setAddress(dto.getAddress());
        }
        if (dto.getSortOrder() != null) {
            org.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            org.setStatus(dto.getStatus());
        }

        sysOrgRepository.save(org);
    }

    /**
     * 删除组织
     */
    @Transactional
    public void delete(Long id) {
        SysOrg org = sysOrgRepository.findById(id)
                .orElseThrow(() -> new BusinessException("组织机构不存在"));
        sysOrgRepository.delete(org);
    }

    /**
     * 递归构建组织树
     */
    private List<SysOrg> buildTree(List<SysOrg> allOrgs, Long parentId) {
        List<SysOrg> tree = new ArrayList<>();
        for (SysOrg org : allOrgs) {
            if (org.getParentId().equals(parentId)) {
                List<SysOrg> children = buildTree(allOrgs, org.getId());
                org.setChildren(children);
                tree.add(org);
            }
        }
        tree.sort(Comparator.comparing(SysOrg::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())));
        return tree;
    }
}
