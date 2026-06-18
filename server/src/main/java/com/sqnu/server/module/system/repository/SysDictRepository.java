package com.sqnu.server.module.system.repository;

import com.sqnu.server.module.system.entity.SysDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 系统字典数据访问层
 */
@Repository
public interface SysDictRepository extends JpaRepository<SysDict, Long> {

    /**
     * 根据字典类型查询字典项列表
     */
    List<SysDict> findByDictType(String dictType);
}
