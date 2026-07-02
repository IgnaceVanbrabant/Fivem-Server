package com.redwoodrp.api.security;

import com.redwoodrp.api.domain.AppUser;
import java.util.Collection;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record AuthenticatedUser(
        UUID id,
        String email,
        String password,
        Collection<? extends GrantedAuthority> authorities) implements UserDetails {
    public static AuthenticatedUser from(AppUser user, Collection<? extends GrantedAuthority> authorities) {
        return new AuthenticatedUser(user.getId(), user.getEmail(), user.getPasswordHash(), authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
