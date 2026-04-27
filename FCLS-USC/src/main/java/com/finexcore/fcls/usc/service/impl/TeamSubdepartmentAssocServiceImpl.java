//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamSubdepartmentAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamSubdepartmentAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamSubdepartmentAssocServiceImpl implements TeamSubdepartmentAssocService {

	private final TeamSubdepartmentAssocRepository teamSubdepartmentAssocRepository;
	private final TeamRepository teamRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response createTeamSubDepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamSubDepartmentAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamSubdepartmentAssoc> teamSubDepartmentAssocList = new ArrayList<>();
		
		if (teamSubDepartmentAssoc instanceof List<?>) {
			for (Object teamSubDepartmentAssocItem : (List<?>) teamSubDepartmentAssoc) {
				TeamSubdepartmentAssoc teamSubDepartmentAssocObj = CommonUtils.extractObject(teamSubDepartmentAssocItem,
						TeamSubdepartmentAssoc.class);
				teamSubDepartmentAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("CRETEMSUBDPT")
									.activityName("Create Team Sub-Department Association").activityDescription("To create team sub-department association").build(),teamSubDepartmentAssocObj,"CRE");
					counter++;
				}
				TeamSubdepartmentAssoc teamSubDepartmentAssocItem1 = createTeamSubDepartmentAssociationsBusinessLogic(teamSubDepartmentAssocObj);
				
				teamSubDepartmentAssocList.add(teamSubDepartmentAssocItem1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Team Subdepartment Associations");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), teamSubDepartmentAssocList);
	

	}
	
	private TeamSubdepartmentAssoc createTeamSubDepartmentAssociationsBusinessLogic(TeamSubdepartmentAssoc teamSubdepartmentAssoc) {
															
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamSubdepartmentAssoc.getTeamRid().getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Subdepartment");
		SubDepartment subDepartment = this.subDepartmentRepository
				.findById(teamSubdepartmentAssoc.getSubDepartmentRid().getSubDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		TeamSubdepartmentAssoc fetchedData = this.teamSubdepartmentAssocRepository
				.findByTeamRidAndSubDepartmentRid(team, subDepartment);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_34, "team",
					"sub-department");
			log.error("Error occurred : {}", msgConfig2);
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		teamSubdepartmentAssoc.setCreateCountry(ipInfo.getCountry(teamSubdepartmentAssoc.getCreateIP()));
		teamSubdepartmentAssoc.setCreateIP(ipInfo.getIpAddress(teamSubdepartmentAssoc.getCreateIP()));
		teamSubdepartmentAssoc.setCreateLocation(ipInfo.getLocation(teamSubdepartmentAssoc.getCreateIP()));
		teamSubdepartmentAssoc.setUpdateCountry(ipInfo.getCountry(teamSubdepartmentAssoc.getCreateIP()));
		teamSubdepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(teamSubdepartmentAssoc.getCreateIP()));
		teamSubdepartmentAssoc.setUpdateLocation(ipInfo.getLocation(teamSubdepartmentAssoc.getCreateIP()));
		TeamSubdepartmentAssoc savedData = this.teamSubdepartmentAssocRepository
				.save(teamSubdepartmentAssoc.createNewInstance());
		return (savedData);
	
	}

	@SneakyThrows
	@Override
	public Response getTeamsBasedOnSubDepartmentRids(Object object) {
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
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamSubdepartmentAssoc extractTeamSubdepartmentAssocObj = CommonUtils.extractObject(object, TeamSubdepartmentAssoc.class);
		extractTeamSubdepartmentAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTEMONSUBDEPT")
			.activityName("Get Teams based on Sub-Department RIDs").activityDescription("To get teams based on sub-department RID").build(),extractTeamSubdepartmentAssocObj,"CRE");
		
		
		if (subDepartmentRids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String subDepartmentRid : subDepartmentRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Subdepartment");
				SubDepartment subDepartment = this.subDepartmentRepository.findById(subDepartmentRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamSubdepartmentAssoc> fetchedAssociations = this.teamSubdepartmentAssocRepository
						.findBySubDepartmentRid(subDepartment);
				if (fetchedAssociations.size() > 0) {
					for (TeamSubdepartmentAssoc teamSubdepartmentAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(teamSubdepartmentAssoc.getTeamRid().getTeamRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(subDepartmentRids.getFilterType())) {
							teams.add(team);
						} else if ("ACT".equals(subDepartmentRids.getFilterType())) {
							if ("Y".equals(team.getIsActive())) {
								teams.add(team);
							}
						} else if ("INACT".equals(subDepartmentRids.getFilterType())) {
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
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "teams");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponse(msgConfig2.getDesc(), null);
			}

			else {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Teams");
				log.info(msgConfig2.getDesc());
				return CommonUtils.successResponseList(msgConfig2.getDesc(), teamList);
			}

		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
					.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();

			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response getSubDepartmentsBasedOnTeamRids(Object object) {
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
		TeamSubdepartmentAssoc extractTeamSubdepartmentAssocObj = CommonUtils.extractObject(object, TeamSubdepartmentAssoc.class);
		extractTeamSubdepartmentAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETSUBDPTONTEM")
			.activityName("Get Sub-Department based on Team Rids").activityDescription("To get sub-department based on teams RIDs").build(),extractTeamSubdepartmentAssocObj,"CRE");
		
		if (teamRids.getRids().size() > 0) {
			Set<SubDepartment> subDepartments = new HashSet<>();
			for (String teamRid : teamRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamSubdepartmentAssoc> fetchedAssociations = this.teamSubdepartmentAssocRepository
						.findByTeamRid(team);
				if (fetchedAssociations.size() > 0) {
					for (TeamSubdepartmentAssoc teamSubdepartmentAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"Subdepartment");
						SubDepartment subDepartment = this.subDepartmentRepository
								.findById(teamSubdepartmentAssoc.getSubDepartmentRid().getSubDepartmentRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(teamRids.getFilterType())) {
							subDepartments.add(subDepartment);
						} else if ("ACT".equals(teamRids.getFilterType())) {
							if ("Y".equals(subDepartment.getIsActive())) {
								subDepartments.add(subDepartment);
							}
						} else if ("INACT".equals(teamRids.getFilterType())) {
							if ("N".equals(subDepartment.getIsActive())) {
								subDepartments.add(subDepartment);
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
			List<SubDepartment> subDepartmentsList = new ArrayList<>(subDepartments);
			if (subDepartmentsList.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "subdepartment");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
						"Subdepartments");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentsList);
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
	public Response deleteTeamSubDepartmentAssocs(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO teamSubDepartmentAssocRids = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		TeamSubdepartmentAssoc extractTeamSubdepartmentAssocObj = CommonUtils.extractObject(object, TeamSubdepartmentAssoc.class);
		extractTeamSubdepartmentAssocObj.setUpdateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("DLTTEMSUBDEPT")
			.activityName("Delete Team Sub-Department Association").activityDescription("Delete team sub-department association based on its RID").build(),extractTeamSubdepartmentAssocObj,"UPD");
	
		if (teamSubDepartmentAssocRids.getRids().size() > 0) {
			this.teamSubdepartmentAssocRepository.deleteAllById(teamSubDepartmentAssocRids.getRids());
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
