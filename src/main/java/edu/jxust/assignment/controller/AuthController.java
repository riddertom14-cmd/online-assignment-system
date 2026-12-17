package edu.jxust.assignment.controller;

import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.common.UserContext;
import edu.jxust.assignment.dto.LoginRequest;
import edu.jxust.assignment.dto.LoginResponse;
import edu.jxust.assignment.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import edu.jxust.assignment.common.UserContext;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }
    @GetMapping("/me")
    public Result<String> me() {
        return Result.success("当前用户：" + UserContext.getUsername()
                + "，角色：" + UserContext.getRole()
                + "，id：" + UserContext.getUserId());
    }
}