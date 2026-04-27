//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamUserRoleAssocServiceImpl				  //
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
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamUserRoleAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamUserRoleAssocServiceImpl implements TeamUserRoleAssocService {

	private final TeamUserRoleAssocRepository teamUserRoleAssocRepository;
	private final TeamRepository teamRepository;
	private final UserRoleRepository userRoleRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createTeamUserRoleAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamUserRoleAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamUserRoleAssoc> teamUserAssocList = new ArrayList<TeamUserRoleAssoc>();
		
		if (teamUserRoleAssoc instanceof List<?>) {
			for (Object teamUserAssocItem : (List<?>) teamUserRoleAssoc) {
				TeamUserRoleAssoc teamUserRoleAssocObj = CommonUtils.extractObject(teamUserAssocItem,
						TeamUserRoleAssoc.class);
				teamUserRoleAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("CRETEMUSROL")
									.activityName("Create Team User Role Association").activityDescription("To create team user role association").build(),teamUserRoleAssocObj,"CRE");
					counter++;
				}
				TeamUserRoleAssoc teamUserRoleAssoc1 = createTeamUserRoleAssociationsBusinessLogic(teamUserRoleAssocObj);
				
				teamUserAssocList.add(teamUserRoleAssoc1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Team-Userrole association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), teamUserAssocList);
	}

	private TeamUserRoleAssoc createTeamUserRoleAssociationsBusinessLogic(TeamUserRoleAssoc teamUserRoleAssoc) {

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamUserRoleAssoc.getTeamRid().getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "Internal Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User Role");
		UserRole userRole = this.userRoleRepository
				.findById(teamUserRoleAssoc.getUserRoleRid().getUserRoleRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "Internal Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		TeamUserRoleAssoc fetchedData = this.teamUserRoleAssocRepository.findByTeamRidAndUserRoleRid(team,
				userRole);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37,
					"team", "user role");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		teamUserRoleAssoc.setCreateCountry(ipInfo.getCountry(teamUserRoleAssoc.getCreateIP()));
		teamUserRoleAssoc.setCreateIP(ipInfo.getIpAddress(teamUserRoleAssoc.getCreateIP()));
		teamUserRoleAssoc.setCreateLocation(ipInfo.getLocation(teamUserRoleAssoc.getCreateIP()));
		teamUserRoleAssoc.setUpdateCountry(ipInfo.getCountry(teamUserRoleAssoc.getCreateIP()));
		teamUserRoleAssoc.setUpdateIP(ipInfo.getIpAddress(teamUserRoleAssoc.getCreateIP()));
		teamUserRoleAssoc.setUpdateLocation(ipInfo.getLocation(teamUserRoleAssoc.getCreateIP()));
		TeamUserRoleAssoc savedData = this.teamUserRoleAssocRepository
				.save(teamUserRoleAssoc.createNewInstance());
		return (savedData);

	}
	
	@SneakyThrows
	@Override
	public Response getTeamsBasedOnUserRoleRids(Object object) {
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
		TeamUserRoleAssoc extractTeamUserRoleAssocObj = CommonUtils.extractObject(object, TeamUserRoleAssoc.class);
		extractTeamUserRoleAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETTEMONUSROL")
			.activityName("Get Teams based on User Role RID").activityDescription("To get teams based on user role RID").build(),extractTeamUserRoleAssocObj,"CRE");
		
		if (userRoleRids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String userRoleRid : userRoleRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User Role");
				UserRole userRole = this.userRoleRepository.findById(userRoleRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "Internal Exception", MsgID.SM_MSG_ID_34,
								msgConfig.getDesc()));
				List<TeamUserRoleAssoc> fetchedData = this.teamUserRoleAssocRepository.findByUserRoleRid(userRole);
				if (fetchedData.size() > 0) {
					for (TeamUserRoleAssoc teamUserRoleAssoc : fetchedData) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(teamUserRoleAssoc.getTeamRid().getTeamRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "Internal Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(userRoleRids.getFilterType())) {
							teams.add(team);
						} else if ("ACT".equals(userRoleRids.getFilterType())) {
							if ("Y".equals(team.getIsActive())) {
								teams.add(team);
							}
						} else if ("INACT".equals(userRoleRids.getFilterType())) {
							if ("N".equals(team.getIsActive())) {
								teams.add(team);
							}
						} else {
							MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
									"filter type");
							StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
									.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
							log.error("Error occurred : {}", errorBuild);
							return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
						}

					}
				}
			}
			List<Team> teamsList = new ArrayList<>(teams);
			if (teamsList.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), teamsList);
			}

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response getUserRolesBasedOnTeamRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO teamRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamUserRoleAssoc extractTeamUserRoleAssocObj = CommonUtils.extractObject(object, TeamUserRoleAssoc.class);
		extractTeamUserRoleAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETUSROLONTEM")
			.activityName("Get User Role based on Team RID").activityDescription("To get user role based on team RID").build(),extractTeamUserRoleAssocObj,"CRE");
		
		if (teamRids.getRids().size() > 0) {
			Set<UserRole> userRoles = new HashSet<>();
			for (String teamRid : teamRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"Internal Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamUserRoleAssoc> fetchedData = this.teamUserRoleAssocRepository.findByTeamRid(team);
				if (fetchedData.size() > 0) {
					for (TeamUserRoleAssoc teamUserRoleAssoc : fetchedData) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"User Role");
						UserRole userRole = this.userRoleRepository
								.findById(teamUserRoleAssoc.getUserRoleRid().getUserRoleRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "Internal Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(teamRids.getFilterType())) {
							userRoles.add(userRole);
						} else if ("ACT".equals(teamRids.getFilterType())) {
							if ("Y".equals(userRole.getIsActive())) {
								userRoles.add(userRole);
							}
						} else if ("INACT".equals(teamRids.getFilterType())) {
							if ("N".equals(userRole.getIsActive())) {
								userRoles.add(userRole);
							}
						} else {
							MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
									"filter type");
							StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
									.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
							log.error("Error occurred : {}", errorBuild);
							return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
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

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response deleteTeamUserRoleAssocRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO teamUserRoleAssocRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamUserRoleAssoc extractTeamUserRoleAssocObj = CommonUtils.extractObject(object, TeamUserRoleAssoc.class);
		extractTeamUserRoleAssocObj.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("DLTTEMUSROL")
						.activityName("Delete Team User Role Association")
						.activityDescription("To delete team user role associations based on its RID").build(),
				extractTeamUserRoleAssocObj, "UPD");

		if (teamUserRoleAssocRids.getRids().size() > 0) {
			this.teamUserRoleAssocRepository.deleteAllById(teamUserRoleAssocRids.getRids());
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Deleted the records");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

}
