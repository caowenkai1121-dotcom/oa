package com.oa;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("Raw password: " + rawPassword);
        System.out.println("Encoded password: " + encodedPassword);
        System.out.println("Matches: " + encoder.matches(rawPassword, encodedPassword));

        // Test with new database hash
        String dbHash = "$2a$10$VCyLzQzeOoUDuY5Z.fVE/.G8zHAOISGF221nprJFVMWx74LJaeqga";
        System.out.println("Matches new db hash: " + encoder.matches(rawPassword, dbHash));
    }
}
