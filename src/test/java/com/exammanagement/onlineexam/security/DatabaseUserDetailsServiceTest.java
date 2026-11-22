package com.exammanagement.onlineexam.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DatabaseUserDetailsServiceTest {

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void shouldLoadAdminFromDatabase() {

        UserDetails admin =
                userDetailsService.loadUserByUsername("admin");

        assertEquals("admin", admin.getUsername());
        assertTrue(admin.isEnabled());
        assertTrue(
                admin.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN"))
        );

        assertNotEquals("admin", admin.getPassword());
    }

    @Test
    void shouldRejectUnknownUsername() {

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(
                        "nonexistent-test-user"
                )
        );
    }
}
