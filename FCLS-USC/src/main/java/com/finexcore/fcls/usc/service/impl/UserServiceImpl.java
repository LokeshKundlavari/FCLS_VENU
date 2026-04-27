//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserServiceImpl							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023          						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.BlockedSetting;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.PasswordPolicy;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.RestrictedPassword;
import com.finexcore.fcls.usc.data.entity.Session;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserBranchAssoc;
import com.finexcore.fcls.usc.data.entity.UserDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UserLoginEntity;
import com.finexcore.fcls.usc.data.entity.UserOTPEntity;
import com.finexcore.fcls.usc.data.entity.UserPasswordManagerEntity;
import com.finexcore.fcls.usc.data.entity.UserProcessingUnitAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UserSetting;
import com.finexcore.fcls.usc.data.entity.UserSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.entity.UserTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.LoginReq;
import com.finexcore.fcls.usc.data.model.LoginResp;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.ResetPasswordReqDTO;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.UserInquireDTO;
import com.finexcore.fcls.usc.data.model.UserResponseDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BlockedSettingRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.RestrictedPasswordRepository;
import com.finexcore.fcls.usc.repository.SessionRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamUserAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserBranchAssocRepository;
import com.finexcore.fcls.usc.repository.UserDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserLoginRepository;
import com.finexcore.fcls.usc.repository.UserOTPRepository;
import com.finexcore.fcls.usc.repository.UserPasswordManagerRepository;
import com.finexcore.fcls.usc.repository.UserProcessingUnitAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserSettingRepository;
import com.finexcore.fcls.usc.repository.UserSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.repository.UserTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.UsersUserRoleAssocRepository;
import com.finexcore.fcls.usc.service.EmailService;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.LdapService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.PasswordPolicyService;
import com.finexcore.fcls.usc.service.UserService;
import com.finexcore.fcls.usc.service.client.ADClient;
import com.finexcore.fcls.usc.service.client.SSOClient;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.CommonUtils.IgnorePropertiesMixin;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	@Value("${jwt.certificatePath}")
	private String certificatePath;

	@Value("${jwt.privateKeyPath}")
	private String privateKeyPath;

	@Value("${jwt.expirationMs}")
	private long jwtExpirationMs;

	private final ADClient adClient;
	private final SSOClient ssoClient;
	private final UsersRepository usersRepository;
	private final UserOTPRepository userOTPRepository;
	private final UserPasswordManagerRepository userPasswordManagerRepository;
	private final BCryptPasswordEncoder bCryptPasswordEncoder;
	private final EmailService emailService;
	private final UserLoginRepository userLoginRepository;

	private final PasswordPolicyService passwordPolicyService;
	private final RestrictedPasswordRepository restrictedPasswordRepository;
	private final LdapService ldapService;
	private final PropertiesConfig prop;
	private final MsgConfigService msgService;
	private final BlockedSettingRepository blockedSettingRepository;
	private final UserTimeRegionAssocRepository userTimeRegionAssocRepository;
	private final UserBranchAssocRepository userBranchAssocRepository;
	private final UserDepartmentAssocRepository userDepartmentAssocRepository;
	private final UserSubdepartmentAssocRepository userSubdepartmentAssocRepository;
	private final UsersUserRoleAssocRepository usersUserRoleAssocRepository;
	private final TeamUserAssocRepository teamUserAssocRepository;
	private final SessionRepository sessionRepository;
	private final CommonUtils commonUtils;
	private final UserProcessingUnitAssocRepository userProcessingUnitAssocRepository;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;

	private final TimeRegionRepository timeRegionRepository;
	private final BranchRepository branchRepository;
	private final DepartmentRepository departmentRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final TeamRepository teamRepository;
	private final UserRoleRepository userRoleRepository;
	private final IpInformationImpl ipInfo;
	private final EventHeaderService eventHeaderService;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final FilterConditionRepository filterConditionRepository;
	private final UserSettingRepository userSettingRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	private final ResourceLoader resourceLoader;
	// @Override
//	public Response createUser(RegisterReqDTO registerReqDTO) {
//		UsersEntity userFetched = this.usersRepository.findByUserId(registerReqDTO.getUsersEntity().getUserId());
//		if (userFetched != null) {
//
//			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002011")
//					.msgDisplay("User Already Exists").build();
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
//		}
//		UsersEntity user = registerReqDTO.getUsersEntity().createNewInstance();
//		this.usersRepository.save(user);
//		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
//		userPasswordManager.setCreateCountry(user.getCreateCountry());
//		userPasswordManager.setCreateIp(user.getCreateIp());
//		userPasswordManager.setCreateUserId(user.getUserId());
//		userPasswordManager.setCreateLocation(user.getCreateLocation());
//		userPasswordManager.setCreateTimestamp(user.getCreateTimestamp());
//		userPasswordManager.setDateChange(user.getCreateTimestamp());
//		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(registerReqDTO.getPassword()));
//		userPasswordManager.setIsActive("Y");
//		userPasswordManager.setUserRid(user);
//		userPasswordManager.setConfigurationRid(user.getRidConfiguration());
//		UserPasswordManagerEntity userPasswordManagerEntity = userPasswordManager.createNewInstance();
//		UserPasswordManagerEntity savedData = this.userPasswordManagerRepository.save(userPasswordManagerEntity);
//
//		return CommonUtils.successResponse("User Registered Successfully", savedData);
//	}

