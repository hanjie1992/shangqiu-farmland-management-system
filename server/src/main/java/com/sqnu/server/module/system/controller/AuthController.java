package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.dto.LoginDTO;
import com.sqnu.server.module.system.entity.SysUser;
import com.sqnu.server.module.system.repository.SysUserRepository;
import com.sqnu.server.module.system.service.SysMenuService;
import com.sqnu.server.module.system.service.SysUserService;
import com.sqnu.server.security.JwtUtils;
import com.sqnu.server.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SysMenuService sysMenuService;
    private final SysUserService sysUserService;
    private final SysUserRepository sysUserRepository;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Transactional
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        // 使用Spring Security进行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getUser();

        // 获取用户权限
        List<String> permissions = sysMenuService.getPermissionsByUserId(user.getId());

        // 生成JWT Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("permissions", permissions);
        String token = jwtUtils.generateToken(user.getUsername(), claims);

        // 更新最后登录时间和IP并持久化
        SysUser managedUser = sysUserRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        managedUser.setLastLoginTime(LocalDateTime.now());
        managedUser.setLastLoginIp(getClientIp(request));
        sysUserRepository.save(managedUser);

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", managedUser);

        return Result.success("登录成功", data);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        SecurityContextHolder.clearContext();
        return Result.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            return Result.unauthorized("请先登录");
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getUser();

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("permissions", loginUser.getPermissions());
        data.put("roles", user.getRoles());

        return Result.data(data);
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
