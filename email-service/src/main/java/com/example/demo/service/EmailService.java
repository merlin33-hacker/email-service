package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;



import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
@Service

public class EmailService {
	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EmailService.class);
	     private final JavaMailSender mailSender;

	     public EmailService(JavaMailSender mailSender) {
	         this.mailSender = mailSender;
	     }

	    @Value("${app.mail.from}")
	    private String fromEmail;
	    private final Map<String, OtpData> otpStore = new HashMap<>();
	    @CircuitBreaker(name="herbal-Email",fallbackMethod="generateotpfallback")
	    public String generateOtp(String email) {
	    	log.info("emailservice otp generating");
	        String otp = String.valueOf(100000 + new Random().nextInt(900000));
	        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5); // expires in 5 minutes
	        otpStore.put(email, new OtpData(otp, expiryTime));
	        return otp;
	    }
	    public String generateotpfallback(String email) {
	    	log.error("generate otp failed");
	    	return "otp generation failed please try again";
	    	
	    }
	    @CircuitBreaker(name="herbal-Email",fallbackMethod="sendotpfallback")
	    @Async
	    public void sendOtpEmail(String to, String otp) {
	        try {
	        	log.info("otp sending");
	            SimpleMailMessage message = new SimpleMailMessage();
	            message.setTo(to);
	            message.setSubject("Your OTP Code");
	            message.setText("Your one-time password (OTP) is: " + otp + "\nIt expires in 5 minutes.");
	            message.setFrom(fromEmail);
	            mailSender.send(message);
	            System.out.println("[✅ OTP SENT] To: " + to + " | OTP: " + otp);
	        } catch (Exception e) {
	        	log.debug("check sendotpEmail method "+ e.getStackTrace());
	            System.err.println("[❌ FAILED TO SEND OTP] " + e.getMessage());
	        }
	    }
	    public String sendotpfallback(String to, String otp) {
	    	log.error("otp sending is failed");
	    	return "otp server is down please try again some time ";
	    }
	    @CircuitBreaker(name="herbal-Email",fallbackMethod="verifyotpfallback")
	    public boolean verifyOtp(String email, String enteredOtp) {
	    	log.info("verifyOtp check");
	        OtpData data = otpStore.get(email);
	        if (data == null) return false;

	        if (LocalDateTime.now().isAfter(data.expiryTime)) {
	            otpStore.remove(email); 
	            log.error("otp expired");
	            return false;
	        }

	        boolean isValid = data.otp.equals(enteredOtp);
	        log.info("otp valid");
	        if (isValid) otpStore.remove(email); // one-time use
	        return isValid;
	    }

	    public String verifyotpfallback(String email, String enteredOtp) {
	    	log.error("otp service verifying server is down");
	    	return "unable to verify the otp please try again after some time";
	    }
	    private static class OtpData {
	        String otp;
	        LocalDateTime expiryTime;
             
	        OtpData(String otp, LocalDateTime expiryTime) {
	            this.otp = otp;
	            this.expiryTime = expiryTime;
	        }
}
}