//	@Override
//	public List<UsersEntity> filterData(List<Filter> filters) {
//		SpecificationBuilder<UsersEntity> specificationBuilder = new SpecificationBuilder<>(filters);
//		return usersRepository.findAll(specificationBuilder.buildSpecification());
//	}

	@Override
	public Response createUser(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		Object usersEntity = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		int counter = 0;
		if (usersEntity instanceof List<?>) {
			for (Object usersEntityItem : (List<?>) usersEntity) {
				UsersEntity registerReqDTO = CommonUtils.extractObject(usersEntityItem, UsersEntity.class);
				registerReqDTO.setCreateUserId(userRid);
				if (counter == 0) {
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
							.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid)
							.activityCode("CREUSR").activityName("Create User").activityDescription("To create user")
							.build(), registerReqDTO, "CRE");
					counter++;
				}
				Map<String, Object> validateReq = new HashMap<>();
				validateReq.put("suppressWarnings", (String) map.get("suppressWarnings"));
				validateReq.put("userId", (String) map.get("userId"));
				validateReq.put(Constants.DATA_ENTITY, registerReqDTO);
				Response validateResult = this.validateUser(validateReq);
				if (validateResult.getStatusResponse().isSuccess()) {
					UsersEntity userFetched = this.usersRepository.findByUserId(registerReqDTO.getUserId());
					if (userFetched != null) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "User");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred: Conflict Exception {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
					}

					if (!CommonUtils.checkIfEmpty(registerReqDTO.getUserEmail())) {
						List<UsersEntity> userEmailIds = this.usersRepository
								.findByUserEmail(registerReqDTO.getUserEmail().toLowerCase());
						if (userEmailIds.size() > 0) {
							StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR")
									.msgCodeId("MSG002084")
									.msgDisplay(
											"The email ID is already associated with another user. Please try a different email ID")
									.build();
							log.error("Error occurred: Conflict Exception {}", errorBuild);
							return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
						}
					}
					UsersEntity user = registerReqDTO.createNewInstance();
					user.setCreateCountry(ipInfo.getCountry(registerReqDTO.getCreateIP()));
					user.setCreateIP(ipInfo.getIpAddress(registerReqDTO.getCreateIP()));
					user.setCreateLocation(ipInfo.getLocation(registerReqDTO.getCreateIP()));
					user.setUserFailedAttempts(0);
					user.setUpdateCountry(ipInfo.getCountry(registerReqDTO.getCreateIP()));
					user.setUpdateIP(ipInfo.getIpAddress(registerReqDTO.getCreateIP()));
					user.setUpdateLocation(ipInfo.getLocation(registerReqDTO.getCreateIP()));
					user.setRidConfiguration("CH00000010");
					user.setIsExternalUser(CommonUtils.defaultIfEmpty(registerReqDTO.getIsExternalUser(), "Y"));
					// user.setIsExternalUser("Y"); //For FAB client
					UsersEntity savedUser = this.usersRepository.save(user);
					UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
					userPasswordManager.setCreateCountry(user.getCreateCountry());
//					userPasswordManager.setCreateIp(user.getCreateIP();
					userPasswordManager.setCreateUserId(user.getUserId());
					userPasswordManager.setCreateLocation(user.getCreateLocation());
					userPasswordManager.setCreateTimestamp(user.getCreateTimestamp());
					userPasswordManager.setDateChange(user.getCreateTimestamp());
					userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode("Test@123"));
					userPasswordManager.setIsActive("Y");
					userPasswordManager.setUserRid(user);
					userPasswordManager.setConfigurationRid(user.getRidConfiguration());
					this.userPasswordManagerRepository.save(userPasswordManager.createNewInstance());
					log.info("User Registered Successfully");
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"User Registered");
					log.info(msgConfig.getDesc());
					return CommonUtils.successResponse(msgConfig.getDesc(), savedUser);
				} else {
					return validateResult;
				}
			}

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig.getDesc());
		}
		return null;

	}

	@Override
	public Response login(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) CommonUtils.getMap(map.get(Constants.DATA_ENTITY)).get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		Object extractedObj = map.get(Constants.DATA_ENTITY);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		LoginReq loginReq = CommonUtils.extractObject(extractedObj, LoginReq.class);

		Response validateUserResponse = new Response();
		UserLoginEntity userLogin = new UserLoginEntity();
		userLogin.setLogonRid(UniqueIDGenerator.generateID("001", "USL"));
		LoginResp loginResp = new LoginResp();
		UsersEntity user = this.usersRepository.findByUserId(loginReq.getUserId());
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "User ID");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Audit obj = CommonUtils.extractObject(extractedObj, Audit.class);
		obj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("LOGIN")
				.activityName("Login").activityDescription("Login request").build(), obj, "CRE");

		userLogin.setUserRid(user.getUserRid());

		if (!user.getIsUiUser().equals(loginReq.getIsUiUser())) {
			failureLogin(userLogin);
			// msgService.getMsgDisplay(MsgID.MSG_TXN_PARTIAL);
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_11);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
		}

		if (checkExceededMaxAttempts(user.getUserRid())) {
			failureLogin(userLogin);
			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002131")
					.msgDisplay("Exceeded max attempts.Contact Security Admin").build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
		}

		if (user.getIsActive().equals("N") || user.getIsUserLocked().equals("Y")) {
			failureLogin(userLogin);
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_12);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
		}

		if (user.getUserExpiryDate() != null && user.getUserExpiryDate().isBefore(LocalDateTime.now())) {
			failureLogin(userLogin);
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_13);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
		}

		/*
		 * Uncomment this block when you are able to get the country ,location , ip
		 * address from the ui during login
		 * 
		 * 
		 * if(checkBlockedSettings(loginReq.getCountry(),loginReq.getLocation(),loginReq
		 * .getIp())) { StatusRespError errorBuild =
		 * StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002186")
		 * .msgDisplay("Something went wrong .Contact Security Admin").build(); return
		 * CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild); }
		 * 
		 */

		// found unused, uncomment when needed. @Charm 20240226
		// List<UserLoginEntity> userLoginSessions =
		// this.userLoginRepository.findByUserRid(user.getUserRid());
		if ((user.getForcePassChange() != null && user.getForcePassChange().equals("Y"))) {
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_14);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
		}
		boolean ldapFailed = false;
		if (prop.getDap().get("ldap") && Constants.YES.equals(user.getIsExternalUser())) {
			if (loginReq != null) {
				loginResp = loginExternalLdap(loginReq);
				loginResp.setUserRid(user.getUserRid());
				loginResp.setIsLdapUser(Constants.YES);
				if (Constants.SUCCESS_STATUS.equals(loginResp.getStatus())) {

					System.out.println("starting token generation" + prop.getJwt().get("privateKeyPath") + "public"
							+ prop.getJwt().get("certificatePath"));

					String jwtToken = null;
					// generate jwt
					try {
						jwtToken = generateToken(userId);
					} catch (Exception e) {
						log.info("Error in genrating access token");
					}
					System.out.println("Token " + jwtToken);

					user.setToken(jwtToken);

					return CommonUtils.successResponse(loginResp.getMessage(), user);
				} else {
					ldapFailed = true;

					log.info("LDAP return value: " + loginResp != null ? loginResp.getMessage() : "");
					log.info("To validate the user [" + user.getUserRid()
							+ "] if exist in FCLS database. If valid to allow to login.");

					// Commenting this code to allow LDAP user to login using the normal user
					// account that is valid in FCLS. @Kishore and Charm 2024April2
					// failureLogin(userLogin);
					// StatusRespError errorBuild =
					// StatusRespError.builder().msgType("ERROR").msgCodeId("MSG00")
					// .msgDisplay(loginResp.getMessage()).build();
					// log.error("Error occurred : {}", errorBuild);
					// return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS,
					// errorBuild);
				}
			}
		} else if (prop.getDap().get("active_directory")) {
			loginResp = adClient.aDConnect(loginReq);
		} else if (prop.getDap().get("sso")) {
			loginResp = ssoClient.ssoConnect(loginReq.getToken());
		} else {
			validateUserResponse = validateUser(loginReq, user);
		}

		// To allow LDAP user to login using the normal user account that is valid in
		// FCLS. @Kishore and Charm 2024April2
		if (ldapFailed) {
			validateUserResponse = validateUser(loginReq, user);
		}

		if (validateUserResponse.getStatusResponse().isSuccess()) {

			if (checkPasswordExpired(user.getUserRid())) {
				failureLogin(userLogin);
				MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_32);
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
			}

			userLogin.setSuccessLogin("Y");
			userLogin.setSuccessLoginDate(LocalDateTime.now());
			Session activeSession = this.sessionRepository.findByUserRidAndIsActive(user.getUserRid(), "Y");
			if (activeSession != null) {
//				failureLogin(userLogin);
//				StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002072")
//						.msgDisplay("You have an active session.Kindly reach out to security admin").build();
//				log.error("Error occurred : {}", errorBuild);
//				return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);

				// @not checking the session as per the fab requirment

				activeSession.setSessionEndTime(LocalDateTime.now());
				activeSession.setSessionEndType("AUTOCLEAR");
				activeSession.setIsActive("N");
				this.sessionRepository.save(activeSession);
			}

			// Create Session
			this.createSession(user.getUserRid());
			//

			userLogin.setUpdateCountry(ipInfo.getCountry(userLogin.getCreateIP()));
			userLogin.setUpdateIP(ipInfo.getIpAddress(userLogin.getCreateIP()));
			userLogin.setUpdateLocation(ipInfo.getLocation(userLogin.getCreateIP()));
			this.userLoginRepository.save(userLogin);
			if (user.getUserFailedAttempts() > 0) {
				user.setUserFailedAttempts(0);
				this.usersRepository.save(user);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Logged in");
			log.info(msgConfig.getDesc());

			System.out.println("starting token generation" + prop.getJwt().get("privateKeyPath") + "public"
					+ prop.getJwt().get("certificatePath"));

			String jwtToken = null;
			// generate jwt
			try {
				jwtToken = generateToken(userId);
			} catch (Exception e) {
				log.info("Error in genrating access token");
			}
			System.out.println("Token " + jwtToken);

			user.setToken(jwtToken);
			return CommonUtils.successResponse(msgConfig.getDesc(), user);

		} else {
			failureLogin(userLogin);
			user.setUserFailedAttempts(user.getUserFailedAttempts() + 1);
			this.usersRepository.save(user);
			log.info("Invalid Credentials");
			return validateUserResponse;

		}

	}

	// Generate token using userRID as the subject
	public String generateToken(String userId) throws Exception {
		System.out.println("inside generateToken");

		Date now = new Date();
		Date validity = new Date(now.getTime() + jwtExpirationMs);

		// Create claims
		JWTClaimsSet claimsSet = new JWTClaimsSet.Builder().subject(userId).issueTime(now).expirationTime(validity)
				.build();
		System.out.println("entering getPrivateKey");

		// Create signing key from private key file
		PrivateKey privateKey = getPrivateKey();

		System.out.println("exit getPrivateKey" + privateKey);

		// Generate the token
		SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claimsSet);
		signedJWT.sign(new RSASSASigner(privateKey));

		return signedJWT.serialize();
	}

	// Read Private Key from file
	private PrivateKey getPrivateKey() throws Exception {
		// Read the private key file
		Resource resource = resourceLoader.getResource(privateKeyPath);
//    	String pkey=Path.of(resource.getURI()).toString();
		String pkey = prop.getJwt().get("privateKeyPath");
		System.out.println("Extracted Path: " + pkey);

		// Read the private key file
		File keyFile = new File(pkey);
		// File keyFile = new File(privateKeyPath);
		String key = new String(Files.readAllBytes(keyFile.toPath()));

		// Remove the header and footer of the private key
		key = key.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s",
				"");

		// Decode the base64 string to get the private key bytes
		byte[] keyBytes = Base64.getDecoder().decode(key);

		// Generate the private key from the byte array using PKCS8 format
		PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		return keyFactory.generatePrivate(spec);
	}

	// Read Public Key from Certificate for validation
	private PublicKey getPublicKeyFromCertificate() throws Exception {
		CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
		File certFile = new File(certificatePath);
		X509Certificate certificate = (X509Certificate) certFactory
				.generateCertificate(Files.newInputStream(certFile.toPath()));
		return certificate.getPublicKey();
	}

	private void failureLogin(UserLoginEntity userLogin) {
		userLogin.setFailedLogin("Y");
		userLogin.setFailedLoginDate(LocalDateTime.now());
		this.userLoginRepository.save(userLogin);
	}

	@SneakyThrows
	public boolean checkPasswordExpired(String userRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.usersRepository.findById(userRid).orElseThrow(() -> new Exception(msgConfig.getDesc()));
		UserPasswordManagerEntity passwordEntity = this.userPasswordManagerRepository.findByUserRidAndIsActive(user,
				"Y");
		LocalDateTime dateChange = passwordEntity.getDateChange();
		if (dateChange != null) {
			PasswordPolicy passwordPolicy = fetchActivePasswordPolicy();
			if (passwordPolicy == null) {
				return false;
			}
			int minResetAge = passwordPolicy.getMinResetAge();
			if ((LocalDateTime.now()).isBefore(dateChange.plusDays(minResetAge))) {
				return false;
			}
			return true;
		}
		return false;

	}

	public void createSession(String userRid) {
		Session obj = new Session();
		obj.setConfigurationRid("123123");
		obj.setSessionStartTime(LocalDateTime.now());
		obj.setIsActive("Y");
		obj.setUserRid(userRid);
		this.sessionRepository.save(obj.createNewInstance());
	}

	@Override
	public Response generateOTP(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
//		String userIdForOtp = (String) CommonUtils.getMap(map.get(Constants.DATA_ENTITY)).get("userId");
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		UsersEntity userFetched = this.usersRepository.findByUserId(userId);
		if (userFetched == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "User ID");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		String userRid = appConfig.convertUserIdToUserRid(userId);
		UsersEntity userEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		userEntityObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("GENRTOTP")
				.activityName("Generate OTP").activityDescription("Generate OTP").build(), userEntityObj, "CRE");

		if (CommonUtils.checkIfEmpty(userFetched.getUserEmail())) {
			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002083")
					.msgDisplay("Unable to generate OTP, as no user email found .Kindly reach out to security admin")
					.build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		UserOTPEntity existingOTP = this.userOTPRepository.findByUserRidAndOtpStatus(userFetched.getUserRid(), "Y");
		if (existingOTP != null) {
			existingOTP.setOtpStatus("N");
			this.userOTPRepository.save(existingOTP);
		}
		UserOTPEntity newOtp1 = new UserOTPEntity();
		UserOTPEntity newOtp = newOtp1.createNewInstance();
		newOtp.setUserRid(userFetched.getUserRid());
		newOtp.setOtpStatus("Y");
		newOtp.setOtpCode(String.format("%06d", new Random().nextInt(999999)));
		newOtp.setOptExpiryTime(LocalDateTime.now().plusMinutes(1));
		newOtp.setOptCreationTime(LocalDateTime.now());
		this.userOTPRepository.save(newOtp);
		System.out.print("OTP : " + newOtp.getOtpCode());
		Map<String, Object> model = new HashMap<>();
		model.put("userid", userFetched.getUserFirstName());
		model.put("otp", newOtp.getOtpCode());
		// XXX: To bring back the commented one line below to send an OTP in the email.
		this.emailService.sendMail(model, "otp-template.ftl", userFetched.getUserEmail(), "Finexcore - Validate OTP");
		log.info("OTP created successfully for user id: " + userId + " OTP code: " + newOtp.getOtpCode());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "OTP sent");
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response verifyOTP(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		UsersEntity user = this.usersRepository.findByUserId(userId);
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "User ID");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		String otpCode = (String) map.get("otpCode");
		UsersEntity usersEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		usersEntityObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("VERFYOTP")
				.activityName("Verify OTP").activityDescription("Verify OTP").build(), usersEntityObj, "CRE");

		UserOTPEntity otp = this.userOTPRepository.findByUserRidAndOtpCodeAndOtpStatus(user.getUserRid(), otpCode, "Y");
		if (otp == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "OTP");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		if (otp.getOptExpiryTime().isAfter(LocalDateTime.now())) {
			otp.setOtpStatus("N");
			otp.setOptValidationStatus("VALID");
			this.userOTPRepository.save(otp);
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "OTP verified");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
		otp.setOtpStatus("N");
		otp.setOptValidationStatus("EXPRD");
		this.userOTPRepository.save(otp);
		MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_16);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

	@Override
	public Response validateUser(LoginReq loginReq, UsersEntity user) {
		UserPasswordManagerEntity passwordObj = this.userPasswordManagerRepository.findByUserRidAndIsActive(user, "Y");
		if (passwordObj != null
				&& bCryptPasswordEncoder.matches(loginReq.getPassword(), passwordObj.getCurrentPassword())) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_17, "Credentials");
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Password");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild);
	}

	@Override
	public Response forgotPassword(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		UsersEntity user = this.usersRepository.findByUserId(userId);
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UsersEntity usersEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		usersEntityObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("FRGOTPWD")
				.activityName("Forgot Password").activityDescription("Forgot password").build(), usersEntityObj, "CRE");

		MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_18);
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response resetPassword(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Object extractedObj = map.get(Constants.DATA_ENTITY);
		ResetPasswordReqDTO resetPasswordReqDTO = CommonUtils.extractObject(extractedObj, ResetPasswordReqDTO.class);
		UserPasswordManagerEntity usersEntityDTO = CommonUtils.extractObject(extractedObj,
				UserPasswordManagerEntity.class);
		usersEntityDTO.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("RESTPWD")
				.activityName("Reset Password").activityDescription("Reset password").build(), usersEntityDTO, "UPD");
		UsersEntity user = this.usersRepository.findByUserId(resetPasswordReqDTO.getUserId());
		UserPasswordManagerEntity password = this.userPasswordManagerRepository.findByUserRidAndIsActive(user, "Y");
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		if (user.getIsExternalUser().equals("Y")) {

			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002082").msgDisplay(
					"LDAP user accounts cannot change passwords through this platform. Please contact your system administrator for assistance")
					.build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

		}
		Response passwordPolicies = checkPasswordPolicies(resetPasswordReqDTO);
		if (!passwordPolicies.getStatusResponse().isSuccess()) {
			return passwordPolicies;
		}
