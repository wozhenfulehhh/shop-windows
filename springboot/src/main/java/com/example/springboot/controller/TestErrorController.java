package com.example.springboot.controller;

import com.example.springboot.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestErrorController {
    @GetMapping("/test-error")
    public Result testError() {
        try {
            // reproduce the error
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.example.springboot.entity.Goods>().orderByDesc(com.example.springboot.entity.Goods::getDate);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
        return Result.success();
    }
}
