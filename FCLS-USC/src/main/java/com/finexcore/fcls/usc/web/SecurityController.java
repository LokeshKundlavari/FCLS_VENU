///**
// * 
// */
//package com.finexcore.controller;
//
//import com.finexcore.model.*;
//import com.finexcore.service.SecurityService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.media.Content;
//import io.swagger.v3.oas.annotations.media.Schema;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
///**
// * 
// */
//@CrossOrigin(origins = "*")
//@RequestMapping("/security")
//@RestController
//@Tag(name = "security APIs", description = "Available endpoints in this module for testing and documentation")
//public class SecurityController  {
//
//	private final SecurityService service;
//
//	public SecurityController(SecurityService service) {
//		this.service = service;
//	}
//
//	@PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Register User Service", description = "To be able perform Registration Service", responses = {
//	@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginResp.class))) })
//	public ResponseEntity<RegisterUserResp> register(@RequestBody RegisterUserReq request) {
//		return service.register(request);
//	}
//
//	@PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "User Login Service", description = "To be able perform Login Service", responses = {
//	@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginResp.class))) })
//	public ResponseEntity<LoginResp> login(@RequestBody LoginReq request) {
//		return service.login(request);
//	}
//
//	@GetMapping(value = "/generateOTP/{userRid}", produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Generate OTP Service", description = "Generate OTP Service", responses = {
//			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = OtpResp.class))) })
//	public ResponseEntity<OtpResp> generateOTP(@PathVariable("userRid") String userRid) {
//		return service.generateOTP(userRid);
//	}
//	@GetMapping(value = "/resendOTP/{userRid}", produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Resend OTP Service", description = "Resend OTP Service", responses = {
//			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = OtpResp.class))) })
//	public ResponseEntity<OtpResp> resendOTP(@PathVariable("userRid") String userRid) {
//		return service.generateOTP(userRid);
//	}
//	@GetMapping(value = "/verifyOTP/{userRid}/{otpCode}", produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Verify OTP Service", description = "Verify OTP Service", responses = {
//			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = OtpResp.class))) })
//	public ResponseEntity<OtpResp> verifyOTP(@PathVariable("userRid") String userRid,@PathVariable("otpCode") String otpCode) {
//		return service.verifyOTP(userRid,otpCode);
//	}
//
//	@GetMapping(value = "/validateUser/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Validate User Service", description = "Validate User Service", responses = {
//			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginResp.class))) })
//	public ResponseEntity<LoginResp> validateUser(@PathVariable("userId") String userId) {
//		return service.validateUser(userId);
//	}
//
//	@GetMapping(value = "/forgetPassword/{userRid}", produces = MediaType.APPLICATION_JSON_VALUE)
//	@Operation(summary = "Verify OTP Service", description = "Verify OTP Service", responses = {
//			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginResp.class))) })
//	public ResponseEntity<LoginResp> forgetPassword(@PathVariable("userRid") String userRid) {
//		return service.forgetPassword(userRid);
//	}
//
//
//}