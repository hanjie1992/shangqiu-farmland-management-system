package com.sqnu.server.module.system.service;

import com.sqnu.server.common.exception.BusinessException;
import com.sqnu.server.module.system.dto.MenuDTO;
import com.sqnu.server.module.system.entity.SysMenu;
import com.sqnu.server.module.system.entity.SysRole;
import com.sqnu.server.module.system.entity.SysUser;
import com.sqnu.server.module.system.repository.SysMenuRepository;
import com.sqnu.server.module.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统菜单业务层
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuRepository sysMenuRepository;
    private final SysUserRepository sysUserRepository;

    /**
     * 获取菜单树结构
     */
    public List<SysMenu> treeList() {
        List<SysMenu> allMenus = sysMenuRepository.findAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 根据用户ID获取权限标识列表
     */
    @Transactional(readOnly = true)
    public List<String> getPermissionsByUserId(Long userId) {
        SysUser user = sysUserRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Set<String> permissions = new HashSet<>();
        if (user.getRoles() != null) {
            for (SysRole role : user.getRoles()) {
                if (role.getMenus() != null) {
                    for (SysMenu menu : role.getMenus()) {
                        if (StringUtils.hasText(menu.getPermission())) {
                            permissions.add(menu.getPermission());
                        }
                    }
                }
            }
        }
        return new ArrayList<>(permissions);
    }

    /**
     * 创建菜单
     */
    @Transactional
    public void create(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        menu.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        menu.setName(dto.getName());
        menu.setType(dto.getType());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setIcon(dto.getIcon());
        menu.setPermission(dto.getPermission());
        menu.setSortOrder(dto.getSortOrder());
        menu.setVisible(dto.getVisible());
        menu.setStatus(dto.getStatus());
        sysMenuRepository.save(menu);
    }

    /**
     * 更新菜单
     */
    @Transactional
    public void update(Long id, MenuDTO dto) {
        SysMenu menu = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException("菜单不存在"));

        if (dto.getParentId() != null) {
            menu.setParentId(dto.getParentId());
        }
        if (StringUtils.hasText(dto.getName())) {
            menu.setName(dto.getName());
        }
        if (StringUtils.hasText(dto.getType())) {
            menu.setType(dto.getType());
        }
        if (dto.getPath() != null) {
            menu.setPath(dto.getPath());
        }
        if (dto.getComponent() != null) {
            menu.setComponent(dto.getComponent());
        }
        if (dto.getIcon() != null) {
            menu.setIcon(dto.getIcon());
        }
        if (dto.getPermission() != null) {
            menu.setPermission(dto.getPermission());
        }
        if (dto.getSortOrder() != null) {
            menu.setSortOrder(dto.getSortOrder());
        }
        if (dto.getVisible() != null) {
            menu.setVisible(dto.getVisible());
        }
        if (dto.getStatus() != null) {
            menu.setStatus(dto.getStatus());
        }

        sysMenuRepository.save(menu);
    }

    /**
     * 删除菜单
     */
    @Transactional
    public void delete(Long id) {
        SysMenu menu = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException("菜单不存在"));
        // 删除所有子菜单
        List<SysMenu> children = sysMenuRepository.findByParentIdOrderBySortOrder(id);
        if (children != null && !children.isEmpty()) {
            for (SysMenu child : children) {
                delete(child.getId());
            }
        }
        sysMenuRepository.delete(menu);
    }

    /**
     * 递归构建菜单树
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (menu.getParentId().equals(parentId)) {
                List<SysMenu> children = buildTree(allMenus, menu.getId());
                menu.setChildren(children);
                tree.add(menu);
            }
        }
        // 按排序字段排序
        tree.sort(Comparator.comparing(SysMenu::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())));
        return tree;
    }
}
