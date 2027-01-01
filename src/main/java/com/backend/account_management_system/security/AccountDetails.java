package com.backend.account_management_system.security;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.backend.account_management_system.dao.entity.Account;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AccountDetails implements UserDetails{

    private final Account account;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name()));
	}

	@Override
	public @Nullable String getPassword() {
		return account.getPassword();
	}

	@Override
	public String getUsername() {
		return account.getEmail();
	}

	public UUID getId() {
	    return account.getId();
	}


}
