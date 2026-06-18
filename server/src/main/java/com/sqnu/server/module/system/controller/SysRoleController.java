package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.dto.RoleDTO;
import com.sqnu.server.module.system.entity.SysRole;
import com.sqnu.server.module.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 */
@RestController
@RequestMapping("/api/v1/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    /**
     * 查询所有角色列表
     */
    @GetMapping("/list")
    public Result<List<SysRole>> listAll() {
        List<SysRole> roles = sysRoleService.listAll();
        return Result.data(roles);
    }

    /**
     * 创建角色
     */
    @PostMapping
    public Result<Void> create(@RequestBody RoleDTO dto) {
        sysRoleService.create(dto);
        return Result.success("角色创建成功");
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody RoleDTO dto) {
        sysRoleService.update(id, dto);
        return Result.success("角色更新成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return Result.success("角色删除成功");
    }

    /**
     * 为角色分配菜单权限
     */
    @PutMapping("/{id}/menus")
    public Result<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return Result.success("菜单分配成功");
    }
}
