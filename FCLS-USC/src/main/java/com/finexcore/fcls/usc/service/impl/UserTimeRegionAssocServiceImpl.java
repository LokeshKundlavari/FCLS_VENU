//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTimeRegionAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.UserTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserTimeRegionAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserTimeRegionAssocServiceImpl implements UserTimeRegionAssocService {

	private final UsersRepository usersRepository;
	private final UserTimeRegionAssocRepository userTimeRegionAssocRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createUserTimeRegionAssociations(Object object) {
		
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userTimeRegionAssoc = map.get(Constants.DATA_ENTITY);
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
		
		if (userTimeRegionAssoc instanceof List<?>) {
			List<UserTimeRegionAssoc> userTimeRegionAssocResp = new ArrayList<UserTimeRegionAssoc>();
			for (Object userTimeRegionAssocItem : (List<?>) userTimeRegionAssoc) {
				UserTimeRegionAssoc extractUserTimeRegionAssocObj = CommonUtils.extractObject(userTimeRegionAssocItem, UserTimeRegionAssoc.class);
				extractUserTimeRegionAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRTIMRGN")
									.activityName("Create User Time Region Association").activityDescription("To create user time region association").build(), extractUserTimeRegionAssocObj, "CRE");
					counter++;
				}
				UserTimeRegionAssoc createUserTimeRegionAssoc1 = createUserTimeRegionAssocBusinessLogic(extractUserTimeRegionAssocObj);
				userTimeRegionAssocResp.add(createUserTimeRegionAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"User Time Region association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userTimeRegionAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
	}

	private UserTimeRegionAssoc createUserTimeRegionAssocBusinessLogic(UserTimeRegionAssoc userTimeRegionAssoc) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.usersRepository.findById(userTimeRegionAssoc.getUserRid().getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		TimeRegion timeRegion = this.timeRegionRepository
				.findById(userTimeRegionAssoc.getTimeRegionRid().getTimeRegionRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		UserTimeRegionAssoc fetchedData = this.userTimeRegionAssocRepository.findByUserRidAndTimeRegionRid(user,
				timeRegion);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "user",
					"time region");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}

		if ("Y".equals(userTimeRegionAssoc.getIsMainTimeRegion())) {
			UserTimeRegionAssoc mainTimeRegionData = this.userTimeRegionAssocRepository
					.findByUserRidAndIsMainTimeRegion(user, "Y");
			if (mainTimeRegionData != null) {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39, "user",
						"time region");
				throw new CustomException(msgConfig2.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39, msgConfig2.getDesc());
			}
		}
		userTimeRegionAssoc.setIsMainTimeRegion(CommonUtils.defaultIfEmpty(userTimeRegionAssoc.getIsMainTimeRegion(), "N"));
		userTimeRegionAssoc.setCreateCountry(ipInfo.getCountry(userTimeRegionAssoc.getCreateIP()));
		userTimeRegionAssoc.setCreateIP(ipInfo.getIpAddress(userTimeRegionAssoc.getCreateIP()));
		userTimeRegionAssoc.setCreateLocation(ipInfo.getLocation(userTimeRegionAssoc.getCreateIP()));
		userTimeRegionAssoc.setUpdateCountry(ipInfo.getCountry(userTimeRegionAssoc.getCreateIP()));
		userTimeRegionAssoc.setUpdateIP(ipInfo.getIpAddress(userTimeRegionAssoc.getCreateIP()));
		userTimeRegionAssoc.setUpdateLocation(ipInfo.getLocation(userTimeRegionAssoc.getCreateIP()));
		return this.userTimeRegionAssocRepository
				.save(userTimeRegionAssoc.createNewInstance());
	}
	
	@SneakyThrows
	@Override
	public Response markAsUserMainTimeRegion(Object object) {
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
		String userTimeRegionRid = (String) map.get("userTimeRegionRid");
		UserTimeRegionAssoc userTimeRegionAssocObj = CommonUtils.extractObject(object, UserTimeRegionAssoc.class);
		userTimeRegionAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSRTIMRGN")
				.activityName("Mark as User main Time Region").activityDescription("To mark as user main time region").build(),
				userTimeRegionAssocObj, "UPD");
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"User-Time Region Association");
		UserTimeRegionAssoc userTimeRegionAssoc = this.userTimeRegionAssocRepository.findById(userTimeRegionRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		UserTimeRegionAssoc mainAssociation = this.userTimeRegionAssocRepository
				.findByUserRidAndIsMainTimeRegion(userTimeRegionAssoc.getUserRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainTimeRegion("N");
			this.userTimeRegionAssocRepository.save(mainAssociation);
		}
		userTimeRegionAssoc.setIsMainTimeRegion("Y");
		userTimeRegionAssoc.setUpdateCountry(ipInfo.getCountry(userTimeRegionAssocObj.getCreateIP()));
		userTimeRegionAssoc.setUpdateIP(ipInfo.getIpAddress(userTimeRegionAssocObj.getCreateIP()));
		userTimeRegionAssoc.setUpdateLocation(ipInfo.getLocation(userTimeRegionAssocObj.getCreateIP()));
		this.userTimeRegionAssocRepository.save(userTimeRegionAssoc);
		CommonUtils.updateAuditFields(userTimeRegionAssoc, userTimeRegionAssocObj);
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}



	@SneakyThrows
	@Override
	public Response getTimeRegionsBasedOnUserRids(Object object) {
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
		UserTimeRegionAssoc extractUserTimeRegionAssocObj = CommonUtils.extractObject(object, UserTimeRegionAssoc.class);
		extractUserTimeRegionAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETTIMRGNONUSR")
			.activityName("Get Time Region by User RID").activityDescription("To get time region by user's RID").build(),extractUserTimeRegionAssocObj,"CRE");
		
		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<TimeRegion> timeRegions = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			UsersEntity user = this.usersRepository.findById(userRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
					"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<UserTimeRegionAssoc> fetchedAssociations = this.userTimeRegionAssocRepository.findByUserRid(user);
			if (fetchedAssociations.size() > 0) {
				for (UserTimeRegionAssoc userTimeRegionAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"Time Region");
					TimeRegion timeRegion = this.timeRegionRepository
							.findById(userTimeRegionAssoc.getTimeRegionRid().getTimeRegionRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					if ("ALL".equals(userRids.getFilterType())) {
						timeRegions.add(timeRegion);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(timeRegion.getIsActive())) {
							timeRegions.add(timeRegion);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
						if ("N".equals(timeRegion.getIsActive())) {
							timeRegions.add(timeRegion);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}

				}
			}

		}
		List<TimeRegion> timeRegionsList = new ArrayList<>(timeRegions);
		if (timeRegionsList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Time Regions");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Time Regions");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), timeRegionsList);
		}

	}

	@SneakyThrows
	@Override
	public Response getUsersBasedOnTimeRegionRids(Object object) {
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
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserTimeRegionAssoc extractUserTimeRegionAssocObj = CommonUtils.extractObject(object, UserTimeRegionAssoc.class);
		extractUserTimeRegionAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETUSRONTIMRGN")
			.activityName("Get User by Time Region RID").activityDescription("To get user by time region RID").build(),extractUserTimeRegionAssocObj,"CRE");
		
		if (timeRegionRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String timeRegionRid : timeRegionRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
			TimeRegion timeRegion = this.timeRegionRepository.findById(timeRegionRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
							msgConfig.getDesc()));
			List<UserTimeRegionAssoc> fetchedAssociations = this.userTimeRegionAssocRepository
					.findByTimeRegionRid(timeRegion);
			if (fetchedAssociations.size() > 0) {
				for (UserTimeRegionAssoc userTimeRegionAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
					UsersEntity user = this.usersRepository.findById(userTimeRegionAssoc.getUserRid().getUserRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(timeRegionRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(timeRegionRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(timeRegionRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<UsersEntity> usersList = new ArrayList<>(users);
		if (usersList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "user");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), usersList);
		}

	}

	@SneakyThrows
	@Override
	public Response deleteUserTimeRegionAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userTimeRegionAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserTimeRegionAssoc userTimeRegionAssocObj = CommonUtils.extractObject(object, UserTimeRegionAssoc.class);
		userTimeRegionAssocObj.setUpdateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("DLTUSRTIMRGN")
				.activityName("Delete User Time Region Association").activityDescription("To delete user time region association based on its RID").build(),userTimeRegionAssocObj,"UPD");
		
		if (userTimeRegionAssocs.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

		}
		this.userTimeRegionAssocRepository.deleteAllById(userTimeRegionAssocs.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted Records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);

	}

}
