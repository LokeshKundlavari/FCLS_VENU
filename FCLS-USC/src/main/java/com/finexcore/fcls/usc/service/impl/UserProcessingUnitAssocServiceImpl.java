
//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 02-Jan-2024																// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.UserProcessingUnitAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.UserProcessingUnitAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserProcessingUnitAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserProcessingUnitAssocServiceImpl implements UserProcessingUnitAssocService{
	
	private final UsersRepository usersRepository;
	private final UserProcessingUnitAssocRepository userProcessingUnitAssocRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@Override
	public Response createUserPorcessingUnitAssociation(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userProcessingUnitAssoc = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		
		if (userProcessingUnitAssoc instanceof List<?>) {
			List<UserProcessingUnitAssoc> userProcessingUnitAssocResp = new ArrayList<UserProcessingUnitAssoc>();
			for (Object userProcessingUnitAssocItem : (List<?>) userProcessingUnitAssoc) {
				UserProcessingUnitAssoc extractUserProcessingUnitAssocObj = CommonUtils.extractObject(userProcessingUnitAssocItem, UserProcessingUnitAssoc.class);
				extractUserProcessingUnitAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRPROCUNT")
									.activityName("Create User Department Association").activityDescription("To create user department association").build(), extractUserProcessingUnitAssocObj, "CRE");
					counter++;
				}
				UserProcessingUnitAssoc createUserProcessingUnitAssoc1 = createUserProcessingUnitAssocBusinessLogic(extractUserProcessingUnitAssocObj);
				userProcessingUnitAssocResp.add(createUserProcessingUnitAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"User-Processing Unit association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userProcessingUnitAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
	}

	private UserProcessingUnitAssoc createUserProcessingUnitAssocBusinessLogic(UserProcessingUnitAssoc userProcessingUnitAssoc) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.usersRepository.findById(userProcessingUnitAssoc.getUserRid().getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", msgConfig.getId(),
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
		ProcessingUnit processingUnit = this.processingUnitRepository
				.findById(userProcessingUnitAssoc.getProcessingUnitRid().getProcessingUnitRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", msgConfig1.getId(),
						msgConfig1.getDesc()));
		UserProcessingUnitAssoc fetchedData = this.userProcessingUnitAssocRepository
				.findByUserRidAndProcessingUnitRid(user, processingUnit);

		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "User", "processing");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", msgConfig2.getId(),
					msgConfig2.getDesc());
		}
		if("Y".equals(userProcessingUnitAssoc.getIsMainProcessingUnit())) {
			UserProcessingUnitAssoc mainProcessingUnit = this.userProcessingUnitAssocRepository.findByUserRidAndIsMainProcessingUnit(user, "Y");
			if(mainProcessingUnit!=null) {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_39, "user", "processing unit");
				throw new CustomException(msgConfig2.getMsgType(), "Conflict Exception", msgConfig2.getId(),
						msgConfig2.getDesc());
			}
		}
		userProcessingUnitAssoc.setCreateCountry(ipInfo.getCountry(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setCreateIP(ipInfo.getIpAddress(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setCreateLocation(ipInfo.getLocation(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setUpdateCountry(ipInfo.getCountry(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setUpdateIP(ipInfo.getIpAddress(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setUpdateLocation(ipInfo.getLocation(userProcessingUnitAssoc.getCreateIP()));
		userProcessingUnitAssoc.setIsMainProcessingUnit(CommonUtils.defaultIfEmpty(userProcessingUnitAssoc.getIsMainProcessingUnit(), "N"));
		UserProcessingUnitAssoc savedData = this.userProcessingUnitAssocRepository
				.save(userProcessingUnitAssoc.createNewInstance());
		return (savedData);
	}
	
	@Override
	public Response getProcessingUnitsBasedOnUserRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserProcessingUnitAssoc extractUserProcessingUnitAssocObj = CommonUtils.extractObject(object, UserProcessingUnitAssoc.class);
		extractUserProcessingUnitAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETPROCUNTONUSR")
			.activityName("Get Processing Unit by User RID").activityDescription("To get processing unit by user's RID").build(),extractUserProcessingUnitAssocObj,"CRE");
		
		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		
		Set<ProcessingUnit> processingUnits = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			UsersEntity user = this.usersRepository.findById(userRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
					"No Resource Found Exception",msgConfig.getId(), msgConfig.getDesc()));
			
			List<UserProcessingUnitAssoc> fetchedAssociations = this.userProcessingUnitAssocRepository
					.findByUserRid(user);
			
			if (fetchedAssociations.size() > 0) {
				for (UserProcessingUnitAssoc userProcessingUnitAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
					ProcessingUnit processingUnit = this.processingUnitRepository
							.findById(userProcessingUnitAssoc.getProcessingUnitRid().getProcessingUnitRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", msgConfig1.getId(),
									msgConfig1.getDesc()));
					
					if ("ALL".equals(userRids.getFilterType())) {
						processingUnits.add(processingUnit);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
						if ("N".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType()).msgCodeId(msgConfig2.getId())
								.msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<ProcessingUnit> processingUnitList = new ArrayList<>(processingUnits);
		if (processingUnitList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Processing Units");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		}
		else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "List of Processing Units");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), processingUnitList);
		}
		
	}

	@Override
	public Response getUsersBasedOnProcessingUnitRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO processingUnitRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserProcessingUnitAssoc extractUserProcessingUnitAssocObj = CommonUtils.extractObject(object, UserProcessingUnitAssoc.class);
		extractUserProcessingUnitAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETUSRONPROCUNT")
			.activityName("Get User by Processing Unit RID").activityDescription("To get user by processing unit RID").build(),extractUserProcessingUnitAssocObj,"CRE");
		
		
		if (processingUnitRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String processingUnitRid : processingUnitRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
			ProcessingUnit processingUnit = this.processingUnitRepository
					.findById(processingUnitRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", msgConfig.getId(),
							msgConfig.getDesc()));
			
			List<UserProcessingUnitAssoc> fetchedAssociations = this.userProcessingUnitAssocRepository
					.findByProcessingUnitRid(processingUnit);
			
			if (fetchedAssociations.size() > 0) {
				for (UserProcessingUnitAssoc userProcessingUnitAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
					UsersEntity user = this.usersRepository
							.findById(userProcessingUnitAssoc.getUserRid().getUserRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", msgConfig1.getId(), msgConfig1.getDesc()));
					
					if ("ALL".equals(processingUnitRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(processingUnitRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(processingUnitRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType()).msgCodeId(msgConfig2.getId())
								.msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<UsersEntity> userList = new ArrayList<>(users);
		if (userList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		}
		else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "List of Users");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), userList);
		}
		
	}

	@Override
	public Response deleteUserPorcessingUnitAssociation(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userPorcessingUnitAssociation = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserProcessingUnitAssoc userProcessingUnitAssocObj = CommonUtils.extractObject(object, UserProcessingUnitAssoc.class);
		userProcessingUnitAssocObj.setUpdateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("DLTUSRPROCUNT")
				.activityName("Delete User Processing Unit Association").activityDescription("To delete user processing unit association based on its RID").build(),userProcessingUnitAssocObj,"UPD");
		
		if (userPorcessingUnitAssociation.getRids().isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType()).msgCodeId(msgConfig2.getId())
					.msgDisplay(msgConfig2.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.userProcessingUnitAssocRepository.deleteAllById(userPorcessingUnitAssociation.getRids());
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "User-Processing Unit associations have been deleted");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponse(msgConfig2.getDesc(), null);
	}

	@Override
	public Response markMainNotMainUserProcessingUnitAssoc(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String userProcessingUnitAssocRid = (String) map.get("userProcessingUnitAssocRid");
		UserProcessingUnitAssoc userProcessingUnitAssocObj = CommonUtils.extractObject(object, UserProcessingUnitAssoc.class);
		userProcessingUnitAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSRPROCUNT")
				.activityName("Mark as User main Processing Unit").activityDescription("To mark as user main processing unit").build(),
				userProcessingUnitAssocObj, "UPD");
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User-Processing Unit Association");
		UserProcessingUnitAssoc userProcessingUnitAssoc = this.userProcessingUnitAssocRepository
				.findById(userProcessingUnitAssocRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc()));
		UserProcessingUnitAssoc mainProcessingUnit = this.userProcessingUnitAssocRepository.findByUserRidAndIsMainProcessingUnit(userProcessingUnitAssoc.getUserRid(), "Y");
		if(mainProcessingUnit!=null) {
			mainProcessingUnit.setIsMainProcessingUnit("N");
			this.userProcessingUnitAssocRepository.save(mainProcessingUnit);
		}
		userProcessingUnitAssoc.setIsMainProcessingUnit("Y");
		CommonUtils.updateAuditFields(userProcessingUnitAssoc, userProcessingUnitAssocObj);
		this.userProcessingUnitAssocRepository.save(userProcessingUnitAssoc);
	MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked Main");
		log.info(msgConfig1.getDesc());

				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}

}
