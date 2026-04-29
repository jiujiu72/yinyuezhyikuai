package com.example.music;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordFixTest {
    
    @Test
    public void generateAndVerifyPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String rawPassword = "admin123";
        
        System.out.println("=== 密码生成与验证 ===");
        System.out.println("原始密码: " + rawPassword);
        System.out.println();
        
        System.out.println("=== 生成多个BCrypt哈希值 ===");
        for (int i = 0; i < 3; i++) {
            String encodedPassword = encoder.encode(rawPassword);
            System.out.println("哈希" + (i+1) + ": " + encodedPassword);
            System.out.println("哈希长度: " + encodedPassword.length());
            System.out.println("验证匹配: " + encoder.matches(rawPassword, encodedPassword));
            System.out.println();
        }
        
        System.out.println("=== 分析现有数据库中的密码 ===");
        String dbPassword = "$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6";
        System.out.println("数据库中的密码: " + dbPassword);
        System.out.println("数据库密码长度: " + dbPassword.length());
        
        System.out.println();
        System.out.println("=== 问题分析 ===");
        System.out.println("标准BCrypt哈希长度: 60字符");
        System.out.println("当前数据库密码长度: " + dbPassword.length() + "字符");
        System.out.println("问题: 数据库中的密码可能是两个哈希值被错误地拼接在一起");
        
        System.out.println();
        System.out.println("=== 验证数据库密码 ===");
        boolean matches = encoder.matches(rawPassword, dbPassword);
        System.out.println("密码匹配结果: " + matches);
        
        System.out.println();
        System.out.println("=== 解决方案 ===");
        System.out.println("需要用正确的BCrypt哈希值更新数据库");
        System.out.println("生成的正确哈希示例:");
        String correctHash = encoder.encode(rawPassword);
        System.out.println(correctHash);
        
        System.out.println();
        System.out.println("=== SQL 更新语句 ===");
        System.out.println("USE user_system;");
        System.out.println("UPDATE user SET password = '" + correctHash + "' WHERE username = 'admin';");
    }
}
