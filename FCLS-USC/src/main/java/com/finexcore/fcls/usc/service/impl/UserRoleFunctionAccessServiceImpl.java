//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserRoleFunctionAccessServiceImpl			  //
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
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Session;
import com.finexcore.fcls.usc.data.entity.UserFunction;
import com.finexcore.fcls.usc.data.entity.UserLoginEntity;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UserRoleFunctionAccess;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SessionRepository;
import com.finexcore.fcls.usc.repository.UserFunctionRepository;
import com.finexcore.fcls.usc.repository.UserLoginRepository;
import com.finexcore.fcls.usc.repository.UserRoleFunctionAccessRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.UsersUserRoleAssocRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserFunctionService;
import com.finexcore.fcls.usc.service.UserRoleFunctionAccessService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserRoleFunctionAccessServiceImpl implements UserRoleFunctionAccessService {
	
	@Value("${jwt.certificatePath}")
	private String certificatePath;

	@Value("${jwt.privateKeyPath}")
	private String privateKeyPath;

	@Value("${jwt.expirationMs}")
	private long jwtExpirationMs;

	private final UserFunctionService userFunctionService;
	private final UserRoleFunctionAccessRepository userRoleFunctionAccessRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserFunctionRepository userFunctionRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	private final UsersUserRoleAssocRepository usersUserRoleAssocRepository;
	private final UsersRepository usersRepository;

	private final UserLoginRepository userLoginRepository;
	private final SessionRepository sessionRepository;
	private final PropertiesConfig prop;
	private final ResourceLoader resourceLoader;

	@Value("${encryption.key}")
	private String secreteKey;

	@Override
	public Response createUserRoleFunctionAcess(UserRoleFunctionAccess userRoleFunctionAccess) {
		userRoleFunctionAccess.setAccessOwnerType("ROLE");
		Object template = userFunctionService.generateUserFunctionMasterTemplate();

		ObjectMapper objectMapper = new ObjectMapper();
		String jsonString = null;
		try {
			jsonString = objectMapper.writeValueAsString(template);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			log.error("Error occurred during serialization : {}", e.getMessage());
		}
		String encryptedJson = null;
		try {
			encryptedJson = encryptString(jsonString, secreteKey);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error occurred during encryption : {}", e.getMessage());
		}
		userRoleFunctionAccess.setAccessString(encryptedJson);
		userRoleFunctionAccess.setCreateCountry(ipInfo.getCountry(userRoleFunctionAccess.getCreateIP()));
		userRoleFunctionAccess.setCreateIP(ipInfo.getIpAddress(userRoleFunctionAccess.getCreateIP()));
		userRoleFunctionAccess.setCreateLocation(ipInfo.getLocation(userRoleFunctionAccess.getCreateIP()));
		userRoleFunctionAccess.setUpdateCountry(ipInfo.getCountry(userRoleFunctionAccess.getCreateIP()));
		userRoleFunctionAccess.setUpdateIP(ipInfo.getIpAddress(userRoleFunctionAccess.getCreateIP()));
		userRoleFunctionAccess.setUpdateLocation(ipInfo.getLocation());
		UserRoleFunctionAccess savedData = this.userRoleFunctionAccessRepository.save(userRoleFunctionAccess);
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Userrole functions");
		log.info("UserRole Functions Created Successfully");
		return CommonUtils.successResponse(msgConfig.getDesc(), savedData);

	}

	public String encryptString(String password, String passphrase) throws Exception {
		SecretKey secretKey = new SecretKeySpec(passphrase.getBytes(), "AES");
		Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
		byte[] encryptedPassword = encryptCipher.doFinal(password.getBytes());
		return Base64.getEncoder().encodeToString(encryptedPassword);
	}

	public String decryptString(String encryptedPasswordString, String passphrase) throws Exception {
		SecretKey secretKey = new SecretKeySpec(passphrase.getBytes(), "AES");
		Cipher decryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
		byte[] decryptedPassword = decryptCipher.doFinal(Base64.getDecoder().decode(encryptedPasswordString));
		return new String(decryptedPassword);
	}

	@SneakyThrows
	@Override
	public Response addAccessRights(Object req) {

		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		String userRoleRid = (String) map.get("userRoleRid");
		Object object = map.get(Constants.DATA_ENTITY);
		UserFunction reqData = CommonUtils.extractObject(req, UserFunction.class);
		reqData.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("ADDACESRIGHT")
				.activityName("Add Access Rights").activityDescription("Add access rights").build(), reqData, "CRE");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Userrole");
		this.userRoleRepository.findById(userRoleRid).orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
				"No Resource Found Exception", msgConfig1.getId(), msgConfig1.getDesc()));
		UserRoleFunctionAccess fetchedData = this.userRoleFunctionAccessRepository
				.findByAccessOwnerTypeAndRidOwner("ROLE", userRoleRid);
		ObjectMapper objectMapper = new ObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);
		String encryptedString = encryptString(jsonString, secreteKey);
		fetchedData.setAccessString(encryptedString);
		fetchedData.setUpdateCountry(ipInfo.getCountry(reqData.getCreateIP()));
		fetchedData.setUpdateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
		fetchedData.setUpdateLocation(ipInfo.getLocation(reqData.getCreateIP()));
		this.userRoleFunctionAccessRepository.save(fetchedData);
		log.info("UserRole Functions Updated Successfully");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"UserRole Functions Updated");
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	@Override
	public Response getAccessRightsOfUserRoleWhileLogin(Object rawObject) {

		Map<String, Object> map = CommonUtils.getMap(rawObject);

		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		String userRoleRid = (String) map.get("userRoleRid");

		UserFunction reqData = CommonUtils.extractObject(rawObject, UserFunction.class);
		reqData.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
				.activityCode("GETACESRIGHTFRLOGN").activityName("Get Access Rights Of User Role While Login")
				.activityDescription("Get access rights of user role while login").build(), reqData, "CRE");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Userrole");
		this.userRoleRepository.findById(userRoleRid).orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
				"No Resource Found Exception", msgConfig1.getId(), msgConfig1.getDesc()));
		UserRoleFunctionAccess fetchedData = this.userRoleFunctionAccessRepository
				.findByAccessOwnerTypeAndRidOwner("ROLE", userRoleRid);
		if (fetchedData == null) {

			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002080")
							.msgDisplay("No user functions assigned for this user role").build());

		}
		String encryptedData = fetchedData.getAccessString();
		String decryptedString = decryptString(encryptedData, secreteKey);
		ObjectMapper objectMapper = new ObjectMapper();
		Object object = objectMapper.readValue(decryptedString, Object.class);

		Object masterTemplate = userFunctionService.generateUserFunctionMasterTemplate();

		String jsonString = objectMapper.writeValueAsString(masterTemplate);
		TypeReference<Map<String, List<String>>> typeReference = new TypeReference<Map<String, List<String>>>() {
		};
		Map<String, List<String>> masterTemplateMap = objectMapper.readValue(jsonString, typeReference);
		Map<String, List<String>> decryptedMap = objectMapper.readValue(decryptedString, typeReference);

		if (masterTemplateMap.size() == decryptedMap.size()) {
			log.info("UserRole Functions Fetched Successfully");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"Userrole functions");
			return CommonUtils.successResponse(msgConfig.getDesc(), object);
		}

		for (Map.Entry<String, List<String>> entry : masterTemplateMap.entrySet()) {
			decryptedMap.putIfAbsent(entry.getKey(), new ArrayList<String>());
		}

		String meregedString = objectMapper.writeValueAsString(decryptedMap);
		Object mergedTemplateObject = objectMapper.readValue(meregedString, Object.class);

		log.info("UserRole Functions Fetched Successfully");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Userrole functions");
		return CommonUtils.successResponse(msgConfig.getDesc(), mergedTemplateObject);
	}

	@SneakyThrows
	@Override
	public Response getAccessRightsOfUserRoleWhileAssigning(Object rawObject) {

		Map<String, Object> map = CommonUtils.getMap(rawObject);

		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		String userRoleRid = (String) map.get("userRoleRid");

		UserFunction reqData = CommonUtils.extractObject(rawObject, UserFunction.class);
		reqData.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
				.activityCode("GETACESRIGHTFRLOGN").activityName("Get Access Rights Of User Role While Login")
				.activityDescription("Get access rights of user role while login").build(), reqData, "CRE");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Userrole");
		this.userRoleRepository.findById(userRoleRid).orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
				"No Resource Found Exception", msgConfig1.getId(), msgConfig1.getDesc()));
		UserRoleFunctionAccess fetchedData = this.userRoleFunctionAccessRepository
				.findByAccessOwnerTypeAndRidOwner("ROLE", userRoleRid);
		if (fetchedData == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002080")
							.msgDisplay("No user functions assigned for this user role").build());

		}
		String encryptedData = fetchedData.getAccessString();
		String decryptedString = decryptString(encryptedData, secreteKey);

		Object masterTemplate = userFunctionService.generateUserFunctionMasterTemplate();

		ObjectMapper objectMapper = new ObjectMapper();
		String jsonString = objectMapper.writeValueAsString(masterTemplate);
		TypeReference<Map<String, List<String>>> typeReference = new TypeReference<Map<String, List<String>>>() {
		};
		Map<String, List<String>> masterTemplateMap = objectMapper.readValue(jsonString, typeReference);
		Map<String, List<String>> decryptedMap = objectMapper.readValue(decryptedString, typeReference);

		for (Map.Entry<String, List<String>> entry : masterTemplateMap.entrySet()) {
			decryptedMap.putIfAbsent(entry.getKey(), new ArrayList<String>());
		}

		String meregedString = objectMapper.writeValueAsString(decryptedMap);
		Object mergedTemplateObject = objectMapper.readValue(meregedString, Object.class);
		log.info("UserRole Functions Fetched Successfully");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Userrole functions");
		return CommonUtils.successResponse(msgConfig.getDesc(), mergedTemplateObject);

	}

	@Override
	public Response getRidsOfUserFunctionsWithAccessRights(Object req) {

		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		// String userRoleRid = (String) map.get("userRoleRid");//found unused,
		// uncomment when needed. @Charm 20240226
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserRoleFunctionAccess userRoleFunctionAccessObj = CommonUtils.extractObject(req, UserRoleFunctionAccess.class);
		userRoleFunctionAccessObj.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("USERFUN SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("ACRIWITRID")
						.activityName("Access Rights with RID")
						.activityDescription("This api is used to fetch access rights with rid").build(),
				userRoleFunctionAccessObj, "CRE");

		Response response = this.getAccessRightsOfUserRoleWhileAssigning(map);
		if (response.getStatusResponse().isSuccess()) {
			@SuppressWarnings("unchecked")
			Map<String, List<String>> template = (Map<String, List<String>>) response.getContent().get(0);
			Map<String, String> result = new HashMap<>();
			template.remove("ApiCodes");
			for (Map.Entry<String, List<String>> entry : template.entrySet()) {
				UserFunction userFunction = this.userFunctionRepository.findByFunctionCode(entry.getKey().toString());
				if (!entry.getValue().isEmpty() && userFunction != null) {
					if (entry.getValue().get(0).equals("001")) {
						result.put(userFunction.getUserFunctionRid(), "1");
					}
					if (entry.getValue().get(0).equals("002")) {
						result.put(userFunction.getUserFunctionRid(), "2");
					}
					if (entry.getValue().get(0).equals("003")) {
						result.put(userFunction.getUserFunctionRid(), "3");
					}

				}

			}
			log.info("Rids with access rights fetched successfully");
			return CommonUtils.successResponse("Rids with access rights fetched successfully", result);
		}
		return null;
	}

	@SneakyThrows
	@Override
	public Response mockLogin(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String userId=field.getUserId();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("RESENDNOT")
				.activityName("Resend the notice").activityDescription("This api is used to resend the notce").build(),
				auditObject, "CRE");

		Map<String, Object> result = new HashMap<>();

		String userRoleRid = null;
		String decryptedTemplateString = null;
		boolean found = false;

		UsersEntity user = this.usersRepository.findById(userRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000", "Invalid User RID"));

		UserLoginEntity userLogin = new UserLoginEntity();
		userLogin.setLogonRid(UniqueIDGenerator.generateID("001", "USL"));

		List<UsersUserRoleAssoc> fetchedData = this.usersUserRoleAssocRepository.findByUserRid(user);
		for (UsersUserRoleAssoc usersUserRoleAssoc : fetchedData) {
			if ("Y".equals(usersUserRoleAssoc.getIsMainUserRole())) {

				UserRoleFunctionAccess userRoleFunctionAccess = this.userRoleFunctionAccessRepository
						.findByAccessOwnerTypeAndRidOwner("ROLE", usersUserRoleAssoc.getUserRoleRid().getUserRoleRid());

				
				if (userRoleFunctionAccess != null) {					

					String encryptedData = userRoleFunctionAccess.getAccessString();
					String decryptedString = decryptString(encryptedData, secreteKey);
					ObjectMapper objectMapper = new ObjectMapper();
					TypeReference<Map<String, List<String>>> typeReference = new TypeReference<Map<String, List<String>>>() {
					};
					Map<String, List<String>> masterTemplateMap = objectMapper.readValue(decryptedString,
							typeReference);

					for (Map.Entry<String, List<String>> entry : masterTemplateMap.entrySet()) {
						if (entry.getKey().equals("LOA.LOA") && !entry.getValue().isEmpty()) {
							if (entry.getValue().get(0).equals("001") || entry.getValue().get(0).equals("002")) {
								userRoleRid = usersUserRoleAssoc.getUserRoleRid().getUserRoleRid();
								decryptedTemplateString = decryptedString;
								userRoleRid = usersUserRoleAssoc.getUserRoleRid().getUserRoleRid();
								found = true;
								break;
							}
						}

					}
					if (found) {
						break;
					}

				}

			}
		}
		
		if (userRoleRid == null) {

			for (UsersUserRoleAssoc usersUserRoleAssoc : fetchedData) {
				UserRoleFunctionAccess userRoleFunctionAccess = this.userRoleFunctionAccessRepository
						.findByAccessOwnerTypeAndRidOwner("ROLE", usersUserRoleAssoc.getUserRoleRid().getUserRoleRid());

				if (userRoleFunctionAccess != null) {

					String encryptedData = userRoleFunctionAccess.getAccessString();
					String decryptedString = decryptString(encryptedData, secreteKey);
					ObjectMapper objectMapper = new ObjectMapper();
					TypeReference<Map<String, List<String>>> typeReference = new TypeReference<Map<String, List<String>>>() {
					};
					Map<String, List<String>> masterTemplateMap = objectMapper.readValue(decryptedString,
							typeReference);

					for (Map.Entry<String, List<String>> entry : masterTemplateMap.entrySet()) {
						if (entry.getKey().equals("LOA.LOA") && !entry.getValue().isEmpty()) {
							if (entry.getValue().get(0).equals("001") || entry.getValue().get(0).equals("002")) {
								userRoleRid = usersUserRoleAssoc.getUserRoleRid().getUserRoleRid();
								decryptedTemplateString = decryptedString;
								found = true;
								break;
							}
						}

					}

				}
				if (found) {
					break;
				}

			}

		}

		if (userRoleRid == null) {
			userLogin.setUserRid(userRid);
			userLogin.setFailedLogin("Y");
			userLogin.setFailedLoginDate(LocalDateTime.now());
			this.userLoginRepository.save(userLogin);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG000")
							.msgDisplay("No Suitable User Role Found.Access Denied").build());
		}

		Object template = null;
		ObjectMapper objectMapper = new ObjectMapper();
		template = objectMapper.readValue(decryptedTemplateString, Object.class);

		Object masterTemplate = userFunctionService.generateUserFunctionMasterTemplate();
		String jsonString = objectMapper.writeValueAsString(masterTemplate);
		TypeReference<Map<String, List<String>>> typeReference = new TypeReference<Map<String, List<String>>>() {
		};
		Map<String, List<String>> masterTemplateMap = objectMapper.readValue(jsonString, typeReference);
		Map<String, List<String>> decryptedMap = objectMapper.readValue(decryptedTemplateString, typeReference);

		if (masterTemplateMap.size() != decryptedMap.size()) {

			for (Map.Entry<String, List<String>> entry : masterTemplateMap.entrySet()) {
				decryptedMap.putIfAbsent(entry.getKey(), new ArrayList<String>());
			}

			String meregedString = objectMapper.writeValueAsString(decryptedMap);
			template = objectMapper.readValue(meregedString, Object.class);
		}

		UserRole userRole = this.userRoleRepository.findById(userRoleRid).orElse(null);
		result.put("userRid", userRid);
		result.put("userRoleRid", userRoleRid);
		result.put("userId", field.getUserId());
		result.put("isUserAuthentic", true);
		result.put("userName", user.getUserFirstName() + " " + user.getUserLastName());
		result.put("tempalte", template);
		result.put("userRole", userRole);

		userLogin.setSuccessLogin("Y");
		userLogin.setUserRid(userRid);
		userLogin.setSuccessLoginDate(LocalDateTime.now());
		this.userLoginRepository.save(userLogin);

		Session activeSession = this.sessionRepository.findByUserRidAndIsActive(user.getUserRid(), "Y");
		if (activeSession != null) {			
			activeSession.setSessionEndTime(LocalDateTime.now());
			activeSession.setSessionEndType("AUTOCLEAR");
			activeSession.setIsActive("N");
			this.sessionRepository.save(activeSession);
		}
		
		String jwtToken = null;
		// generate jwt
		try {
			jwtToken = generateToken(userId);
		} catch (Exception e) {
			log.info("Error in genrating access token");
		}
		System.out.println("Token " + jwtToken);

		user.setToken(jwtToken);
		result.put("user",user);

		Session obj = new Session();
		obj.setConfigurationRid("123123");
		obj.setSessionStartTime(LocalDateTime.now());
		obj.setIsActive("Y");
		obj.setUserRid(userRid);
		this.sessionRepository.save(obj.createNewInstance());
		
		

		return CommonUtils.successResponseMap("User Role Template Fetched Successfully", result);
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
//	    	String pkey=Path.of(resource.getURI()).toString();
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
}
