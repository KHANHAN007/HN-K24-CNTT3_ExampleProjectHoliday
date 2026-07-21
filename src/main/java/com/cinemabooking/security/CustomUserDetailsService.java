package com.cinemabooking.security;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByEmailIgnoreCase(username)
            .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
        return new CinemaUserDetails(user);
    }

    private static String normalizeStatus(String status) {
        return status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
    }

    public static class CinemaUserDetails implements UserDetails {

        private final AppUser user;

        public CinemaUserDetails(AppUser user) {
            this.user = user;
        }

        public AppUser getUser() {
            return user;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            String role = normalizeRole(user.getRole());
            return List.of(new SimpleGrantedAuthority(role));
        }

        private String normalizeRole(String role) {
            if (role == null || role.isBlank()) {
                return "ROLE_USER";
            }
            String normalized = role.trim();
            while (normalized.startsWith("ROLE_")) {
                normalized = normalized.substring(5);
            }
            normalized = normalized.toUpperCase(Locale.ROOT);
            return normalized.isBlank() ? "ROLE_USER" : "ROLE_" + normalized;
        }

        @Override
        public String getPassword() {
            return user.getPassword();
        }

        @Override
        public String getUsername() {
            return user.getEmail();
        }

        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return !"LOCKED".equals(normalizeStatus(user.getStatus()));
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return "ACTIVE".equals(normalizeStatus(user.getStatus())) && user.isEmailVerified();
        }
    }
}
