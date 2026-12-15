package org.route.nilemartspringboot.common.security;

import lombok.Getter;
import org.route.nilemartspringboot.user.enums.AccountStatus;
import org.route.nilemartspringboot.user.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomerUserDetails implements UserDetails {
    @Getter
    private final Integer customerId;
    private final String email;
    private final String password;
    /**
     * Checked by AuthService after the password (so a wrong password never reveals that an account is blocked)
     * and by the JWT filter, so a blocked account's existing tokens are rejected.
     */
    @Getter
    private final boolean blocked;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomerUserDetails(User user) {
        this.customerId = user.getId();
        this.email = user.getEmail();
        this.password = user.getHashPassword();
        this.blocked = user.getAccountStatus() == AccountStatus.BLOCKED;

        this.authorities = List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                )
        );
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

}
