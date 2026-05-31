// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookYouServices.entities.User;
import com.bookYouServices.entities.UserAdditionalDetails;
import com.bookYouServices.service.CustomAdditionalDetailsService;
import com.bookYouServices.service.CustomUserDetailsService;

import customException.CustomDatabaseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


/**
 * Controller for handling authentication-related requests.
 */
@Controller
public class HomeController {

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Autowired
	private CustomAdditionalDetailsService customAdditionalService;

	@GetMapping("/")
	public String home(@RequestParam(value = "error", required = false) String error, Model model) {
		if (error != null) {
			model.addAttribute("message", "Invalid email or password");
		}
		return "login";
	}

	/**
	 * Shared post-login handler for form login and OAuth2.
	 */
	@RequestMapping("/loggedIn")
	public String afterLogin(Model model, Authentication authentication, HttpSession session) {
		String email = resolveEmail(authentication);
		if (email == null) {
			return "redirect:/";
		}

		try {
			User user = customUserDetailsService.findByEmail(email);
			session.setAttribute("user", user);
			UserAdditionalDetails addOn = customAdditionalService.getById(user.getId());
			if (addOn == null) {
				return "addtionalInfo";
			}
			session.setAttribute("addOn", addOn);
			model = customAdditionalService.updateDashboard(model, user, addOn);
			return "home";
		} catch (CustomDatabaseException e) {
			model.addAttribute("errorMessage", e.getMessage());
			return "error";
		}
	}

	private String resolveEmail(Authentication authentication) {
		if (authentication == null) {
			return null;
		}
		Object principal = authentication.getPrincipal();
		if (principal instanceof OAuth2User oauth2User) {
			return oauth2User.getAttribute("email");
		}
		if (principal instanceof UserDetails userDetails) {
			return userDetails.getUsername();
		}
		return null;
	}

	@GetMapping("/signup")
	public String signupPage() {
		return "signup";
	}

	@PostMapping("/signup")
	public String signup(HttpServletRequest request, Model model) {
		String name = request.getParameter("userName");
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		long phno = Long.parseLong(request.getParameter("phno"));
		String address = request.getParameter("address1") + request.getParameter("address2");
		String city = request.getParameter("city");
		String state = request.getParameter("state");
		int pincode = Integer.parseInt(request.getParameter("pincode"));

		User user = new User(name, email, password);
		UserAdditionalDetails additionalDetails =
			new UserAdditionalDetails(address, city, state, pincode, phno, user);

		try {
			customUserDetailsService.saveUser(user);
			customAdditionalService.saveAddOn(additionalDetails);
			model.addAttribute("signUpSuccess", "Sign up successful. Please log in.");
			return "login";
		} catch (CustomDatabaseException e) {
			model.addAttribute("errorMessage", e.getMessage());
			return "error";
		}
	}
}
