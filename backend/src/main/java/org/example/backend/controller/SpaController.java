package org.example.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({
        "/",
        "/login",
        "/register",
        "/profile",
        "/notification",
        "/demand/**",
        "/order/**",
        "/review/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
