package com.baseball.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baseball.dto.LoginDTO;
import com.baseball.dto.RegisterDTO;
import com.baseball.entity.SysRole;
import com.baseball.entity.SysUser;
import com.baseball.exception.BusinessException;
import com.baseball.mapper.SysRoleMapper;
import com.baseball.mapper.SysUserMapper;
import com.baseball.service.SysUserService;
import com.baseball.utils.JwtUtil;
import com.baseball.vo.LoginVO;
import com.baseball.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private SysRoleMapper sysRoleMapper;
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        
        SysUser user = ((com.baseball.security.LoginUser) authentication.getPrincipal()).getUser();
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleCode());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUser(convertToUserVO(user));
        
        return loginVO;
    }
    
    @Override
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次密码输入不一致");
        }
        
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, registerDTO.getUsername())
        );
        
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        SysRole role = sysRoleMapper.selectById(registerDTO.getRoleId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        SysUser user = new SysUser();
        BeanUtils.copyProperties(registerDTO, user);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRoleCode(role.getRoleCode());
        user.setStatus(1);
        
        save(user);
    }
    
    @Override
    public UserVO getUserInfo(Long userId) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToUserVO(user);
    }
    
    @Override
    public Page<UserVO> getUserPage(Page<SysUser> page, String keyword, Long roleId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getRealName, keyword)
                    .or()
                    .like(SysUser::getPhone, keyword)
            );
        }
        
        if (roleId != null) {
            wrapper.eq(SysUser::getRoleId, roleId);
        }
        
        wrapper.orderByDesc(SysUser::getCreateTime);
        
        Page<SysUser> userPage = page(page, wrapper);
        
        Page<UserVO> voPage = new Page<>();
        voPage.setCurrent(userPage.getCurrent());
        voPage.setSize(userPage.getSize());
        voPage.setTotal(userPage.getTotal());
        
        List<UserVO> voList = new ArrayList<>();
        for (SysUser user : userPage.getRecords()) {
            voList.add(convertToUserVO(user));
        }
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    @Override
    public void updateUserStatus(Long userId, Integer status) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
    }
    
    @Override
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }
    
    @Override
    public void assignRole(Long userId, Long roleId) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        user.setRoleId(roleId);
        user.setRoleCode(role.getRoleCode());
        updateById(user);
    }
    
    private UserVO convertToUserVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        
        if (user.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(user.getRoleId());
            if (role != null) {
                vo.setRoleName(role.getRoleName());
            }
        }
        
        return vo;
    }
}
