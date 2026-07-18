package com.iisga.demo3.service;

public class LoginService {
    public boolean authenticate(String username, String password) {
        return "admin".equals(username) && "admin".equals(password);
    }
}