package com.sqnu.server.module.system.repository;

import com.sqnu.server.module.system.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 系统菜单数据访问层
 */
@Repository
public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {

    /**
     * 根据父菜单ID查询子菜单列表(按排序升序)
     */
    List<SysMenu> findByParentIdOrderBySortOrder(Long parentId);

    /**
     * 根据菜单类型查询菜单列表
     */
    List<SysMenu> findByTypeIn(List<String> types);
}
