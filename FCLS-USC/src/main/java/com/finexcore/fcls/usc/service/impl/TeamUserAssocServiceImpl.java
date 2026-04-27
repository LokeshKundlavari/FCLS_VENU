//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamUserAssocServiceImpl					  //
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
import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamUserAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamUserAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamUserAssocServiceImpl implements TeamUserAssocService {

	private final TeamUserAssocRepository teamUserAssocRepository;
	private final TeamRepository teamRepository;
	private final UsersRepository userRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response createTeamUserAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamUserAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamUserAssoc> teamUserAssocList = new ArrayList<TeamUserAssoc>();
		if (teamUserAssoc instanceof List<?>) {
			for (Object teamUserAssocItem : (List<?>) teamUserAssoc) {
				TeamUserAssoc teamUserAssocObj = CommonUtils.extractObject(teamUserAssocItem,
						TeamUserAssoc.class);
				teamUserAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CRETEMUSR")
									.activityName("Create Team User Association").activityDescription("To create team user association").build(),teamUserAssocObj,"CRE");
					counter++;
				}
				TeamUserAssoc teamUserAssoc1 = createTeamUserAssociationsBusinessLogic(teamUserAssocObj);
				
				teamUserAssocList.add(teamUserAssoc1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Team User association");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), teamUserAssocList);
	}
	
	private TeamUserAssoc createTeamUserAssociationsBusinessLogic(TeamUserAssoc teamUserAssoc) {

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamUserAssoc.getTeamRid().getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity user = this.userRepository.findById(teamUserAssoc.getUserRid().getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		TeamUserAssoc fetchedData = this.teamUserAssocRepository.findByTeamRidAndUserRid(team, user);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "team", "user");
			log.error("Error occurred : {}", msgConfig2);
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		teamUserAssoc.setCreateCountry(ipInfo.getCountry(teamUserAssoc.getCreateIP()));
		teamUserAssoc.setCreateIP(ipInfo.getIpAddress(teamUserAssoc.getCreateIP()));
		teamUserAssoc.setCreateLocation(ipInfo.getLocation(teamUserAssoc.getCreateIP()));
		teamUserAssoc.setUpdateCountry(ipInfo.getCountry(teamUserAssoc.getCreateIP()));
		teamUserAssoc.setUpdateIP(ipInfo.getIpAddress(teamUserAssoc.getCreateIP()));
		teamUserAssoc.setUpdateLocation(ipInfo.getLocation(teamUserAssoc.getCreateIP()));
		TeamUserAssoc savedData = this.teamUserAssocRepository.save(teamUserAssoc.createNewInstance());
		return (savedData);

	}

	@SneakyThrows
	@Override
	public Response getTeamsBasedOnUserRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO rids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamUserAssoc extractTeamUserAssocObj = CommonUtils.extractObject(object, TeamUserAssoc.class);
		extractTeamUserAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("GETTEMONUSR")
			.activityName("Get Teams based on User RID").activityDescription("To get teams based on user RID").build(),extractTeamUserAssocObj,"CRE");
		
		if (rids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String rid : rids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
				UsersEntity user = this.userRepository.findById(rid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamUserAssoc> fetchedAssociations = this.teamUserAssocRepository.findByUserRid(user);
				if (fetchedAssociations.size() > 0) {
					for (TeamUserAssoc teamUserAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(teamUserAssoc.getTeamRid().getTeamRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(rids.getFilterType())) {
							teams.add(team);
						} else if ("ACT".equals(rids.getFilterType())) {
							if ("Y".equals(team.getIsActive())) {
								teams.add(team);
							}
						} else if ("INACT".equals(rids.getFilterType())) {
							if ("N".equals(team.getIsActive())) {
								teams.add(team);
							}
						} else {
							MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
									"filter type");
							StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
									.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
							log.error("Error occurred : {}", errorBuild);
							return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
						}
					}

				}

			}
			List<Team> teamList = new ArrayList<>(teams);
			if (teamList.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), teamList);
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
	public Response getUsersBasedOnTeamRids(Object object) {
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
		TeamUserAssoc extractTeamUserAssocObj = CommonUtils.extractObject(object, TeamUserAssoc.class);
		extractTeamUserAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("GETUSRONTEM")
			.activityName("Get Users based on Team RID").activityDescription("To get users based on team RID").build(),extractTeamUserAssocObj,"CRE");
		
		if (teamRids.getRids().size() > 0) {
			Set<UsersEntity> users = new HashSet<>();
			for (String teamRid : teamRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamUserAssoc> fetchedData = this.teamUserAssocRepository.findByTeamRid(team);
				if (fetchedData.size() > 0) {

					for (TeamUserAssoc teamUserAssoc : fetchedData) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
						UsersEntity user = this.userRepository.findById(teamUserAssoc.getUserRid().getUserRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(teamRids.getFilterType())) {
							users.add(user);
						} else if ("ACT".equals(teamRids.getFilterType())) {
							if ("Y".equals(user.getIsActive())) {
								users.add(user);
							}
						} else if ("INACT".equals(teamRids.getFilterType())) {
							if ("N".equals(user.getIsActive())) {
								users.add(user);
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
			List<UsersEntity> usersList = new ArrayList<>(users);
			if (usersList.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "User");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), usersList);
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
	public Response deleteTeamUserAssocRids(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO teamUserAssocRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamUserAssoc extractTeamUserAssocObj = CommonUtils.extractObject(object, TeamUserAssoc.class);
		extractTeamUserAssocObj.setUpdateUserId(userRid);
		
			commonUtils.createAuditRecord(
					Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("DLTTEMUSR")
							.activityName("Delete Team User Association").activityDescription("To delete team user associations based on its RID").build(),extractTeamUserAssocObj,"UPD");
		
		if (teamUserAssocRids.getRids().size() > 0) {
			this.teamUserAssocRepository.deleteAllById(teamUserAssocRids.getRids());
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Deleted the records");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error(msgConfig.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

}
