////************************************************************************************//
////                                                                                    //
////		Program/Class/Routine Name      : MsgConfigService                            //
////		Company                         : FINEXCORE Software Solutions                //
////		Written by                      : Charm B.                                    //
////		Written on                      : August2023                                  //
////		Code Review by                  : (Code reviewed name)                        //
////		Code Review on                  : (Review on date)                            //
////		Description                     : Message Config Service to perform the logic //
////                                                                                    //
////************************************************************************************//
//package com.finexcore.service.impl;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Optional;
//import java.util.Random;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import com.finexcore.annotation.util.UniqueIDGenerator;
//import com.finexcore.client.ADClient;
//import com.finexcore.client.LdapClient;
//import com.finexcore.client.MessagingClient;
//import com.finexcore.client.SSOClient;
//import com.finexcore.entity.UserLoginEntity;
//import com.finexcore.entity.UserOTPEntity;
//import com.finexcore.entity.UserPasswordManagerEntity;
//import com.finexcore.entity.UsersEntity;
//import com.finexcore.model.LoginReq;
//import com.finexcore.model.LoginResp;
//import com.finexcore.model.OtpResp;
//import com.finexcore.model.RegisterUserReq;
//import com.finexcore.model.RegisterUserResp;
//import com.finexcore.model.ResetPasswordReqDTO;
//import com.finexcore.repository.UserOTPRepository;
//import com.finexcore.repository.UserPasswordManagerRepository;
//import com.finexcore.repository.UsersRepository;
//import com.finexcore.service.EmailService;
//import com.finexcore.service.LoggingService;
//import com.finexcore.service.SecurityService;
//import com.finexcore.utils.Constants;
//
//import lombok.RequiredArgsConstructor;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@RequiredArgsConstructor
//@Service
//public class SecurityServiceImpl implements SecurityService {
//
//	@Value("${dap.ldap}")
//	private boolean ldap;
//	@Value("${dap.active.directory}")
//	private boolean ad;
//	@Value("${dap.sso}")
//	private boolean sso;
//
//	private final  LdapClient ldapClient;
//	private final ADClient adClient;
//	private final SSOClient ssoClient;
//	private final MessagingClient messagingClient;
//	private final UsersRepository usersRepository;
//	private final UserOTPRepository userOTPRepository;
//	private final UserPasswordManagerRepository userPasswordManagerRepository;
//	private final LoggingService loggingService;
//	private final BCryptPasswordEncoder bCryptPasswordEncoder;
//	private final EmailService emailService;
//
//	@Override
//	@SneakyThrows
//	public ResponseEntity<RegisterUserResp> register(RegisterUserReq request) {
//		log.info("Register process started");
//		try {
//			Optional<UsersEntity> dbUser = usersRepository.findByUserId(request.getUserId());
//			if(dbUser.isPresent()) 
//				return ResponseEntity.ok(RegisterUserResp.builder().status(Constants.FAILURE_STATUS).message("The userid already exists.").build());
//			
//			UsersEntity user = new UsersEntity();
//			user.setUserRid(UniqueIDGenerator.generateID("001","USE"));
//			user.setUserId("987676");
//			user.setUserPrefix("Mr. ");
//			user.setFirstName(request.getFirstName());
//			user.setLastName(request.getLastName());
//			user.setIsUiUser(request.getIsUiUser());
//			user.setUserId(request.getUserId());
//			user.setCreateUserId(Constants.LOGIN_DEFAULT_USER);
//			user.setCreateCountry(Constants.LOGIN_DEFAULT_CNTRY);
//			user.setCreateLocation(Constants.LOGIN_DEFAULT_LOC);
//			user.setCreateIp(Constants.LOGIN_DEFAULT_IP);
//
//			UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
//			userPasswordManager.setPasswordManagerRid(UniqueIDGenerator.generateID("001", "UPM"));
//			userPasswordManager.setUserRid(user.getUserRid());
//			userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(request.getPassword()));
//			userPasswordManager.setIsActive("Y");
//			userPasswordManager.setCreateUserId(Constants.LOGIN_DEFAULT_USER);
//			userPasswordManager.setCreateCountry(Constants.LOGIN_DEFAULT_CNTRY);
//			userPasswordManager.setCreateLocation(Constants.LOGIN_DEFAULT_LOC);
//			userPasswordManager.setCreateIp(Constants.LOGIN_DEFAULT_IP);
//
//			String userRid = usersRepository.save(user).getUserRid();
//			log.info("User Registered UserRid: " + userRid);
//			userPasswordManagerRepository.save(userPasswordManager);
//			return ResponseEntity.ok(RegisterUserResp.builder().status(Constants.SUCCESS_STATUS).message("User Registered.").build());
//		}catch (Exception ex){
//			ex.printStackTrace();
//			log.info("User not Registered. " + ex.getMessage());
//			return ResponseEntity.ok(RegisterUserResp.builder().status(Constants.FAILURE_STATUS).message("User not Registered.").build());
//		}
//	}
//
//	@Override
//	@SneakyThrows
//	public ResponseEntity<LoginResp> login(LoginReq req) {
//		log.info("Login process started");
//		UserLoginEntity userLogin = new UserLoginEntity();
//		LoginResp loginResp = new LoginResp();
//		Optional<UsersEntity> user = usersRepository.findByUserId(req.getUserId());
//		if(user.isEmpty()) return ResponseEntity.ok(LoginResp.builder().status(Constants.FAILURE_STATUS).message("The userid you entered is incorrect. Please try again").build());
//		if(Objects.nonNull(req.getIsUiUser()) && !user.get().getIsUiUser().equals(req.getIsUiUser())) return ResponseEntity.ok(LoginResp.builder().status(Constants.FAILURE_STATUS).message("The userid you entered is not UI user.").build());
//		if(ldap) loginResp = ldapClient.LdapConnect(req);
//		if(ad) loginResp = adClient.aDConnect(req);
//		if(sso) loginResp = ssoClient.ssoConnect(req.getToken());
//		if(!ldap && !ad && !sso) loginResp = validateUsernamePass(req,user.get());
//
//		userLogin.setLogonRid(UniqueIDGenerator.generateID("001","USL"));
//		if(loginResp.getStatus().contains(Constants.SUCCESS_STATUS)){
//			userLogin.setSuccessLogin("Y");
//			userLogin.setSuccessLoginDate(LocalDateTime.now());
//			loginResp.setUserRid(user.get().getUserRid());
//
//		}else {
//			userLogin.setFailedLogin("Y");
//			userLogin.setFailedLoginDate(LocalDateTime.now());
//			log.info(loginResp.getUserRid() + " User Logged In Failed.");
//		}
//		loggingService.saveUserLogin(userLogin);
//
//		return ResponseEntity.ok(loginResp);
//	}
//
//	@Override
//	public ResponseEntity<OtpResp> generateOTP(String userRid) {
//		log.info("Generate OTP process started");
//		try {
//			Optional<UsersEntity> user = usersRepository.findByUserRid(userRid);
//			if (user.isEmpty())
//				return ResponseEntity.ok(OtpResp.builder().status(Constants.FAILURE_STATUS).message("The userid you entered is incorrect. Please try again").build());
//
//			Optional<UserOTPEntity> otpEntityOptional = userOTPRepository.findByUserRidAndOtpStatus(userRid,"Y");
//			otpEntityOptional.ifPresent(userOTPEntity -> {
//				userOTPEntity.setOtpStatus("N");
//				userOTPRepository.save(userOTPEntity);
//			});
//
//			UserOTPEntity newOtp = new UserOTPEntity();
//			newOtp.setOtpRid(UniqueIDGenerator.generateID("001", "USO"));
//			newOtp.setUserRid(userRid);
//			newOtp.setOtpStatus("Y");
//			newOtp.setOptCode(String.format("%06d", new Random().nextInt(999999)));
//			newOtp.setOptExpiryTime(LocalDateTime.now().plusMinutes(30));
//			newOtp.setCreateUserId(Constants.LOGGING_DEFAULT_USER);
//			newOtp.setCreateCountry(Constants.LOGGING_DEFAULT_CNTRY);
//			newOtp.setCreateLocation(Constants.LOGGING_DEFAULT_LOC);
//			newOtp.setCreateIp(Constants.LOGGING_DEFAULT_IP);
//			userOTPRepository.save(newOtp);
//			
//			List<String> toEmails=new ArrayList<>(Arrays.asList("r161291@rguktrkv.ac.in","kishorekumar.g@finexcore.com"));
//			List<String> bccEmails=new ArrayList<>(Arrays.asList("gkishorekumar961@gmail.com"));
//			Map<String, Object> model = new HashMap<>();
//			model.put("userid", user.get().getFirstName());
//			model.put("otp", newOtp.getOptCode());
//			this.emailService.sendEmail(model, "otp-template.ftl", toEmails, bccEmails);
//			
//			log.info("OTP created successfully for userRid: " + userRid + " OTP code: " + newOtp.getOptCode());
//			return ResponseEntity.ok(OtpResp.builder().status(Constants.SUCCESS_STATUS).message("OTP created successfully.").userRid(userRid).build());
//		}catch (Exception ex){
//			ex.printStackTrace();
//			return ResponseEntity.ok(OtpResp.builder().status(Constants.FAILURE_STATUS).message("OTP creation failed.").build());
//		}
//
//
//	}
//
//	@Override
//	public ResponseEntity<OtpResp> verifyOTP(String userRid, String otpCode) {
//		log.info("Verify OTP process started");
//		Optional<UsersEntity> user = usersRepository.findByUserRid(userRid);
//		if (user.isEmpty())
//			return ResponseEntity.ok(OtpResp.builder().status(Constants.FAILURE_STATUS).message("The userid you entered is incorrect. Please try again").build());
//
//		Optional<UserOTPEntity> otpEntityOptional = userOTPRepository.findByUserRidAndOptCode(userRid,otpCode);
//		if(otpEntityOptional.isPresent() && otpEntityOptional.get().getOtpStatus().equals("Y") && LocalDateTime.now().isBefore(otpEntityOptional.get().getOptExpiryTime())) return ResponseEntity.ok(OtpResp.builder().status(Constants.SUCCESS_STATUS).message("OTP verified").userRid(userRid).build());
//		else return ResponseEntity.ok(OtpResp.builder().status(Constants.FAILURE_STATUS).message("OTP not verified").userRid(userRid).build());
//	}
//
//	@Override
//	public ResponseEntity<LoginResp> validateUser(String userId) {
//		log.info("Validate user process started");
//		Optional<UsersEntity> user = usersRepository.findByUserId(userId);
//		if (user.isEmpty())
//			return ResponseEntity.ok(LoginResp.builder().status(Constants.FAILURE_STATUS).message("The userid you entered is incorrect. Please try again").build());
//		else return ResponseEntity.ok(LoginResp.builder().status(Constants.SUCCESS_STATUS).message("The userid you entered is validated.").userRid(user.get().getUserRid()).build());
//
//	}
//
//	@Override
//	public ResponseEntity<LoginResp> forgetPassword(String userRid) {
//		log.info("Forget process started");
//		Optional<UsersEntity> user = usersRepository.findByUserRid(userRid);
//		if (user.isEmpty())
//			return ResponseEntity.ok(LoginResp.builder().status(Constants.FAILURE_STATUS).message("The userRid you entered is incorrect. Please try again").build());
//		messagingClient.sendEmail("forgetPasswordTemplate", userRid);
//		log.info("Forget password email sent to security admin for userRid: " + userRid);
//		return ResponseEntity.ok(LoginResp.builder().status(Constants.SUCCESS_STATUS).message("Your request for changing password has been processed successfully.").userRid(userRid).build());
//	}
//
//	@SneakyThrows
//	public LoginResp validateUsernamePass(LoginReq req, UsersEntity user){
//		Optional<UserPasswordManagerEntity> userPasswordManager = userPasswordManagerRepository.findByUserRid(user.getId());
//		if (userPasswordManager.isPresent() && bCryptPasswordEncoder.matches(req.getPassword(),userPasswordManager.get().getCurrentPassword())) return LoginResp.builder().status(Constants.SUCCESS_STATUS).message(Constants.SUCCESS_USER_LOGIN).userRid(user.getId()).build();
//		else return LoginResp.builder().status(Constants.FAILURE_STATUS).message(Constants.FAILURE_USER_LOGIN).build();
//	}
//
//	@Override
//	public LoginResp resetPassword(ResetPasswordReqDTO resetPasswordReqDTO) {
//		Optional<UsersEntity> user = usersRepository.findByUserRid(resetPasswordReqDTO.getUserRid());
//		if(user.isEmpty()) {
//			return LoginResp.builder().status(Constants.FAILURE_STATUS).message("The userRid you entered is incorrect. Please try again").build();
//		}
//		
//		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
//		userPasswordManager.setPasswordManagerRid(UniqueIDGenerator.generateID("001", "UPM"));
//		userPasswordManager.setUserRid(resetPasswordReqDTO.getUserRid());
//		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(resetPasswordReqDTO.getPassword()));
//		userPasswordManager.setIsActive("Y");
//		userPasswordManager.setCreateUserId(Constants.LOGIN_DEFAULT_USER);
//		userPasswordManager.setCreateCountry(Constants.LOGIN_DEFAULT_CNTRY);
//		userPasswordManager.setCreateLocation(Constants.LOGIN_DEFAULT_LOC);
//		userPasswordManager.setCreateIp(Constants.LOGIN_DEFAULT_IP);
//		return null;
//	}
//}