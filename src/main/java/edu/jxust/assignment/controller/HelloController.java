package edu.jxust.assignment.controller;

import edu.jxust.assignment.common.BusinessException;
import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.mapper.SysUserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HelloController {

    private final SysUserMapper sysUserMapper;

    public HelloController(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("在线作业系统后端启动成功");
    }

    @GetMapping("/users")
    public Result<List<String>> users() {
        List<String> list = sysUserMapper.selectList(null).stream()
                .map(u -> u.getUsername() + " " + u.getRealName() + " " + u.getRole())
                .toList();
        return Result.success(list);
    }

    @GetMapping("/error-test")
    public Result<Void> errorTest() {
        throw new BusinessException("这是一个业务异常测试");
    }
}