//		Response validatePasswordHistory = this.validatePasswordHistory(resetPasswordReqDTO);
//		if (!validatePasswordHistory.getStatusResponse().isSuccess()) {
//			return validatePasswordHistory;
//		}
		if (checkForRestrictedPassword(resetPasswordReqDTO.getNewPassword())) {
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_30);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
		userPasswordManager.setDateChange(LocalDateTime.now());
		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(resetPasswordReqDTO.getNewPassword()));
		userPasswordManager.setIsActive("Y");
		userPasswordManager.setUserRid(user);
		userPasswordManager.setConfigurationRid(user.getRidConfiguration());
		CommonUtils.readAuditFields(userPasswordManager, usersEntityDTO);
		UserPasswordManagerEntity userPasswordManagerEntity = userPasswordManager.createNewInstance();
		this.userPasswordManagerRepository.save(userPasswordManagerEntity);
		password.setIsActive("N");
		CommonUtils.updateAuditFields(password, usersEntityDTO);
		this.userPasswordManagerRepository.save(password);

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Password Changed");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	// by user
	@Override
	public Response changePassword(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Object extractedObj = map.get(Constants.DATA_ENTITY);
		ResetPasswordReqDTO resetPasswordReqDTO = CommonUtils.extractObject(extractedObj, ResetPasswordReqDTO.class);
		UserPasswordManagerEntity usersEntityDTO = CommonUtils.extractObject(extractedObj,
				UserPasswordManagerEntity.class);
		usersEntityDTO.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CHNGPWD")
				.activityName("Change Password").activityDescription("Change password").build(), usersEntityDTO, "UPD");
		UsersEntity user = this.usersRepository.findByUserId(resetPasswordReqDTO.getUserId());
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		if (user.getIsExternalUser().equals("Y")) {

			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002082").msgDisplay(
					"LDAP user accounts cannot change passwords through this platform. Please contact your system administrator for assistance")
					.build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

		}
		UserPasswordManagerEntity password = this.userPasswordManagerRepository.findByUserRidAndIsActive(user, "Y");
		if (!bCryptPasswordEncoder.matches(resetPasswordReqDTO.getOldPassword(), password.getCurrentPassword())) {
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_20);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		Response passwordPolicies = checkPasswordPolicies(resetPasswordReqDTO);
		if (!passwordPolicies.getStatusResponse().isSuccess()) {
			return passwordPolicies;
		}
		Response validatePasswordHistory = this.validatePasswordHistory(resetPasswordReqDTO);
		if (!validatePasswordHistory.getStatusResponse().isSuccess()) {
			return validatePasswordHistory;
		}
		if (checkForRestrictedPassword(resetPasswordReqDTO.getNewPassword())) {
			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_30);
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}

		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
		userPasswordManager.setDateChange(LocalDateTime.now());
		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(resetPasswordReqDTO.getNewPassword()));
		userPasswordManager.setIsActive("Y");
		userPasswordManager.setUserRid(user);
		userPasswordManager.setConfigurationRid(user.getRidConfiguration());
		CommonUtils.readAuditFields(userPasswordManager, usersEntityDTO);
		UserPasswordManagerEntity userPasswordManagerEntity = userPasswordManager.createNewInstance();
		this.userPasswordManagerRepository.save(userPasswordManagerEntity);
		password.setIsActive("N");
		CommonUtils.updateAuditFields(password, usersEntityDTO);
		this.userPasswordManagerRepository.save(password);
		List<UserLoginEntity> userLoginSessions = this.userLoginRepository.findByUserRid(user.getUserRid());
		if (userLoginSessions.size() == 0
				|| (user.getForcePassChange() != null && user.getForcePassChange().equals("Y"))) {
			user.setForcePassChange("N");
			CommonUtils.updateAuditFields(user, usersEntityDTO);
			this.usersRepository.save(user);
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Password Changed");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);

	}

	@SneakyThrows
	@Override
	public Response validatePasswordHistory(ResetPasswordReqDTO resetPasswordReqDTO) {
		UsersEntity user = this.usersRepository.findByUserId(resetPasswordReqDTO.getUserId());
		if (user == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		List<UserPasswordManagerEntity> userPasswordList = new ArrayList<>();
		UserPasswordManagerEntity currentPassword = this.userPasswordManagerRepository.findByUserRidAndIsActive(user,
				"Y");
		userPasswordList.add(currentPassword);

		List<UserPasswordManagerEntity> historicalPasswords = this.userPasswordManagerRepository
				.findByUserRidAndIsActiveOrderByDateChangeDesc(user, "N");

		historicalPasswords = historicalPasswords.stream().filter(entity -> entity.getDateChange() != null)
				.collect(Collectors.toList());

		Collections.sort(historicalPasswords,
				(entity1, entity2) -> entity2.getDateChange().compareTo(entity1.getDateChange()));

		PasswordPolicy passwordPolicy = fetchActivePasswordPolicy();

		if (passwordPolicy == null) {
			return CommonUtils.successResponse("No active password policy found", null);
		}

		int maxHistoryCount = passwordPolicy.getHistoryCount() - 1;

		if (historicalPasswords.size() > maxHistoryCount) {
			historicalPasswords = historicalPasswords.subList(0, maxHistoryCount);
		}

		userPasswordList.addAll(historicalPasswords);

		boolean passwordMatch = userPasswordList.stream().anyMatch(
				each -> bCryptPasswordEncoder.matches(resetPasswordReqDTO.getNewPassword(), each.getCurrentPassword()));

		if (passwordMatch) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_21,
					String.valueOf(passwordPolicy.getHistoryCount()));
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_22,
				String.valueOf(passwordPolicy.getHistoryCount()));
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	@Override
	public Response checkPasswordPolicies(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		ResetPasswordReqDTO resetPasswordReqDTO = CommonUtils.extractObject(object, ResetPasswordReqDTO.class);
		PasswordPolicy passwordPolicy = fetchActivePasswordPolicy();
		if (passwordPolicy == null) {
			return CommonUtils.successResponse("No active password poloicy found", null);
		}

		String specialCharsRegex = Pattern.quote(passwordPolicy.getAllowedSpecialCharacters());
		String regex = "";
		List<StatusRespError> failedPolicies = new ArrayList<>();

		if (resetPasswordReqDTO.getNewPassword().length() < passwordPolicy.getMinLength()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_23,
					String.valueOf(passwordPolicy.getMinLength()));
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			failedPolicies.add(errorBuild);
		}

		if (resetPasswordReqDTO.getNewPassword().length() > passwordPolicy.getMaxLength()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_24,
					String.valueOf(passwordPolicy.getMaxLength()));
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			failedPolicies.add(errorBuild);
		}

		if ("N".equals(passwordPolicy.getAllowRepeatedCharacters())) {

			if (hasRepeatedCharacters(resetPasswordReqDTO.getNewPassword())) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_45, "Repeated");
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				failedPolicies.add(errorBuild);
			}

		}

		if ("N".equals(passwordPolicy.getAllowNumericCharacters())
				&& resetPasswordReqDTO.getNewPassword().matches(".*\\d.*")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_45, "Numeric");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			failedPolicies.add(errorBuild);
		}

		if ("Y".equals(passwordPolicy.getForceAtleastOneNumericCharacter())
				&& !resetPasswordReqDTO.getNewPassword().matches(".*\\d.*")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_44, "numeric");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			failedPolicies.add(errorBuild);
		}

		if ("Y".equals(passwordPolicy.getForceAtleastOneSpecialCharacter())) {
			if (!resetPasswordReqDTO.getNewPassword().matches(".*[" + specialCharsRegex + "].*")) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_44, "special");
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				failedPolicies.add(errorBuild);
			}
		}

		if (!CommonUtils.checkIfEmpty(passwordPolicy.getAllowedSpecialCharacters())) {
			if (!resetPasswordReqDTO.getNewPassword()
					.matches("[" + Pattern.quote(passwordPolicy.getAllowedSpecialCharacters()) + "a-zA-Z0-9]*")) {
				StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG000")
						.msgDisplay("Password contains restricted special characters").build();
				log.error("Error occurred : {}", errorBuild);
				failedPolicies.add(errorBuild);
			}
		}

		if ("Y".equals(passwordPolicy.getForceUpperLower())) {
			regex += "^(?=.*[a-z])(?=.*[A-Z]).*$";
			if (!resetPasswordReqDTO.getNewPassword().matches(regex)) {
				MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_25);
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				failedPolicies.add(errorBuild);
			}
		}
		if ("N".equals(passwordPolicy.getAllowUserName())) {
			UsersEntity user = this.usersRepository.findByUserId(resetPasswordReqDTO.getUserId());
			if (user == null) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);

			}
			if (resetPasswordReqDTO.getNewPassword().equals(user.getUserId())) {
				MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_26);
				StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
						.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
				log.error("Error occurred : {}", errorBuild);
				failedPolicies.add(errorBuild);
			}
		}

		return (failedPolicies.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, failedPolicies);

	}

	public static boolean hasRepeatedCharacters(String str) {
		if (str == null || str.isBlank()) {
			return false;
		}

		Set<Character> visited = new HashSet<>();

		for (char c : str.toCharArray()) {
			if (!Character.isWhitespace(c)) {
				if (visited.contains(c)) {
					return true;
				}
				visited.add(c);
			}
		}

		return false;
	}

	@SneakyThrows
	@Override
	public Response generatePassword() {
		SecureRandom random = new SecureRandom();

		PasswordPolicy passwordPolicy = fetchActivePasswordPolicy();
		if (passwordPolicy == null) {
			return CommonUtils.successResponse("Password auto generated successfully",
					UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8));
		}
		int length = passwordPolicy.getMaxLength();

		StringBuilder password = new StringBuilder();

		String upperCaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		String lowerCaseChars = "abcdefghijklmnopqrstuvwxyz";
		String numericChars = "0123456789";
		String specialChars = passwordPolicy.getAllowedSpecialCharacters();
		specialChars = specialChars.replace(",", "");

		if ("Y".equals(passwordPolicy.getForceUpperLower())) {
			password.append(upperCaseChars.charAt(random.nextInt(upperCaseChars.length())));
			password.append(lowerCaseChars.charAt(random.nextInt(lowerCaseChars.length())));
			length -= 2;
		}

		if ("Y".equals(passwordPolicy.getForceAtleastOneSpecialCharacter())) {
			password.append(specialChars.charAt(random.nextInt(specialChars.length())));
			length--;
		}

		if ("Y".equals(passwordPolicy.getForceAtleastOneNumericCharacter())) {
			password.append(numericChars.charAt(random.nextInt(numericChars.length())));
			length--;
		}

		String allowedChars = "";

		if ("Y".equals(passwordPolicy.getAllowNumericCharacters())) {
			allowedChars += numericChars;
		}

		for (int i = 0; i < length; i++) {
			allowedChars += upperCaseChars + lowerCaseChars + specialChars;
			password.append(allowedChars.charAt(random.nextInt(allowedChars.length())));
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Password Created");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), password.toString());
	}

	@SneakyThrows
	@Override
	public Response InactivateUsersBasedOnMaxInactiveAge() {
		PasswordPolicy passwordPolicy = fetchActivePasswordPolicy();
		if (passwordPolicy == null) {
			return CommonUtils.successResponse("No active password policy found", null);
		}
		int maxInactiveAge = passwordPolicy.getMaxInactiveAge();
		List<UsersEntity> users = this.usersRepository.findByIsActive("Y");
		users.forEach(each -> {
			UserLoginEntity lastLoginEntity = userLoginRepository
					.findFirstByUserRidOrderBySuccessLoginDateDesc(each.getUserRid());
			if (lastLoginEntity != null) {
				LocalDateTime loginDate = lastLoginEntity.getSuccessLoginDate();
				if (LocalDateTime.now().isAfter(loginDate.plusDays(maxInactiveAge))) {
					each.setIsActive("N");
					this.usersRepository.save(each);
				}
			}
		});

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated the users");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response fetchUsers(String filterType) {
		if (filterType.equals("ALL")) {
			List<UsersEntity> allUsers = this.usersRepository.findAll();
			for (UsersEntity user : allUsers) {
				if ("Y".equals(user.getIsActive())) {
					user.setIsActive("ACTIV");
				} else {
					user.setIsActive("INACT");

				}
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Retrived users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), allUsers);
		} else if (filterType.equals("ACT")) {
			List<UsersEntity> activeUsers = this.usersRepository.findByIsActive("Y");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Retrived active users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), activeUsers);
		} else if (filterType.equals("INACT")) {
			List<UsersEntity> inactiveUsers = this.usersRepository.findByIsActive("N");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Retrived inactive users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), inactiveUsers);
		} else if (filterType.equals("LOCK")) {
			List<UsersEntity> lockedUsers = this.usersRepository.findByIsUserLocked("Y");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Retrived locked users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), lockedUsers);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

	// Modified by Charm
	// Date: 17Nov2023
	// Description: Added user login for LDAP user
	@Override
	public LoginResp loginExternalLdap(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userPass = (String) map.get("password");
		String userId = (String) map.get("userId");

		LoginResp resp = new LoginResp();
		resp.setStatus(Constants.SUCCESS_STATUS);
		resp.setUserRid(userId);
		try {
			log.info("Logging in to LDAP with user id [" + userId + "]");
			boolean valid = ldapService.authenticateLdapUser(userId, userPass);
			// boolean valid = ldapAuthenticate(userId, userPass); //not use
			log.info("Logging in to LDAP with user id [" + userId + "], authenticate result [" + valid + "]");
			if (valid) {
				resp.setMessage(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "User Logged In"));
				resp.setStatus(Constants.SUCCESS_STATUS);
			} else {
				resp.setMessage(msgService.getMsgDisplay(MsgID.SM_MSG_ID_63));
				resp.setStatus(Constants.FAILURE_STATUS);
			}
		} catch (Exception e) {
			resp.setStatus(Constants.FAILURE_STATUS);
			resp.setMessage("Internal Error occur. Please contact Administrator.");
			log.error("Exception Error occur: " + e.getMessage());
			e.printStackTrace();
		}
		return resp;
	}

	// Note: This method is unused as the authentication is only for LDAP
	// credentials not to compare it in FCLS credentials. @Charm 12March2024
