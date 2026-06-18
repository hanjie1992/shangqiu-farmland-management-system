package com.sqnu.server.module.system.service;

import com.sqnu.server.common.exception.BusinessException;
import com.sqnu.server.module.system.dto.UserDTO;
import com.sqnu.server.module.system.entity.SysRole;
import com.sqnu.server.module.system.entity.SysUser;
import com.sqnu.server.module.system.repository.SysRoleRepository;
import com.sqnu.server.module.system.repository.SysUserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统用户业务层
 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository sysUserRepository;
    private final SysRoleRepository sysRoleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    public Page<SysUser> list(int page, int size, String keyword, Long orgId, Integer status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Specification<SysUser> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("deleted"), 0));
            if (StringUtils.hasText(keyword)) {
                Predicate p1 = cb.like(root.get("username"), "%" + keyword + "%");
                Predicate p2 = cb.like(root.get("realName"), "%" + keyword + "%");
                Predicate p3 = cb.like(root.get("phone"), "%" + keyword + "%");
                predicates.add(cb.or(p1, p2, p3));
            }
            if (orgId != null) {
                predicates.add(cb.equal(root.get("orgId"), orgId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return sysUserRepository.findAll(spec, pageable);
    }

    /**
     * 根据ID查询用户
     */
    public SysUser getById(Long id) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 创建用户
     */
    @Transactional
    public void create(UserDTO dto) {
        // 检查用户名是否已存在
        sysUserRepository.findByUsername(dto.getUsername()).ifPresent(u -> {
            throw new BusinessException("用户名已存在");
        });

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setOrgId(dto.getOrgId());
        user.setPosition(dto.getPosition());
        user.setStatus(dto.getStatus());

        // 设置角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            List<SysRole> roles = sysRoleRepository.findAllById(dto.getRoleIds());
            user.setRoles(roles);
        }

        sysUserRepository.save(user);
    }

    /**
     * 更新用户
     */
    @Transactional
    public void update(Long id, UserDTO dto) {
        SysUser user = getById(id);

        // 检查用户名是否被其他用户占用
        if (StringUtils.hasText(dto.getUsername()) && !dto.getUsername().equals(user.getUsername())) {
            sysUserRepository.findByUsername(dto.getUsername()).ifPresent(u -> {
                if (!u.getId().equals(id)) {
                    throw new BusinessException("用户名已存在");
                }
            });
            user.setUsername(dto.getUsername());
        }

        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getOrgId() != null) {
            user.setOrgId(dto.getOrgId());
        }
        if (dto.getPosition() != null) {
            user.setPosition(dto.getPosition());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        // 更新角色
        if (dto.getRoleIds() != null) {
            List<SysRole> roles = sysRoleRepository.findAllById(dto.getRoleIds());
            user.setRoles(roles);
        }

        // 密码单独处理，不在update中修改密码
        sysUserRepository.save(user);
    }

    /**
     * 删除用户(软删除)
     */
    @Transactional
    public void delete(Long id) {
        SysUser user = getById(id);
        user.setDeleted(1);
        sysUserRepository.save(user);
    }

    /**
     * 重置密码
     */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        SysUser user = getById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserRepository.save(user);
    }
}
