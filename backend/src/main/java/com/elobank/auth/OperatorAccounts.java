package com.elobank.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
class OperatorAccounts implements UserDetailsService {
    private final JdbcTemplate jdbc;

    OperatorAccounts(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return jdbc.query("""
                SELECT username, password_hash FROM auth_users
                WHERE username = ? AND role = ?
                """, (row, index) -> User.withUsername(row.getString("username"))
                .password(row.getString("password_hash"))
                .roles(Role.OPERATOR.name())
                .build(), username, Role.OPERATOR.name())
                .stream()
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}