//	private boolean ldapAuthenticate(String uid, String userPassword) {
//		String storedPasswordString = "";
//		try {
//			LdapPerson person = ldapRepo.findByUserId(uid);
//			if (person != null) {
//				log.info("ldapAuthenticate person exist..");
//				String[] storedPasswordArray = person.getUserPassword().split(",");
//				int[] storedPasswordInts = new int[storedPasswordArray.length];
//				for (int i = 0; i < storedPasswordArray.length; i++) {
//					storedPasswordInts[i] = Integer.parseInt(storedPasswordArray[i].trim());
//				}
//
//				StringBuilder storedPasswordStringBuilder = new StringBuilder();
//				for (int value : storedPasswordInts) {
//					storedPasswordStringBuilder.append((char) value);
//				}
//				storedPasswordString = storedPasswordStringBuilder.toString();
//			}
//		} catch (Exception e) {
//			log.error("Exception error in ldapAuthenticate: " + e.getMessage());
//			e.printStackTrace();
//		}
//		log.info(StringUtils.isEmpty(storedPasswordString) ? 
//				"This LDAP uid [" + uid + " dont exist. Please check." : "This LDAP uid [" + uid + " exist..");
//		return storedPasswordString.equals(userPassword);
//	}

	@SneakyThrows
	@Override
	public Response activateOrInactivateUser(String userRid, String actType) {
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
		UsersEntity user = this.usersRepository.findById(userRid)
				.orElseThrow(() -> new Exception(msgConfig1.getDesc()));
		String isActive = user.getIsActive();
		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				user.setIsActive("Y");
				user.setUserFailedAttempts(0);
				this.usersRepository.save(user);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		}

		else if (actType.equals("INACT")) {
			if (isActive.equals("Y")) {
				user.setIsActive("N");
				this.usersRepository.save(user);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

	@Override
	@SneakyThrows
	public Response lockOrUnlcokUser(String userRid, String lockType) {
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.usersRepository.findById(userRid)
				.orElseThrow(() -> new Exception(msgConfig1.getDesc()));
		String lockIndicator = user.getIsUserLocked();
		if (lockType.equals("LOCK")) {
			if (lockIndicator.equals("N")) {
				user.setIsUserLocked("Y");
				this.usersRepository.save(user);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "User locked");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_58);
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		}

		else if (lockType.equals("UNLOCK")) {
			if (lockIndicator.equals("Y")) {
				user.setIsUserLocked("N");
				user.setUserFailedAttempts(0);
				this.usersRepository.save(user);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "User unlocked");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_59);
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

//	public boolean checkExceededMaxAttempts1(@RequestParam String userRid) {
//
//		UserLoginEntity successfulLoginEntity = this.userLoginRepository
//				.findFirstByUserRidOrderBySuccessLoginDateDesc(userRid);
//		if (successfulLoginEntity != null) {
//			LocalDateTime successLoginDate = successfulLoginEntity.getSuccessLoginDate();
//			int userFailedAttempts = this.userLoginRepository.countByUserRidAndFailedLoginDateGreaterThan(userRid,
//					successLoginDate);
//			if (userFailedAttempts > Integer.valueOf(prop.getUser().get("failed_attempts"))) {
//				return true;
//			} else {
//				return false;
//			}
//		}
//		return false;
//	}

	@SneakyThrows
	public boolean checkExceededMaxAttempts(@RequestParam String userRid) {
//		Integer.valueOf(prop.getUser().get("failed_attempts"))
//		PasswordPolicy passwordPolicy = this.passwordPolicyService.fetchActivePasswordPolicy();

		UserSetting activeUserSettings = this.userSettingRepository.findByIsActive("Y");
		if (activeUserSettings == null) {
			return false;
		}

		int maxFailedAttempts = activeUserSettings.getFailedLoginAttempts();
		Optional<UsersEntity> use = this.usersRepository.findById(userRid);
		if (use.isPresent()) {
			UsersEntity user = use.get();
			int userFailedAttempts = user.getUserFailedAttempts();
			if (userFailedAttempts >= maxFailedAttempts) {
				user.setIsUserLocked("Y");
				this.usersRepository.save(user);
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	private boolean checkForRestrictedPassword(String password) {
		List<RestrictedPassword> fetchedData = this.restrictedPasswordRepository.findByIsActive("Y");
		return fetchedData != null
				&& fetchedData.stream().anyMatch(data -> data.getRestrictedKeywordList().contains(password));
	}

	public boolean checkBlockedSettings(String country, String location, String ip) {
		boolean result = false;
		if (country == null) {
			result = true;
		} else {
			BlockedSetting fetchedData = this.blockedSettingRepository.findByParameterTypeAndParameterAndIsActive("CTY",
					country, "Y");
			if (fetchedData != null) {
				result = true;
			}
		}

		if (location == null) {
			result = true;
		} else {
			BlockedSetting fetchedData = this.blockedSettingRepository.findByParameterTypeAndParameterAndIsActive("LOC",
					location, "Y");
			if (fetchedData != null) {
				result = true;
			}
		}

		if (ip == null) {
			result = true;
		} else {
			BlockedSetting fetchedData = this.blockedSettingRepository.findByParameterTypeAndParameterAndIsActive("IPA",
					ip, "Y");
			if (fetchedData != null) {
				result = true;
			}
		}
		return result;
	}

	@Override
	public Response validateUser(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object usersEntityObj = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		UsersEntity userEntity = CommonUtils.extractObject(usersEntityObj, UsersEntity.class);
		userEntity.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("VLDTUSR")
				.activityName("Validate User").activityDescription("Validate user").build(), userEntity, "CRE");

		List<StatusRespError> errorBuild = new ArrayList<>();
		UsersEntity userFetched = this.usersRepository.findByUserId(userEntity.getUserId());
		if (userFetched != null && CommonUtils.checkIfEmpty(userEntity.getUserRid())) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "User");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}
		List<UsersEntity> userFetchedFnameMatch = this.usersRepository
				.findByUserFirstName(userEntity.getUserFirstName());
		if (userFetchedFnameMatch == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
					"User with give First Name");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}
		List<UsersEntity> userFetchedLnameMatch = this.usersRepository
				.findByUserFirstName(userEntity.getUserLastName());
		if (userFetchedLnameMatch == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
					"User with give Last Name");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}
		UsersEntity user = userEntity.createNewInstance();
		if (user.getUserId() == null || user.getUserId().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Id");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getUserEmail() == null || user.getUserEmail().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User email");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getUserPrefix() == null || user.getUserPrefix().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User prefix");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getUserFirstName() == null || user.getUserFirstName().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User First Name");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getUserLastName() == null || user.getUserLastName().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Last Name");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getContanctNumber1() == null || user.getContanctNumber1().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User Primary Contact Number");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (user.getUserCountry() == null || user.getUserCountry().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Country");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

//		if (user.getUserLocation() == null || user.getUserLocation().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Location");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		if (user.getUserLanguage() == null || user.getUserLanguage().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Language");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}

//		if (user.getRidManager() == null || user.getRidManager().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User Manager");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}

		LocalDateTime currentDateTime = LocalDateTime.now();

		// Compare with the current date-time
//		if (user.getUserExpiryDate() == null || user.getUserExpiryDate().isBefore(currentDateTime)) {
//			MsgConfigResponse msgConfig = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_33);
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}

		if (!CommonUtils.checkIfEmpty(user.getUserEmail())) {
			List<UsersEntity> userEmailIds = this.usersRepository.findByUserEmail(user.getUserEmail().toLowerCase());
			if (userEmailIds.size() > 0) {

				if (userFetched == null || !userFetched.getUserEmail().equalsIgnoreCase(user.getUserEmail())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002084").msgDisplay(
							"The email ID is already associated with another user. Please try a different email ID")
							.build());
				}

			}
		}
		List<UsersEntity> result = new ArrayList<>();
		result.add(user);

