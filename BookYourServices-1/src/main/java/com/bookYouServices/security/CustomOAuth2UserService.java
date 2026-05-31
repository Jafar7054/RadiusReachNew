// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.security;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.bookYouServices.entities.User;
import com.bookYouServices.repository.UserrRepository;


/**
 * Custom implementation of OAuth2UserService for managing user authentication and registration.
 */
@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

	@Autowired
	private UserrRepository usersRepository;

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) {
		OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
		OAuth2User oauth2User = delegate.loadUser(userRequest);

		Map<String, Object> attributes = oauth2User.getAttributes();
		String email = (String) attributes.get("email");
		String firstName = (String) attributes.get("given_name");
		String lastName = (String) attributes.get("family_name");

		User user = usersRepository.findByEmail(email);
		if (user == null) {
			user = new User();
			user.setEmail(email);
			user.setUserName((firstName != null ? firstName : "") + (lastName != null ? lastName : ""));
			usersRepository.save(user);
		}

		return oauth2User;
	}
}
