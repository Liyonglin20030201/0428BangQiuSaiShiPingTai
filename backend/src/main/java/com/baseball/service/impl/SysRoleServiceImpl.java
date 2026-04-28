package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.entity.SysRole;
import com.baseball.mapper.SysRoleMapper;
import com.baseball.service.SysRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
    
    @Override
    public List<SysRole> getAllRoles() {
        return list(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
    }
}