//		if (errorBuild.size() == 0) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
//			return CommonUtils.successResponseList(msgConfig.getDesc(), result);
//		} else {
//			return CommonUtils.failResponseList("Internal Error", errorBuild);
//		}
		return (errorBuild.size() == 0)
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);

	}

	@Override
	public Response getAllManagers() {
		List<String> result = new ArrayList<>();
		List<UsersEntity> users = this.usersRepository.findByIsActive("Y");
		for (UsersEntity user : users) {
			result.add(user.getUserFirstName() + " - " + user.getUserId());
		}
		log.info("Managers fetched successfully");
//		commonUtils.createAuditRecord(
//				Audit.builder().moduleRid("SEC").subModuleRid("USR").eventRid(null).userRid(null).activityCode("GETMNG")
//						.activityName("Get all managers").activityDescription("Get all managers").build());
		return CommonUtils.successResponseList("Managers fetched successfully", result);
	}

	@SneakyThrows
	private PasswordPolicy fetchActivePasswordPolicy() {
		Response activePasswordPolicy = this.passwordPolicyService.fetchActivePasswordPolicy();
		if (activePasswordPolicy.getStatusResponse().isSuccess()) {
			Object object = activePasswordPolicy.getContent().get(0);
			ObjectMapper objectMapper = new ObjectMapper().addMixIn(PasswordPolicy.class, IgnorePropertiesMixin.class);
			objectMapper.registerModule(new JavaTimeModule());
			String jsonString = objectMapper.writeValueAsString(object);
			PasswordPolicy passwordPolicy = objectMapper.readValue(jsonString, PasswordPolicy.class);
			return passwordPolicy;
		} else {
			return null;
		}
	}

	@SneakyThrows
	@Override
	public Response getUserInquireData(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String covertedUserRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		String userRid = (String) map.get("userRid");
		UsersEntity usersEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		usersEntityObj.setCreateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270")
						.eventRid(null).userRid(covertedUserRid).activityCode("GETUSRINQDATA")
						.activityName("Get User Inquire Data").activityDescription("Get user inquire data").build(),
				usersEntityObj, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.usersRepository.findById(userRid).orElseThrow(() -> new Exception(msgConfig.getDesc()));
		UserInquireDTO obj = new UserInquireDTO();
		obj.setUser(user);

		List<UserTimeRegionAssoc> userTimeRegionAssocs = this.userTimeRegionAssocRepository.findByUserRid(user);
		List<UserResponseDTO<TimeRegion>> timeRegions = new ArrayList<>();
		for (UserTimeRegionAssoc userTimeRegionAssoc : userTimeRegionAssocs) {
			timeRegions.add(UserResponseDTO.<TimeRegion>builder().object(userTimeRegionAssoc.getTimeRegionRid())
					.isMain(userTimeRegionAssoc.getIsMainTimeRegion()).build());
		}
		obj.setTimeRegions(timeRegions);

		List<UserBranchAssoc> userBranchAssocs = this.userBranchAssocRepository.findByUserRid(user);
		List<UserResponseDTO<Branch>> branches = new ArrayList<>();
		for (UserBranchAssoc userBranchAssoc : userBranchAssocs) {
			branches.add(UserResponseDTO.<Branch>builder().object(userBranchAssoc.getBranchRid())
					.isMain(userBranchAssoc.getIsMainBranch()).build());
		}
		obj.setBranches(branches);

		List<UserDepartmentAssoc> userDepartmentAssocs = this.userDepartmentAssocRepository.findByUserRid(user);
		List<UserResponseDTO<Department>> departments = new ArrayList<>();
		for (UserDepartmentAssoc userDepartmentAssoc : userDepartmentAssocs) {
			departments.add(UserResponseDTO.<Department>builder().object(userDepartmentAssoc.getDepartmentRid())
					.isMain(userDepartmentAssoc.getIsMainDepartment()).build());
		}
		obj.setDepartments(departments);

		List<UserSubdepartmentAssoc> userSubdepartmentAssocs = this.userSubdepartmentAssocRepository
				.findByUserRid(user);
		List<UserResponseDTO<SubDepartment>> subDepartments = new ArrayList<>();
		for (UserSubdepartmentAssoc userSubdepartmentAssoc : userSubdepartmentAssocs) {
			subDepartments
					.add(UserResponseDTO.<SubDepartment>builder().object(userSubdepartmentAssoc.getSubDepartmentRid())
							.isMain(userSubdepartmentAssoc.getIsMainSubDepartment()).build());
		}
		obj.setSubDepartments(subDepartments);

		List<UsersUserRoleAssoc> usersUserRoleAssocs = this.usersUserRoleAssocRepository.findByUserRid(user);
		List<UserResponseDTO<UserRole>> userRoles = new ArrayList<>();
		for (UsersUserRoleAssoc usersUserRoleAssoc : usersUserRoleAssocs) {
			userRoles.add(UserResponseDTO.<UserRole>builder().object(usersUserRoleAssoc.getUserRoleRid())
					.isMain(usersUserRoleAssoc.getIsMainUserRole()).build());
		}
		obj.setUserRoles(userRoles);

		List<TeamUserAssoc> teamUserAssocs = this.teamUserAssocRepository.findByUserRid(user);
		List<Team> teams = new ArrayList<>();
		for (TeamUserAssoc teamUserAssoc : teamUserAssocs) {
			teams.add(teamUserAssoc.getTeamRid());
		}
		obj.setTeams(teams);

		List<UserProcessingUnitAssoc> userProcessingUnitAssocs = this.userProcessingUnitAssocRepository
				.findByUserRid(user);
		List<UserResponseDTO<ProcessingUnit>> processingUnits = new ArrayList<>();
		for (UserProcessingUnitAssoc userProcessingUnitAssoc : userProcessingUnitAssocs) {
			processingUnits.add(
					UserResponseDTO.<ProcessingUnit>builder().object(userProcessingUnitAssoc.getProcessingUnitRid())
							.isMain(userProcessingUnitAssoc.getIsMainProcessingUnit()).build());
		}
		obj.setProcessingUnits(processingUnits);

		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Data");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponse(msgConfig2.getDesc(), obj);
	}

	@Override
	public Response getFilteredUsers(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(req, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270")
						.eventRid(null).userRid(userRid).activityCode("USRFLTDATA")
						.activityName("Fetch users filtered data")
						.activityDescription("This api is used to fetch the filtered data of users").build(),
				userFilter, "CRE");

		List<UsersEntity> entireData = this.usersRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<UsersEntity> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<UsersEntity> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = usersRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the users filtered data successfully", filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the users filtered data successfully", filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the users data successfully", entireData);
		}

	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid1 = appConfig.convertUserIdToUserRid(userId);

		List<EventDetails> eventDetails = new ArrayList<>();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid1).activityCode("INITUSRUPD")
				.activityName("Initiate user update").activityDescription("This api is used to initiate update user")
				.build(), eventHeader, "CRE");

		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail = new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

