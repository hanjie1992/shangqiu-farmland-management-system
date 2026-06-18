package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.dto.UserDTO;
import com.sqnu.server.module.system.entity.SysUser;
import com.sqnu.server.module.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统用户控制器
 */
@RestController
@RequestMapping("/api/v1/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    public Result<Page<SysUser>> list(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long orgId,
                                       @RequestParam(required = false) Integer status) {
        Page<SysUser> userPage = sysUserService.list(page, size, keyword, orgId, status);
        return Result.data(userPage);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.data(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<Void> create(@RequestBody UserDTO dto) {
        sysUserService.create(dto);
        return Result.success("用户创建成功");
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserDTO dto) {
        sysUserService.update(id, dto);
        return Result.success("用户更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success("用户删除成功");
    }

    /**
     * 重置密码
     */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newPassword = body.get("newPassword");
        sysUserService.resetPassword(id, newPassword);
        return Result.success("密码重置成功");
    }
}
