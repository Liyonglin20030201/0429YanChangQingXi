package com.tobacco.cleaning.controller;

import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.dto.LoginDTO;
import com.tobacco.cleaning.entity.system.SysRole;
import com.tobacco.cleaning.entity.system.SysUser;
import com.tobacco.cleaning.util.JwtUtil;
import com.tobacco.cleaning.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        SysUser user = (SysUser) authentication.getPrincipal();
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        List<String> roles = user.getRoles().stream()
            .map(SysRole::getRoleCode)
            .collect(Collectors.toList());

        LoginVO loginVO = LoginVO.builder()
            .token(token)
            .userId(user.getId())
            .username(user.getUsername())
            .realName(user.getRealName())
            .avatar(user.getAvatar())
            .roles(roles)
            .permissions(user.getPermissions())
            .build();

        return Result.success("登录成功", loginVO);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<SysUser> getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SysUser) {
            SysUser user = (SysUser) authentication.getPrincipal();
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error(401, "未登录");
    }

    @ApiOperation("登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        SecurityContextHolder.clearContext();
        return Result.success("登出成功", null);
    }
}
