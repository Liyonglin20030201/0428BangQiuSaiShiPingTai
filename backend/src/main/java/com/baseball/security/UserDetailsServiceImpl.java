package com.baseball.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baseball.entity.SysUser;
import com.baseball.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
        );
        
        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        
        return new LoginUser(user);
    }
}
