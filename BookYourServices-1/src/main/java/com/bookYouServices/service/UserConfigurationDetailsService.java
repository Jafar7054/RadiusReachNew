// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bookYouServices.entities.User;
import com.bookYouServices.repository.UserrRepository;

@Service
public class UserConfigurationDetailsService implements UserDetailsService {

	@Autowired
	private UserrRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(username);
		if (user == null) {
			throw new UsernameNotFoundException("User not found: " + username);
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			throw new UsernameNotFoundException("User has no password set: " + username);
		}
		return new org.springframework.security.core.userdetails.User(
			user.getEmail(),
			user.getPassword(),
			getAuthorities(user));
	}

	private Collection<? extends GrantedAuthority> getAuthorities(User user) {
		List<SimpleGrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
		return authorities;
	}
}
