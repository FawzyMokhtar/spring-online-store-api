package com.fm.onlinestore.admin.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/admin")
@Tag(name = "Admin", description = "Operations related to admin authentication")
public class AdminController {
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello, Admin!";
    }
}
