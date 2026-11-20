package com.northbridge.casevault;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

//This class will show home page only after login

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }
}