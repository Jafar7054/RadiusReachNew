// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bookYouServices.entities.User;
import com.bookYouServices.repository.UserrRepository;

import customException.CustomDatabaseException;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing user details.
 */
@Service
@Slf4j
public class CustomUserDetailsService {

	@Autowired
	private UserrRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public User findByEmailAndPassword(String email, String password) throws CustomDatabaseException {
		try {
			return userRepository.findByEmailAndPassword(email, password);
		} catch (DataAccessException exception) {
			log.error("Unable to fetch user based on the provided email and password. Error message: ", exception);
			throw new CustomDatabaseException("User not found", exception);
		}
	}

	public User findByEmail(String email) throws CustomDatabaseException {
		try {
			return userRepository.findByEmail(email);
		} catch (DataAccessException exception) {
			log.error("Unable to fetch user based on the provided email. Error message: ", exception);
			throw new CustomDatabaseException("User not found", exception);
		}
	}

	public void saveUser(User user) throws CustomDatabaseException {
		try {
			if (user.getPassword() != null && !user.getPassword().isBlank()
					&& !user.getPassword().startsWith("$2a$")) {
				user.setPassword(passwordEncoder.encode(user.getPassword()));
			}
			userRepository.save(user);
			log.info("User added successfully.");
		} catch (RuntimeException exception) {
			log.error("Unable to add User to the database. Error message: ", exception);
			throw new CustomDatabaseException("User not added", exception);
		}
	}
}
