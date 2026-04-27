//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubdepartmentUserRoleAssocServiceImpl		  //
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
import com.finexcore.fcls.usc.data.entity.SubdepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.SubdepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.SubdepartmentUserRoleAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubdepartmentUserRoleAssocServiceImpl implements SubdepartmentUserRoleAssocService {

	private final SubdepartmentUserRoleAssocRepository subdepartmentUserRoleAssocRepository;
	private final SubDepartmentRepository subdepartmentRepository;
	private final UserRoleRepository userRoleRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createSubDepartmentUserRoleAssociations(
			Object subDepartmentUserRoleAssocsObj) {
		Map<String, Object> map = CommonUtils.getMap(subDepartmentUserRoleAssocsObj);
		Object subDepartmentUserRoleAssoc = map.get(Constants.DATA_ENTITY);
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
		if (subDepartmentUserRoleAssoc instanceof List<?>) {
			List<SubdepartmentUserRoleAssoc> subdepartmentUserRoleAssocList = new ArrayList<SubdepartmentUserRoleAssoc>();
			for (Object subDepartmentUserRoleAssocItem : (List<?>) subDepartmentUserRoleAssoc) {
				SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc = CommonUtils.extractObject(subDepartmentUserRoleAssocItem, SubdepartmentUserRoleAssoc.class);
				subdepartmentUserRoleAssoc.setCreateUserId(userRid);
				SubdepartmentUserRoleAssoc createsubdepartmentUserRoleAssoc1 = createSubDepartmentUserRoleAssociationsBusinessLogic(subdepartmentUserRoleAssoc);
				if(counter == 0) {
					
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("CRESDEPTUSROL")
									.activityName("Create Time Region User Role Association").activityDescription("To create time region user role association").build(),subdepartmentUserRoleAssoc,"CRE");
					counter++;
				}
				subdepartmentUserRoleAssocList.add(createsubdepartmentUserRoleAssoc1);
			}
			
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Subdepartment - UserRole Association");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponseList(msgConfig1.getDesc(), subdepartmentUserRoleAssocList);

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
			
		}
	}
	
	private SubdepartmentUserRoleAssoc createSubDepartmentUserRoleAssociationsBusinessLogic(SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc) {
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User Role");
		UserRole userRole = this.userRoleRepository
				.findById(subdepartmentUserRoleAssoc.getUserRoleRid().getUserRoleRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Subdepartment");
		SubDepartment subDepartment = this.subdepartmentRepository
				.findById(subdepartmentUserRoleAssoc.getSubDepartmentRid().getSubDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc1 = this.subdepartmentUserRoleAssocRepository
				.findBySubDepartmentRidAndUserRoleRid(subDepartment, userRole);
		if (subdepartmentUserRoleAssoc1 != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38,
					"userrole", "subdepartment");
			log.error("Error occurred : {}", msgConfig2.getDesc());
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		subdepartmentUserRoleAssoc =subdepartmentUserRoleAssoc.createNewInstance();

		subdepartmentUserRoleAssoc.setIsMainUserRole(CommonUtils.defaultIfEmpty(subdepartmentUserRoleAssoc.getIsMainUserRole(), "N"));
		subdepartmentUserRoleAssoc.setCreateCountry(ipInfo.getCountry(subdepartmentUserRoleAssoc.getCreateIP()));
		subdepartmentUserRoleAssoc.setCreateIP(ipInfo.getIpAddress(subdepartmentUserRoleAssoc.getCreateIP()));
		subdepartmentUserRoleAssoc.setCreateLocation(ipInfo.getLocation(subdepartmentUserRoleAssoc.getCreateIP()));
		subdepartmentUserRoleAssoc.setUpdateCountry(ipInfo.getCountry(subdepartmentUserRoleAssoc.getCreateIP()));
		subdepartmentUserRoleAssoc.setUpdateIP(ipInfo.getIpAddress(subdepartmentUserRoleAssoc.getCreateIP()));
		subdepartmentUserRoleAssoc.setUpdateLocation(ipInfo.getLocation(subdepartmentUserRoleAssoc.getCreateIP()));
		return this.subdepartmentUserRoleAssocRepository
				.save(subdepartmentUserRoleAssoc);
		
	}

	@SneakyThrows
	@Override
	public Response markAsMainUserRole(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String subDepartmentUserRoleRid = (String) map.get("subDepartmentUserRoleRid");
		SubdepartmentUserRoleAssoc subdepartmentUserRoleAssocObj = CommonUtils.extractObject(object, SubdepartmentUserRoleAssoc.class);
		subdepartmentUserRoleAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("MRKMAINUSROL")
						.activityName("Mark as main User Role").activityDescription("To mark as main user role").build(),subdepartmentUserRoleAssocObj,"UPD");
		
		SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc = this
				.findSubDepartmentUserRoleAssocByRid(subDepartmentUserRoleRid);
		SubdepartmentUserRoleAssoc mainAssociation = this.subdepartmentUserRoleAssocRepository
				.findBySubDepartmentRidAndIsMainUserRole(subdepartmentUserRoleAssoc.getSubDepartmentRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainUserRole("N");
			this.subdepartmentUserRoleAssocRepository.save(mainAssociation);
		}
		subdepartmentUserRoleAssoc.setIsMainUserRole("Y");
		this.subdepartmentUserRoleAssocRepository.save(subdepartmentUserRoleAssoc);
		CommonUtils.updateAuditFields(subdepartmentUserRoleAssoc, subdepartmentUserRoleAssocObj);
		
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}


	@SneakyThrows
	@Override
	public Response getSubDepartmentsBasedOnUserRoleRids(Object object) {
		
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
		SubdepartmentUserRoleAssoc extractSubdepartmentUserRoleObj = CommonUtils.extractObject(object, SubdepartmentUserRoleAssoc.class);
		extractSubdepartmentUserRoleObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETSDEPTONUSEROL")
				.activityName("Get Subdepartment based on User Role RID").activityDescription("To get subdepartment based on user role RID").build(),extractSubdepartmentUserRoleObj,"CRE");
			
		if (userRoleRids.getRids().size() > 0) {
			Set<SubDepartment> subDepartments = new HashSet<>();
			for (String userRoleId : userRoleRids.getRids()) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User Role");
				UserRole userRole = this.userRoleRepository.findById(userRoleId)
						.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
				List<SubdepartmentUserRoleAssoc> fetchedAssociations = this.subdepartmentUserRoleAssocRepository
						.findByUserRoleRid(userRole);
				if (fetchedAssociations.size() > 0) {
					for (SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"Subdepartment");
						SubDepartment subDepartment = this.subdepartmentRepository
								.findById(subdepartmentUserRoleAssoc.getSubDepartmentRid().getSubDepartmentRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
						if ("ALL".equals(userRoleRids.getFilterType())) {
							subDepartments.add(subDepartment);
						} else if ("ACT".equals(userRoleRids.getFilterType())) {
							if ("Y".equals(subDepartment.getIsActive())) {
								subDepartments.add(subDepartment);
							}
						} else if ("INACT".equals(userRoleRids.getFilterType())) {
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
				
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Subdepartment");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
				
			else {
				
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
						"Subdepartments");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentsList);
			}
				
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}

	}

	@SneakyThrows
	@Override
	public Response getUserRolesBasedOnSubDepartmentRids(Object object) {
		
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO subDepartmentRids = CommonUtils.extractObject(object, RidDTO.class);
		SubdepartmentUserRoleAssoc extractSubdepartmentUserRoleObj = CommonUtils.extractObject(object, SubdepartmentUserRoleAssoc.class);
		extractSubdepartmentUserRoleObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("GETUSROLONSDEPT")
				.activityName("Get User Role based on Subdepartment RID").activityDescription("To get user role based on subdepartment RID").build(),extractSubdepartmentUserRoleObj,"CRE");
		
		if (subDepartmentRids.getRids().size() > 0) {
			Set<UserRole> userRoles = new HashSet<>();
			for (String subDepartmentRid : subDepartmentRids.getRids()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Subdepartment");
				SubDepartment subDepartment = this.subdepartmentRepository.findById(subDepartmentRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				List<SubdepartmentUserRoleAssoc> fetchedAssociations = this.subdepartmentUserRoleAssocRepository
						.findBySubDepartmentRid(subDepartment);
				if (fetchedAssociations.size() > 0) {
					for (SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc : fetchedAssociations) {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
								"User Role");
						UserRole userRole = this.userRoleRepository
								.findById(subdepartmentUserRoleAssoc.getUserRoleRid().getUserRoleRid())
								.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
										MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
						if ("ALL".equals(subDepartmentRids.getFilterType())) {
							userRoles.add(userRole);
						} else if ("ACT".equals(subDepartmentRids.getFilterType())) {
							if ("Y".equals(userRole.getIsActive())) {
								userRoles.add(userRole);
							}
						} else if ("INACT".equals(subDepartmentRids.getFilterType())) {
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
				
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
						"UserRoles");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
				
			else {
				
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
						"UserRoles");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponseList(msgConfig1.getDesc(), userRolesList);
			}
				
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response deleteSubDepartmentUserRoleAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO subDepartmentUserRoleAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		SubdepartmentUserRoleAssoc extractSubdepartmentUserRoleObj = CommonUtils.extractObject(object, SubdepartmentUserRoleAssoc.class);
		extractSubdepartmentUserRoleObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("DLTSDEPTUSROL")
				.activityName("Delete Subdepartment User Role RID").activityDescription("To delete subdepartment user role based on its RID").build(),extractSubdepartmentUserRoleObj,"UPD");
		
		if (subDepartmentUserRoleAssocs.getRids().size() > 0) {
			this.subdepartmentUserRoleAssocRepository.deleteAllById(subDepartmentUserRoleAssocs.getRids());
			
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
					"Deleted the records");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponse(msgConfig1.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}

	}

	@SneakyThrows
	private SubdepartmentUserRoleAssoc findSubDepartmentUserRoleAssocByRid(String subDepartmentUserRoleRid) {
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Subdepartment-Userrole Association");
		return this.subdepartmentUserRoleAssocRepository.findById(subDepartmentUserRoleRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
	}

}
