package com.sqnu.server.security;

import com.sqnu.server.module.system.entity.SysUser;
import com.sqnu.server.module.system.repository.SysUserRepository;
import com.sqnu.server.module.system.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Spring Security用户详情服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserRepository sysUserRepository;
    private final SysMenuService sysMenuService;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserRepository.findByUsernameAndDeleted(username, 0)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在或已注销: " + username));

        List<String> permissions = sysMenuService.getPermissionsByUserId(user.getId());
        return new LoginUser(user, permissions);
    }
}
