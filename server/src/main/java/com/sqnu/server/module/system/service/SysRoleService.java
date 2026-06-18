package com.sqnu.server.module.system.service;

import com.sqnu.server.common.exception.BusinessException;
import com.sqnu.server.module.system.dto.RoleDTO;
import com.sqnu.server.module.system.entity.SysMenu;
import com.sqnu.server.module.system.entity.SysRole;
import com.sqnu.server.module.system.repository.SysMenuRepository;
import com.sqnu.server.module.system.repository.SysRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统角色业务层
 */
@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleRepository sysRoleRepository;
    private final SysMenuRepository sysMenuRepository;

    /**
     * 查询所有角色列表
     */
    public List<SysRole> listAll() {
        return sysRoleRepository.findAll();
    }

    /**
     * 创建角色
     */
    @Transactional
    public void create(RoleDTO dto) {
        // 检查角色编码是否已存在
        sysRoleRepository.findByCode(dto.getCode()).ifPresent(r -> {
            throw new BusinessException("角色编码已存在");
        });

        SysRole role = new SysRole();
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setDescription(dto.getDescription());
        role.setDataScope(dto.getDataScope());
        role.setStatus(dto.getStatus());
        role.setSortOrder(dto.getSortOrder());

        // 设置菜单
        if (dto.getMenuIds() != null && !dto.getMenuIds().isEmpty()) {
            List<SysMenu> menus = sysMenuRepository.findAllById(dto.getMenuIds());
            role.setMenus(menus);
        }

        sysRoleRepository.save(role);
    }

    /**
     * 更新角色
     */
    @Transactional
    public void update(Long id, RoleDTO dto) {
        SysRole role = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));

        // 检查编码是否被其他角色占用
        if (StringUtils.hasText(dto.getCode()) && !dto.getCode().equals(role.getCode())) {
            sysRoleRepository.findByCode(dto.getCode()).ifPresent(r -> {
                if (!r.getId().equals(id)) {
                    throw new BusinessException("角色编码已存在");
                }
            });
            role.setCode(dto.getCode());
        }

        if (StringUtils.hasText(dto.getName())) {
            role.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            role.setDescription(dto.getDescription());
        }
        if (dto.getDataScope() != null) {
            role.setDataScope(dto.getDataScope());
        }
        if (dto.getStatus() != null) {
            role.setStatus(dto.getStatus());
        }
        if (dto.getSortOrder() != null) {
            role.setSortOrder(dto.getSortOrder());
        }

        // 更新菜单
        if (dto.getMenuIds() != null) {
            List<SysMenu> menus = sysMenuRepository.findAllById(dto.getMenuIds());
            role.setMenus(menus);
        }

        sysRoleRepository.save(role);
    }

    /**
     * 删除角色
     */
    @Transactional
    public void delete(Long id) {
        SysRole role = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        sysRoleRepository.delete(role);
    }

    /**
     * 为角色分配菜单权限
     */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = sysRoleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        List<SysMenu> menus = sysMenuRepository.findAllById(menuIds);
        role.setMenus(menus);
        sysRoleRepository.save(role);
    }
}