//		String userRid = eventHeader.getBusinessObjectRid();//found unused, uncomment when needed. @Charm 20240226
		UserInquireDTO newDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), UserInquireDTO.class);
		UsersEntity userData = this.usersRepository.findById(newDto.getUser().getUserRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid User RID"));
		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(userData, newDto.getUser());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		// TIMEREGIONS
		List<UserTimeRegionAssoc> timeRegionsData = this.userTimeRegionAssocRepository.findByUserRid(userData);
		Map<String, String> newTimeRegionMap = new HashMap<>();
		newDto.getTimeRegions().stream()
				.forEach(each -> newTimeRegionMap.put(each.getObject().getTimeRegionRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newTimeRegionMap.entrySet()) {
			boolean matched = false;
			for (UserTimeRegionAssoc timeRegionAssociation : timeRegionsData) {
				if (timeRegionAssociation.getTimeRegionRid().getTimeRegionRid().equals(each.getKey())
						&& timeRegionAssociation.getIsMainTimeRegion().equals(each.getValue())) {
					matched = true;
					break;
				} else if (timeRegionAssociation.getTimeRegionRid().getTimeRegionRid().equals(each.getKey())) {
					if (!timeRegionAssociation.getIsMainTimeRegion().equals(each.getValue())) {
						matched = true;
						// updated
						EventDetails eventDetail = prepareEventDetailObject("timeRegion", "timeRegionRid",
								timeRegionAssociation.getTimeRegionRid().getTimeRegionRid(),
								timeRegionAssociation.getIsMainTimeRegion(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								timeRegionAssociation.getUserTimeRegionRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("timeRegion", "timeRegionRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		timeRegionsData.stream().forEach(each -> {
			if (!newTimeRegionMap.containsKey(each.getTimeRegionRid().getTimeRegionRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("timeRegion", "timeRegionRid",
						each.getTimeRegionRid().getTimeRegionRid(), each.getIsMainTimeRegion(), null, null,
						eventHeaderRid, eventHeader.getRidEvent(), "DELETE", each.getUserTimeRegionRid());
				eventDetails.add(eventDetail);
			}
		});

		// BRANCHES
		List<UserBranchAssoc> branchesData = this.userBranchAssocRepository.findByUserRid(userData);

		Map<String, String> newBranchMap = new HashMap<>();
		newDto.getBranches().stream()
				.forEach(each -> newBranchMap.put(each.getObject().getBranchRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newBranchMap.entrySet()) {
			boolean matched = false;
			for (UserBranchAssoc branchAssociation : branchesData) {
				if (branchAssociation.getBranchRid().getBranchRid().equals(each.getKey())
						&& branchAssociation.getIsMainBranch().equals(each.getValue())) {
					matched = true;
					break;
				} else if (branchAssociation.getBranchRid().getBranchRid().equals(each.getKey())) {
					if (!branchAssociation.getIsMainBranch().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = prepareEventDetailObject("branch", "branchRid",
								branchAssociation.getBranchRid().getBranchRid(), branchAssociation.getIsMainBranch(),
								each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								branchAssociation.getUserBranchRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("branch", "branchRid", null, null, each.getKey(),
						each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		branchesData.stream().forEach(each -> {
			if (!newBranchMap.containsKey(each.getBranchRid().getBranchRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("branch", "branchRid",
						each.getBranchRid().getBranchRid(), each.getIsMainBranch(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getUserBranchRid());
				eventDetails.add(eventDetail);
			}
		});

		// PROCESSING UNITS

		List<UserProcessingUnitAssoc> processingUnitsData = this.userProcessingUnitAssocRepository
				.findByUserRid(userData);

		Map<String, String> newProcessingUnitMap = new HashMap<>();
		newDto.getProcessingUnits().stream()
				.forEach(each -> newProcessingUnitMap.put(each.getObject().getProcessingUnitRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newProcessingUnitMap.entrySet()) {
			boolean matched = false;
			for (UserProcessingUnitAssoc processingUnitAssociation : processingUnitsData) {
				if (processingUnitAssociation.getProcessingUnitRid().getProcessingUnitRid().equals(each.getKey())
						&& processingUnitAssociation.getIsMainProcessingUnit().equals(each.getValue())) {
					matched = true;
					break;
				} else if (processingUnitAssociation.getProcessingUnitRid().getProcessingUnitRid()
						.equals(each.getKey())) {
					if (!processingUnitAssociation.getIsMainProcessingUnit().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = prepareEventDetailObject("processingUnit", "processingUnitRid",
								processingUnitAssociation.getProcessingUnitRid().getProcessingUnitRid(),
								processingUnitAssociation.getIsMainProcessingUnit(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								processingUnitAssociation.getUserProcessingUnitRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("processingUnit", "processingUnitRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		processingUnitsData.stream().forEach(each -> {
			if (!newProcessingUnitMap.containsKey(each.getProcessingUnitRid().getProcessingUnitRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("processingUnit", "processingUnitRid",
						each.getProcessingUnitRid().getProcessingUnitRid(), each.getIsMainProcessingUnit(), null, null,
						eventHeaderRid, eventHeader.getRidEvent(), "DELETE", each.getUserProcessingUnitRid());
				eventDetails.add(eventDetail);
			}
		});

		// DEPARTMENTS

		List<UserDepartmentAssoc> departmentsData = this.userDepartmentAssocRepository.findByUserRid(userData);

		Map<String, String> newDepartmentMap = new HashMap<>();
		newDto.getDepartments().stream()
				.forEach(each -> newDepartmentMap.put(each.getObject().getDepartmentRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newDepartmentMap.entrySet()) {
			boolean matched = false;
			for (UserDepartmentAssoc departmentAssociation : departmentsData) {
				if (departmentAssociation.getDepartmentRid().getDepartmentRid().equals(each.getKey())
						&& departmentAssociation.getIsMainDepartment().equals(each.getValue())) {
					matched = true;
					break;
				} else if (departmentAssociation.getDepartmentRid().getDepartmentRid().equals(each.getKey())) {
					if (!departmentAssociation.getIsMainDepartment().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = prepareEventDetailObject("department", "departmentRid",
								departmentAssociation.getDepartmentRid().getDepartmentRid(),
								departmentAssociation.getIsMainDepartment(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								departmentAssociation.getUserDepartmentRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("department", "departmentRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		departmentsData.stream().forEach(each -> {
			if (!newDepartmentMap.containsKey(each.getDepartmentRid().getDepartmentRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("department", "departmentRid",
						each.getDepartmentRid().getDepartmentRid(), each.getIsMainDepartment(), null, null,
						eventHeaderRid, eventHeader.getRidEvent(), "DELETE", each.getUserDepartmentRid());
				eventDetails.add(eventDetail);
			}
		});
		// SUB DEPARTMENTS

		List<UserSubdepartmentAssoc> subDepartmentsData = this.userSubdepartmentAssocRepository.findByUserRid(userData);

		Map<String, String> newSubDepartmentMap = new HashMap<>();
		newDto.getSubDepartments().stream()
				.forEach(each -> newSubDepartmentMap.put(each.getObject().getSubDepartmentRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newSubDepartmentMap.entrySet()) {
			boolean matched = false;
			for (UserSubdepartmentAssoc subDepartmentAssociation : subDepartmentsData) {
				if (subDepartmentAssociation.getSubDepartmentRid().getSubDepartmentRid().equals(each.getKey())
						&& subDepartmentAssociation.getIsMainSubDepartment().equals(each.getValue())) {
					matched = true;
					break;
				} else if (subDepartmentAssociation.getSubDepartmentRid().getSubDepartmentRid().equals(each.getKey())) {
					if (!subDepartmentAssociation.getIsMainSubDepartment().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = prepareEventDetailObject("subDepartment", "subDepartmentRid",
								subDepartmentAssociation.getSubDepartmentRid().getSubDepartmentRid(),
								subDepartmentAssociation.getIsMainSubDepartment(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								subDepartmentAssociation.getUserSubdepartmentRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("subDepartment", "subDepartmentRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		subDepartmentsData.stream().forEach(each -> {
			if (!newSubDepartmentMap.containsKey(each.getSubDepartmentRid().getSubDepartmentRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("subDepartment", "subDepartmentRid",
						each.getSubDepartmentRid().getSubDepartmentRid(), each.getIsMainSubDepartment(), null, null,
						eventHeaderRid, eventHeader.getRidEvent(), "DELETE", each.getUserSubdepartmentRid());
				eventDetails.add(eventDetail);
			}
		});

		// USER ROLES

		List<UsersUserRoleAssoc> userRolesData = this.usersUserRoleAssocRepository.findByUserRid(userData);

		Map<String, String> newUserRoleMap = new HashMap<>();
		newDto.getUserRoles().stream()
				.forEach(each -> newUserRoleMap.put(each.getObject().getUserRoleRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newUserRoleMap.entrySet()) {
			boolean matched = false;
			for (UsersUserRoleAssoc userUserRoleAssociation : userRolesData) {
				if (userUserRoleAssociation.getUserRoleRid().getUserRoleRid().equals(each.getKey())
						&& userUserRoleAssociation.getIsMainUserRole().equals(each.getValue())) {
					matched = true;
					break;
				} else if (userUserRoleAssociation.getUserRoleRid().getUserRoleRid().equals(each.getKey())) {
					if (!userUserRoleAssociation.getIsMainUserRole().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = prepareEventDetailObject("userRole", "userRoleRid",
								userUserRoleAssociation.getUserRoleRid().getUserRoleRid(),
								userUserRoleAssociation.getIsMainUserRole(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								userUserRoleAssociation.getUsersUserRoleRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = prepareEventDetailObject("userRole", "userRoleRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);

			}
		}

		userRolesData.stream().forEach(each -> {
			if (!newUserRoleMap.containsKey(each.getUserRoleRid().getUserRoleRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("userRole", "userRoleRid",
						each.getUserRoleRid().getUserRoleRid(), each.getIsMainUserRole(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getUsersUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		// TEAMS

		List<TeamUserAssoc> teamsData = this.teamUserAssocRepository.findByUserRid(userData);

		List<String> collect = teamsData.stream().map(each -> each.getTeamRid().getTeamRid())
				.collect(Collectors.toList());
		for (Team team : newDto.getTeams()) {
			if (!collect.contains(team.getTeamRid())) {
				EventDetails eventDetail = prepareNoStatusEventDetailObject("team", "teamRid:" + team.getTeamRid(),
						"Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newTeams = new ArrayList<>();
		newDto.getTeams().forEach(each -> {
			newTeams.add(each.getTeamRid());
		});

		teamsData.stream().forEach(each -> {
			if (!newTeams.contains(each.getTeamRid().getTeamRid())) {
				// deleted
				EventDetails eventDetail = prepareEventDetailObject("team", "teamRid", each.getTeamRid().getTeamRid(),
						null, null, null, eventHeaderRid, eventHeader.getRidEvent(), "DELETE", each.getTeamUserRid());
				eventDetails.add(eventDetail);
			}
		});
		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	private EventDetails prepareEventDetailObject(String fieldName, String ridType, String oldKey, String oldValue,
			String newKey, String newValue, String eventHeaderRid, String event, String operationType,
			String associationRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(fieldName);
		if (operationType.equals("CREATE")) {
			eventDetail.setFieldValueOld(null);
			String keyValueString = ridType + ":" + newKey + ",status:" + newValue;
			eventDetail.setFieldValueNew(keyValueString);
			eventDetail.setOperationType(operationType);

		} else if (operationType.equals("DELETE")) {

			String keyValueString = ridType + ":" + oldKey + ",status:" + oldValue + ",associationRid:"
					+ associationRid;
			eventDetail.setFieldValueOld(keyValueString);
			eventDetail.setFieldValueNew(null);
			eventDetail.setOperationType(operationType);
		} else {
			String keyValueStringOld = ridType + ":" + oldKey + ",status:" + oldValue;
			eventDetail.setFieldValueOld(keyValueStringOld);
			String keyValueString = ridType + ":" + newKey + ",status:" + newValue + ",associationRid:"
					+ associationRid;
			eventDetail.setFieldValueNew(keyValueString);
			eventDetail.setOperationType(operationType);
		}
		eventDetail.setFieldType("Object");
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(event);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;

	}

	public EventDetails prepareDirectFieldEventDetailObject(FieldChangeDTO field, String eventHeaderRid,
			String eventRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(field.getFieldName());
		eventDetail.setFieldValueOld(field.getOldValue() != null ? field.getOldValue().toString() : null);
		eventDetail.setFieldValueNew(field.getNewValue() != null ? field.getNewValue().toString() : null);
		eventDetail.setFieldType(field.getFieldType());
		eventDetail.setOperationType("UPDATE");
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(eventRid);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;
	}

	@SneakyThrows
	@Override
	public Response completeUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");

		String userRid = appConfig.convertUserIdToUserRid(userId);
		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("USE")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}
		UsersEntity user = this.usersRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid User RID"));
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> userData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// USER
			if (!eventDetail.getFieldType().equals("Object")) {
				userData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

			// TIMEREGION
			else if (eventDetail.getFieldName().equals("timeRegion")) {
				processTimeRegion(eventDetail, user, eventHeader);
			}
			// BRANCH
			else if (eventDetail.getFieldName().equals("branch")) {
				processBranch(eventDetail, user, eventHeader);
			}
			// DEPARTMENT
			else if (eventDetail.getFieldName().equals("department")) {
				processDepartment(eventDetail, user, eventHeader);
			}
			// SUBDEPARTMENT
			else if (eventDetail.getFieldName().equals("subDepartment")) {
				processSubDepartment(eventDetail, user, eventHeader);
			}
			// PROCESSING UNIT
			else if (eventDetail.getFieldName().equals("processingUnit")) {
				processProcessingUnit(eventDetail, user, eventHeader);
			}
			// USER ROLE
			else if (eventDetail.getFieldName().equals("userRole")) {
				processUserRole(eventDetail, user, eventHeader);
			}
			// TEAM
			else if (eventDetail.getFieldName().equals("team")) {
				processTeam(eventDetail, user, eventHeader);
			}

		}
		UsersEntity userUpdatedObj = CommonUtils.extractObject(userData, UsersEntity.class);
		UsersEntity updatedUser = CommonUtils.mergeObjects(user, userUpdatedObj);
		CommonUtils.moveCreateFieldsToUpdate(updatedUser, eventHeader);
		this.usersRepository.save(updatedUser);
		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		return CommonUtils.successResponse("Updated successfully", null);
	}

	public Map<String, Object> splitForCreate(String input, Object userEntity, String associationName) {
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("userRid", userEntity);
		if (input != null && !input.isEmpty()) {
			String[] pairs = input.split(",");
			for (String pair : pairs) {
				String[] keyValue = pair.split(":");
				if (keyValue.length == 2) {
					if (keyValue[0].equals("status")) {
						resultMap.put(associationName, keyValue[1].trim());
					} else {
						resultMap.put(keyValue[0].trim(), keyValue[1].trim());
					}
				}
			}
		}
		return resultMap;
	}

	public Map<String, String> splitForUpdate(String input) {
		Map<String, String> resultMap = new HashMap<>();
		if (input != null && !input.isEmpty()) {
			String[] pairs = input.split(",");
			for (String pair : pairs) {
				String[] keyValue = pair.split(":");
				if (keyValue.length == 2) {
					resultMap.put(keyValue[0].trim(), keyValue[1].trim());
				}
			}
		}
		return resultMap;
	}

	public <T> T prepareCreate(Map<String, Object> preparedMap, Class<T> expectedAssociationClass) {
		Object objectFromMap = CommonUtils.getObjectFromMap(preparedMap);
		return CommonUtils.extractObject(objectFromMap, expectedAssociationClass);
	}

	public String prepareDelete(String fieldValue) {
		return Arrays.stream(fieldValue.split(",")).map(pair -> pair.split(":"))
				.filter(keyValue -> keyValue.length == 2 && keyValue[0].equals("associationRid")).findFirst()
				.map(keyValue -> keyValue[1]).orElseThrow(null);
	}

	public void processTimeRegion(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.userTimeRegionAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user, "isMainTimeRegion");
			TimeRegion timeRegion = this.timeRegionRepository.findById(preparedMap.get("timeRegionRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid timeregion RID"));
			preparedMap.put("timeRegionRid", timeRegion);
			UserTimeRegionAssoc preparedObject = prepareCreate(preparedMap, UserTimeRegionAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.userTimeRegionAssocRepository.save(preparedObject.createNewInstance());
		}

		else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UserTimeRegionAssoc userTimeRegion = this.userTimeRegionAssocRepository
					.findById(preparedMap.get("associationRid")).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", "MSG002034", "Invalid Usertimeregion Association RID"));
			userTimeRegion.setIsMainTimeRegion(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(userTimeRegion, eventHeader);
			this.userTimeRegionAssocRepository.save(userTimeRegion);
		}

	}

	public void processBranch(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.userBranchAssocRepository.deleteById(associationRid);
		}

		else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user, "isMainBranch");
			Branch branch = this.branchRepository.findById(preparedMap.get("branchRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid branch RID"));
			preparedMap.put("branchRid", branch);
			UserBranchAssoc preparedObject = prepareCreate(preparedMap, UserBranchAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.userBranchAssocRepository.save(preparedObject.createNewInstance());
		}

		else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UserBranchAssoc userBranch = this.userBranchAssocRepository.findById(preparedMap.get("associationRid"))
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid userbranch Association RID"));
			userBranch.setIsMainBranch(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(userBranch, eventHeader);
			this.userBranchAssocRepository.save(userBranch);
		}

	}

	public void processDepartment(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {
		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.userDepartmentAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user, "isMainDepartment");
			Department department = this.departmentRepository.findById(preparedMap.get("departmentRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid department RID"));
			preparedMap.put("departmentRid", department);

			UserDepartmentAssoc preparedObject = prepareCreate(preparedMap, UserDepartmentAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.userDepartmentAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UserDepartmentAssoc userDepartment = this.userDepartmentAssocRepository
					.findById(preparedMap.get("associationRid")).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", "MSG002034", "Invalid userdepartment Association RID"));
			userDepartment.setIsMainDepartment(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(userDepartment, eventHeader);
			this.userDepartmentAssocRepository.save(userDepartment);
		}
	}

	public void processSubDepartment(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.userSubdepartmentAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user,
					"isMainSubDepartment");
			SubDepartment subDepartment = this.subDepartmentRepository
					.findById(preparedMap.get("subDepartmentRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid subdepartment RID"));
			preparedMap.put("subDepartmentRid", subDepartment);
			UserSubdepartmentAssoc preparedObject = prepareCreate(preparedMap, UserSubdepartmentAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.userSubdepartmentAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UserSubdepartmentAssoc userSubDepartment = this.userSubdepartmentAssocRepository
					.findById(preparedMap.get("associationRid")).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", "MSG002034", "Invalid usersubdepartment Association RID"));
			userSubDepartment.setIsMainSubDepartment(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(userSubDepartment, eventHeader);
			this.userSubdepartmentAssocRepository.save(userSubDepartment);
		}

	}

	public void processProcessingUnit(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.userProcessingUnitAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user,
					"isMainProcessingUnit");
			ProcessingUnit processingUnit = this.processingUnitRepository
					.findById(preparedMap.get("processingUnitRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid processing unit RID"));
			preparedMap.put("processingUnitRid", processingUnit);
			UserProcessingUnitAssoc preparedObject = prepareCreate(preparedMap, UserProcessingUnitAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.userProcessingUnitAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UserProcessingUnitAssoc userProcessingUnitAssoc = this.userProcessingUnitAssocRepository
					.findById(preparedMap.get("associationRid"))
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid user processing unit Association RID"));
			userProcessingUnitAssoc.setIsMainProcessingUnit(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(userProcessingUnitAssoc, eventHeader);
			this.userProcessingUnitAssocRepository.save(userProcessingUnitAssoc);
		}

	}

	public void processUserRole(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {
		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.usersUserRoleAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user, "isMainUserRole");
			UserRole userRole = this.userRoleRepository.findById(preparedMap.get("userRoleRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid userrole RID"));
			preparedMap.put("userRoleRid", userRole);
			UsersUserRoleAssoc preparedObject = prepareCreate(preparedMap, UsersUserRoleAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.usersUserRoleAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			UsersUserRoleAssoc usersUserRoleAssoc = this.usersUserRoleAssocRepository
					.findById(preparedMap.get("associationRid")).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", "MSG002034", "Invalid users userrole Association RID"));
			usersUserRoleAssoc.setIsMainUserRole(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(usersUserRoleAssoc, eventHeader);
			this.usersUserRoleAssocRepository.save(usersUserRoleAssoc);
		}
	}

	public void processTeam(EventDetails eventDetail, UsersEntity user, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = prepareDelete(eventDetail.getFieldValueOld());
			this.teamUserAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user, "isMainTeam");
			Team team = this.teamRepository.findById(preparedMap.get("teamRid").toString()).orElseThrow(
					() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid team RID"));
			preparedMap.put("teamRid", team);
			TeamUserAssoc preparedObject = prepareCreate(preparedMap, TeamUserAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.teamUserAssocRepository.save(preparedObject.createNewInstance());
		}

	}

	@Override
	public Response compareObjects(Object object) {

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
						.activityDescription("This api is used to initiate update bank").build(),
				audit, "CRE");

		UsersEntity user = this.usersRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid User RID"));

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("userRid", eventHeader.getBusinessObjectRid());
		Object userInquireDataOld = this.getUserInquireData(map1).getContent().get(0);
		result.put("old", userInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		UserInquireDTO userInquireDataUpdated = new UserInquireDTO();
		Map<String, Object> userData = new HashMap<>();

		for (EventDetails eventDetail : eventDetails) {

			if (!eventDetail.getFieldType().equals("Object")) {
				userData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			} else if (eventDetail.getFieldName().equals("timeRegion")) {
				userInquireDataUpdated.getTimeRegions().add(handleEntityEvent(eventDetail, TimeRegion.class,
						"timeRegionRid", "isMainTimeRegion", "status", timeRegionRepository));
			} else if (eventDetail.getFieldName().equals("branch")) {
				userInquireDataUpdated.getBranches().add(handleEntityEvent(eventDetail, Branch.class, "branchRid",
						"isMainBranch", "status", branchRepository));
			} else if (eventDetail.getFieldName().equals("department")) {
				userInquireDataUpdated.getDepartments().add(handleEntityEvent(eventDetail, Department.class,
						"departmentRid", "isMainDepartment", "status", departmentRepository));
			} else if (eventDetail.getFieldName().equals("subDepartment")) {
				userInquireDataUpdated.getSubDepartments().add(handleEntityEvent(eventDetail, SubDepartment.class,
						"subDepartmentRid", "isMainSubDepartment", "status", subDepartmentRepository));
			} else if (eventDetail.getFieldName().equals("processingUnit")) {
				userInquireDataUpdated.getProcessingUnits().add(handleEntityEvent(eventDetail, ProcessingUnit.class,
						"processingUnitRid", "isMainProcessingUnit", "status", processingUnitRepository));
			} else if (eventDetail.getFieldName().equals("userRole")) {
				userInquireDataUpdated.getUserRoles().add(handleEntityEvent(eventDetail, UserRole.class, "userRoleRid",
						"isMainUserRole", "status", userRoleRepository));
			} else if (eventDetail.getFieldName().equals("team")) {
				if (eventDetail.getOperationType().equals("CREATE")) {
					Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), user,
							"isMainTeam");
					Team team = this.teamRepository.findById(preparedMap.get("teamRid").toString())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
									"Invalid team RID"));
					userInquireDataUpdated.getTeams().add(team);
				}
			}
		}

		Object userObj = CommonUtils.getObjectFromMap(userData);
		userInquireDataUpdated.setUser(CommonUtils.extractObject(userObj, UsersEntity.class));

		result.put("new", userInquireDataUpdated);

		return CommonUtils.successResponseMap("Fetched Successfully", result);
	}

	private <T> UserResponseDTO<T> handleEntityEvent(EventDetails eventDetail, Class<T> entityType,
			String entityIdFieldName, String statusFieldNameCreate, String statusFieldNameUpdate,
			JpaRepository<T, String> repository) {
		if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = splitForCreate(eventDetail.getFieldValueNew(), null,
					statusFieldNameCreate);
			return handleEntity(preparedMap, entityType, entityIdFieldName, statusFieldNameCreate, repository);
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = splitForUpdate(eventDetail.getFieldValueNew());
			return handleEntity(preparedMap, entityType, entityIdFieldName, statusFieldNameUpdate, repository);
		}
		return null;
	}

	private <T> UserResponseDTO<T> handleEntity(Map<String, ?> preparedMap, Class<T> entityType,
			String entityIdFieldName, String statusFieldName, JpaRepository<T, String> repository) {
		T entity = repository.findById(String.valueOf(preparedMap.get(entityIdFieldName))).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid entity RID"));

		return createResponseDTO(entity, preparedMap, statusFieldName);
	}

	private <T> UserResponseDTO<T> createResponseDTO(T entity, Map<String, ?> preparedMap, String statusFieldName) {
		return UserResponseDTO.<T>builder().object(entity).isMain(String.valueOf(preparedMap.get(statusFieldName)))
				.build();
	}

	private EventDetails prepareNoStatusEventDetailObject(String fieldName, String newValue, String fieldType,
			String operationType, String eventHeaderRid, String eventRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(fieldName);
		eventDetail.setFieldValueOld(null);
		eventDetail.setFieldValueNew(newValue);
		eventDetail.setFieldType(fieldType);
		eventDetail.setOperationType(operationType);
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(eventRid);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;
	}

	@Override
	public Response updateBusinessObjectStatus(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setUpdateUserId(field.getUserRid());
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDUSRSTAT")
						.activityName("Update user business object status")
						.activityDescription("This api is used to update user business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		UsersEntity user = this.usersRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid User RID"));
		user.setMainStatus(obj.getMainStatus());
		user.setSubStatus(obj.getSubStatus());

		this.usersRepository.save(user);
		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("User status updated successfully", null);
	}

	@Override
	public Response createUserBasedOnDTO(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		SubDepartment auditObject = CommonUtils.extractObject(object, SubDepartment.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(userRid).activityCode("CRESDEPDTO").activityName("Create Subdepartment")
						.activityDescription("This api is used to create subdepartment").build(),
				auditObject, "CRE");

		UserInquireDTO userInquireDTO = CommonUtils.extractObject(map.get("content"), UserInquireDTO.class);

		CommonUtils.createAuditFields(userInquireDTO.getUser(), auditObject);

		Map<String, Object> validateReq = new HashMap<>();
		validateReq.put("suppressWarnings", (String) map.get("suppressWarnings"));
		validateReq.put("userId", (String) map.get("userId"));
		validateReq.put(Constants.DATA_ENTITY, userInquireDTO.getUser());
		Response validateResult = this.validateUser(validateReq);
		if (!validateResult.getStatusResponse().isSuccess()) {
			return validateResult;
		}
		UsersEntity savedData = this.usersRepository.save(userInquireDTO.getUser().createNewInstance());

		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();

		userPasswordManager.setDateChange(LocalDateTime.now());
		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode("Test@123"));
		userPasswordManager.setIsActive("Y");
		userPasswordManager.setUserRid(savedData);
		userPasswordManager.setConfigurationRid(savedData.getRidConfiguration());
		userPasswordManager.setCreateCountry(savedData.getCreateCountry());
		userPasswordManager.setCreateUserId(savedData.getUserRid());
		userPasswordManager.setCreateLocation(savedData.getCreateLocation());
		userPasswordManager.setCreateTimestamp(LocalDateTime.now());
		this.userPasswordManagerRepository.save(userPasswordManager.createNewInstance());

		List<UserTimeRegionAssoc> timeRegionAssociationData = new ArrayList<>();
		for (UserResponseDTO<TimeRegion> data : userInquireDTO.getTimeRegions()) {
			UserTimeRegionAssoc obj = new UserTimeRegionAssoc();
			obj.setUserRid(savedData);
			obj.setTimeRegionRid(data.getObject());
			obj.setIsMainTimeRegion(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			timeRegionAssociationData.add(obj.createNewInstance());
		}
		this.userTimeRegionAssocRepository.saveAll(timeRegionAssociationData);

		List<UserBranchAssoc> branchAssociationData = new ArrayList<>();
		for (UserResponseDTO<Branch> data : userInquireDTO.getBranches()) {
			UserBranchAssoc obj = new UserBranchAssoc();
			obj.setUserRid(savedData);
			obj.setBranchRid(data.getObject());
			obj.setIsMainBranch(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			branchAssociationData.add(obj.createNewInstance());
		}
		this.userBranchAssocRepository.saveAll(branchAssociationData);

		List<UserProcessingUnitAssoc> processingUnitAssociationData = new ArrayList<>();
		for (UserResponseDTO<ProcessingUnit> data : userInquireDTO.getProcessingUnits()) {
			UserProcessingUnitAssoc obj = new UserProcessingUnitAssoc();
			obj.setUserRid(savedData);
			obj.setProcessingUnitRid(data.getObject());
			obj.setIsMainProcessingUnit(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			processingUnitAssociationData.add(obj.createNewInstance());
		}
		this.userProcessingUnitAssocRepository.saveAll(processingUnitAssociationData);

		List<UserDepartmentAssoc> departmentAssociationData = new ArrayList<>();
		for (UserResponseDTO<Department> data : userInquireDTO.getDepartments()) {
			UserDepartmentAssoc obj = new UserDepartmentAssoc();
			obj.setUserRid(savedData);
			obj.setDepartmentRid(data.getObject());
			obj.setIsMainDepartment(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			departmentAssociationData.add(obj.createNewInstance());
		}
		this.userDepartmentAssocRepository.saveAll(departmentAssociationData);

		List<UserSubdepartmentAssoc> subDepartmentAssociationData = new ArrayList<>();
		for (UserResponseDTO<SubDepartment> data : userInquireDTO.getSubDepartments()) {
			UserSubdepartmentAssoc obj = new UserSubdepartmentAssoc();
			obj.setUserRid(savedData);
			obj.setSubDepartmentRid(data.getObject());
			obj.setIsMainSubDepartment(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			subDepartmentAssociationData.add(obj.createNewInstance());
		}
		this.userSubdepartmentAssocRepository.saveAll(subDepartmentAssociationData);

		List<UsersUserRoleAssoc> userRoleAssociationData = new ArrayList<>();
		for (UserResponseDTO<UserRole> data : userInquireDTO.getUserRoles()) {
			UsersUserRoleAssoc obj = new UsersUserRoleAssoc();
			obj.setUserRid(savedData);
			obj.setUserRoleRid(data.getObject());
			obj.setIsMainUserRole(data.getIsMain());
			CommonUtils.createAuditFields(obj, auditObject);
			userRoleAssociationData.add(obj.createNewInstance());
		}
		this.usersUserRoleAssocRepository.saveAll(userRoleAssociationData);

		List<TeamUserAssoc> teamAssociationData = new ArrayList<>();
		for (Team data : userInquireDTO.getTeams()) {
			TeamUserAssoc obj = new TeamUserAssoc();
			obj.setUserRid(savedData);
			obj.setTeamRid(data);
			CommonUtils.createAuditFields(obj, auditObject);
			teamAssociationData.add(obj.createNewInstance());
		}
		this.teamUserAssocRepository.saveAll(teamAssociationData);

		map.put("userRid", savedData.getUserRid());
		return CommonUtils.successResponse("Created successfully",
				this.getUserInquireData(auditObject).getContent().get(0));
	}

	@Override
	public Response searchUsers(Object req) {

		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");

		String pageNumber = (String) map.get("pageNo");
		String pageRecords = (String) map.get("records");
		String sortColumn = (String) map.get("sortColumn");
		String searchKeyword = (String) map.get("searchKeyword");
		String isSearch = (String) map.get("isSearch");

		sortColumn = (sortColumn != null && !sortColumn.isBlank()) ? sortColumn : "userId";

		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(req, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270")
						.eventRid(null).userRid(userRid).activityCode("USRFLTDATA")
						.activityName("Fetch users filtered data")
						.activityDescription("This api is used to fetch the filtered data of users").build(),
				userFilter, "CRE");

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);
		List<UsersEntity> filteredData = null;
		if (filter != null && isSearch.equals("N")) {
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<UsersEntity> filterEvaluator = new FilterEvaluator<>(filterConditions);
				Specification<UsersEntity> buildSpecification = filterEvaluator.buildSpecification();
				Specification<UsersEntity> searchSpecification = createSearchSpecification(searchKeyword);
				if (searchSpecification != null) {
					buildSpecification = buildSpecification.and(searchSpecification);
				}
				Pageable pageable = createPageable(pageNumber, pageRecords, sortColumn);
				if (pageable != null) {
					filteredData = usersRepository.findAll(buildSpecification, pageable).getContent();
				} else {
					filteredData = usersRepository.findAll(buildSpecification);
				}

			} else {
				filteredData = performPagedSearch(searchKeyword, pageNumber, pageRecords, sortColumn);
				return CommonUtils.successResponseList("Fetched the users filtered data successfully", filteredData);
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the users filtered data successfully", filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the users filtered data successfully", filteredData);

		} else {
			filteredData = performPagedSearch(searchKeyword, pageNumber, pageRecords, sortColumn);
			return CommonUtils.successResponseList("Fetched the users filtered data successfully", filteredData);
		}

	}

	public List<UsersEntity> performPagedSearch(String searchKeyword, String pageNumber, String pageRecords,
			String sortColumn) {
		Specification<UsersEntity> searchSpecification = createSearchSpecification(searchKeyword);
		Pageable pageable = createPageable(pageNumber, pageRecords, sortColumn);

		Page<UsersEntity> pageResult = searchSpecification != null
				? usersRepository.findAll(searchSpecification, pageable)
				: usersRepository.findAll(pageable);

		return pageResult.getContent();
	}

	private Specification<UsersEntity> createSearchSpecification(String searchKeyword) {
		if (searchKeyword != null && !searchKeyword.isBlank()) {
			return this.search(searchKeyword);
		}
		return null;
	}

	private Pageable createPageable(String pageNumber, String pageRecords, String sortColumn) {
		if (pageNumber != null && !pageNumber.isBlank() && pageRecords != null && !pageRecords.isBlank()
				&& sortColumn != null && !sortColumn.isBlank()) {
			return PageRequest.of(Integer.parseInt(pageNumber), Integer.parseInt(pageRecords), Sort.by(sortColumn));
		}
		return Pageable.unpaged();
	}

	@Override
	public Specification<UsersEntity> search(String keyword) {
		return (root, query, criteriaBuilder) -> {
			if (keyword == null || keyword.isBlank()) {
				return criteriaBuilder.conjunction(); // Empty predicate if no keyword provided
			} else {
				String pattern = "%" + keyword.toLowerCase() + "%"; // Case-insensitive search
				EntityType<UsersEntity> entityType = root.getModel();
				Set<SingularAttribute<? super UsersEntity, ?>> attributes = entityType.getSingularAttributes();
				Predicate[] predicates = attributes.stream().map(attribute -> {
					if (attribute.getJavaType().equals(String.class)) {
						// For String attributes
						return criteriaBuilder.like(criteriaBuilder.lower(root.get(attribute.getName())), pattern);
					} else if (attribute.getJavaType().equals(Integer.class)) {
						// For Integer attributes
						return criteriaBuilder.like(root.get(attribute.getName()).as(String.class), pattern);
					} else if (attribute.getJavaType().equals(LocalDateTime.class)) {
						// For LocalDate attributes
						return criteriaBuilder.like(criteriaBuilder.function("to_char", String.class,
								root.get(attribute.getName()), criteriaBuilder.literal("YYYY-MM-DD")), pattern);
					} else if (attribute.getJavaType().equals(BigDecimal.class)) {
						// For BigDecimal attributes
						return criteriaBuilder.like(
								criteriaBuilder.function("to_char", String.class, root.get(attribute.getName())),
								pattern);
					} else {
						// For other types, exclude from search
						return criteriaBuilder.conjunction();
					}
				}).toArray(Predicate[]::new);
				return criteriaBuilder.or(predicates);
			}
		};
	}

	@Override
	public Response passwordDispatch(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		UsersEntity userEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		userEntityObj.setCreateUserId(userRid);
		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270")
								.eventRid(null).userRid(userRid).activityCode("GENRTPAS")
								.activityName("Generate Password").activityDescription("Generate Password").build(),
						userEntityObj, "CRE");

		Optional<UsersEntity> user = this.usersRepository.findById((String) map.get("businessObjectRid"));
		UsersEntity userFetched = user.orElseGet(UsersEntity::new);

		if (user.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "User Rid");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred in userFetched : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		if (userFetched.getIsExternalUser().equals("Y")) {
			return CommonUtils.successResponse("Password generation not required as it is External user", null);
		}

		// Comment the below block after testing
		UserPasswordManagerEntity password = this.userPasswordManagerRepository.findByUserRidAndIsActive(userFetched,
				"Y");
		if (password != null) {
			password.setIsActive("N");
			this.userPasswordManagerRepository.save(password);
		}

		UserPasswordManagerEntity userPasswordManager = new UserPasswordManagerEntity();
		userPasswordManager.setCreateCountry(userFetched.getCreateCountry());
		userPasswordManager.setCreateIP(userFetched.getCreateIP());
		userPasswordManager.setCreateUserId(userFetched.getUserId());
		userPasswordManager.setCreateLocation(userFetched.getCreateLocation());
		userPasswordManager.setCreateTimestamp(LocalDateTime.now());
		userPasswordManager.setDateChange(LocalDateTime.now());
		String autoGeneratedPassword = this.generatePassword().getContent().get(0).toString();
		userPasswordManager.setCurrentPassword(bCryptPasswordEncoder.encode(autoGeneratedPassword));
		userPasswordManager.setIsActive("Y");
		userPasswordManager.setUserRid(userFetched);
		userPasswordManager.setConfigurationRid(userFetched.getRidConfiguration());
		UserPasswordManagerEntity userPasswordManagerEntity = userPasswordManager.createNewInstance();
		this.userPasswordManagerRepository.save(userPasswordManagerEntity);

		Map<String, Object> model = new HashMap<>();
		model.put("userId", userFetched.getUserId());
		model.put("password", autoGeneratedPassword);
		model.put("firstName", userFetched.getUserFirstName());
		this.emailService.sendMail(model, "password-dispatch.ftl", userFetched.getUserEmail(),
				"Welcome! FCLS Account Details");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Password dispatched");
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

}
