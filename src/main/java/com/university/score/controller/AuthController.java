package com.university.score.controller;

import com.university.score.entity.User;
import com.university.score.repository.UserRepository;
import com.university.score.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // 登录接口
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        System.out.println("=== Login Request ===");
        System.out.println("input username: " + username);
        System.out.println("input password: " + password);

        User user = userRepository.findByUsername(username);
        if (user == null) {
            System.out.println("Error: user not found: " + username);
            return ResponseEntity.status(401).body("用户名或密码错误");
        }

        System.out.println("db password hash: " + user.getPassword());

        boolean match = passwordEncoder.matches(password, user.getPassword());
        System.out.println("password match: " + match);

        if (!match) {
            return ResponseEntity.status(401).body("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole().getRoleName());
        return ResponseEntity.ok(result);
    }

    // 临时接口：获取 123456 对应的 BCrypt 密文（调试用，正式上线前务必删除）
    @GetMapping("/encode-pwd")
    public String encodePassword() {
        return passwordEncoder.encode("123456");
    }
}