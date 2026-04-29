package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.dto.LoginDTO;
import com.baseball.dto.RegisterDTO;
import com.baseball.entity.SysUser;
import com.baseball.vo.LoginVO;
import com.baseball.vo.UserVO;

public interface SysUserService extends IService<SysUser> {
    
    LoginVO login(LoginDTO loginDTO);
    
    void register(RegisterDTO registerDTO);
    
    UserVO getUserInfo(Long userId);
    
    Page<UserVO> getUserPage(Page<SysUser> page, String keyword, Long roleId);
    
    void updateUserStatus(Long userId, Integer status);
    
    void resetPassword(Long userId, String newPassword);
    
    void assignRole(Long userId, Long roleId);
}
