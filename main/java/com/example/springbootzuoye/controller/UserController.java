package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            User newUser = userService.createUser(user);
            // 清除密码后再返回
            newUser.setPassword(null);
            return ResponseEntity.ok(newUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> user = userService.findById(id);
        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    

    
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable User.UserRole role) {
        List<User> users = userService.getActiveUsersByRole(role);
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String keyword) {
        List<User> users = userService.searchUsers(keyword);
        return ResponseEntity.ok(users);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestParam String username, @RequestParam String password) {
        try {
            User user = userService.loginUser(username, password);
            // 清除密码后再返回
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            // 1. 查出原用户
            User user = userService.getUserById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            // 2. 更新字段
            if (userDetails.getUsername() != null && !userDetails.getUsername().isEmpty()) {
                // 检查用户名是否已存在（排除当前用户）
                if (!user.getUsername().equals(userDetails.getUsername())) {
                    if (userService.findByUsername(userDetails.getUsername()).isPresent()) {
                        return ResponseEntity.badRequest().body("用户名已存在");
                    }
                }
                user.setUsername(userDetails.getUsername());
            }
            
            if (userDetails.getRealName() != null) {
                user.setRealName(userDetails.getRealName());
            }
            
            if (userDetails.getPhone() != null) {
                user.setPhone(userDetails.getPhone());
            }
            
            if (userDetails.getEmail() != null) {
                user.setEmail(userDetails.getEmail());
            }
            
            if (userDetails.getRole() != null) {
                user.setRole(userDetails.getRole());
            }

            // 3. 更新密码（如果提供了新密码）
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                user.setPassword(userDetails.getPassword());
            }

            // 4. 保存回数据库
            User updatedUser = userService.updateUser(user);
            // 清除密码后再返回
            updatedUser.setPassword(null);

            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}