//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamDepartmentAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamDepartmentAssoc;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.TeamDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamDepartmentAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamDepartmentAssocServiceImpl implements TeamDepartmentAssocService {

	private final TeamDepartmentAssocRepository teamDepartmentAssocRepository;
	private final TeamRepository teamRepository;
	private final DepartmentRepository departmentRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createTeamDepartmentAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object teamDepartmentAssoc = map.get(Constants.DATA_ENTITY);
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
		List<TeamDepartmentAssoc> teamDepartmentAssocList = new ArrayList<>();
		
		if (teamDepartmentAssoc instanceof List<?>) {
			for (Object teamDepartmentAssocItem : (List<?>) teamDepartmentAssoc) {
				TeamDepartmentAssoc teamDepartmentAssocObj = CommonUtils.extractObject(teamDepartmentAssocItem,
						TeamDepartmentAssoc.class);
				teamDepartmentAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("CRETEMDPT")
									.activityName("Create Team Department Association").activityDescription("To create team department association").build(),teamDepartmentAssocObj,"CRE");
					counter++;
				}
				TeamDepartmentAssoc teamDepartmentAssocItem1 = createTeamDepartmentAssociationsBusinessLogic(teamDepartmentAssocObj);
				
				teamDepartmentAssocList.add(teamDepartmentAssocItem1);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
			
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Team-Department Associations");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponseList(msgConfig1.getDesc(), teamDepartmentAssocList);
		
	}

	private TeamDepartmentAssoc createTeamDepartmentAssociationsBusinessLogic(TeamDepartmentAssoc teamDepartmentAssoc) {
	
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
		Team team = this.teamRepository.findById(teamDepartmentAssoc.getTeamRid().getTeamRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
		Department department = this.departmentRepository
				.findById(teamDepartmentAssoc.getDepartmentRid().getDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		TeamDepartmentAssoc fetchedData = this.teamDepartmentAssocRepository.findByTeamRidAndDepartmentRid(team,
				department);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "team",
					"department");
			log.error("Error occurred : {}", msgConfig2);
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
			
		}

		teamDepartmentAssoc.setCreateCountry(ipInfo.getCountry(teamDepartmentAssoc.getCreateIP()));
		teamDepartmentAssoc.setCreateIP(ipInfo.getIpAddress(teamDepartmentAssoc.getCreateIP()));
		teamDepartmentAssoc.setCreateLocation(ipInfo.getLocation(teamDepartmentAssoc.getCreateIP()));
		teamDepartmentAssoc.setUpdateCountry(ipInfo.getCountry(teamDepartmentAssoc.getCreateIP()));
		teamDepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(teamDepartmentAssoc.getCreateIP()));
		teamDepartmentAssoc.setUpdateLocation(ipInfo.getLocation(teamDepartmentAssoc.getCreateIP()));
		TeamDepartmentAssoc savedData = this.teamDepartmentAssocRepository
				.save(teamDepartmentAssoc.createNewInstance());
		return (savedData);
	
	}

	@SneakyThrows
	@Override
	public Response getTeamsBasedOnDepartmentRids(Object object) {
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
		TeamDepartmentAssoc extractTeamDepartmentAssocObj = CommonUtils.extractObject(object, TeamDepartmentAssoc.class);
		extractTeamDepartmentAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETTEMONDEPT")
			.activityName("Get Teams").activityDescription("To get teams based on department RID").build(),extractTeamDepartmentAssocObj,"CRE");
		
		if (rids.getRids().size() > 0) {
			Set<Team> teams = new HashSet<>();
			for (String departmentRid : rids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
				Department department = this.departmentRepository.findById(departmentRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<TeamDepartmentAssoc> fetchedData = this.teamDepartmentAssocRepository
						.findByDepartmentRid(department);
				if (fetchedData.size() > 0) {
					for (TeamDepartmentAssoc teamDepartmentAssoc : fetchedData) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
						Team team = this.teamRepository.findById(teamDepartmentAssoc.getTeamRid().getTeamRid())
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

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "teams");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
				
			else {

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
	public Response getDepartmentsBasedOnTeamRids(Object object) {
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
		TeamDepartmentAssoc extractTeamDepartmentAssocObj = CommonUtils.extractObject(object, TeamDepartmentAssoc.class);
		extractTeamDepartmentAssocObj.setCreateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("GETDPTONTEM")
			.activityName("Get Department").activityDescription("To get department based on teams RID").build(),extractTeamDepartmentAssocObj,"CRE");
		if (rids.getRids().size() > 0) {
			Set<Department> departments = new HashSet<>();
			for (String teamRid : rids.getRids()) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Team");
				Team team = this.teamRepository.findById(teamRid).orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
				List<TeamDepartmentAssoc> fetchedData = this.teamDepartmentAssocRepository.findByTeamRid(team);
				if (fetchedData.size() > 0) {
					for (TeamDepartmentAssoc teamDepartmentAssoc : fetchedData) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"Department");
						Department department = this.departmentRepository
								.findById(teamDepartmentAssoc.getDepartmentRid().getDepartmentRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
						if ("ALL".equals(rids.getFilterType())) {
							departments.add(department);
						} else if ("ACT".equals(rids.getFilterType())) {
							if ("Y".equals(department.getIsActive())) {
								departments.add(department);
							}
						} else if ("INACT".equals(rids.getFilterType())) {
							if ("N".equals(department.getIsActive())) {
								departments.add(department);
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
			List<Department> departmentsList = new ArrayList<>(departments);
			if (departmentsList.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "department");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
				
			else {

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Departments");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), departmentsList);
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
	public Response deleteTeamDepartmentAssocRids(Object object) {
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
		TeamDepartmentAssoc extractTeamDepartmentAssocObj = CommonUtils.extractObject(object, TeamDepartmentAssoc.class);
		extractTeamDepartmentAssocObj.setUpdateUserId(userRid);
		
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("DLTTEMDEPT")
			.activityName("Delete Team Department Association").activityDescription("Delete team department association based on its RID").build(),extractTeamDepartmentAssocObj,"UPD");
		
		
		if (rids.getRids().size() > 0) {
			this.teamDepartmentAssocRepository.deleteAllById(rids.getRids());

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
