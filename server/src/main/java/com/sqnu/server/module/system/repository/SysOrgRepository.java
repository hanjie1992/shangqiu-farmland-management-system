package com.sqnu.server.module.system.repository;

import com.sqnu.server.module.system.entity.SysOrg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 系统组织机构数据访问层
 */
@Repository
public interface SysOrgRepository extends JpaRepository<SysOrg, Long> {

    /**
     * 根据上级组织ID查询子组织列表
     */
    List<SysOrg> findByParentId(Long parentId);
}
