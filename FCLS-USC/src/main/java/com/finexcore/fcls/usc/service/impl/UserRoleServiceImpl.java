//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserRoleServiceImpl						  //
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
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.BranchUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.SubdepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.TimeRegionUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UserRoleFunctionAccess;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.UserResponseDTO;
import com.finexcore.fcls.usc.data.model.UserRoleInquireDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.BranchUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.SubdepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.TimeRegionUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleFunctionAccessRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.UsersUserRoleAssocRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserRoleFunctionAccessService;
import com.finexcore.fcls.usc.service.UserRoleService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

	private final UserRoleRepository userRoleRepository;
	private final UserRoleFunctionAccessService userRoleFunctionAccessService;

	private final UsersUserRoleAssocRepository usersUserRoleAssocRepository;
	private final TeamUserRoleAssocRepository teamUserRoleAssocRepository;
	private final BranchUserRoleAssocRepository branchUserRoleAssocRepository;
	private final TimeRegionUserRoleAssocRepository timeRegionUserRoleAssocRepository;
	private final DepartmentUserRoleAssocRepository departmentUserRoleAssocRepository;
	private final SubdepartmentUserRoleAssocRepository subdepartmentUserRoleAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final BranchRepository branchRepository;
	private final DepartmentRepository departmentRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final UsersRepository usersRepository;
	private final TeamRepository teamRepository;
	private final UserRoleFunctionAccessRepository userRoleFunctionAccessRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;

	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Value("${encryption.key}")
	private String secreteKey;

	@SneakyThrows
	@Override
	public Response createUserRole(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userRole = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;

		if (userRole instanceof List<?>) {
			List<UserRole> userRoleResp = new ArrayList<UserRole>();
			for (Object userRoleItem : (List<?>) userRole) {
				UserRole extractUserRoleObj = CommonUtils.extractObject(userRoleItem, UserRole.class);
				extractUserRoleObj.setCreateUserId(userRid);
				if (counter == 0) {
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
							.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
							.activityCode("CREUSROL").activityName("Create User Role")
							.activityDescription("To create user role").build(), extractUserRoleObj, "CRE");
					counter++;
				}
				UserRole createUserRole1 = createUserRoleBusinessLogic(extractUserRoleObj);
				userRoleResp.add(createUserRole1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "User Role");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userRoleResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig.getDesc());
		}
	}

	private UserRole createUserRoleBusinessLogic(UserRole userRole) {
		UserRole fetchedRole = this.userRoleRepository.findByUserRoleId(userRole.getUserRoleId());
		if (fetchedRole != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Role ID");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", msgConfig.getId(),
					msgConfig.getDesc());
		}
		UserRole role1 = userRole.createNewInstance();

		UserRoleFunctionAccess userRoleFunctionAccess = new UserRoleFunctionAccess();
		userRoleFunctionAccess.setConfigurationRid("123123");
		userRoleFunctionAccess.setRidOwner(role1.getUserRoleRid());
		this.userRoleFunctionAccessService.createUserRoleFunctionAcess(userRoleFunctionAccess.createNewInstance());

		// @This is the temporary fox for configuration ,Charm will fix
		role1.setRidConfiguration("CH00000013");
		role1.setCreateCountry(ipInfo.getCountry(userRole.getCreateIP()));
		role1.setCreateIP(ipInfo.getIpAddress(userRole.getCreateIP()));
		role1.setCreateLocation(ipInfo.getLocation(userRole.getCreateIP()));
		role1.setUpdateCountry(ipInfo.getCountry(userRole.getCreateIP()));
		role1.setUpdateIP(ipInfo.getIpAddress(userRole.getCreateIP()));
		role1.setUpdateLocation(ipInfo.getLocation(userRole.getCreateIP()));
		UserRole savedData = this.userRoleRepository.save(role1);
		return (savedData);
	}

	@Override
	@SneakyThrows
	public Response getAllUserRoles(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		UserRole userRoleObj = CommonUtils.extractObject(object, UserRole.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		userRoleObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETUSROL")
				.activityName("Get all User Role").activityDescription("To get all user role based on its RID").build(),
				userRoleObj, "CRE");

		if (filterType.equals("ALL")) {
			List<UserRole> fetchedData = this.userRoleRepository.findAll();
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		}

		else if (filterType.equals("ACT")) {
			List<UserRole> fetchedData = this.userRoleRepository.findByIsActive("Y");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"All active user roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);

		}

		else if (filterType.equals("INACT")) {
			List<UserRole> fetchedData = this.userRoleRepository.findByIsActive("N");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"All inactive user roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

	@Override
	@SneakyThrows
	public Response activateOrInactivate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String actType = (String) map.get("actType");
		UserRole userRoleObj = CommonUtils.extractObject(object, UserRole.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		userRoleObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTUSROL")
						.activityName("Activate or Inactivate User Role")
						.activityDescription("To activate or inactivate user role based on its RID").build(),
				userRoleObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
		UserRole userRole = this.userRoleRepository.findById(userRoleObj.getUserRoleRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		String isActive = userRole.getIsActive();
		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				userRole.setIsActive("Y");
				userRole.setUpdateCountry(ipInfo.getCountry(userRoleObj.getCreateIP()));
				userRole.setUpdateIP(ipInfo.getIpAddress(userRoleObj.getCreateIP()));
				userRole.setUpdateLocation(ipInfo.getLocation(userRoleObj.getCreateIP()));
				this.userRoleRepository.save(userRole);
				CommonUtils.updateAuditFields(userRole, userRoleObj);
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		}

		if (actType.equals("INACT")) {

			Response response = checkAssociations(userRole);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;
			else {
				if (isActive.equals("Y")) {
					userRole.setIsActive("N");
					userRole.setUpdateCountry(ipInfo.getCountry(userRoleObj.getCreateIP()));
					userRole.setUpdateIP(ipInfo.getIpAddress(userRoleObj.getCreateIP()));
					userRole.setUpdateLocation(ipInfo.getLocation(userRoleObj.getCreateIP()));
					this.userRoleRepository.save(userRole);
					CommonUtils.updateAuditFields(userRole, userRoleObj);
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				} else {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				}
			}
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

	public Response checkAssociations(UserRole userRole) {

		if (!this.usersUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("User -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		} else if (!this.teamUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("Team -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		} else if (!this.branchUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("Branch -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		} else if (!this.timeRegionUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("TimeRegion -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		} else if (!this.departmentUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("Department -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		} else if (!this.subdepartmentUserRoleAssocRepository.findByUserRoleRid(userRole).isEmpty()) {
			return messageConstruct("SubDepartment -UserRole", "UserRole", MsgID.SM_MSG_ID_68);
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_36, "Associations", "Team");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);

	}

	public Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " associations Exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);

	}

	@SuppressWarnings("unchecked")
	@Override
	public Response getUserRoleInquireData(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRoleRid = (String) map.get("userRoleRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserRole userRoleAudit = CommonUtils.extractObject(object, UserRole.class);
		userRoleAudit.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("USRROLINQR")
						.activityName("Get Userrole Inquire Data")
						.activityDescription("This api is used to fetch the userrole inquire data").build(),
				userRoleAudit, "CRE");

		//
		UserRoleInquireDTO userRoleInquireDTO = new UserRoleInquireDTO();
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "UserRole");
		UserRole userRole = this.userRoleRepository.findById(userRoleRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		userRoleInquireDTO.setUserRole(userRole);
		List<TimeRegionUserRoleAssoc> timeRegionUserRoleData = this.timeRegionUserRoleAssocRepository
				.findByUserRoleRid(userRole);

		if (!timeRegionUserRoleData.isEmpty()) {
			timeRegionUserRoleData.stream()
					.forEach(each -> userRoleInquireDTO.getTimeRegions().add(each.getTimeRegionRid()));
		}

		List<BranchUserRoleAssoc> branchUserRoleData = this.branchUserRoleAssocRepository.findByUserRoleRid(userRole);
		if (!branchUserRoleData.isEmpty()) {
			branchUserRoleData.stream().forEach(each -> {
				userRoleInquireDTO.getBranches().add(UserResponseDTO.<Branch>builder().object(each.getBranchRid())
						.isMain(each.getIsMainUserRole()).build());
			}

			);
		}

		List<DepartmentUserRoleAssoc> departmentUserRoleData = this.departmentUserRoleAssocRepository
				.findByUserRoleRid(userRole);
		if (!departmentUserRoleData.isEmpty()) {

			departmentUserRoleData.stream().forEach(each -> {
				userRoleInquireDTO.getDepartments().add(UserResponseDTO.<Department>builder()
						.object(each.getDepartmentRid()).isMain(each.getIsMainUserRole()).build());
			}

			);

		}

		List<SubdepartmentUserRoleAssoc> subDepartmentUserRoleData = this.subdepartmentUserRoleAssocRepository
				.findByUserRoleRid(userRole);
		if (!subDepartmentUserRoleData.isEmpty()) {

			subDepartmentUserRoleData.stream().forEach(each -> {
				userRoleInquireDTO.getSubDepartments().add(UserResponseDTO.<SubDepartment>builder()
						.object(each.getSubDepartmentRid()).isMain(each.getIsMainUserRole()).build());
			});		
		}

		List<TeamUserRoleAssoc> teamUserRoleData = this.teamUserRoleAssocRepository.findByUserRoleRid(userRole);
		if (!teamUserRoleData.isEmpty()) {
			teamUserRoleData.stream().forEach(each -> userRoleInquireDTO.getTeams().add(each.getTeamRid()));
		}

		List<UsersUserRoleAssoc> userUserRoleData = this.usersUserRoleAssocRepository.findByUserRoleRid(userRole);
		if (!userUserRoleData.isEmpty()) {
			userUserRoleData.stream().forEach(each -> userRoleInquireDTO.getUsers().add(each.getUserRid()));
		}
		map.put("userRoleRid", userRoleRid);
		Response accessRights = this.userRoleFunctionAccessService
				.getAccessRightsOfUserRoleWhileAssigning(CommonUtils.getObjectFromMap(map));
		if (accessRights.getStatusResponse().isSuccess()) {
			userRoleInquireDTO.setUserFunctions((Map<String, List<String>>) accessRights.getContent().get(0));
		}

		Response rids = this.userRoleFunctionAccessService
				.getRidsOfUserFunctionsWithAccessRights(CommonUtils.getObjectFromMap(map));
		if (rids.getStatusResponse().isSuccess()) {
			userRoleInquireDTO.setUserFunctionRid(rids.getContent());
		}
		return CommonUtils.successResponse("Userrole inquire data fetched successfully", userRoleInquireDTO);

	}

	@Override
	public Response getFilteredUserRoles(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("USRLFLTDTA").activityName("Fetch Filtered Data")
						.activityDescription("This api is used to fetch the filtered data of userroles").build(),
				userFilter, "CRE");

		List<UserRole> entireData = this.userRoleRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<UserRole> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<UserRole> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = userRoleRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the user roles filtered data successfully",
						filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the user roles filtered data successfully", filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the user roles data successfully", entireData);
		}
	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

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

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("INITURLUPD")
						.activityName("Initiate userrole update")
						.activityDescription("This api is used to initiate update userrole").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper1 = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper1.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String userRoleRid = eventHeader.getBusinessObjectRid();
		UserRoleInquireDTO newDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), UserRoleInquireDTO.class);

		UserRole userRoleData = this.userRoleRepository.findById(userRoleRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Userrole RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(userRoleData, newDto.getUserRole());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		// TIMEREGIONS
		List<TimeRegionUserRoleAssoc> timeRegionData = this.timeRegionUserRoleAssocRepository
				.findByUserRoleRid(userRoleData);

		List<String> oldTimeRegions = timeRegionData.stream().map(each -> each.getTimeRegionRid().getTimeRegionRid())
				.collect(Collectors.toList());
		for (TimeRegion timeRegion : newDto.getTimeRegions()) {
			if (!oldTimeRegions.contains(timeRegion.getTimeRegionRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("timeRegion", null,
						"timeRegionRid:" + timeRegion.getTimeRegionRid(), "Object", "CREATE", eventHeaderRid,
						eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newTimeRegions = new ArrayList<>();
		newDto.getTimeRegions().forEach(each -> {
			newTimeRegions.add(each.getTimeRegionRid());
		});

		timeRegionData.stream().forEach(each -> {
			if (!newTimeRegions.contains(each.getTimeRegionRid().getTimeRegionRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("timeRegion", "timeRegionRid",
						each.getTimeRegionRid().getTimeRegionRid(), null, null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getTimeRegionUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		
		
		// BRANCHES

		List<BranchUserRoleAssoc> branchesData = this.branchUserRoleAssocRepository.findByUserRoleRid(userRoleData);
		Map<String, String> newBranchMap = new HashMap<>();
		newDto.getBranches().stream()
				.forEach(each -> newBranchMap.put(each.getObject().getBranchRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newBranchMap.entrySet()) {
			boolean matched = false;
			for (BranchUserRoleAssoc branchUserRoleAssoc : branchesData) {
				if (branchUserRoleAssoc.getBranchRid().getBranchRid().equals(each.getKey())
						&& branchUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
					matched = true;
					break;
				} else if (branchUserRoleAssoc.getBranchRid().getBranchRid().equals(each.getKey())) {
					if (!branchUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
								branchUserRoleAssoc.getBranchRid().getBranchRid(),
								branchUserRoleAssoc.getIsMainUserRole(), each.getKey(), each.getValue(), eventHeaderRid,
								eventHeader.getRidEvent(), "UPDATE", branchUserRoleAssoc.getBranchUserRoleRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);
			}
		}

		branchesData.stream().forEach(each -> {
			if (!newBranchMap.containsKey(each.getBranchRid().getBranchRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
						each.getBranchRid().getBranchRid(), each.getIsMainUserRole(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getBranchUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		
		
		// DEPARTMENT
		
		
		List<DepartmentUserRoleAssoc> departmentData = this.departmentUserRoleAssocRepository
				.findByUserRoleRid(userRoleData);

		Map<String, String> newDepartmentMap = new HashMap<>();
		newDto.getDepartments().stream()
				.forEach(each -> newDepartmentMap.put(each.getObject().getDepartmentRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newDepartmentMap.entrySet()) {
			boolean matched = false;
			for (DepartmentUserRoleAssoc departmentUserRoleAssoc : departmentData) {
				if (departmentUserRoleAssoc.getDepartmentRid().getDepartmentRid().equals(each.getKey())
						&& departmentUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
					matched = true;
					break;
				} else if (departmentUserRoleAssoc.getDepartmentRid().getDepartmentRid().equals(each.getKey())) {
					if (!departmentUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail =CommonUtils.prepareEventDetailObject("department", "departmentRid",
								departmentUserRoleAssoc.getDepartmentRid().getDepartmentRid(),
								departmentUserRoleAssoc.getIsMainUserRole(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								departmentUserRoleAssoc.getDepartmentUserRoleRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid", null,
						null, each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE",
						null);
				eventDetails.add(eventDetail);
			}
		}

		departmentData.stream().forEach(each -> {
			if (!newDepartmentMap.containsKey(each.getDepartmentRid().getDepartmentRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid",
						each.getDepartmentRid().getDepartmentRid(), each.getIsMainUserRole(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getDepartmentUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		// SUB DEPARTMENT
		
		List<SubdepartmentUserRoleAssoc> subDepartmentData = this.subdepartmentUserRoleAssocRepository
				.findByUserRoleRid(userRoleData);
		Map<String, String> newSubDepartmentMap = new HashMap<>();
		newDto.getSubDepartments().stream()
				.forEach(each -> newSubDepartmentMap.put(each.getObject().getSubDepartmentRid(), each.getIsMain()));

		for (Map.Entry<String, String> each : newSubDepartmentMap.entrySet()) {
			boolean matched = false;
			for (SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc : subDepartmentData) {
				if (subdepartmentUserRoleAssoc.getSubDepartmentRid().getSubDepartmentRid().equals(each.getKey())
						&& subdepartmentUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
					matched = true;
					break;
				} else if (subdepartmentUserRoleAssoc.getSubDepartmentRid().getSubDepartmentRid().equals(each.getKey())) {
					if (!subdepartmentUserRoleAssoc.getIsMainUserRole().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = CommonUtils.prepareEventDetailObject("subDepartment", "subDepartmentRid",
								subdepartmentUserRoleAssoc.getSubDepartmentRid().getSubDepartmentRid(),
								subdepartmentUserRoleAssoc.getIsMainUserRole(), each.getKey(), each.getValue(), eventHeaderRid,
								eventHeader.getRidEvent(), "UPDATE", subdepartmentUserRoleAssoc.getSubDepartmentUserRoleRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("subDepartment", "subDepartmentRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);
			}
		}

		subDepartmentData.stream().forEach(each -> {
			if (!newSubDepartmentMap.containsKey(each.getSubDepartmentRid().getSubDepartmentRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("subDepartment", "subDepartmentRid",
						each.getSubDepartmentRid().getSubDepartmentRid(), each.getIsMainUserRole(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getSubDepartmentUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		// USERS

		List<UsersUserRoleAssoc> userData = this.usersUserRoleAssocRepository.findByUserRoleRid(userRoleData);

		List<String> oldUsers = userData.stream().map(each -> each.getUserRid().getUserRid())
				.collect(Collectors.toList());

		for (UsersEntity user : newDto.getUsers()) {
			if (!oldUsers.contains(user.getUserRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("user", null,
						"userRid:" + user.getUserRid(), "Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newUsers = new ArrayList<>();
		newDto.getUsers().forEach(each -> {
			newUsers.add(each.getUserRid());
		});

		userData.stream().forEach(each -> {
			if (!newUsers.contains(each.getUserRid().getUserRid())) {
				// newUsers
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("user", "userRid",
						each.getUserRid().getUserRid(), null, null, null, eventHeaderRid, eventHeader.getRidEvent(),
						"DELETE", each.getUsersUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		// TEAMS

		List<TeamUserRoleAssoc> teamData = this.teamUserRoleAssocRepository.findByUserRoleRid(userRoleData);

		List<String> oldTeams = teamData.stream().map(each -> each.getTeamRid().getTeamRid())
				.collect(Collectors.toList());

		for (Team team : newDto.getTeams()) {
			if (!oldTeams.contains(team.getTeamRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("team", null,
						"teamRid:" + team.getTeamRid(), "Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newTeams = new ArrayList<>();
		newDto.getTeams().forEach(each -> {
			newTeams.add(each.getTeamRid());
		});

		teamData.stream().forEach(each -> {
			if (!newTeams.contains(each.getTeamRid().getTeamRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("team", "teamRid",
						each.getTeamRid().getTeamRid(), null, null, null, eventHeaderRid, eventHeader.getRidEvent(),
						"DELETE", each.getTeamUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		map.put("userRoleRid", userRoleRid);
		Response accessRights = this.userRoleFunctionAccessService
				.getAccessRightsOfUserRoleWhileAssigning(CommonUtils.getObjectFromMap(map));
		if (accessRights.getStatusResponse().isSuccess()) {

			Map<String, List<String>> updatedUserFunctions = newDto.getUserFunctions();
			@SuppressWarnings("unchecked")
			Map<String, List<String>> changes = CommonUtils.identifyModifiedFields(
					(Map<String, List<String>>) accessRights.getContent().get(0), updatedUserFunctions);
			EventDetails eventDetail = new EventDetails().createNewInstance();
			eventDetail.setFieldName("userFunction");
			eventDetail.setFieldValueOld(null);
			ObjectMapper objectMapper = new ObjectMapper();
			eventDetail.setFieldValueNew(objectMapper.writeValueAsString(changes));
			eventDetail.setFieldType("Object");
			eventDetail.setOperationType("UPDATE");
			eventDetail.setEventHeaderRid(eventHeaderRid);
			eventDetail.setRidEvent(eventHeader.getRidEvent());
			eventDetail.setIsChangeEvent("Y");
			eventDetail.setIsInitialEvent("N");
			eventDetails.add(eventDetail);
		}

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);

	}

	@SuppressWarnings("unchecked")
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

		if (!eventHeader.getBusinessObjectRid().contains("URO")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}
		UserRole userRole = this.userRoleRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Userrole RID"));
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> userRoleData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// TEAM
			if (!eventDetail.getFieldType().equals("Object")) {
				userRoleData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
			// TIMEREGION
			else if (eventDetail.getFieldName().equals("timeRegion")) {
				processUserRoleAssociation(eventDetail, timeRegionUserRoleAssocRepository, userRole, null,
						timeRegionRepository, "timeRegionRid", TimeRegionUserRoleAssoc.class, eventHeader);
			}

			// BRANCH
			else if (eventDetail.getFieldName().equals("branch")) {
				processBranch(eventDetail, userRole, eventHeader);
			}
			// DEPARTMENT
			else if (eventDetail.getFieldName().equals("department")) {
				processDepartment(eventDetail, userRole, eventHeader);
			}
			// SUBDEPARTMENT
			else if (eventDetail.getFieldName().equals("subDepartment")) {
				processSubDepartment(eventDetail, userRole, eventHeader);
			}
			// TEAM
			else if (eventDetail.getFieldName().equals("team")) {
				processUserRoleAssociation(eventDetail, teamUserRoleAssocRepository, userRole, null, teamRepository,
						"teamRid", TeamUserRoleAssoc.class, eventHeader);
			}
			// USER
			else if (eventDetail.getFieldName().equals("user")) {
				processUserRoleAssociation(eventDetail, usersUserRoleAssocRepository, userRole, null, usersRepository,
						"userRid", UsersUserRoleAssoc.class, eventHeader);
			}

			// USER FUNCTION
			else if (eventDetail.getFieldName().equals("userFunction")) {
				map.put("userRoleRid", eventHeader.getBusinessObjectRid());
				Response accessRights = this.userRoleFunctionAccessService
						.getAccessRightsOfUserRoleWhileAssigning(CommonUtils.getObjectFromMap(map));
				if (accessRights.getStatusResponse().isSuccess()) {
					Map<String, List<String>> old = (Map<String, List<String>>) accessRights.getContent().get(0);
					ObjectMapper objectMapper = new ObjectMapper();
					Map<String, List<String>> newChanges = objectMapper.readValue(eventDetail.getFieldValueNew(),
							new TypeReference<Map<String, List<String>>>() {
							});
					for (Map.Entry<String, List<String>> entry : newChanges.entrySet()) {
						String key = entry.getKey();
						List<String> oldValue = entry.getValue();
						old.put(key, oldValue);
					}
					String encryptedString = encryptString(objectMapper.writeValueAsString(old), secreteKey);
					UserRoleFunctionAccess fetchedData = this.userRoleFunctionAccessRepository
							.findByAccessOwnerTypeAndRidOwner("ROLE", eventHeader.getBusinessObjectRid());
					fetchedData.setAccessString(encryptedString);
					CommonUtils.moveCreateFieldsToUpdate(fetchedData, eventHeader);
					this.userRoleFunctionAccessRepository.save(fetchedData);
				}
			}
		}

		UserRole userRoleUpdatedObj = CommonUtils.extractObject(userRoleData, UserRole.class);
		UserRole updatedUserRole = CommonUtils.mergeObjects(userRole, userRoleUpdatedObj);
		CommonUtils.moveCreateFieldsToUpdate(updatedUserRole, eventHeader);
		this.userRoleRepository.save(updatedUserRole);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);

		return CommonUtils.successResponse("Updated successfully", null);

	}
	
	public void processBranch(EventDetails eventDetail, UserRole userRole, EventHeader eventHeader) {
		
		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
			this.branchUserRoleAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
					"userRoleRid", userRole, "isMainUserRole");

			Branch branch = this.branchRepository.findById(preparedMap.get("branchRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid branch RID"));
			preparedMap.put("branchRid", branch);
			BranchUserRoleAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
					BranchUserRoleAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.branchUserRoleAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
			BranchUserRoleAssoc branchUserRoleAssoc = this.branchUserRoleAssocRepository
					.findById(preparedMap.get("associationRid"))
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid userrole branch Association RID"));
			branchUserRoleAssoc.setIsMainUserRole(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(branchUserRoleAssoc, eventHeader);
			this.branchUserRoleAssocRepository.save(branchUserRoleAssoc);
		}
		
	}

	public void processDepartment(EventDetails eventDetail, UserRole userRole, EventHeader eventHeader) {
		
		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
			this.departmentUserRoleAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
					"userRoleRid", userRole, "isMainUserRole");

			Department department = this.departmentRepository.findById(preparedMap.get("departmentRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid Department RID"));
			preparedMap.put("departmentRid", department);
			DepartmentUserRoleAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
					DepartmentUserRoleAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.departmentUserRoleAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
			DepartmentUserRoleAssoc departmentUserRoleAssoc = this.departmentUserRoleAssocRepository
					.findById(preparedMap.get("associationRid"))
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid userrole department Association RID"));
			departmentUserRoleAssoc.setIsMainUserRole(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(departmentUserRoleAssoc, eventHeader);
			this.departmentUserRoleAssocRepository.save(departmentUserRoleAssoc);
		}
	}

	public void processSubDepartment(EventDetails eventDetail, UserRole userRole, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
			this.subdepartmentUserRoleAssocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
					"userRoleRid", userRole, "isMainUserRole");

			SubDepartment subDepartment = this.subDepartmentRepository.findById(preparedMap.get("subDepartmentRid").toString())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid Subdepartment RID"));
			preparedMap.put("subDepartmentRid", subDepartment);
			SubdepartmentUserRoleAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
					SubdepartmentUserRoleAssoc.class);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			this.subdepartmentUserRoleAssocRepository.save(preparedObject.createNewInstance());
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
			SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc = this.subdepartmentUserRoleAssocRepository
					.findById(preparedMap.get("associationRid"))
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
							"Invalid userrole subdepartment Association RID"));
			subdepartmentUserRoleAssoc.setIsMainUserRole(preparedMap.get("status"));
			CommonUtils.moveCreateFieldsToUpdate(subdepartmentUserRoleAssoc, eventHeader);
			this.subdepartmentUserRoleAssocRepository.save(subdepartmentUserRoleAssoc);
		}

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

	@SuppressWarnings("unchecked")
	public <T, E> void processUserRoleAssociation(EventDetails eventDetail, JpaRepository<E, String> assocRepository,
			Object entityObject, String statusFieldNameUpdate, JpaRepository<T, String> repository, String entityRid,
			Class<E> entityType, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
			assocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(), "userRoleRid",
					entityObject, statusFieldNameUpdate);
			T entity = repository.findById(String.valueOf(preparedMap.get(entityRid))).orElseThrow(
					() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid entity RID"));

			preparedMap.put(entityRid, entity);
			E preparedObject = CommonUtils.prepareCreate(preparedMap, entityType);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			assocRepository.save(((GenericEntity<E>) preparedObject).createNewInstance());
		}

	}

	@SneakyThrows
	@Override
	public Response compareObjects(Object object) {
//
//		Map<String, Object> result = new HashMap<>();
//		Map<String, Object> map = CommonUtils.getMap(object);
//		String userId = (String) map.get("userId");
//		String userRid = appConfig.convertUserIdToUserRid(userId);
//
//		String businessObjectRid = (String) map.get("businessObjectRid");
//		String ridEvent = (String) map.get("ridEvent");
//		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
//				businessObjectRid, "PEND");
//		if (eventHeader == null) {
//			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
//					.msgCodeId("MSG000").msgDisplay("No Event header record found").build());
//		}
//		String eventHeaderRid = eventHeader.getRidEventHeader();
//
//		Audit audit = CommonUtils.extractObject(object, Audit.class);
//		audit.setCreateUserId(userRid);
//		commonUtils.createAuditRecord(
//				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
//						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
//						.activityDescription("This api is used to initiate update bank").build(),
//				audit, "CRE");
//		map.put("userRoleRid", eventHeader.getBusinessObjectRid());
//		Object userRoleInquireDataOld = this.getUserRoleInquireData(CommonUtils.getObjectFromMap(map)).getContent()
//				.get(0);
//
//		result.put("old", userRoleInquireDataOld);
//		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
//		UserRoleInquireDTO newDto = new UserRoleInquireDTO();
//		Map<String, Object> userRoleData = new HashMap<>();
//		for (EventDetails eventDetail : eventDetails) {
//
//			// USER ROLE
//			if (!eventDetail.getFieldType().equals("Object")) {
//				userRoleData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
//			}
//			// TIME REGION
//			else if (eventDetail.getFieldName().equals("timeRegion")) {
//				TimeRegion data = handleEntityEvent(eventDetail, TimeRegion.class, "timeRegionRid", null, null,
//						timeRegionRepository);
//				if (data != null) {
//					newDto.getTimeRegions().add(data);
//				}
//
//			}
//			// BRANCH
//			else if (eventDetail.getFieldName().equals("branch")) {
//				Branch data = handleEntityEvent(eventDetail, Branch.class, "branchRid", null, null, branchRepository);
//				if (data != null) {
//					newDto.getBranches().add(data);
//				}
//
//			}
//			// DEPARTMENT
//			else if (eventDetail.getFieldName().equals("department")) {
//				Department data = handleEntityEvent(eventDetail, Department.class, "departmentRid", null, null,
//						departmentRepository);
//				if (data != null) {
//					newDto.getDepartments().add(data);
//				}
//
//			}
//			// SUB DEPARTMENT
//			else if (eventDetail.getFieldName().equals("subDepartment")) {
//				SubDepartment data = handleEntityEvent(eventDetail, SubDepartment.class, "subDepartmentRid", null, null,
//						subDepartmentRepository);
//				if (data != null) {
//					newDto.getSubDepartments().add(data);
//				}
//
//			}
//			// TEAM
//			else if (eventDetail.getFieldName().equals("team")) {
//
//				Team data = handleEntityEvent(eventDetail, Team.class, "teamRid", null, null, teamRepository);
//				if (data != null) {
//					newDto.getTeams().add(data);
//				}
//
//			}
//			// USER
//			else if (eventDetail.getFieldName().equals("user")) {
//				UsersEntity data = handleEntityEvent(eventDetail, UsersEntity.class, "userRid", null, null,
//						usersRepository);
//				if (data != null) {
//					newDto.getUsers().add(data);
//				}
//
//			}
//
//			else if (eventDetail.getFieldName().equals("userFunction")) {
//				ObjectMapper objectMapper = new ObjectMapper();
//				Map<String, List<String>> newChanges = objectMapper.readValue(eventDetail.getFieldValueNew(),
//						new TypeReference<Map<String, List<String>>>() {
//						});
//				newDto.setUserFunctions(newChanges);
//			}
//
//		}
//		UserRole userRoleObj = CommonUtils.extractObject(userRoleData, UserRole.class);
//		newDto.setUserRole(userRoleObj);
//		result.put("new", newDto);
//		return CommonUtils.successResponseMap("Fetched sucessfully", result);
return null;
	}

	public static <T> T handleEntityEvent(EventDetails eventDetail, Class<T> entityType, String entityIdFieldName,
			String statusFieldNameCreate, String statusFieldNameUpdate, JpaRepository<T, String> repository) {
		if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(), null, null,
					statusFieldNameCreate);
			return handleEntity(preparedMap, entityType, entityIdFieldName, statusFieldNameCreate, repository);
		}
		return null;
	}

	public static <T> T handleEntity(Map<String, ?> preparedMap, Class<T> entityType, String entityIdFieldName,
			String statusFieldName, JpaRepository<T, String> repository) {
		T entity = repository.findById(String.valueOf(preparedMap.get(entityIdFieldName))).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid entity RID"));
		return entity;
	}

	public String encryptString(String password, String passphrase) throws Exception {
		SecretKey secretKey = new SecretKeySpec(passphrase.getBytes(), "AES");
		Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
		byte[] encryptedPassword = encryptCipher.doFinal(password.getBytes());
		return Base64.getEncoder().encodeToString(encryptedPassword);
	}

	@Override
	public Response validateUserRoles(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userRoles = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig2.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig2.getDesc());
		}
		List<StatusRespError> errorBuild = new ArrayList<>();
		List<UserRole> userRoleResp = new ArrayList<UserRole>();
		if (userRoles.toString().isEmpty()) {
			errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
					.msgDisplay("No Input Data Found").build());
			log.error("Error occurred : {}", errorBuild);
		}

		if (userRoles instanceof List<?>) {

			for (Object userRoleItem : (List<?>) userRoles) {
				UserRole userRoleObj = CommonUtils.extractObject(userRoleItem, UserRole.class);
				String userRid = appConfig.convertUserIdToUserRid(userId);
				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
								.eventRid(null).userRid(userRid).activityCode("VALTEAM").activityName("Validate team")
								.activityDescription("To validate team using the RID").build(),
						userRoleObj, "CRE");

				//userRoleObj = userRoleObj.createNewInstance();
				UserRole fetchedData = this.userRoleRepository.findByUserRoleId(userRoleObj.getUserRoleId());
				userRoleResp.add(fetchedData);
				if (fetchedData != null && CommonUtils.checkIfEmpty(userRoleObj.getUserRoleId())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002048")
							.msgDisplay("User Role Id Already Exists").build());
					log.error("Error occurred : {}", errorBuild);
				}
			}

		}

		if (errorBuild.size() == 0) {
			return CommonUtils.successResponseList("Validation Success", userRoleResp);
		} else {
			return CommonUtils.failResponseList(InternalMsgRespEnum.ERR, errorBuild);
		}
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
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDUROSTAT")
						.activityName("Update userrole business object status")
						.activityDescription("This api is used to update userrole business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		UserRole userRole = this.userRoleRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Userrole RID"));

		userRole.setMainStatus(obj.getMainStatus());
		userRole.setSubStatus(obj.getSubStatus());
		this.userRoleRepository.save(userRole);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Userrole status updated successfully", null);
	}
}
