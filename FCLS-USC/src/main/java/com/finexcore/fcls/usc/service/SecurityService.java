//package com.finexcore.service;
//
//import com.finexcore.model.*;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//@Service
//public interface SecurityService {
//
//	 ResponseEntity<RegisterUserResp> register(RegisterUserReq request);
//	 ResponseEntity<LoginResp> login(LoginReq request);
//	 ResponseEntity<OtpResp> generateOTP(String userRid);
//	 ResponseEntity<OtpResp> verifyOTP(String userRid, String otpCode);
//
//	ResponseEntity<LoginResp> validateUser(String userId);
//	ResponseEntity<LoginResp> forgetPassword(String userRid);
//	LoginResp resetPassword(ResetPasswordReqDTO resetPasswordReqDTO);
//	
//}