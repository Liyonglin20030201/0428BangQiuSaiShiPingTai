package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.security.LoginUser;
import com.baseball.service.SysUserService;
import com.baseball.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private SysUserService sysUserService;
    
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@AuthenticationPrincipal LoginUser loginUser) {
        UserVO userVO = sysUserService.getUserInfo(loginUser.getUser().getId());
        return Result.success(userVO);
    }
    
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<UserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long roleId) {
        
        Page<UserVO> page = sysUserService.getUserPage(
                new Page<>(current, size), keyword, roleId
        );
        return Result.success(page.getRecords(), page.getTotal());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = sysUserService.getUserInfo(id);
        return Result.success(userVO);
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysUserService.updateUserStatus(id, status);
        return Result.success();
    }
    
    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        sysUserService.resetPassword(id, newPassword);
        return Result.success();
    }
    
    @PutMapping("/{id}/assign-role")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> assignRole(@PathVariable Long id, @RequestParam Long roleId) {
        sysUserService.assignRole(id, roleId);
        return Result.success();
    }
}
