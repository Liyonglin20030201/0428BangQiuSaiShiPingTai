package com.baseball.controller;

import com.baseball.common.Result;
import com.baseball.dto.LoginDTO;
import com.baseball.dto.RegisterDTO;
import com.baseball.entity.SysRole;
import com.baseball.service.SysRoleService;
import com.baseball.service.SysUserService;
import com.baseball.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private SysRoleService sysRoleService;
    
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = sysUserService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }
    
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        sysUserService.register(registerDTO);
        Result<Void> result = Result.success();
        result.setMessage("注册成功");
        return result;
    }
    
    @GetMapping("/roles")
    public Result<List<SysRole>> getRoles() {
        List<SysRole> roles = sysRoleService.getAllRoles();
        return Result.success(roles);
    }
}
