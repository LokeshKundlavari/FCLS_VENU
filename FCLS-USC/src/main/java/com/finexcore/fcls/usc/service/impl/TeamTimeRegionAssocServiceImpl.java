//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamTimeRegionAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.TeamTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamTimeRegionAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamTimeRegionAssocServiceImpl implements TeamTimeRegionAssocService {

	private final TeamRepository teamRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final TeamTimeRegionAssocRepository teamTimeRegionAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@Override
	@SneakyThrows
	public Response createTeamTimeRegionAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamTimeRegionAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamTimeRegionAssoc> teamTimeRegionAssocList = new ArrayList<TeamTimeRegionAssoc>();
		if (teamTimeRegionAssoc instanceof List<?>) {
			for (Object teamTimeRegionAssocItem : (List<?>) teamTimeRegionAssoc) {
				TeamTimeRegionAssoc teamTimeRegionAssocObj = CommonUtils.extractObject(teamTimeRegionAssocItem,
						TeamTimeRegionAssoc.class);
				teamTimeRegionAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("CRETEMTIM")
									.activityName("Create Team Time Region Association").activityDescription("To create team time region association").build(),teamTimeRegionAssocObj,"CRE");
					counter++;
				}
				TeamTimeRegionAssoc teamTimeRegionAssoc1 = createTeamTimeRegionAssociationsBusinessLogic(teamTimeRegionAssocObj);
				
				teamTimeRegionAssocList.add(teamTimeRegionAssoc1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Team-Time Region association");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), teamTimeRegionAssocList);
	}

	private TeamTimeRegionAssoc createTeamTimeRegionAssociationsBusinessLogic(TeamTimeRegionAssoc teamTimeRegionAssoc) {

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		TimeRegion timeRegion = this.timeRegionRepository.findById(teamTimeRegionAssoc.getTimeRegionRid().getTimeRegionRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamTimeRegionAssoc.getTeamRid().getTeamRid()).orElseThrow(
				() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		TeamTimeRegionAssoc fetchedData = this.teamTimeRegionAssocRepository.findByTeamRidAndTimeRegionRid(team,
				timeRegion);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "team", "time-region");
			log.error("Error occurred : {}", msgConfig2);
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		teamTimeRegionAssoc.setCreateCountry(ipInfo.getCountry(teamTimeRegionAssoc.getCreateIP()));
		teamTimeRegionAssoc.setCreateIP(ipInfo.getIpAddress(teamTimeRegionAssoc.getCreateIP()));
		teamTimeRegionAssoc.setCreateLocation(ipInfo.getLocation(teamTimeRegionAssoc.getCreateIP()));
		teamTimeRegionAssoc.setUpdateCountry(ipInfo.getCountry(teamTimeRegionAssoc.getCreateIP()));
		teamTimeRegionAssoc.setUpdateIP(ipInfo.getIpAddress(teamTimeRegionAssoc.getCreateIP()));
		teamTimeRegionAssoc.setUpdateLocation(ipInfo.getLocation(teamTimeRegionAssoc.getCreateIP()));
		TeamTimeRegionAssoc savedData = this.teamTimeRegionAssocRepository.save(teamTimeRegionAssoc.createNewInstance());
		return (savedData);

	}
	
	@Override
	@SneakyThrows
	public Response getTeamsBasedOnTimeRegionRids(Object object) {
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
		TeamTimeRegionAssoc extractTeamTimeRegionAssocObj = CommonUtils.extractObject(object, TeamTimeRegionAssoc.class);
		extractTeamTimeRegionAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTEMONTIM")
			.activityName("Get Teams based on Time Region RID").activityDescription("To get teams based on time region RID").build(),extractTeamTimeRegionAssocObj,"CRE");
		
		if (rids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String timeRegionRid : rids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
				TimeRegion timeRegion = this.timeRegionRepository.findById(timeRegionRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamTimeRegionAssoc> fetchedAssociations = this.teamTimeRegionAssocRepository
						.findByTimeRegionRid(timeRegion);
				if (fetchedAssociations.size() > 0) {
					for (TeamTimeRegionAssoc each : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(each.getTeamRid().getTeamRid())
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
							StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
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
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "List of Teams");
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

	@Override
	@SneakyThrows
	public Response getTimeRegionsBasedOnTeamRids(Object object) {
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
		TeamTimeRegionAssoc extractTeamTimeRegionAssocObj = CommonUtils.extractObject(object, TeamTimeRegionAssoc.class);
		extractTeamTimeRegionAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTIMONTEM")
			.activityName("Get Time Region based on Team RID").activityDescription("To get time region based on branch RID").build(),extractTeamTimeRegionAssocObj,"CRE");
		
		if (rids.getRids().size() > 0) {
			Set<TimeRegion> timeregions = new HashSet<>();
			for (String teamRid : rids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamTimeRegionAssoc> fetchedAssociations = this.teamTimeRegionAssocRepository.findByTeamRid(team);
				if (fetchedAssociations.size() > 0) {

					for (TeamTimeRegionAssoc each : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"Time Region");
						TimeRegion timeRegion = this.timeRegionRepository
								.findById(each.getTimeRegionRid().getTimeRegionRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(rids.getFilterType())) {
							timeregions.add(timeRegion);
						} else if ("ACT".equals(rids.getFilterType())) {
							if ("Y".equals(timeRegion.getIsActive())) {
								timeregions.add(timeRegion);
							}
						} else if ("INACT".equals(rids.getFilterType())) {
							if ("N".equals(timeRegion.getIsActive())) {
								timeregions.add(timeRegion);
							}
						} else {
							MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
									"filter type");
							StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getDesc())
									.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
							log.error("Error occurred : {}", errorBuild);
							return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
						}
					}

				}
			}
			List<TimeRegion> timeRegionList = new ArrayList<>(timeregions);
			if (timeRegionList.isEmpty()) {

				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Time Regions");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponse(msgConfig2.getDesc(), null);
			} else {

				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
						"List of Time Regions");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponseList(msgConfig2.getDesc(), timeRegionList);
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
	public Response deleteTeamTimeRegionAssocRids(Object object) {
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
		TeamTimeRegionAssoc extractTeamTimeRegionAssocObj = CommonUtils.extractObject(object, TeamTimeRegionAssoc.class);
		extractTeamTimeRegionAssocObj.setUpdateUserId(userRid);
		
			commonUtils.createAuditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("DLTTEMTIM")
							.activityName("Delete Team Time Region Association").activityDescription("To delete team time region associations based on its RID").build(),extractTeamTimeRegionAssocObj,"UPD");
		
		if (rids.getRids().size() > 0) {
			this.teamTimeRegionAssocRepository.deleteAllById(rids.getRids());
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
