package com.baseball.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    
    List<SysRole> getAllRoles();
}
