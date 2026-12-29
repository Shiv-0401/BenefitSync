package com.benefitsync.api.security;

import com.benefitsync.api.model.AppUser;
import com.benefitsync.api.model.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** What Spring Security knows about a user while checking their password. */
public record AppUserPrincipal(String username, String passwordHash, Role role, String employeeId, String displayName)
        implements UserDetails {

    static AppUserPrincipal from(AppUser user) {
        String displayName = user.getEmployee() == null
                ? "Administrator"
                : user.getEmployee().getFirstName() + " " + user.getEmployee().getLastName();
        String employeeId = user.getEmployee() == null ? null : user.getEmployee().getId();
        return new AppUserPrincipal(user.getUsername(), user.getPasswordHash(), user.getRole(), employeeId, displayName);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return "AppUserPrincipal[username=" + username + ", role=" + role + "]";
    }
}
