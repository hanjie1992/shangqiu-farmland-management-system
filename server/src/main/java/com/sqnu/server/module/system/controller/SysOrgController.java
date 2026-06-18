package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.dto.OrgDTO;
import com.sqnu.server.module.system.entity.SysOrg;
import com.sqnu.server.module.system.service.SysOrgService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统组织机构控制器
 */
@RestController
@RequestMapping("/api/v1/system/org")
@RequiredArgsConstructor
public class SysOrgController {

    private final SysOrgService sysOrgService;

    /**
     * 获取组织树
     */
    @GetMapping("/tree")
    public Result<List<SysOrg>> treeList() {
        List<SysOrg> tree = sysOrgService.treeList();
        return Result.data(tree);
    }

    /**
     * 创建组织
     */
    @PostMapping
    public Result<Void> create(@RequestBody OrgDTO dto) {
        sysOrgService.create(dto);
        return Result.success("组织机构创建成功");
    }

    /**
     * 更新组织
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody OrgDTO dto) {
        sysOrgService.update(id, dto);
        return Result.success("组织机构更新成功");
    }

    /**
     * 删除组织
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysOrgService.delete(id);
        return Result.success("组织机构删除成功");
    }
}
