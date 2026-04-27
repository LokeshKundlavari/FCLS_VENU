//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserSubdepartmentAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.UserSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.UserSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserSubdepartmentAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSubdepartmentAssocServiceImpl implements UserSubdepartmentAssocService {

	private final UserSubdepartmentAssocRepository userSubdepartmentAssocRepository;
	private final UsersRepository usersRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createUserSubdepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userSubdepartmentAssoc = map.get(Constants.DATA_ENTITY);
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
		
		if (userSubdepartmentAssoc instanceof List<?>) {
			List<UserSubdepartmentAssoc> userSubdepartmentAssocResp = new ArrayList<UserSubdepartmentAssoc>();
			for (Object userSubdepartmentAssocItem : (List<?>) userSubdepartmentAssoc) {
				UserSubdepartmentAssoc extractUserSubdepartmentAssocObj = CommonUtils.extractObject(userSubdepartmentAssocItem, UserSubdepartmentAssoc.class);
				extractUserSubdepartmentAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRSDEPT")
									.activityName("Create User Subdepartment Association").activityDescription("To create user subdepartment association").build(), extractUserSubdepartmentAssocObj, "CRE");
					counter++;
				}
				UserSubdepartmentAssoc createUserSubdepartmentAssoc1 = createUserSubdepartmentAssocBusinessLogic(extractUserSubdepartmentAssocObj);
				userSubdepartmentAssocResp.add(createUserSubdepartmentAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"User Subdepartment association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userSubdepartmentAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
	}
	
	private UserSubdepartmentAssoc createUserSubdepartmentAssocBusinessLogic(UserSubdepartmentAssoc userSubdepartmentAssoc) {
		UsersEntity user = this.findUserByRid(userSubdepartmentAssoc.getUserRid().getUserRid());
		SubDepartment subDepartment = this
				.findSubDepartmentByRid(userSubdepartmentAssoc.getSubDepartmentRid().getSubDepartmentRid());
		UserSubdepartmentAssoc fetchedData = this.userSubdepartmentAssocRepository
				.findByUserRidAndSubDepartmentRid(user, subDepartment);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "user",
					"subdepartment");
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig.getDesc());
		}
		if ("Y".equals(userSubdepartmentAssoc.getIsMainSubDepartment())) {
			UserSubdepartmentAssoc mainAssociation = this.userSubdepartmentAssocRepository
					.findByUserRidAndIsMainSubDepartment(user, "Y");
			if (mainAssociation != null) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_38, "user",
						"subdepartment");
				throw new CustomException(msgConfig.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_38, msgConfig.getDesc());
			}
		}

		userSubdepartmentAssoc.setIsMainSubDepartment(CommonUtils.defaultIfEmpty(userSubdepartmentAssoc.getIsMainSubDepartment(), "N"));
		userSubdepartmentAssoc.setCreateCountry(ipInfo.getCountry(userSubdepartmentAssoc.getCreateIP()));
		userSubdepartmentAssoc.setCreateIP(ipInfo.getIpAddress(userSubdepartmentAssoc.getCreateIP()));
		userSubdepartmentAssoc.setCreateLocation(ipInfo.getLocation(userSubdepartmentAssoc.getCreateIP()));
		userSubdepartmentAssoc.setUpdateCountry(ipInfo.getCountry(userSubdepartmentAssoc.getCreateIP()));
		userSubdepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(userSubdepartmentAssoc.getCreateIP()));
		userSubdepartmentAssoc.setUpdateLocation(ipInfo.getLocation(userSubdepartmentAssoc.getCreateIP()));
		return this.userSubdepartmentAssocRepository
				.save(userSubdepartmentAssoc.createNewInstance());
	}

	@Override
	public Response markAsUserMainSubdepartment(Object object) {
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
		String userSubdepartmentRid = (String) map.get("userSubdepartmentRid");
		UserSubdepartmentAssoc userSubdepartmentAssocObj = CommonUtils.extractObject(object, UserSubdepartmentAssoc.class);
		userSubdepartmentAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSRSDEPT")
				.activityName("Mark as User main Subdepartment").activityDescription("To mark as user main subdepartment").build(),
				userSubdepartmentAssocObj, "UPD");
		
		UserSubdepartmentAssoc userSubDepartment = this.findUserSubDepartmentByRid(userSubdepartmentRid);
		UserSubdepartmentAssoc mainAssociation = this.userSubdepartmentAssocRepository
				.findByUserRidAndIsMainSubDepartment(userSubDepartment.getUserRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainSubDepartment("N");
			this.userSubdepartmentAssocRepository.save(mainAssociation);
		}
		userSubDepartment.setIsMainSubDepartment("Y");
		userSubDepartment.setUpdateCountry(ipInfo.getCountry(userSubdepartmentAssocObj.getCreateIP()));
		userSubDepartment.setUpdateIP(ipInfo.getIpAddress(userSubdepartmentAssocObj.getCreateIP()));
		userSubDepartment.setUpdateLocation(ipInfo.getLocation(userSubdepartmentAssocObj.getCreateIP()));
		this.userSubdepartmentAssocRepository.save(userSubDepartment);
		CommonUtils.updateAuditFields(userSubDepartment, userSubdepartmentAssocObj);
		log.info("Activated Successfully");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
		return CommonUtils.successResponse(msgConfig.getDesc(), null);

	}


	@SneakyThrows
	@Override
	public Response getSubdepartmentsBasedOnUserRids(Object object) {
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
		UserSubdepartmentAssoc extractUserSubdepartmentAssocObj = CommonUtils.extractObject(object, UserSubdepartmentAssoc.class);
		extractUserSubdepartmentAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETSDEPTONUSR")
			.activityName("Get Subdepartment by User RID").activityDescription("To get subdepartment by user's RID").build(),extractUserSubdepartmentAssocObj,"CRE");
		
		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<SubDepartment> subDepartments = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			UsersEntity user = this.findUserByRid(userRid);
			List<UserSubdepartmentAssoc> fetchedAssociations = this.userSubdepartmentAssocRepository
					.findByUserRid(user);
			if (fetchedAssociations.size() > 0) {
				for (UserSubdepartmentAssoc userSubdepartmentAssoc : fetchedAssociations) {
					SubDepartment subDepartment = this
							.findSubDepartmentByRid(userSubdepartmentAssoc.getSubDepartmentRid().getSubDepartmentRid());

					if ("ALL".equals(userRids.getFilterType())) {
						subDepartments.add(subDepartment);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(subDepartment.getIsActive())) {
							subDepartments.add(subDepartment);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
						if ("N".equals(subDepartment.getIsActive())) {
							subDepartments.add(subDepartment);
						}
					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"Filter Type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<SubDepartment> subDepartmentsList = new ArrayList<>(subDepartments);
		if (subDepartmentsList.isEmpty()) {
			log.info("No Subdepartments Found");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Subdepartments");

			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			log.info("Subdepartments fetched successfully");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Subdepartments");
			return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentsList);

		}
	}

	@SneakyThrows
	@Override
	public Response getUsersBasedOnSubdepartmentRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO subDepartmentRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserSubdepartmentAssoc extractUserSubdepartmentAssocObj = CommonUtils.extractObject(object, UserSubdepartmentAssoc.class);
		extractUserSubdepartmentAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETUSRONSDEPT")
			.activityName("Get User by Subdepartment RID").activityDescription("To get user by subdepartment RID").build(),extractUserSubdepartmentAssocObj,"CRE");
		
		if (subDepartmentRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String subDepartmentRid : subDepartmentRids.getRids()) {
			SubDepartment subDepartment = this.findSubDepartmentByRid(subDepartmentRid);
			List<UserSubdepartmentAssoc> fetchedAssociations = this.userSubdepartmentAssocRepository
					.findBySubDepartmentRid(subDepartment);
			if (fetchedAssociations.size() > 0) {
				for (UserSubdepartmentAssoc userSubdepartmentAssoc : fetchedAssociations) {
					UsersEntity user = this.findUserByRid(userSubdepartmentAssoc.getUserRid().getUserRid());

					if ("ALL".equals(subDepartmentRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(subDepartmentRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(subDepartmentRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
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
		List<UsersEntity> usersList = new ArrayList<>(users);
		if (usersList.isEmpty()) {
			log.info("No Users Found");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User");
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			log.info("Users fetched successfully");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users");
			return CommonUtils.successResponseList(msgConfig.getDesc(), usersList);

		}

	}

	@SneakyThrows
	@Override
	public Response deleteUserSubdepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userSubdepartmentAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserSubdepartmentAssoc userSubdepartmentAssocObj = CommonUtils.extractObject(object, UserSubdepartmentAssoc.class);
		userSubdepartmentAssocObj.setUpdateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("DLTUSRSDEPT")
				.activityName("Delete User Subdepartment Association").activityDescription("To delete user subdepartment association based on its RID").build(),userSubdepartmentAssocObj,"UPD");
		
		if (userSubdepartmentAssocs.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.userSubdepartmentAssocRepository.deleteAllById(userSubdepartmentAssocs.getRids());

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted Records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	private UsersEntity findUserByRid(String userRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		return this.usersRepository.findById(userRid).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private SubDepartment findSubDepartmentByRid(String subDepartmentRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Subdepartment");
		return this.subDepartmentRepository.findById(subDepartmentRid).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private UserSubdepartmentAssoc findUserSubDepartmentByRid(String userSubDepartmentRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User-Subdepartment");
		return this.userSubdepartmentAssocRepository.findById(userSubDepartmentRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
	}

}
