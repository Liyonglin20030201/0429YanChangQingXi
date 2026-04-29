package com.tobacco.cleaning.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.entity.system.SysUser;

public interface SysUserService extends IService<SysUser> {
    
    SysUser getByUsername(String username);
}
