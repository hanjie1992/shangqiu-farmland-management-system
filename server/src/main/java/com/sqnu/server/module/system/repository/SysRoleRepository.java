package com.sqnu.server.module.system.repository;

import com.sqnu.server.module.system.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统角色数据访问层
 */
@Repository
public interface SysRoleRepository extends JpaRepository<SysRole, Long> {

    /**
     * 根据角色编码查询角色
     */
    Optional<SysRole> findByCode(String code);
}
