// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.bookYouServices.service.UserConfigurationDetailsService;


/**
 * Configuration class for application security settings.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private UserConfigurationDetailsService userConfigurationDetailsService;

	@Autowired
	private CustomOAuth2UserService customOAuth2UserService;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(
					"/",
					"/login",
					"/signup",
					"/perform-login",
					"/oauth2/**",
					"/h2-console/**",
					"/error"
				).permitAll()
				.requestMatchers("/resources/**", "/templates/**", "/css/**", "/js/**").permitAll()
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/")
				.loginProcessingUrl("/perform-login")
				.usernameParameter("email")
				.passwordParameter("password")
				.defaultSuccessUrl("/loggedIn", true)
				.failureUrl("/?error=true")
				.permitAll()
			)
			.oauth2Login(oauth -> oauth
				.loginPage("/")
				.userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
				.defaultSuccessUrl("/loggedIn", true)
			)
			.logout(logout -> logout
				.logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
				.logoutSuccessUrl("/")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID")
				.permitAll()
			);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authManager(HttpSecurity http) throws Exception {
		return http.getSharedObject(AuthenticationManagerBuilder.class)
			.userDetailsService(userConfigurationDetailsService)
			.passwordEncoder(passwordEncoder())
			.and()
			.build();
	}
}
