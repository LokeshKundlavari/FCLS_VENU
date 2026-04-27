//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamBranchAssocServiceImpl				  //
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
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamBranchAssoc;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.TeamBranchAssocRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamBranchAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamBranchAssocServiceImpl implements TeamBranchAssocService {

	private final TeamRepository teamRepository;
	private final BranchRepository branchRepository;
	private final TeamBranchAssocRepository teamBranchAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@Override
	@SneakyThrows
	public Response createTeamBranchAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamBranchAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamBranchAssoc> teamBranchAssocList = new ArrayList<TeamBranchAssoc>();
		if (teamBranchAssoc instanceof List<?>) {
			for (Object teamBranchAssocItem : (List<?>) teamBranchAssoc) {
				TeamBranchAssoc teamBranchAssocObj = CommonUtils.extractObject(teamBranchAssocItem,
						TeamBranchAssoc.class);
				teamBranchAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("CRETEMBRN")
									.activityName("Create Team Branch Association").activityDescription("To create team branch association").build(),teamBranchAssocObj,"CRE");
					counter++;
				}
				TeamBranchAssoc teamBranchAssoc1 = createTeamBranchAssociationsBusinessLogic(teamBranchAssocObj);
				
				teamBranchAssocList.add(teamBranchAssoc1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Team-Branch association");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponseList(msgConfig1.getDesc(), teamBranchAssocList);

	}

	private TeamBranchAssoc createTeamBranchAssociationsBusinessLogic(TeamBranchAssoc teamBranchAssoc) {

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamBranchAssoc.getTeamRid().getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
		Branch branch = this.branchRepository.findById(teamBranchAssoc.getBranchRid().getBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		TeamBranchAssoc fetchedData = this.teamBranchAssocRepository.findByTeamRidAndBranchRid(team, branch);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "team", "branch");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		teamBranchAssoc.setCreateCountry(ipInfo.getCountry(teamBranchAssoc.getCreateIP()));
		teamBranchAssoc.setCreateIP(ipInfo.getIpAddress(teamBranchAssoc.getCreateIP()));
		teamBranchAssoc.setCreateLocation(ipInfo.getLocation(teamBranchAssoc.getCreateIP()));
		teamBranchAssoc.setUpdateCountry(ipInfo.getCountry(teamBranchAssoc.getCreateIP()));
		teamBranchAssoc.setUpdateIP(ipInfo.getIpAddress(teamBranchAssoc.getCreateIP()));
		teamBranchAssoc.setUpdateLocation(ipInfo.getLocation(teamBranchAssoc.getCreateIP()));
		TeamBranchAssoc savedData = this.teamBranchAssocRepository.save(teamBranchAssoc.createNewInstance());
		return (savedData);

	}

	@SneakyThrows
	@Override
	public Response getTeamsBasedOnBranchRids(Object object) {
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
		TeamBranchAssoc extractTeamBranchAssocObj = CommonUtils.extractObject(object, TeamBranchAssoc.class);
		extractTeamBranchAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTEMONBRN")
			.activityName("Get Teams based on Branch RID").activityDescription("To get teams based on branch RID").build(),extractTeamBranchAssocObj,"CRE");
		if (rids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String branchRid : rids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
				Branch branch = this.branchRepository.findById(branchRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamBranchAssoc> fetchedAssociations = this.teamBranchAssocRepository.findByBranchRid(branch);
				if (fetchedAssociations.size() > 0) {
					for (TeamBranchAssoc teamBranch : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(teamBranch.getTeamRid().getTeamRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
										"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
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

				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Teams");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}

			else {

				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Teams");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponseList(msgConfig1.getDesc(), teamList);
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
	public Response getBranchesBasedOnTeamRids(Object object) {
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
		TeamBranchAssoc extractTeamBranchAssocObj = CommonUtils.extractObject(object, TeamBranchAssoc.class);
		extractTeamBranchAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETBRNONTEM")
							.activityName("Get Branches based on Team RID").activityDescription("To get branches based on team RID").build(),extractTeamBranchAssocObj,"CRE");
		if (rids.getRids().size() > 0) {
			Set<Branch> branches = new HashSet<>();
			for (String teamRid : rids.getRids()) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid)
						.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
				List<TeamBranchAssoc> fetchedAssociations = this.teamBranchAssocRepository.findByTeamRid(team);
				if (fetchedAssociations.size() > 0) {
					for (TeamBranchAssoc teamBranchAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"Branch");
						Branch branch = this.branchRepository.findById(teamBranchAssoc.getBranchRid().getBranchRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
										"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
						if ("ALL".equals(rids.getFilterType())) {
							branches.add(branch);
						} else if ("ACT".equals(rids.getFilterType())) {
							if ("Y".equals(branch.getIsActive())) {
								branches.add(branch);
							}
						} else if ("INACT".equals(rids.getFilterType())) {
							if ("N".equals(branch.getIsActive())) {
								branches.add(branch);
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
			List<Branch> branchesList = new ArrayList<>(branches);
			if (branchesList.isEmpty()) {

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branches");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}

			else {

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Branches");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), branchesList);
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
	public Response deleteTeamBranchAssocRids(Object object) {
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
		TeamBranchAssoc extractTeamBranchAssocObj = CommonUtils.extractObject(object, TeamBranchAssoc.class);
		extractTeamBranchAssocObj.setUpdateUserId(userRid);
		
		commonUtils.createAuditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("DLTTEMBRN")
							.activityName("Delete Team Branch Association").activityDescription("To delete team branch associations based on its RID").build(),extractTeamBranchAssocObj,"UPD");
		if (rids.getRids().size() > 0) {
			this.teamBranchAssocRepository.deleteAllById(rids.getRids());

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
