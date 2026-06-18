package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.dto.MenuDTO;
import com.sqnu.server.module.system.entity.SysMenu;
import com.sqnu.server.module.system.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单控制器
 */
@RestController
@RequestMapping("/api/v1/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    /**
     * 获取菜单树
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> treeList() {
        List<SysMenu> tree = sysMenuService.treeList();
        return Result.data(tree);
    }

    /**
     * 创建菜单
     */
    @PostMapping
    public Result<Void> create(@RequestBody MenuDTO dto) {
        sysMenuService.create(dto);
        return Result.success("菜单创建成功");
    }

    /**
     * 更新菜单
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MenuDTO dto) {
        sysMenuService.update(id, dto);
        return Result.success("菜单更新成功");
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success("菜单删除成功");
    }
}
