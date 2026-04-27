//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UsersUserRoleAssocServiceImpl				  //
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
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FetchDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.UserResponseDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.UsersUserRoleAssocRepository;
import com.finexcore.fcls.usc.service.BranchUserRoleAssocService;
import com.finexcore.fcls.usc.service.DepartmentUserRoleAssocService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.SubdepartmentUserRoleAssocService;
import com.finexcore.fcls.usc.service.TimeRegionUserRoleAssocService;
import com.finexcore.fcls.usc.service.UsersUserRoleAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UsersUserRoleAssocServiceImpl implements UsersUserRoleAssocService {

	private final UsersUserRoleAssocRepository usersUserRoleRepository;
	private final UsersRepository usersRepository;
	private final UserRoleRepository userRoleRepository;

	private final TimeRegionUserRoleAssocService timeRegionUserRoleAssocService;
	private final BranchUserRoleAssocService branchUserRoleAssocService;
	private final DepartmentUserRoleAssocService departmentUserRoleAssocService;
	private final SubdepartmentUserRoleAssocService subDepartmentUserRoleAssocService;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response createUsersUserRole(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object usersUserRoleAssoc = map.get(Constants.DATA_ENTITY);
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
		
		if (usersUserRoleAssoc instanceof List<?>) {
			List<UsersUserRoleAssoc> usersUserRoleAssocResp = new ArrayList<UsersUserRoleAssoc>();
			for (Object usersUserRoleAssocItem : (List<?>) usersUserRoleAssoc) {
				UsersUserRoleAssoc extractUsersUserRoleAssocObj = CommonUtils.extractObject(usersUserRoleAssocItem, UsersUserRoleAssoc.class);
				extractUsersUserRoleAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRUSROL")
									.activityName("Create Users User Role Association").activityDescription("To create users user role association").build(), extractUsersUserRoleAssocObj, "CRE");
					counter++;
				}
				UsersUserRoleAssoc createUsersUserRoleAssoc1 = createUsersUserRoleAssocBusinessLogic(extractUsersUserRoleAssocObj);
				usersUserRoleAssocResp.add(createUsersUserRoleAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Users User Role association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), usersUserRoleAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
	}
	
	private UsersUserRoleAssoc createUsersUserRoleAssocBusinessLogic(UsersUserRoleAssoc usersUserRole) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity usersEntity = this.usersRepository.findById(usersUserRole.getUserRid().getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
		UserRole role = this.userRoleRepository.findById(usersUserRole.getUserRoleRid().getUserRoleRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		UsersUserRoleAssoc usersUserRoleData = this.usersUserRoleRepository.findByUserRidAndUserRoleRid(usersEntity,
				role);
		if (usersUserRoleData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "user", "userrole");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}

		UsersUserRoleAssoc userRole1 = usersUserRole.createNewInstance();
		if ("Y".equals(usersUserRole.getIsMainUserRole())) {
			UsersUserRoleAssoc currentMainAssoc = this.usersUserRoleRepository
					.findByUserRidAndIsMainUserRole(usersEntity, "Y");
			if (currentMainAssoc != null) {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39, "user", "role");
				throw new CustomException(msgConfig2.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39,
						msgConfig2.getDesc());
			}

		}
		userRole1.setIsMainUserRole(CommonUtils.defaultIfEmpty(userRole1.getIsMainUserRole(), "N"));
		userRole1.setCreateCountry(ipInfo.getCountry(usersUserRole.getCreateIP()));
		userRole1.setCreateIP(ipInfo.getIpAddress(usersUserRole.getCreateIP()));
		userRole1.setCreateLocation(ipInfo.getLocation(usersUserRole.getCreateIP()));
		userRole1.setUpdateCountry(ipInfo.getCountry(usersUserRole.getCreateIP()));
		userRole1.setUpdateIP(ipInfo.getIpAddress(usersUserRole.getCreateIP()));
		userRole1.setUpdateLocation(ipInfo.getLocation(usersUserRole.getCreateIP()));
		return this.usersUserRoleRepository.save(userRole1);
	}

	@Override
	@SneakyThrows
	public Response markAsMainUserRole(Object object) {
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
		String usersUserRoleRid = (String) map.get("usersUserRoleRid");
		UsersUserRoleAssoc usersUserRoleAssocObj = CommonUtils.extractObject(object, UsersUserRoleAssoc.class);
		usersUserRoleAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSROL")
				.activityName("Mark as main User Role").activityDescription("To mark as main user role").build(),
				usersUserRoleAssocObj, "UPD");
		
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Users-UserRole Association");
		UsersUserRoleAssoc fetchedData = this.usersUserRoleRepository.findById(usersUserRoleRid)
				.orElseThrow(() -> new CustomException(msgConfig2.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig2.getDesc()));
		UsersUserRoleAssoc fetchMainAssociation = this.usersUserRoleRepository
				.findByUserRidAndIsMainUserRole(fetchedData.getUserRid(), "Y");
		if (fetchMainAssociation != null) {
			fetchMainAssociation.setIsMainUserRole("N");
			this.usersUserRoleRepository.save(fetchMainAssociation);
		}
		fetchedData.setIsMainUserRole("Y");
		fetchedData.setUpdateCountry(ipInfo.getCountry(usersUserRoleAssocObj.getCreateIP()));
		fetchedData.setUpdateIP(ipInfo.getIpAddress(usersUserRoleAssocObj.getCreateIP()));
		fetchedData.setUpdateLocation(ipInfo.getLocation(usersUserRoleAssocObj.getCreateIP()));
		this.usersUserRoleRepository.save(fetchedData);
		CommonUtils.updateAuditFields(fetchedData, usersUserRoleAssocObj);
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked as main role");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);

	}

	@SneakyThrows
	@Override
	public Response getAllUserRolesofUsers(Object object) {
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
		UsersUserRoleAssoc extractUsersUserRoleAssocObj = CommonUtils.extractObject(object, UsersUserRoleAssoc.class);
		extractUsersUserRoleAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETALLUROOFUSR")
			.activityName("Get All User Roles of Users").activityDescription("To get all user roles of users").build(),extractUsersUserRoleAssocObj,"CRE");
		
		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UserRole> userRoles = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			UsersEntity usersEntity = this.usersRepository.findById(userRid).orElseThrow(
					() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<UsersUserRoleAssoc> fetchedData = this.usersUserRoleRepository.findByUserRid(usersEntity);
			if (fetchedData.size() > 0) {
				for (UsersUserRoleAssoc usersUserRoleAssoc : fetchedData) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
					UserRole userRole = this.userRoleRepository
							.findById(usersUserRoleAssoc.getUserRoleRid().getUserRoleRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
									msgConfig1.getDesc()));

					if ("ALL".equals(userRids.getFilterType())) {
						userRoles.add(userRole);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
						if ("N".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType()).msgCodeId(msgConfig2.getId())
								.msgDisplay(msgConfig2.getDesc()).build();
								log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User Roles of a user");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), new ArrayList<>(userRoles));

	}

	@SneakyThrows
	@Override
	public Response getAllUsersOfUserRoles(Object object) {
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
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UsersUserRoleAssoc extractUsersUserRoleAssocObj = CommonUtils.extractObject(object, UsersUserRoleAssoc.class);
		extractUsersUserRoleAssocObj.setCreateUserId(covertedUserRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("GETALLUSROFURO")
			.activityName("Get All User Roles of Users").activityDescription("To get all user roles of users").build(),extractUsersUserRoleAssocObj,"CRE");
		
		if (userRoleRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String userRoleRid : userRoleRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
			UserRole userRole = this.userRoleRepository.findById(userRoleRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
							msgConfig.getDesc()));
			List<UsersUserRoleAssoc> fetchedData = this.usersUserRoleRepository.findByUserRoleRid(userRole);
			if (fetchedData.size() > 0) {
				for (UsersUserRoleAssoc usersUserRoleAssoc : fetchedData) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
					UsersEntity user = this.usersRepository.findById(usersUserRoleAssoc.getUserRid().getUserRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
									msgConfig1.getDesc()));

					if ("ALL".equals(userRoleRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(userRoleRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(userRoleRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType()).msgCodeId(msgConfig2.getId())
								.msgDisplay(msgConfig2.getDesc()).build();
								log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}

		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users of a user role");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), new ArrayList<>(users));
	}

	@SneakyThrows
	@Override
	public Response deleteUsersUserRoleAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userUserRoleRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UsersUserRoleAssoc usersUserRoleAssocObj = CommonUtils.extractObject(object, UsersUserRoleAssoc.class);
		usersUserRoleAssocObj.setUpdateUserId(covertedUserRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid).activityCode("DLTUSRURO")
				.activityName("Delete Users User Role Association").activityDescription("To delete users user role association based on its RID").build(),usersUserRoleAssocObj,"UPD");
		
		if (userUserRoleRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.usersUserRoleRepository.deleteAllById(userUserRoleRids.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted Records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	@Override
	public Response getUserRolesBasedOnDTO(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		FetchDTO rids = CommonUtils.extractObject(object, FetchDTO.class);
		UserRole userRole = CommonUtils.extractObject(object, UserRole.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		userRole.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("FETCHURO")
			.activityName("Fetch User Roles").activityDescription("To fetch user roles based on its RID").build(),userRole,"CRE");
		
		if (rids.getSubDepartmentRids().size() > 0) {
			RidDTO subDepartmentRids = new RidDTO();
			subDepartmentRids.setRids(rids.getSubDepartmentRids());
			subDepartmentRids.setFilterType(rids.getFilterType());
			map.put("rids", subDepartmentRids.getRids());
			return this.subDepartmentUserRoleAssocService.getUserRolesBasedOnSubDepartmentRids(map);
		} else if (rids.getDepartmentRids().size() > 0) {
			RidDTO departmentRids = new RidDTO();
			departmentRids.setRids(rids.getDepartmentRids());
			departmentRids.setFilterType(rids.getFilterType());
			map.put("rids", departmentRids.getRids());
			return this.departmentUserRoleAssocService.getUserRolesBasedOnDepartmentRids(map);
		} else if (rids.getBranchRids().size() > 0) {
			RidDTO branchRids = new RidDTO();
			branchRids.setRids(rids.getBranchRids());
			branchRids.setFilterType(rids.getFilterType());
			map.put("rids", branchRids.getRids());
			return this.branchUserRoleAssocService.getAllUserRolesByBranch(map);
		} else if (rids.getTimeRegionRids().size() > 0) {
			RidDTO timeRegionRids = new RidDTO();
			timeRegionRids.setRids(rids.getTimeRegionRids());
			timeRegionRids.setFilterType(rids.getFilterType());
			map.put("rids", timeRegionRids.getRids());
			return this.timeRegionUserRoleAssocService.getUserRolesBasedOnTimeRegionRids(map);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SuppressWarnings("rawtypes")
	@SneakyThrows
	@Override
	public Response getUserRolesOfUser(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		UsersUserRoleAssoc usersUserRoleAssocObj = CommonUtils.extractObject(object, UsersUserRoleAssoc.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		usersUserRoleAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("GETUSROLEOFUSR")
			.activityName("Get User Roles Of User").activityDescription("To get user roles of user based on its RID").build(),usersUserRoleAssocObj,"CRE");
	
		
		UsersEntity usersEntity = this.usersRepository.findByUserId(userId);
		if(usersEntity==null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		List<UserResponseDTO> result = new ArrayList<>();
		List<UsersUserRoleAssoc> fetchedData = this.usersUserRoleRepository.findByUserRid(usersEntity);
		for (UsersUserRoleAssoc usersUserRoleAssoc : fetchedData) {
			UserResponseDTO build = UserResponseDTO.builder().object(usersUserRoleAssoc.getUserRoleRid())
					.isMain(usersUserRoleAssoc.getIsMainUserRole()).build();
			if ("ALL".equals(filterType)) {
				result.add(build);
			} else if ("ACT".equals(filterType)) {
				if ("Y".equals(usersUserRoleAssoc.getUserRoleRid().getIsActive())) {
					result.add(build);
				}

			} else if ("INACT".equals(filterType)) {
				if ("N".equals(usersUserRoleAssoc.getUserRoleRid().getIsActive())) {
					result.add(build);
				}
			}
		}

		if (result.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User role");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), result);
		}
	}

}
