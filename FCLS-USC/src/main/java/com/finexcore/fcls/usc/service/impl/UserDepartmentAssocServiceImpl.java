//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserDepartmentAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.UserDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.UserDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserDepartmentAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDepartmentAssocServiceImpl implements UserDepartmentAssocService {

	private final UserDepartmentAssocRepository userDepartmentAssocRepository;
	private final UsersRepository usersRepository;
	private final DepartmentRepository departmentRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response createUserDepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userDepartmentAssocs = map.get(Constants.DATA_ENTITY);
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
		
		if (userDepartmentAssocs instanceof List<?>) {
			List<UserDepartmentAssoc> userDepartmentAssocResp = new ArrayList<UserDepartmentAssoc>();
			for (Object userDepartmentAssocItem : (List<?>) userDepartmentAssocs) {
				UserDepartmentAssoc extractUserDepartmentAssocObj = CommonUtils.extractObject(userDepartmentAssocItem, UserDepartmentAssoc.class);
				extractUserDepartmentAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRDEPT")
									.activityName("Create User Department Association").activityDescription("To create user department association").build(), extractUserDepartmentAssocObj, "CRE");
					counter++;
				}
				UserDepartmentAssoc createUserDepartmentAssoc1 = createUserDepartmentAssocBusinessLogic(extractUserDepartmentAssocObj);
				userDepartmentAssocResp.add(createUserDepartmentAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"User-Department association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userDepartmentAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
	}
	
	private UserDepartmentAssoc createUserDepartmentAssocBusinessLogic(UserDepartmentAssoc userDepartmentAssoc) {
		UsersEntity user = this.findUserByRid(userDepartmentAssoc.getUserRid().getUserRid());
		Department department = this.findDepartmentByRid(userDepartmentAssoc.getDepartmentRid().getDepartmentRid());
		UserDepartmentAssoc fetchedData = this.userDepartmentAssocRepository.findByUserRidAndDepartmentRid(user,
				department);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "user", "department");
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig.getDesc());

		}
		if ("Y".equals(userDepartmentAssoc.getIsMainDepartment())) {
			UserDepartmentAssoc mainDepartment = this.userDepartmentAssocRepository
					.findByUserRidAndIsMainDepartment(user, "Y");
			if (mainDepartment != null) {
				
				MsgConfigResponse msgConfig = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39, "user", "department");
				throw new CustomException(msgConfig.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39,
						msgConfig.getDesc());
			}
		}
		
		userDepartmentAssoc.setIsMainDepartment(CommonUtils.defaultIfEmpty(userDepartmentAssoc.getIsMainDepartment(), "N"));
		userDepartmentAssoc.setCreateCountry(ipInfo.getCountry(userDepartmentAssoc.getCreateIP()));
		userDepartmentAssoc.setCreateIP(ipInfo.getIpAddress(userDepartmentAssoc.getCreateIP()));
		userDepartmentAssoc.setCreateLocation(ipInfo.getLocation(userDepartmentAssoc.getCreateIP()));
		userDepartmentAssoc.setUpdateCountry(ipInfo.getCountry(userDepartmentAssoc.getCreateIP()));
		userDepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(userDepartmentAssoc.getCreateIP()));
		userDepartmentAssoc.setUpdateLocation(ipInfo.getLocation(userDepartmentAssoc.getCreateIP()));
		return this.userDepartmentAssocRepository
				.save(userDepartmentAssoc.createNewInstance());
	}

	@SneakyThrows
	@Override
	public Response markAsUserMainDepartment(Object object) {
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
		String userDepartmentAssocRid = (String) map.get("userDepartmentRid");
		UserDepartmentAssoc userDepartmentAssoObj = CommonUtils.extractObject(object, UserDepartmentAssoc.class);
		userDepartmentAssoObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSRDEPT")
				.activityName("Mark as User main Department").activityDescription("To mark as user main department").build(),
				userDepartmentAssoObj, "UPD");

		UserDepartmentAssoc userDepartmentAssoc = this.findUserDepartmentByRid(userDepartmentAssocRid);
		UserDepartmentAssoc mainAssociation = this.userDepartmentAssocRepository
				.findByUserRidAndIsMainDepartment(userDepartmentAssoc.getUserRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainDepartment("N");
			mainAssociation.setUpdateCountry(ipInfo.getCountry(userDepartmentAssoObj.getCreateIP()));
			mainAssociation.setUpdateIP(ipInfo.getIpAddress(userDepartmentAssoObj.getCreateIP()));
			mainAssociation.setUpdateLocation(ipInfo.getLocation(userDepartmentAssoObj.getCreateIP()));
			this.userDepartmentAssocRepository.save(mainAssociation);
		}
		userDepartmentAssoc.setIsMainDepartment("Y");
		userDepartmentAssoc.setUpdateCountry(ipInfo.getCountry(userDepartmentAssoObj.getCreateIP()));
		userDepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(userDepartmentAssoObj.getCreateIP()));
		userDepartmentAssoc.setUpdateLocation(ipInfo.getLocation(userDepartmentAssoObj.getCreateIP()));
		this.userDepartmentAssocRepository.save(userDepartmentAssoc);
		CommonUtils.updateAuditFields(userDepartmentAssoc, userDepartmentAssoObj);
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}


	@SneakyThrows
	@Override
	public Response getDepartmentsBasedOnUserRids(Object object) {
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
		UserDepartmentAssoc extractUserDepartmentAssocObj = CommonUtils.extractObject(object, UserDepartmentAssoc.class);
		extractUserDepartmentAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETDEPTONUSR")
			.activityName("Get Department by User RID").activityDescription("To get department by user's RID").build(),extractUserDepartmentAssocObj,"CRE");
		
		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<Department> departments = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			UsersEntity user = this.findUserByRid(userRid);
			List<UserDepartmentAssoc> fetchedAssociations = this.userDepartmentAssocRepository.findByUserRid(user);
			if (fetchedAssociations.size() > 0) {
				for (UserDepartmentAssoc userDepartmentAssoc : fetchedAssociations) {
					Department department = this
							.findDepartmentByRid(userDepartmentAssoc.getDepartmentRid().getDepartmentRid());

					if ("ALL".equals(userRids.getFilterType())) {
						departments.add(department);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
						if ("N".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
								.msgDisplay(msgConfig.getDesc()).build();
								log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);

					}
				}

			}
		}

		List<Department> departmentsList = new ArrayList<>(departments);

		if (departmentsList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Departments");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Departments");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), departmentsList);
		}

	}

	@SneakyThrows
	@Override
	public Response getUsersBasedOnDepartmentRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO departmentRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserDepartmentAssoc extractUserDepartmentAssocObj = CommonUtils.extractObject(object, UserDepartmentAssoc.class);
		extractUserDepartmentAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETUSRONDEPT")
			.activityName("Get User by Department RID").activityDescription("To get user by department's RID").build(),extractUserDepartmentAssocObj,"CRE");
		
		if (departmentRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String departmentRid : departmentRids.getRids()) {
			Department department = this.findDepartmentByRid(departmentRid);
			List<UserDepartmentAssoc> fetchedAssociations = this.userDepartmentAssocRepository
					.findByDepartmentRid(department);
			if (fetchedAssociations.size() > 0) {
				for (UserDepartmentAssoc userDepartmentAssoc : fetchedAssociations) {
					UsersEntity user = this.findUserByRid(userDepartmentAssoc.getUserRid().getUserRid());

					if ("ALL".equals(departmentRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(departmentRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(departmentRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
						}
					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getDesc()).msgCodeId(msgConfig.getId())
								.msgDisplay(msgConfig.getDesc()).build();
								log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}

		List<UsersEntity> usersList = new ArrayList<>(users);
		if (usersList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), usersList);
		}

	}

	@SneakyThrows
	@Override
	public Response deleteUserDepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userDepartmentAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserDepartmentAssoc userDepartmentAssoObj = CommonUtils.extractObject(object, UserDepartmentAssoc.class);
		userDepartmentAssoObj.setUpdateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("DLTUSRDEPT")
				.activityName("Delete User Department Association").activityDescription("To delete user department association based on its RID").build(),userDepartmentAssoObj,"UPD");
		
		if (userDepartmentAssocs.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.userDepartmentAssocRepository.deleteAllById(userDepartmentAssocs.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted Records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	private UsersEntity findUserByRid(String userRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		return this.usersRepository.findById(userRid).orElseThrow(
				() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private Department findDepartmentByRid(String departmentRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
		return this.departmentRepository.findById(departmentRid).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private UserDepartmentAssoc findUserDepartmentByRid(String userDepartmentRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User -Department");
		return this.userDepartmentAssocRepository.findById(userDepartmentRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
	}

}
