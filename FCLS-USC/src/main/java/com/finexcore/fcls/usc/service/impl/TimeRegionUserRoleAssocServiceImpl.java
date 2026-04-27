//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TimeRegionUserRoleAssocServiceImpl		  //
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.TimeRegionUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.TimeRegionUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TimeRegionUserRoleAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TimeRegionUserRoleAssocServiceImpl implements TimeRegionUserRoleAssocService {

	private final TimeRegionUserRoleAssocRepository timeRegionUserRoleAssocRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final UserRoleRepository userRoleRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createTimeRegionUserRoleAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object timeRegionUserRoleAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TimeRegionUserRoleAssoc> timeRegionUserAssocList = new ArrayList<TimeRegionUserRoleAssoc>();
		
		if (timeRegionUserRoleAssoc instanceof List<?>) {
			for (Object timeRegionUserAssocItem : (List<?>) timeRegionUserRoleAssoc) {
				TimeRegionUserRoleAssoc timeRegionUserRoleAssocObj = CommonUtils.extractObject(timeRegionUserAssocItem,
						TimeRegionUserRoleAssoc.class);
				timeRegionUserRoleAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("CRETIMRGNUSROL")
									.activityName("Create Time Region User Role Association").activityDescription("To create time region user role association").build(),timeRegionUserRoleAssocObj,"CRE");
					counter++;
				}
				TimeRegionUserRoleAssoc timeRegionUserRoleAssoc1 = createTimeRegionUserRoleAssociationsBusinessLogic(timeRegionUserRoleAssocObj);
				
				timeRegionUserAssocList.add(timeRegionUserRoleAssoc1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Time Region - User Role association");
				log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), timeRegionUserAssocList);
	}

	private TimeRegionUserRoleAssoc createTimeRegionUserRoleAssociationsBusinessLogic(TimeRegionUserRoleAssoc timeRegionUserRoleAssoc) {

		TimeRegion timeRegion = this
				.findTimeRegionByRid(timeRegionUserRoleAssoc.getTimeRegionRid().getTimeRegionRid());
		UserRole userRole = this.findUserRoleByRid(timeRegionUserRoleAssoc.getUserRoleRid().getUserRoleRid());
		TimeRegionUserRoleAssoc fetchedData = this.timeRegionUserRoleAssocRepository
				.findByTimeRegionRidAndUserRoleRid(timeRegion, userRole);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "time region",
					"userrole");
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig.getDesc());
		}
		timeRegionUserRoleAssoc.setCreateCountry(ipInfo.getCountry(timeRegionUserRoleAssoc.getCreateIP()));
		timeRegionUserRoleAssoc.setCreateIP(ipInfo.getIpAddress(timeRegionUserRoleAssoc.getCreateIP()));
		timeRegionUserRoleAssoc.setCreateLocation(ipInfo.getLocation(timeRegionUserRoleAssoc.getCreateIP()));
		timeRegionUserRoleAssoc.setUpdateCountry(ipInfo.getCountry(timeRegionUserRoleAssoc.getCreateIP()));
		timeRegionUserRoleAssoc.setUpdateIP(ipInfo.getIpAddress(timeRegionUserRoleAssoc.getCreateIP()));
		timeRegionUserRoleAssoc.setUpdateLocation(ipInfo.getLocation(timeRegionUserRoleAssoc.getCreateIP()));
		TimeRegionUserRoleAssoc savedData = this.timeRegionUserRoleAssocRepository
				.save(timeRegionUserRoleAssoc.createNewInstance());
		return (savedData);

	}
	
	@SneakyThrows
	@Override
	public Response getTimeRegionsBasedOnUserRoleRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userRoleRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TimeRegionUserRoleAssoc extractTimeRegionUserRoleAssocObj = CommonUtils.extractObject(object, TimeRegionUserRoleAssoc.class);
		extractTimeRegionUserRoleAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETTIMONUSROL")
			.activityName("Get Time Region based on User Role RID").activityDescription("To get time region based on user role RID").build(),extractTimeRegionUserRoleAssocObj,"CRE");
		
		if (userRoleRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

		}
		Set<TimeRegion> timeRegions = new HashSet<>();
		for (String userRoleId : userRoleRids.getRids()) {
			UserRole userRole = this.findUserRoleByRid(userRoleId);
			List<TimeRegionUserRoleAssoc> fetchedData = this.timeRegionUserRoleAssocRepository
					.findByUserRoleRid(userRole);
			if (fetchedData.size() > 0) {
				for (TimeRegionUserRoleAssoc timeRegionUserRoleAssoc : fetchedData) {
					TimeRegion timeRegion = this
							.findTimeRegionByRid(timeRegionUserRoleAssoc.getTimeRegionRid().getTimeRegionRid());

					if ("ALL".equals(userRoleRids.getFilterType())) {
						timeRegions.add(timeRegion);
					} else if ("ACT".equals(userRoleRids.getFilterType())) {
						if ("Y".equals(timeRegion.getIsActive())) {
							timeRegions.add(timeRegion);
						}
					} else if ("INACT".equals(userRoleRids.getFilterType())) {
						if ("N".equals(timeRegion.getIsActive())) {
							timeRegions.add(timeRegion);
						}
					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<TimeRegion> timeRegionList = new ArrayList<>(timeRegions);
		if (timeRegionList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Time Region");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Time Regions");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), timeRegionList);
		}

	}

	@SneakyThrows
	@Override
	public Response getUserRolesBasedOnTimeRegionRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO timeRegionRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TimeRegionUserRoleAssoc extractTimeRegionUserRoleObj = CommonUtils.extractObject(object, TimeRegionUserRoleAssoc.class);
		extractTimeRegionUserRoleObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETUSROLONTIM")
			.activityName("Get User Role based on Time Region RID").activityDescription("To get user role based on time region RID").build(),extractTimeRegionUserRoleObj,"CRE");
		
		if (timeRegionRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UserRole> userRoles = new HashSet<>();
		for (String timeRegionRid : timeRegionRids.getRids()) {
			TimeRegion timeRegion = this.findTimeRegionByRid(timeRegionRid);
			List<TimeRegionUserRoleAssoc> fetchedData = this.timeRegionUserRoleAssocRepository
					.findByTimeRegionRid(timeRegion);
			if (fetchedData.size() > 0) {
				for (TimeRegionUserRoleAssoc timeRegionUserRoleAssoc : fetchedData) {
					UserRole userRole = this
							.findUserRoleByRid(timeRegionUserRoleAssoc.getUserRoleRid().getUserRoleRid());

					if ("ALL".equals(timeRegionRids.getFilterType())) {
						userRoles.add(userRole);
					} else if ("ACT".equals(timeRegionRids.getFilterType())) {
						if ("Y".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else if ("INACT".equals(timeRegionRids.getFilterType())) {
						if ("N".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");

						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}

		List<UserRole> userRolesList = new ArrayList<>(userRoles);
		if (userRolesList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User Role");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User Roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userRolesList);
		}

	}

	@SneakyThrows
	@Override
	public Response deleteTimeRegionUserRoleAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO timeRegionUserRoleAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		TimeRegionUserRoleAssoc extractTimeRegionUserRoleObj = CommonUtils.extractObject(object,
				TimeRegionUserRoleAssoc.class);
		extractTimeRegionUserRoleObj.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("DLTTIMUSROL")
					.activityName("Delete Time Region User Role Association").activityDescription("To delete time region user role associations based on its RID").build(),extractTimeRegionUserRoleObj,"UPD");
	
		if (timeRegionUserRoleAssocs.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.timeRegionUserRoleAssocRepository.deleteAllById(timeRegionUserRoleAssocs.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted Records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	private TimeRegion findTimeRegionByRid(String timeRegionRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		return this.timeRegionRepository.findById(timeRegionRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private UserRole findUserRoleByRid(String userRoleRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
		return this.userRoleRepository.findById(userRoleRid).orElseThrow(
				() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private TimeRegionUserRoleAssoc findTimeRegionUserRoleByRid(String timeRegionUserRoleRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region-User Role");
		return this.timeRegionUserRoleAssocRepository.findById(timeRegionUserRoleRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
	}

}
