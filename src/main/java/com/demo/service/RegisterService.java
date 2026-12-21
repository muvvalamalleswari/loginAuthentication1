
package com.demo.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.demo.dto.RegisterDTO;
import com.demo.repository.UserRepository;

@Service
public class RegisterService {

	private final UserRepository userRepository;
	private final JavaMailSender mailSender;
	private final JwtService jwtService;

	private final SecureRandom random = new SecureRandom();

	private final Map<String, PendingRegistration> otpStore = new ConcurrentHashMap<>();

	public RegisterService(UserRepository userRepository, JavaMailSender mailSender, JwtService jwtService) {

		this.userRepository = userRepository;
		this.mailSender = mailSender;
		this.jwtService = jwtService;
	}

	public String sendOtp(RegisterDTO dto) {

		String email = dto.getEmail();

		// Generate new OTP every time
		String otp = String.format("%06d", random.nextInt(1000000));

		// OTP valid for 5 minutes
		long expiryTime = Instant.now().plusSeconds(300).toEpochMilli();

		// Store or replace previous OTP for this email
		otpStore.put(email, new PendingRegistration(dto, otp, expiryTime));

		// Send OTP email
		SimpleMailMessage message = new SimpleMailMessage();

		message.setTo(email);
		message.setSubject("Registration OTP Verification");

		message.setText("Your new OTP is: " + otp + "\n\nThis OTP is valid for 5 minutes."
				+ "\n\nIf you requested another OTP, use the latest one.");

		mailSender.send(message);

		return "OTP sent successfully to your Gmail";
	}

	// Verify OTP and generate JWT
	public String verifyOtp(String email, String enteredOtp) {

		PendingRegistration pending = otpStore.get(email);

		if (pending == null) {
			return "Please request OTP first";
		}

		if (Instant.now().toEpochMilli() > pending.expiryTime) {
			otpStore.remove(email);
			return "OTP expired. Please request a new OTP";
		}

		if (!pending.otp.equals(enteredOtp)) {
			return "Invalid OTP";
		}

		// Verified Gmail ID
		String verifiedEmail = pending.dto.getEmail();

		// Remove OTP after successful verification
		otpStore.remove(email);

		// Generate JWT Token
		String token = jwtService.generateToken(verifiedEmail);

		return token;
	}

	// Temporary OTP storage
	private static class PendingRegistration {

		private final RegisterDTO dto;
		private final String otp;
		private final long expiryTime;

		public PendingRegistration(RegisterDTO dto, String otp, long expiryTime) {

			this.dto = dto;
			this.otp = otp;
			this.expiryTime = expiryTime;
		}
	}
}
