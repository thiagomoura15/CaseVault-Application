package com.northbridge.casevault.admin;

import java.util.UUID;
import com.northbridge.casevault.user.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

//this class will show the user list and the Disable/Enable buttons
//and pass the work to AdminService
@Controller
@RequestMapping("/admin/users")
public class AdminController {

    private final AdminService admin;
    private final CurrentUserService currentUser;

    public AdminController(AdminService admin, CurrentUserService currentUser) {
        this.admin = admin;
        this.currentUser = currentUser;
    }

    //shows every account and whether it is active
    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", admin.listUsers());
        // The auditor's own id, so the page hides their own Disable button.
        model.addAttribute("me", currentUser.get().getId());
        return "admin/users";
    }

    //runs when the auditor clicks Disable
    @PostMapping("/{id}/disable")
    public String disable(@PathVariable UUID id) {
        admin.setEnabled(id, false, currentUser.get());
        return "redirect:/admin/users";
    }

    //runs when the auditor clicks Enable
    @PostMapping("/{id}/enable")
    public String enable(@PathVariable UUID id) {
        admin.setEnabled(id, true, currentUser.get());
        return "redirect:/admin/users";
    }
}