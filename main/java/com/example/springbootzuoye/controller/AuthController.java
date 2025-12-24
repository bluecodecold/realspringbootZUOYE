package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }
    
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String realName,
            @RequestParam String phone,
            @RequestParam String email,
            @RequestParam User.UserRole role,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setRealName(realName);
            user.setPhone(phone);
            user.setEmail(email);
            user.setRole(role);
            
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("success", "注册成功！请使用新账户登录。");
            return "redirect:/login";
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }
    
    @PostMapping("/login")
    public String loginUser(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = userService.loginUser(username, password);
            session.setAttribute("currentUser", user);
            return "redirect:/dashboard";
            
        } catch (RuntimeException e) {
            return "redirect:/login?error";
        }
    }
}