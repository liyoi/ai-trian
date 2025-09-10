package com.liyong.ai.controller;

import com.liyong.ai.entity.User;
import com.liyong.ai.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @Resource()
    UserService userService;
    @RequestMapping("/hello")
    public static String hello() {
        return "hello spring!";
    }

    @RequestMapping("/getUser/{id}")
    public User getUser(@PathVariable String id) {
        User user = userService.getOne(new QueryWrapper().eq("id", id));
        user.setPassword("******");
        user.setIsDelete(0);
        user.setCreateTime(null);
        user.setUpdateTime(null);
        user.setEditTime(null);
        return user;

    }
}
