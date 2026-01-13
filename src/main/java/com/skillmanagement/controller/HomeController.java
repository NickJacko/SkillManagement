package com.skillmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/product")
    public String product() {
        return "product";
    }

    @GetMapping("/trust")
    public String trust() {
        return "trust";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}