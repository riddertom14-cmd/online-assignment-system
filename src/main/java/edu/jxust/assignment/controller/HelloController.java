package edu.jxust.assignment.controller;

import edu.jxust.assignment.entity.SysUser;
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
    public String hello() {
        return "在线作业系统后端启动成功";
    }

    @GetMapping("/users")
    public List<String> users() {
        return sysUserMapper.selectList(null).stream()
                .map(u -> u.getUsername() + " " + u.getRealName() + " " + u.getRole())
                .toList();
    }
}