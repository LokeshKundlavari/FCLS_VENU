//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : PasswordPolicyServiceImpl					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.BlockedSetting;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.PasswordPolicy;
import com.finexcore.fcls.usc.data.entity.RestrictedPassword;
import com.finexcore.fcls.usc.data.entity.SuperAdminSetting;
import com.finexcore.fcls.usc.data.entity.UserSetting;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.GeneralSettingDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RestrictedPasswordEnquireDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BlockedSettingRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.PasswordPolicyRepository;
import com.finexcore.fcls.usc.repository.RestrictedPasswordRepository;
import com.finexcore.fcls.usc.repository.SuperAdminSettingRepository;
import com.finexcore.fcls.usc.repository.UserSettingRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.PasswordPolicyService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class PasswordPolicyServiceImpl implements PasswordPolicyService {

	private final PasswordPolicyRepository passwordPolicyRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	private final UserSettingRepository userSettingRepository;
	private final BlockedSettingRepository blockedSettingRepository;
	private final SuperAdminSettingRepository superAdminSettingRepository;
	private final RestrictedPasswordRepository restrictedPasswordRepository;
	private final UsersRepository usersRepository;
	private final EventHeaderService eventHeaderService;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;

	@Override
	public Response createPasswordPolicy(Object passwordPolicy1) {
		Map<String, Object> map = CommonUtils.getMap(passwordPolicy1);
		Object passwordPolicy = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(passwordPolicy1);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;

		if (passwordPolicy instanceof List<?>) {
			List<PasswordPolicy> passwordPolicyResp = new ArrayList<PasswordPolicy>();
			for (Object passwordPolicyItem : (List<?>) passwordPolicy) {

				PasswordPolicy extractPasswordPolicyObj = CommonUtils.extractObject(passwordPolicyItem,
						PasswordPolicy.class);
				extractPasswordPolicyObj.setCreateUserId(userRid);
				PasswordPolicy createPasswordPolicy = createPasswordPolicyBusinessLogic(extractPasswordPolicyObj);
				passwordPolicyResp.add(createPasswordPolicy);
				if (counter == 0) {

					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
									.activityCode("CREPWPOLCY").activityName("Create Password Policy")
									.activityDescription("To create a new Password Policy").build(),
							passwordPolicy, "CRE");
					counter++;
				}
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "PasswordPolicy");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), passwordPolicyResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
	}

	public PasswordPolicy createPasswordPolicyBusinessLogic(PasswordPolicy passwordPolicy1) {
		PasswordPolicy passwordPolicy = passwordPolicy1.createNewInstance();
		PasswordPolicy activePolicy = this.passwordPolicyRepository.findByIsActive("Y");
		if (activePolicy != null) {
			activePolicy.setIsActive("N");

			CommonUtils.updateAuditFields(activePolicy, passwordPolicy1);
			activePolicy.setCreateCountry(ipInfo.getCountry(passwordPolicy1.getCreateIP()));
			activePolicy.setCreateIP(ipInfo.getIpAddress(passwordPolicy1.getCreateIP()));
			activePolicy.setCreateLocation(ipInfo.getLocation(passwordPolicy1.getCreateIP()));
			activePolicy.setUpdateCountry(ipInfo.getCountry(passwordPolicy1.getCreateIP()));
			activePolicy.setUpdateIP(ipInfo.getIpAddress(passwordPolicy1.getCreateIP()));
			activePolicy.setUpdateLocation(ipInfo.getLocation(passwordPolicy1.getCreateIP()));
			this.passwordPolicyRepository.save(activePolicy);
		}

		return this.passwordPolicyRepository.save(passwordPolicy);
	}

	@SneakyThrows
	@Override
	public Response fetchActivePasswordPolicy() {
		PasswordPolicy passwordPolicy = this.passwordPolicyRepository.findByIsActive("Y");
		if (passwordPolicy != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "PasswordPolicy");
			return CommonUtils.successResponse(msgConfig.getDesc(), passwordPolicy);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"Active Password Policy");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response activateOrInactivatePasswordPolicy(Object passwordPolicyReq) {
		Map<String, Object> map = CommonUtils.getMap(passwordPolicyReq);

		CommonFields field = commonUtils.getCommonFields(passwordPolicyReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		PasswordPolicy passwordPolicyObj = CommonUtils.extractObject(passwordPolicyReq, PasswordPolicy.class);
		passwordPolicyObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTPSWDPLCY")
						.activityName("Activate or Inactivate password Policy")
						.activityDescription("To activate or inactivate password Policy based on its RID").build(),
				passwordPolicyObj, "UPD");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Password Policy");
		PasswordPolicy passwordPolicy = this.passwordPolicyRepository.findById(passwordPolicyObj.getPasswordPolicyRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		String isActive = passwordPolicy.getIsActive();
		if ("ACT".equals(actType)) {
			if ("N".equals(isActive)) {
				passwordPolicy.setIsActive("Y");
				CommonUtils.updateAuditFields(passwordPolicy, passwordPolicyObj);
				passwordPolicy.setUpdateCountry(ipInfo.getCountry(passwordPolicyObj.getCreateIP()));
				passwordPolicy.setUpdateIP(ipInfo.getIpAddress(passwordPolicyObj.getCreateIP()));
				passwordPolicy.setUpdateLocation(ipInfo.getLocation(passwordPolicyObj.getCreateIP()));
				this.passwordPolicyRepository.save(passwordPolicy);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else if ("INACT".equals(actType)) {
			if ("Y".equals(isActive)) {
				passwordPolicy.setIsActive("N");
				CommonUtils.updateAuditFields(passwordPolicy, passwordPolicyObj);
				passwordPolicy.setUpdateCountry(ipInfo.getCountry(passwordPolicyObj.getCreateIP()));
				passwordPolicy.setUpdateIP(ipInfo.getIpAddress(passwordPolicyObj.getCreateIP()));
				passwordPolicy.setUpdateLocation(ipInfo.getLocation(passwordPolicyObj.getCreateIP()));
				this.passwordPolicyRepository.save(passwordPolicy);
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
			log.error("Error occurred : {}", msgConfig);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, msgConfig);
		}
	}

	@Override
	public Response createGeneralSetting(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		Map<String, Object> map = CommonUtils.getMap(object);
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("CREGENSET")
						.activityName("Create General Settings")
						.activityDescription("This api is used to create a general settings").build(),
				auditObject, "CRE");

		GeneralSettingDTO generalSettingDTO = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				GeneralSettingDTO.class);

		CommonUtils.createAuditFields(generalSettingDTO.getPasswordPolicy(), auditObject);
		CommonUtils.createAuditFields(generalSettingDTO.getUserSetting(), auditObject);
		CommonUtils.createAuditFields(generalSettingDTO.getSuperAdminSetting(), auditObject);

		List<BlockedSetting> blockedSettings = new ArrayList<>();
		for (BlockedSetting obj : generalSettingDTO.getBlockedSettings()) {
			blockedSettings.add((BlockedSetting) CommonUtils.createAuditFields(obj, auditObject).createNewInstance());

		}

		PasswordPolicy activePasswordPolicy = this.passwordPolicyRepository.findByIsActive("Y");
		if (activePasswordPolicy != null) {
			activePasswordPolicy.setIsActive("N");
			CommonUtils.moveCreateFieldsToUpdate(activePasswordPolicy, auditObject);
			this.passwordPolicyRepository.save(activePasswordPolicy);
		}

		UserSetting activeUserSetting = this.userSettingRepository.findByIsActive("Y");
		if (activeUserSetting != null) {
			activeUserSetting.setIsActive("N");
			CommonUtils.moveCreateFieldsToUpdate(activeUserSetting, auditObject);
			this.userSettingRepository.save(activeUserSetting);
		}

		SuperAdminSetting activeSuperAdminSetting = this.superAdminSettingRepository.findByIsActive("Y");
		if (activeSuperAdminSetting != null) {
			activeSuperAdminSetting.setIsActive("N");
			CommonUtils.moveCreateFieldsToUpdate(activeSuperAdminSetting, auditObject);
			this.superAdminSettingRepository.save(activeSuperAdminSetting);

		}

		List<BlockedSetting> activeBlockedSettings = this.blockedSettingRepository.findByIsActive("Y");
		for (BlockedSetting obj : activeBlockedSettings) {
			obj.setIsActive("N");
			CommonUtils.moveCreateFieldsToUpdate(obj, auditObject);
			this.blockedSettingRepository.save(obj);
		}

		this.passwordPolicyRepository.save(generalSettingDTO.getPasswordPolicy().createNewInstance());

		this.userSettingRepository.save(generalSettingDTO.getUserSetting().createNewInstance());

		this.superAdminSettingRepository.save(generalSettingDTO.getSuperAdminSetting().createNewInstance());

		this.blockedSettingRepository.saveAll(blockedSettings);

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "General Settings");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}

	@Override
	public Response getGeneralSettingEnquireData(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("GETGENSET")
						.activityName("Get general setting inquire data")
						.activityDescription("This api is used to get the general setting inquire data").build(),
				auditObject, "CRE");

		GeneralSettingDTO generalSettingDTO = new GeneralSettingDTO();
		generalSettingDTO.setPasswordPolicy(this.passwordPolicyRepository.findByIsActive("Y"));
		generalSettingDTO.setUserSetting(this.userSettingRepository.findByIsActive("Y"));
		generalSettingDTO.setSuperAdminSetting(this.superAdminSettingRepository.findByIsActive("Y"));
		generalSettingDTO.setBlockedSettings(this.blockedSettingRepository.findByIsActive("Y"));

		List<RestrictedPassword> fetchedData = this.restrictedPasswordRepository.findByParentRidIsNull();
		for (RestrictedPassword restrictedPassword : fetchedData) {

			Object[] fetchedNames = this.usersRepository.findNameByUserRid(restrictedPassword.getCreateUserId());
			String userName = "";

			if (fetchedNames != null && fetchedNames.length > 0) {
				Object[] innerArray = (Object[]) fetchedNames[0];
				if (innerArray != null) {
					if (innerArray[0] != null && !innerArray[0].toString().isBlank()) {
						userName += innerArray[0].toString() + " ";
					}
					if (innerArray[1] != null && !innerArray[1].toString().isBlank()) {
						userName += innerArray[1].toString() + " ";
					}
					if (innerArray[2] != null && !innerArray[2].toString().isBlank()) {
						userName += innerArray[2].toString();
					}
				}
			}

			String[] split = restrictedPassword.getFileName().split("\\.");
			String lastPart = split[split.length - 1];

			RestrictedPasswordEnquireDTO obj = new RestrictedPasswordEnquireDTO();
			obj.setCreatedUserRid(restrictedPassword.getCreateUserId());
			obj.setCreationTimeStamp(restrictedPassword.getCreateTimestamp());
			obj.setCreatedUserName(userName);
			obj.setFileName(restrictedPassword.getFileName());
			if (!CommonUtils.checkIfEmpty(lastPart)) {
				obj.setFileType(lastPart);
			}
			obj.setIsActive(restrictedPassword.getIsActive());

			generalSettingDTO.getRestrictedPasswordsInquireData().add(obj);
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
				"General setting inquire data");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), generalSettingDTO);
	}

	@Override
	@SneakyThrows
	public Response initiateUpdate(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

		List<EventDetails> eventDetails = new ArrayList<>();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						msgConfig.getId(), msgConfig.getDesc()));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("GENSETUPD").activityName("Initiate General Setting Update")
						.activityDescription("This api is used to initiate update general setting").build(),
				eventHeader, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);
		GeneralSettingDTO generalEnquireDTO = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				GeneralSettingDTO.class);

		PasswordPolicy activePasswordPolicy = this.passwordPolicyRepository.findByIsActive("Y");
		String oldPasswordPolicies = null;
		if (activePasswordPolicy != null) {
			oldPasswordPolicies = objectMapper.writeValueAsString(activePasswordPolicy);
		}
		String newPasswordPolicies = objectMapper.writeValueAsString(generalEnquireDTO.getPasswordPolicy());
		eventDetails.add(CommonUtils.prepareNoStatusEventDetailObject("Password Policies", oldPasswordPolicies,
				newPasswordPolicies, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent()));

		UserSetting activeUserSetting = this.userSettingRepository.findByIsActive("Y");
		String oldUserSetting = null;
		if (activeUserSetting != null) {
			oldUserSetting = objectMapper.writeValueAsString(activeUserSetting);
		}
		String newUserSetting = objectMapper.writeValueAsString(generalEnquireDTO.getUserSetting());
		eventDetails.add(CommonUtils.prepareNoStatusEventDetailObject("User Settings", oldUserSetting, newUserSetting,
				"Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent()));

		SuperAdminSetting activeSuperAdminSetting = this.superAdminSettingRepository.findByIsActive("Y");
		String oldSuperAdminSetting = null;
		if (activeSuperAdminSetting != null) {
			oldSuperAdminSetting = objectMapper.writeValueAsString(activeSuperAdminSetting);
		}
		String newSuperAdminSetting = objectMapper.writeValueAsString(generalEnquireDTO.getSuperAdminSetting());
		eventDetails.add(CommonUtils.prepareNoStatusEventDetailObject("Super Admin Settings", oldSuperAdminSetting,
				newSuperAdminSetting, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent()));

		List<BlockedSetting> activeBlockedSettings = this.blockedSettingRepository.findByIsActive("Y");
		Map<String, String> blockedParameters = new HashMap<>();
		activeBlockedSettings.stream()
				.forEach(each -> blockedParameters.put(each.getParameter(), each.getParameterType()));
		String oldBlockedSettingString = objectMapper.writeValueAsString(blockedParameters);

		List<BlockedSetting> newBlockedSettings = generalEnquireDTO.getBlockedSettings();
		Map<String, String> newBlockedParameters = new HashMap<>();
		newBlockedSettings.stream()
				.forEach(each -> newBlockedParameters.put(each.getParameter(), each.getParameterType()));
		String newBlockedParameterString = objectMapper.writeValueAsString(newBlockedParameters);
		eventDetails.add(CommonUtils.prepareNoStatusEventDetailObject("Blocked Settings", oldBlockedSettingString,
				newBlockedParameterString, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent()));

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		
		return CommonUtils.successResponse("Initiate update created successfully", 
				Map.of("eventHeader", eventHeader.getRidEventHeader(), "eventDetails", eventDetails));

	}

	@Override
	@SneakyThrows
	public Response completeUpdate(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("General Settings")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		boolean isFirst = true;
		String parentReference = null;
		for (EventDetails eventDetail : eventDetails) {
			if (eventDetail.getFieldName().equals("Password Policies")) {

				PasswordPolicy activePasswordPolicy = this.passwordPolicyRepository.findByIsActive("Y");
				if (activePasswordPolicy != null) {
					activePasswordPolicy.setIsActive("N");
					CommonUtils.moveCreateFieldsToUpdate(activePasswordPolicy, eventHeader);
					this.passwordPolicyRepository.save(activePasswordPolicy);
				}

				PasswordPolicy newPasswordPolicy = objectMapper.readValue(eventDetail.getFieldValueNew(),
						PasswordPolicy.class);
				newPasswordPolicy.setIsActive("Y");
				CommonUtils.createAuditFields(newPasswordPolicy, eventHeader);
				this.passwordPolicyRepository.save(newPasswordPolicy.createNewInstance());
			}

			if (eventDetail.getFieldName().equals("User Settings")) {
				UserSetting activeUserSetting = this.userSettingRepository.findByIsActive("Y");
				if (activeUserSetting != null) {
					activeUserSetting.setIsActive("N");
					CommonUtils.moveCreateFieldsToUpdate(activeUserSetting, eventHeader);
					this.userSettingRepository.save(activeUserSetting);
				}
				UserSetting newUserSetting = objectMapper.readValue(eventDetail.getFieldValueNew(), UserSetting.class);
				newUserSetting.setIsActive("Y");
				CommonUtils.createAuditFields(newUserSetting, eventHeader);
				this.userSettingRepository.save(newUserSetting.createNewInstance());
			}

			if (eventDetail.getFieldName().equals("Super Admin Settings")) {
				SuperAdminSetting activeSuperAdminSetting = this.superAdminSettingRepository.findByIsActive("Y");
				if (activeSuperAdminSetting != null) {
					activeSuperAdminSetting.setIsActive("N");
					CommonUtils.moveCreateFieldsToUpdate(activeSuperAdminSetting, eventHeader);
					this.superAdminSettingRepository.save(activeSuperAdminSetting);
				}
				SuperAdminSetting newSuperAdminSetting = objectMapper.readValue(eventDetail.getFieldValueNew(),
						SuperAdminSetting.class);
				newSuperAdminSetting.setIsActive("Y");
				CommonUtils.createAuditFields(newSuperAdminSetting, eventHeader);
				this.superAdminSettingRepository.save(newSuperAdminSetting.createNewInstance());
			}

			if (eventDetail.getFieldName().equals("Blocked Settings")) {
				List<BlockedSetting> activeBlockedSettings = this.blockedSettingRepository.findByIsActive("Y");
				for (BlockedSetting obj : activeBlockedSettings) {
					obj.setIsActive("N");
					CommonUtils.moveCreateFieldsToUpdate(obj, eventHeader);
					this.blockedSettingRepository.save(obj);
				}

				TypeReference<Map<String, String>> typeReference = new TypeReference<Map<String, String>>() {
				};

				Map<String, String> newBlockedSettingsMap = objectMapper.readValue(eventDetail.getFieldValueNew(),
						typeReference);
				for (Map.Entry<String, String> blockedSetting : newBlockedSettingsMap.entrySet()) {
					BlockedSetting obj = new BlockedSetting();
					obj.setParameter(blockedSetting.getKey());
					obj.setParameterType(blockedSetting.getValue());
					obj.setIsActive("Y");
					CommonUtils.createAuditFields(obj, eventHeader);
					this.blockedSettingRepository.save(obj.createNewInstance());
				}
			}

			if (eventDetail.getFieldName().equals("Restricted Passwords")) {
				if (isFirst) {
					List<RestrictedPassword> activePasswords = this.restrictedPasswordRepository.findByIsActive("Y");
					for (RestrictedPassword restrictedPassword : activePasswords) {
						restrictedPassword.setIsActive("N");
						CommonUtils.moveCreateFieldsToUpdate(restrictedPassword, eventHeader);
						this.restrictedPasswordRepository.save(restrictedPassword);

					}
				}

				String[] split = eventDetail.getFieldValueOld().split(",");
				RestrictedPassword obj = new RestrictedPassword();
				obj.setRestrictedKeywordList(eventDetail.getFieldValueNew());
				obj.setIsActive("Y");
				CommonUtils.createAuditFields(obj, eventHeader);
				RestrictedPassword restrictedPassword = obj.createNewInstance();
				restrictedPassword.setFileName(split[1]);

				if (isFirst) {
					parentReference = restrictedPassword.getRestrictedPasswordRid();
				}
				restrictedPassword.setParentRid(parentReference);
				isFirst = false;
				restrictedPassword.setSequenceNumber(Integer.parseInt(split[0]));
				this.restrictedPasswordRepository.save(restrictedPassword.createNewInstance());

			}

		}

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);

		return CommonUtils.successResponse("Updated successfully", null);
	}

	@Override
	@SneakyThrows
	public Response compareObjects(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("COMPGENSET").activityName("Compare General Setting Summary")
						.activityDescription("This api is used to get the edit summary of general settings").build(),
				audit, "CRE");
		map.put("teamRid", eventHeader.getBusinessObjectRid());
		Object oldGeneralSettingInquireDTO = this.getGeneralSettingEnquireData(CommonUtils.getObjectFromMap(map))
				.getContent().get(0);
		
		
		RestrictedPassword fetchedData = this.restrictedPasswordRepository.findByIsActiveAndParentRidIsNull("Y");

			String[] split = fetchedData.getFileName().split("\\.");
			String lastPart = split[split.length - 1];

			RestrictedPasswordEnquireDTO obj1 = new RestrictedPasswordEnquireDTO();
			obj1.setFileName(fetchedData.getFileName());
			if (!CommonUtils.checkIfEmpty(lastPart)) {
				obj1.setFileType(lastPart);
			}
			obj1.setIsActive(fetchedData.getIsActive());
			GeneralSettingDTO object2 = CommonUtils.extractObject(oldGeneralSettingInquireDTO, GeneralSettingDTO.class);
			object2.getRestrictedPasswordsInquireData().remove(0);
			object2.getRestrictedPasswordsInquireData().add(obj1);
			
		result.put("old", object2);

		GeneralSettingDTO newGeneralSettingInquireDTO = new GeneralSettingDTO();
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		for (EventDetails eventDetail : eventDetails) {
			if (eventDetail.getFieldName().equals("Password Policies")) {
				newGeneralSettingInquireDTO.setPasswordPolicy(
						objectMapper.readValue(eventDetail.getFieldValueNew(), PasswordPolicy.class));
			}

			if (eventDetail.getFieldName().equals("User Settings")) {

				newGeneralSettingInquireDTO
						.setUserSetting(objectMapper.readValue(eventDetail.getFieldValueNew(), UserSetting.class));
			}

			if (eventDetail.getFieldName().equals("Super Admin Settings")) {
				newGeneralSettingInquireDTO.setSuperAdminSetting(
						objectMapper.readValue(eventDetail.getFieldValueNew(), SuperAdminSetting.class));
			}

			if (eventDetail.getFieldName().equals("Blocked Settings")) {

				List<BlockedSetting> blockedSettings = new ArrayList<>();

				TypeReference<Map<String, String>> typeReference = new TypeReference<Map<String, String>>() {
				};

				Map<String, String> newBlockedSettingsMap = objectMapper.readValue(eventDetail.getFieldValueNew(),
						typeReference);
				for (Map.Entry<String, String> blockedSetting : newBlockedSettingsMap.entrySet()) {
					BlockedSetting obj = new BlockedSetting();
					obj.setParameter(blockedSetting.getKey());
					obj.setParameterType(blockedSetting.getValue());
					blockedSettings.add(obj);
				}
				newGeneralSettingInquireDTO.setBlockedSettings(blockedSettings);
			}
			
			if (eventDetail.getFieldName().equals("Restricted Passwords")) {
				RestrictedPasswordEnquireDTO obj3 = new RestrictedPasswordEnquireDTO();

				String[] split1 = eventDetail.getFieldValueOld().split(",");

				String[] split2 = split1[1].toString().split("\\.");
				String fileType = split2[split2.length - 1];
				if (!CommonUtils.checkIfEmpty(fileType)) {
					obj3.setFileType(fileType);
				}
				obj3.setFileName(split1[1]);
				newGeneralSettingInquireDTO.getRestrictedPasswordsInquireData().add(obj3);

			}

		}

		result.put("new", newGeneralSettingInquireDTO);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);
	}

}
