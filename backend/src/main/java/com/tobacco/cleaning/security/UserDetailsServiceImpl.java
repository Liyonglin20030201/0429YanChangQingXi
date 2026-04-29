package com.tobacco.cleaning.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tobacco.cleaning.entity.system.SysPermission;
import com.tobacco.cleaning.entity.system.SysRole;
import com.tobacco.cleaning.entity.system.SysUser;
import com.tobacco.cleaning.mapper.system.SysPermissionMapper;
import com.tobacco.cleaning.mapper.system.SysRoleMapper;
import com.tobacco.cleaning.mapper.system.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
        );

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        user.setRoles(roles);

        List<String> permissions = new ArrayList<>();
        if (roles != null && !roles.isEmpty()) {
            List<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toList());
            List<SysPermission> permissionList = permissionMapper.selectPermissionsByRoleIds(roleIds);
            permissions = permissionList.stream()
                .map(SysPermission::getPermissionCode)
                .filter(code -> code != null && !code.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        }
        user.setPermissions(permissions);

        return user;
    }
}
