// AI-Generated Code - 2026-05-30 - Composer
package com.bookYouServices.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * Sends booking notification emails via Spring's {@link JavaMailSender} (Gmail SMTP).
 */
@Service
@Slf4j
public class MailService {

	@Autowired
	private JavaMailSender mailSender;

	@Value("${app.mail.from:${spring.mail.username}}")
	private String fromAddress;

	@Value("${app.mail.from-name:BookYourService}")
	private String fromName;

	public void sendMailToUser(String toAddress, String serviceName, Long vendorContact, String userName) {
		String body = String.format(
			"Dear %s,%n%nYour booking request for \"%s\" has been sent to the service provider.%n"
				+ "You can wait for the vendor to approve it or contact them directly.%n%n"
				+ "Vendor contact: %s%n%nThank you,%n%s",
			userName, serviceName, vendorContact, fromName);
		sendNotification(toAddress, "Booking Request Sent", body);
	}

	public void sendMailToVendor(String toAddress, String serviceName, String vendorName) {
		String body = String.format(
			"Dear %s,%n%nYou have received a new booking request for \"%s\".%n"
				+ "Please approve or decline the request on the website.%n%nThank you,%n%s",
			vendorName, serviceName, fromName);
		sendNotification(toAddress, "Booking Request Received", body);
	}

	public void sendMailOnBookingStatusChangeToUser(String toAddress, String serviceName, String userName) {
		String body = String.format(
			"Dear %s,%n%nThe status of your booking for \"%s\" has been updated.%n"
				+ "Please visit the website to view the latest status.%n%nThank you,%n%s",
			userName, serviceName, fromName);
		sendNotification(toAddress, "Booking Status Updated", body);
	}

	public void sendMailOnBookingConfirmToVendor(
			String toAddress, String serviceName, String vendorName, String date, String time) {
		String body = String.format(
			"Dear %s,%n%nYou approved a booking for \"%s\".%nScheduled for: %s at %s%n%nThank you,%n%s",
			vendorName, serviceName, date, time, fromName);
		sendNotification(toAddress, "Booking Confirmed", body);
	}

	private void sendNotification(String toAddress, String subject, String body) {
		if (!StringUtils.hasText(toAddress)) {
			log.warn("Skipping email \"{}\": recipient address is empty", subject);
			return;
		}
		if (!StringUtils.hasText(fromAddress) || fromAddress.contains("your-email")) {
			log.warn("Skipping email \"{}\": configure spring.mail.username and app.mail.from in application.properties",
				subject);
			return;
		}
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom(fromAddress);
			message.setTo(toAddress);
			message.setSubject(subject);
			message.setText(body);
			mailSender.send(message);
			log.info("Email sent: subject=\"{}\", to={}", subject, toAddress);
		} catch (Exception ex) {
			log.error("Failed to send email: subject=\"{}\", to={}", subject, toAddress, ex);
		}
	}
}
