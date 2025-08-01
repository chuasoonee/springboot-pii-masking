package com.adb.piimasking;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    private String token;
}