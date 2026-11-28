package com.example.cicd.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private static final String VERSION = "v1.2.2";

    @GetMapping("/")
    public String hello() {
        return "Hello from DevOps Final Project - " + VERSION;
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}