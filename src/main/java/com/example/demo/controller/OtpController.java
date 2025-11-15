package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.EmailService;

@RestController
@RequestMapping("/otp")
public class OtpController {

	


	    @Autowired
	    private EmailService otpService;

	    @PostMapping("/generate")
	    public ResponseEntity<String> generateOtp(@RequestParam String email) {
	        String otp = otpService.generateOtp(email);
	        otpService.sendOtpEmail(email, otp);
	        return ResponseEntity.ok("OTP sent successfully to " + email);
	    }
	    @PostMapping("/forgot-otp")
	    public String  generateforgotOtp(@RequestParam String email) {
	        String otp = otpService.generateOtp(email);
	        otpService.sendOtpEmail(email, otp);
	        return "Password reset OTP sent to " + email;
	    }
	    @PostMapping("/forgototp-verify")
	    public Boolean forgotverifyOtp(@RequestParam String email, @RequestParam String otp) {
	       
	        return otpService.verifyOtp(email, otp);
	    }

	    @PostMapping("/verify")
	    public ResponseEntity<Boolean> verifyOtp(@RequestParam String email, @RequestParam String otp) {
	        boolean isValid = otpService.verifyOtp(email, otp);
	        return ResponseEntity.ok(isValid);
	    }
	}

