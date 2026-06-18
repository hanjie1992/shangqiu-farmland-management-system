package com.sqnu.server.module.pest.repository;

import com.sqnu.server.module.pest.entity.PestDiseaseDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 病虫害字典数据访问层
 */
@Repository
public interface PestDiseaseDictRepository extends JpaRepository<PestDiseaseDict, Long>, JpaSpecificationExecutor<PestDiseaseDict> {

    /**
     * 根据分类查询
     */
    List<PestDiseaseDict> findByCategory(String category);

    /**
     * 根据名称模糊查询
     */
    List<PestDiseaseDict> findByNameContaining(String name);
}
