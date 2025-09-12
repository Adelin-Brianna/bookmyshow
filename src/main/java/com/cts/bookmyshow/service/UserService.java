package com.cts.bookmyshow.service;

import com.cts.bookmyshow.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    void save(User user);
    User findByEmail(String email);
}
