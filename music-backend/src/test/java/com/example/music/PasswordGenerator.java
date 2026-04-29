package com.example.music;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String rawPassword = "admin123";
        
        System.out.println("========================================");
        System.out.println("密码生成器");
        System.out.println("========================================");
        System.out.println();
        System.out.println("原始密码: " + rawPassword);
        System.out.println();
        
        System.out.println("生成 3 个 BCrypt 哈希值:");
        System.out.println("----------------------------------------");
        
        for (int i = 0; i < 3; i++) {
            String encodedPassword = encoder.encode(rawPassword);
            boolean matches = encoder.matches(rawPassword, encodedPassword);
            
            System.out.println();
            System.out.println("哈希 " + (i+1) + ":");
            System.out.println("值: " + encodedPassword);
            System.out.println("长度: " + encodedPassword.length() + " 字符");
            System.out.println("验证匹配: " + (matches ? "✓ 通过" : "✗ 失败"));
        }
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("分析数据库中的现有密码");
        System.out.println("========================================");
        System.out.println();
        
        String dbPassword = "$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6";
        System.out.println("数据库中的密码: " + dbPassword);
        System.out.println("密码长度: " + dbPassword.length() + " 字符");
        System.out.println();
        
        System.out.println("问题分析:");
        System.out.println("- 标准 BCrypt 密码格式: $2a$10$ + 22字符salt + 31字符hash = 60字符");
        System.out.println("- 数据库中的密码长度: " + dbPassword.length() + " 字符");
        System.out.println("- 结论: 数据库中的密码看起来像是两个哈希被错误地拼接在一起");
        System.out.println();
        
        System.out.println("验证数据库密码是否能匹配 'admin123':");
        boolean dbMatches = encoder.matches(rawPassword, dbPassword);
        System.out.println("匹配结果: " + (dbMatches ? "✓ 匹配成功" : "✗ 匹配失败"));
        System.out.println();
        
        if (!dbMatches) {
            System.out.println("========================================");
            System.out.println("解决方案");
            System.out.println("========================================");
            System.out.println();
            System.out.println("请使用以下 SQL 语句更新管理员密码:");
            System.out.println();
            
            String correctHash = encoder.encode(rawPassword);
            System.out.println("USE user_system;");
            System.out.println("UPDATE user SET password = '" + correctHash + "' WHERE username = 'admin';");
            System.out.println();
            
            System.out.println("验证新密码:");
            boolean newMatches = encoder.matches(rawPassword, correctHash);
            System.out.println("新密码匹配: " + (newMatches ? "✓ 通过" : "✗ 失败"));
            System.out.println();
            
            System.out.println("执行步骤:");
            System.out.println("1. 复制上面的 SQL 语句");
            System.out.println("2. 在 MySQL 中执行");
            System.out.println("3. 测试管理员登录 (用户名: admin, 密码: admin123)");
        } else {
            System.out.println("数据库中的密码是正确的，问题可能在其他地方。");
            System.out.println("请检查:");
            System.out.println("1. 后端服务是否正常运行");
            System.out.println("2. 数据库连接是否正常");
            System.out.println("3. 前端请求是否正确");
        }
    }
}
