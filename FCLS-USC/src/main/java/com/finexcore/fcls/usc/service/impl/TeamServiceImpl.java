//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamServiceImpl							  //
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamBranchAssoc;
import com.finexcore.fcls.usc.data.entity.TeamDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.TeamSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.TeamTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.entity.TeamUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FetchDTO;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.TeamInquireDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.TeamBranchAssocRepository;
import com.finexcore.fcls.usc.repository.TeamDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.TeamTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.TeamUserAssocRepository;
import com.finexcore.fcls.usc.repository.TeamUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamBranchAssocService;
import com.finexcore.fcls.usc.service.TeamDepartmentAssocService;
import com.finexcore.fcls.usc.service.TeamService;
import com.finexcore.fcls.usc.service.TeamSubdepartmentAssocService;
import com.finexcore.fcls.usc.service.TeamTimeRegionAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class TeamServiceImpl implements TeamService {

	private final TeamRepository teamRepository;
	private final TeamTimeRegionAssocRepository teamTimeRegionAssocRepository;
	private final TeamBranchAssocRepository teamBranchAssocRepository;
	private final TeamUserAssocRepository teamUserAssocRepository;
	private final TeamDepartmentAssocRepository teamDepartmentAssocRepository;
	private final TeamSubdepartmentAssocRepository teamSubdepartmentAssocRepository;
	private final TeamUserRoleAssocRepository teamUserRoleAssocRepository;

	private final TeamTimeRegionAssocService teamTimeRegionAssocService;
	private final TeamBranchAssocService teamBranchAssocService;
	private final TeamDepartmentAssocService teamDepartmentAssocService;
	private final TeamSubdepartmentAssocService teamSubdepartmentAssocService;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final BranchRepository branchRepository;
	private final DepartmentRepository departmentRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final UserRoleRepository userRoleRepository;
	private final UsersRepository usersRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;

	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@SneakyThrows
	@Override
	public Response createTeam(Object object) {

		Response validateResult = validateTeams(object);
		if (validateResult.getStatusResponse().isSuccess()) {
			Map<String, Object> map = CommonUtils.getMap(object);
			Object teams = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			if (userId == null || userId.isBlank()) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
				throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
						msgConfig1.getDesc());
			}
			String userRid = appConfig.convertUserIdToUserRid(userId);
			//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
			int counter = 0;
			if (teams instanceof List<?>) {
				List<Team> teamResp = new ArrayList<Team>();
				for (Object teamItem : (List<?>) teams) {
					Team extractTeamObj = CommonUtils.extractObject(teamItem, Team.class);
					extractTeamObj.setCreateUserId(userRid);
					if (counter == 0) {
						commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
								.subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid)
								.activityCode("CRETEM").activityName("Create Team")
								.activityDescription("To create team").build(), extractTeamObj, "CRE");
						counter++;
					}
					Team createTeam1 = createTeamBusinessLogic(extractTeamObj);
					teamResp.add(createTeam1);
				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), teamResp);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
						msgConfig.getDesc());
			}
		} else {
			return validateResult;
		}
	}

	private Team createTeamBusinessLogic(Team team) {
		Team fetchedData = this.teamRepository.findByTeamCode(team.getTeamCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Team Code");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_37,
					msgConfig.getDesc());
		}
		// @This is the temporary fox for configuration ,Charm will fix
		team.setConfigurationRid("CH00000019");
		team.setCreateCountry(ipInfo.getCountry(team.getCreateIP()));
		team.setCreateIP(ipInfo.getIpAddress(team.getCreateIP()));
		team.setCreateLocation(ipInfo.getLocation(team.getCreateIP()));
		team.setUpdateCountry(ipInfo.getCountry(team.getCreateIP()));
		team.setUpdateIP(ipInfo.getIpAddress(team.getCreateIP()));
		team.setUpdateLocation(ipInfo.getLocation(team.getCreateIP()));
		Team savedData = this.teamRepository.save(team.createNewInstance());
		return (savedData);
	}

	@Override
	@SneakyThrows
	public Response activateOrInactivateTeam(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String actType = (String) map.get("actType");
		Team teamObj = CommonUtils.extractObject(object, Team.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		teamObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTTEM")
						.activityName("Activate or Inactivate Teams")
						.activityDescription("To activate or inactivate teams based on team RID").build(),
				teamObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamObj.getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		String isActive = team.getIsActive();
		if ("ACT".equals(actType)) {
			if ("N".equals(isActive)) {
				team.setIsActive("Y");
				team.setUpdateCountry(ipInfo.getCountry(teamObj.getCreateIP()));
				team.setUpdateIP(ipInfo.getIpAddress(teamObj.getCreateIP()));
				team.setUpdateLocation(ipInfo.getLocation(teamObj.getCreateIP()));
				this.teamRepository.save(team);
				CommonUtils.updateAuditFields(teamObj, team);
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponse(msgConfig2.getDesc(), null);
			} else {

				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponse(msgConfig2.getDesc(), null);
			}
		}

		else if ("INACT".equals(actType)) {

			Response response = checkAssociations(team);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;

			else {

				if ("Y".equals(isActive)) {
					team.setIsActive("N");
					team.setUpdateCountry(ipInfo.getCountry(teamObj.getCreateIP()));
					team.setUpdateIP(ipInfo.getIpAddress(teamObj.getCreateIP()));
					team.setUpdateLocation(ipInfo.getLocation(teamObj.getCreateIP()));
					this.teamRepository.save(team);
					CommonUtils.updateAuditFields(teamObj, team);
					MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig2.getDesc());
					return CommonUtils.successResponse(msgConfig2.getDesc(), null);
				} else {

					MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
					log.info(msgConfig2.getDesc());
					return CommonUtils.successResponse(msgConfig2.getDesc(), null);
				}
			}
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
					.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);

		}
	}

	@Override
	@SneakyThrows
	public Response getAllTeams(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		Team teamObj = CommonUtils.extractObject(object, Team.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		teamObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTEM")
				.activityName("Get all Teams").activityDescription("To get all teams based on team RID").build(),
				teamObj, "CRE");

		if ("ALL".equals(filterType)) {
			List<Team> fetchedData = this.teamRepository.findAll();
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "All teams");
			return CommonUtils.successResponseList(msgConfig2.getDesc(), fetchedData);
		} else if ("ACT".equals(filterType)) {
			List<Team> fetchedData = this.teamRepository.findByIsActive("Y");
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Active teams");
			return CommonUtils.successResponseList(msgConfig2.getDesc(), fetchedData);
		} else if ("INACT".equals(filterType)) {
			List<Team> fetchedData = this.teamRepository.findByIsActive("N");
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Inactive teams");
			return CommonUtils.successResponseList(msgConfig2.getDesc(), fetchedData);
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Activation Type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
					.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response fetchTeams(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		FetchDTO rids = CommonUtils.extractObject(object, FetchDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		Team extractTeamObj = CommonUtils.extractObject(object, Team.class);
		extractTeamObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("FETCHTEM")
			.activityName("Fetch Teams").activityDescription("To fetch all teams based on team RID").build(),extractTeamObj,"CRE");
		
		if (rids.getSubDepartmentRids().size() > 0) {
			RidDTO subDepartmentRids = new RidDTO();
			subDepartmentRids.setRids(rids.getSubDepartmentRids());
			subDepartmentRids.setFilterType(rids.getFilterType());
			map.put("rids", rids.getSubDepartmentRids());
			return this.teamSubdepartmentAssocService.getTeamsBasedOnSubDepartmentRids(map);
		} else if (rids.getDepartmentRids().size() > 0) {
			RidDTO departmentRids = new RidDTO();
			departmentRids.setRids(rids.getDepartmentRids());
			departmentRids.setFilterType(rids.getFilterType());
			map.put("rids", rids.getDepartmentRids());
			return this.teamDepartmentAssocService.getTeamsBasedOnDepartmentRids(map);
		} else if (rids.getBranchRids().size() > 0) {
			RidDTO branchRids = new RidDTO();
			branchRids.setRids(rids.getBranchRids());
			branchRids.setFilterType(rids.getFilterType());
			map.put("rids", rids.getBranchRids());
			return this.teamBranchAssocService.getTeamsBasedOnBranchRids(map);
		} else if (rids.getTimeRegionRids().size() > 0) {
			RidDTO timeRegionRids = new RidDTO();
			timeRegionRids.setRids(rids.getTimeRegionRids());
			timeRegionRids.setFilterType(rids.getFilterType());
			map.put("rids", rids.getTimeRegionRids());
			return this.teamTimeRegionAssocService.getTeamsBasedOnTimeRegionRids(map);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	public Response checkAssociations(Team team) {
		if (!(this.teamTimeRegionAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team -TimeRegion", "Teams", MsgID.SM_MSG_ID_68);
		} else if (!(this.teamBranchAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team-Branch", "Teams", MsgID.SM_MSG_ID_68);
		} else if (!(this.teamUserAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team-User", "Teams", MsgID.SM_MSG_ID_68);
		} else if (!(this.teamDepartmentAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team-Department", "Teams", MsgID.SM_MSG_ID_68);
		} else if (!(this.teamSubdepartmentAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team-SubDepartment", "Teams", MsgID.SM_MSG_ID_68);
		} else if (!(this.teamUserRoleAssocRepository.findByTeamRid(team).isEmpty())) {
			return messageConstruct("Team-Userrole", "Teams", MsgID.SM_MSG_ID_68);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
	}

	public Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " associations Exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);
	}

	@Override
	public Response getTeamInquireData(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String teamRid = (String) map.get("teamRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Team teamObj = CommonUtils.extractObject(object, Team.class);
		teamObj.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("TEAMINQR").activityName("Get Team Inquire Data")
						.activityDescription("This api is used to fetch team inquire data").build(),
				teamObj, "CRE");

		TeamInquireDTO obj = new TeamInquireDTO();

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		obj.setTeam(team);

		List<TeamTimeRegionAssoc> teamTimeRegionData = this.teamTimeRegionAssocRepository.findByTeamRid(team);
		if (!teamTimeRegionData.isEmpty()) {
			teamTimeRegionData.stream().forEach(each -> obj.getTimeRegions().add(each.getTimeRegionRid()));
		}

		List<TeamBranchAssoc> teamBranchData = this.teamBranchAssocRepository.findByTeamRid(team);
		if (!teamBranchData.isEmpty()) {
			teamBranchData.stream().forEach(each -> obj.getBranches().add(each.getBranchRid()));
		}

		List<TeamDepartmentAssoc> teamDepartmentData = this.teamDepartmentAssocRepository.findByTeamRid(team);
		if (!teamDepartmentData.isEmpty()) {
			teamDepartmentData.stream().forEach(each -> obj.getDepartments().add(each.getDepartmentRid()));
		}

		List<TeamSubdepartmentAssoc> teamSubDepartmentData = this.teamSubdepartmentAssocRepository.findByTeamRid(team);
		if (!teamSubDepartmentData.isEmpty()) {
			teamSubDepartmentData.stream().forEach(each -> obj.getSubDepartments().add(each.getSubDepartmentRid()));
		}

		List<TeamUserRoleAssoc> teamUserRoleData = this.teamUserRoleAssocRepository.findByTeamRid(team);
		if (!teamUserRoleData.isEmpty()) {
			teamUserRoleData.stream().forEach(each -> obj.getUserRoles().add(each.getUserRoleRid()));
		}

		List<TeamUserAssoc> teamUserData = this.teamUserAssocRepository.findByTeamRid(team);
		if (!teamUserData.isEmpty()) {
			teamUserData.stream().forEach(each -> obj.getUsers().add(each.getUserRid()));
		}
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Team inquire data fetched");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), obj);
	}

	@Override
	public Response getFilteredTeams(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("TEAMFLTDTA")
						.activityName("Fetch team filtered data")
						.activityDescription("This api is used to fetch the filtered data of teams").build(),
				userFilter, "CRE");

		List<Team> entireData = this.teamRepository.findAll();
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Fetched the teams data");
		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Team> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Team> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = teamRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList(msgConfig.getDesc(), filterEntities);
			}
			return CommonUtils.successResponseList(msgConfig.getDesc(), filteredData);

		} else {
			return CommonUtils.successResponse(msgConfig.getDesc(), entireData);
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
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Event Header");
		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", msgConfig.getId(),
						msgConfig.getDesc()));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("INITTEMUPD").activityName("Initiate team update")
						.activityDescription("This api is used to initiate update team").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		TeamInquireDTO newDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), TeamInquireDTO.class);
		
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Team");
		
		Team teamData = this.teamRepository.findById(newDto.getTeam().getTeamRid()).orElseThrow(
				() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", msgConfig1.getId(),msgConfig1.getDesc()));
		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(teamData, newDto.getTeam());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		// TIMEREGIONS
		List<TeamTimeRegionAssoc> timeRegionData = this.teamTimeRegionAssocRepository.findByTeamRid(teamData);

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
						eventHeader.getRidEvent(), "DELETE", each.getTeamTimeRegionRid());
				eventDetails.add(eventDetail);
			}
		});

		// BRANCH

		List<TeamBranchAssoc> branchData = this.teamBranchAssocRepository.findByTeamRid(teamData);

		List<String> oldBranches = branchData.stream().map(each -> each.getBranchRid().getBranchRid())
				.collect(Collectors.toList());
		for (Branch branch : newDto.getBranches()) {
			if (!oldBranches.contains(branch.getBranchRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("branch", null,
						"branchRid:" + branch.getBranchRid(), "Object", "CREATE", eventHeaderRid,
						eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newBranches = new ArrayList<>();
		newDto.getBranches().forEach(each -> {
			newBranches.add(each.getBranchRid());
		});

		branchData.stream().forEach(each -> {
			if (!newBranches.contains(each.getBranchRid().getBranchRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
						each.getBranchRid().getBranchRid(), null, null, null, eventHeaderRid, eventHeader.getRidEvent(),
						"DELETE", each.getTeamBranchRid());
				eventDetails.add(eventDetail);
			}
		});

		// DEPARTMENT

		List<TeamDepartmentAssoc> departmentData = this.teamDepartmentAssocRepository.findByTeamRid(teamData);

		List<String> oldDepartments = departmentData.stream().map(each -> each.getDepartmentRid().getDepartmentRid())
				.collect(Collectors.toList());
		for (Department department : newDto.getDepartments()) {
			if (!oldDepartments.contains(department.getDepartmentRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("department", null,
						"departmentRid:" + department.getDepartmentRid(), "Object", "CREATE", eventHeaderRid,
						eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newDepartments = new ArrayList<>();
		newDto.getDepartments().forEach(each -> {
			newDepartments.add(each.getDepartmentRid());
		});

		departmentData.stream().forEach(each -> {
			if (!newDepartments.contains(each.getDepartmentRid().getDepartmentRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid",
						each.getDepartmentRid().getDepartmentRid(), null, null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getTeamDepartmentRid());
				eventDetails.add(eventDetail);
			}
		});

		// SUB DEPARTMENT

		List<TeamSubdepartmentAssoc> subDepartmentData = this.teamSubdepartmentAssocRepository.findByTeamRid(teamData);

		List<String> oldSubDepartments = subDepartmentData.stream()
				.map(each -> each.getSubDepartmentRid().getSubDepartmentRid()).collect(Collectors.toList());

		for (SubDepartment subDepartment : newDto.getSubDepartments()) {
			if (!oldSubDepartments.contains(subDepartment.getSubDepartmentRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("subDepartment", null,
						"subDepartmentRid:" + subDepartment.getSubDepartmentRid(), "Object", "CREATE", eventHeaderRid,
						eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newSubDepartments = new ArrayList<>();
		newDto.getSubDepartments().forEach(each -> {
			newSubDepartments.add(each.getSubDepartmentRid());
		});

		subDepartmentData.stream().forEach(each -> {
			if (!newSubDepartments.contains(each.getSubDepartmentRid().getSubDepartmentRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("subDepartment", "subDepartmentRid",
						each.getSubDepartmentRid().getSubDepartmentRid(), null, null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getTeamSubdepartmentRid());
				eventDetails.add(eventDetail);
			}
		});

		// USER ROLES

		List<TeamUserRoleAssoc> userRoleData = this.teamUserRoleAssocRepository.findByTeamRid(teamData);

		List<String> oldUserRoles = userRoleData.stream().map(each -> each.getUserRoleRid().getUserRoleRid())
				.collect(Collectors.toList());

		for (UserRole userRole : newDto.getUserRoles()) {
			if (!oldUserRoles.contains(userRole.getUserRoleRid())) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("userRole", null,
						"userRoleRid:" + userRole.getUserRoleRid(), "Object", "CREATE", eventHeaderRid,
						eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		List<String> newUserRoles = new ArrayList<>();
		newDto.getUserRoles().forEach(each -> {
			newUserRoles.add(each.getUserRoleRid());
		});

		userRoleData.stream().forEach(each -> {
			if (!newUserRoles.contains(each.getUserRoleRid().getUserRoleRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("userRole", "userRoleRid",
						each.getUserRoleRid().getUserRoleRid(), null, null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getTeamUserRoleRid());
				eventDetails.add(eventDetail);
			}
		});

		// USERS

		List<TeamUserAssoc> userData = this.teamUserAssocRepository.findByTeamRid(teamData);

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
						"DELETE", each.getTeamUserRid());
				eventDetails.add(eventDetail);
			}
		});

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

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
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"Event header record");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("TEA")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
					"Event Header");
			throw new CustomException(msgConfig.getMsgType(), "Something went wrong", msgConfig.getId(), msgConfig.getDesc());
		}
		Team team = this.teamRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Team RID"));
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> teamData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// TEAM
			if (!eventDetail.getFieldType().equals("Object")) {
				teamData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
			// TIMEREGION
			else if (eventDetail.getFieldName().equals("timeRegion")) {
				processTeamAssociation(eventDetail, teamTimeRegionAssocRepository, team, null, timeRegionRepository,
						"timeRegionRid", TeamTimeRegionAssoc.class, eventHeader);
			}
			// BRANCH
			else if (eventDetail.getFieldName().equals("branch")) {
				processTeamAssociation(eventDetail, teamBranchAssocRepository, team, null, branchRepository,
						"branchRid", TeamBranchAssoc.class, eventHeader);
			}
			// DEPARTMENT
			else if (eventDetail.getFieldName().equals("department")) {
				processTeamAssociation(eventDetail, teamDepartmentAssocRepository, team, null, departmentRepository,
						"departmentRid", TeamDepartmentAssoc.class, eventHeader);
			}
			// SUBDEPARTMENT
			else if (eventDetail.getFieldName().equals("subDepartment")) {
				processTeamAssociation(eventDetail, teamSubdepartmentAssocRepository, team, null,
						subDepartmentRepository, "subDepartmentRid", TeamSubdepartmentAssoc.class, eventHeader);
			}
			// USERROLE
			else if (eventDetail.getFieldName().equals("userRole")) {
				processTeamAssociation(eventDetail, teamUserRoleAssocRepository, team, null, userRoleRepository,
						"userRoleRid", TeamUserRoleAssoc.class, eventHeader);
			}
			// USER
			else if (eventDetail.getFieldName().equals("user")) {
				processTeamAssociation(eventDetail, teamUserAssocRepository, team, null, usersRepository, "userRid",
						TeamUserAssoc.class, eventHeader);
			}

		}

		Team teamUpdatedObj = CommonUtils.extractObject(teamData, Team.class);
		Team updatedTeam = CommonUtils.mergeObjects(team, teamUpdatedObj);
		CommonUtils.moveCreateFieldsToUpdate(updatedTeam, eventHeader);
		this.teamRepository.save(updatedTeam);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);

		return CommonUtils.successResponse("Updated successfully", null);

	}

	@SuppressWarnings("unchecked")
	public <T, E> void processTeamAssociation(EventDetails eventDetail, JpaRepository<E, String> assocRepository,
			Object entityObject, String statusFieldNameUpdate, JpaRepository<T, String> repository, String entityRid,
			Class<E> entityType, EventHeader eventHeader) {

		if (eventDetail.getOperationType().equals("DELETE")) {
			String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
			assocRepository.deleteById(associationRid);
		} else if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(), "teamRid",
					entityObject, statusFieldNameUpdate);
			T entity = repository.findById(String.valueOf(preparedMap.get(entityRid))).orElseThrow(
					() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid entity RID"));

			preparedMap.put(entityRid, entity);
			E preparedObject = CommonUtils.prepareCreate(preparedMap, entityType);
			CommonUtils.createAuditFields(preparedObject, eventHeader);
			assocRepository.save(((GenericEntity<E>) preparedObject).createNewInstance());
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
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
						.activityDescription("This api is used to initiate update bank").build(),
				audit, "CRE");
		map.put("teamRid", eventHeader.getBusinessObjectRid());
		Object teamInquireDataOld = this.getTeamInquireData(CommonUtils.getObjectFromMap(map)).getContent().get(0);

		result.put("old", teamInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		TeamInquireDTO newDto = new TeamInquireDTO();
		Map<String, Object> teamData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// TEAM
			if (!eventDetail.getFieldType().equals("Object")) {
				teamData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
			// TIME REGION
			else if (eventDetail.getFieldName().equals("timeRegion")) {
				TimeRegion data = handleEntityEvent(eventDetail, TimeRegion.class, "timeRegionRid", null, null,
						timeRegionRepository);
				if (data != null) {
					newDto.getTimeRegions().add(data);
				}

			}
			// BRANCH
			else if (eventDetail.getFieldName().equals("branch")) {
				Branch data = handleEntityEvent(eventDetail, Branch.class, "branchRid", null, null, branchRepository);
				if (data != null) {
					newDto.getBranches().add(data);
				}

			}
			// DEPARTMENT
			else if (eventDetail.getFieldName().equals("department")) {
				Department data = handleEntityEvent(eventDetail, Department.class, "departmentRid", null, null,
						departmentRepository);
				if (data != null) {
					newDto.getDepartments().add(data);
				}

			}
			// SUB DEPARTMENT
			else if (eventDetail.getFieldName().equals("subDepartment")) {
				SubDepartment data = handleEntityEvent(eventDetail, SubDepartment.class, "subDepartmentRid", null, null,
						subDepartmentRepository);
				if (data != null) {
					newDto.getSubDepartments().add(data);
				}

			}
			// USER ROLE
			else if (eventDetail.getFieldName().equals("userRole")) {

				UserRole data = handleEntityEvent(eventDetail, UserRole.class, "userRoleRid", null, null,
						userRoleRepository);
				if (data != null) {
					newDto.getUserRoles().add(data);
				}

			}
			// USER
			else if (eventDetail.getFieldName().equals("user")) {
				UsersEntity data = handleEntityEvent(eventDetail, UsersEntity.class, "userRid", null, null,
						usersRepository);
				if (data != null) {
					newDto.getUsers().add(data);
				}

			}

		}
		Team teamObj = CommonUtils.extractObject(teamData, Team.class);
		newDto.setTeam(teamObj);
		result.put("new", newDto);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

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

	@Override
	public Response validateTeams(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teams = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig2.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig2.getDesc());
		}
		List<StatusRespError> errorBuild = new ArrayList<>();
		List<Team> teamResp = new ArrayList<Team>();
		if (teams.toString().isEmpty()) {
			errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
					.msgDisplay("No Input Data Found").build());
			log.error("Error occurred : {}", errorBuild);
		}

		if (teams instanceof List<?>) {

			for (Object teamItem : (List<?>) teams) {
				Team teamObj = CommonUtils.extractObject(teamItem, Team.class);
				String userRid = appConfig.convertUserIdToUserRid(userId);
				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
								.eventRid(null).userRid(userRid).activityCode("VALTEAM").activityName("Validate team")
								.activityDescription("To validate team using the RID").build(),
						teamObj, "CRE");

				//teamObj = teamObj.createNewInstance();
				Team fetchedData = this.teamRepository.findByTeamCode(teamObj.getTeamCode());
				teamResp.add(fetchedData);
				if (fetchedData != null && CommonUtils.checkIfEmpty(teamObj.getTeamRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002048")
							.msgDisplay("Team Code Already Exists").build());
					log.error("Error occurred : {}", errorBuild);
				}
			}

		}

		if (errorBuild.size() == 0) {
			return CommonUtils.successResponseList("Validation Success", teamResp);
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
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDTEASTAT")
						.activityName("Update team business object status")
						.activityDescription("This api is used to update team business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		Team team = this.teamRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Team RID"));

		team.setMainStatus(obj.getMainStatus());
		team.setSubStatus(obj.getSubStatus());
		this.teamRepository.save(team);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Team status updated successfully", null);

	}

}
