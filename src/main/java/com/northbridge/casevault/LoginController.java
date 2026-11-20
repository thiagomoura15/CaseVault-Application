package com.northbridge.casevault;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

//This class will show login page
@Controller
public class LoginController {

    //Only shows the page. Spring Security itself handles the POST to /login.
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}