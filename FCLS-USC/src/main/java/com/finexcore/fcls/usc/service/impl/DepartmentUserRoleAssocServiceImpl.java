//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentUserRoleAssocServiceImpl		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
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

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.service.DepartmentUserRoleAssocService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentUserRoleAssocServiceImpl implements DepartmentUserRoleAssocService {

	private final DepartmentUserRoleAssocRepository departmentUserRoleAssocRepository;
	private final DepartmentRepository departmentRepository;
	private final UserRoleRepository userRoleRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createDepartmentUserRoleAssociations(Object departmentUserRoleAssocs) {
		Map<String, Object> map = CommonUtils.getMap(departmentUserRoleAssocs);
		Object departmentUserRoleAssocs1 = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(departmentUserRoleAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Subdepartment - UserRole Association");
		log.info(msgConfig1.getDesc());

		int counter = 0;
		if (departmentUserRoleAssocs1.toString().isEmpty()) {
			return getNoInputDataMsg();
		}
		if (departmentUserRoleAssocs1 instanceof List<?>) {
			List<DepartmentUserRoleAssoc> result = new ArrayList<>();
			for (Object departmentUserRoleAssocItem : (List<?>) departmentUserRoleAssocs1) {
				DepartmentUserRoleAssoc departmentUserRoleAssocAssoc = CommonUtils
						.extractObject(departmentUserRoleAssocItem, DepartmentUserRoleAssoc.class);
				departmentUserRoleAssocAssoc.setCreateUserId(userRid);
				DepartmentUserRoleAssoc createdepartmentUserRoleAssoc1 = createDepartmentUserRoleAssociationsBusinessLogic(
						departmentUserRoleAssocAssoc);
				result.add(createdepartmentUserRoleAssoc1);
				if (counter == 0) {

					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
							.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
							.activityCode("CREDEPTUSROL").activityName("Create Department User Role Association")
							.activityDescription("To create department user role association").build(),
							departmentUserRoleAssocAssoc, "CRE");
					counter++;
				}

			}
			return CommonUtils.successResponseList(msgConfig1.getDesc(), result);

		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig2.getDesc());
		}

	}

	private DepartmentUserRoleAssoc createDepartmentUserRoleAssociationsBusinessLogic(
			DepartmentUserRoleAssoc departmentUserRoleAssoc) {

		Department department = this.findDepartmentByRid(departmentUserRoleAssoc.getDepartmentRid().getDepartmentRid());
		UserRole userRole = this.findUserRoleByRid(departmentUserRoleAssoc.getUserRoleRid().getUserRoleRid());
		DepartmentUserRoleAssoc fetchedData = this.departmentUserRoleAssocRepository
				.findByDepartmentRidAndUserRoleRid(department, userRole);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "userrole",
					"department");
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig.getDesc());
		}
		if ("Y".equals(departmentUserRoleAssoc.getIsMainUserRole())) {
			DepartmentUserRoleAssoc mainAssociation = this.departmentUserRoleAssocRepository
					.findByDepartmentRidAndIsMainUserRole(department, "Y");
			if (mainAssociation != null) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_39, "department",
						"userrole");
				throw new CustomException(msgConfig.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39,
						msgConfig.getDesc());
			}
		}
		
		departmentUserRoleAssoc.setIsMainUserRole(CommonUtils.defaultIfEmpty(departmentUserRoleAssoc.getIsMainUserRole(), "N"));
		departmentUserRoleAssoc.setCreateCountry(ipInfo.getCountry(departmentUserRoleAssoc.getCreateIP()));
		departmentUserRoleAssoc.setCreateIP(ipInfo.getIpAddress(departmentUserRoleAssoc.getCreateIP()));
		departmentUserRoleAssoc.setCreateLocation(ipInfo.getLocation(departmentUserRoleAssoc.getCreateIP()));
		departmentUserRoleAssoc.setUpdateCountry(ipInfo.getCountry(departmentUserRoleAssoc.getCreateIP()));
		departmentUserRoleAssoc.setUpdateIP(ipInfo.getIpAddress(departmentUserRoleAssoc.getCreateIP()));
		departmentUserRoleAssoc.setUpdateLocation(ipInfo.getLocation(departmentUserRoleAssoc.getCreateIP()));
		return this.departmentUserRoleAssocRepository.save(departmentUserRoleAssoc.createNewInstance());

	}

	@SneakyThrows
	@Override
	public Response markAsMainUserRole(Object departmentUserRoleRid) {

		Map<String, Object> map = CommonUtils.getMap(departmentUserRoleRid);

		CommonFields field = commonUtils.getCommonFields(departmentUserRoleRid);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String departmentUserRoleRid1 = (String) map.get("departmentUserRoleRid");
		DepartmentUserRoleAssoc departmentUserRoleAssocObj = CommonUtils.extractObject(departmentUserRoleRid,
				DepartmentUserRoleAssoc.class);
		departmentUserRoleAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("MRKMAINUSROL")
				.activityName("Mark as main User Role").activityDescription("To mark as main user role").build(),
				departmentUserRoleAssocObj, "UPD");

		DepartmentUserRoleAssoc departmentUserRoleAssoc = this.findDepartmentUserRoleAssocByRid(departmentUserRoleRid1);
		DepartmentUserRoleAssoc mainAssociation = this.departmentUserRoleAssocRepository
				.findByDepartmentRidAndIsMainUserRole(departmentUserRoleAssoc.getDepartmentRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainUserRole("N");
			CommonUtils.updateAuditFields(mainAssociation, departmentUserRoleAssocObj);
			this.departmentUserRoleAssocRepository.save(mainAssociation);
		}
		departmentUserRoleAssoc.setIsMainUserRole("Y");
		CommonUtils.updateAuditFields(departmentUserRoleAssoc, departmentUserRoleAssocObj);
		this.departmentUserRoleAssocRepository.save(departmentUserRoleAssoc);

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	@Override
	public Response getDepartmentsBasedOnUserRoleRids(Object userRoleRids) {

		CommonFields field = commonUtils.getCommonFields(userRoleRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO userRoleRids1 = CommonUtils.extractObject(userRoleRids, RidDTO.class);
		DepartmentUserRoleAssoc extractDepartmentUserRoleAssocObj = CommonUtils.extractObject(userRoleRids,
				DepartmentUserRoleAssoc.class);
		extractDepartmentUserRoleAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("GETSDEPTONUSEROL")
						.activityName("Get Department based on User Role RID")
						.activityDescription("To get department based on user role RID").build(),
				extractDepartmentUserRoleAssocObj, "CRE");

		if (userRoleRids1.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user");
			throw new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
					msgConfig.getDesc());
		}
		Set<Department> departments = new HashSet<>();
		for (String userRoleRid : userRoleRids1.getRids()) {
			UserRole userRole = this.findUserRoleByRid(userRoleRid);
			List<DepartmentUserRoleAssoc> fetchedData = this.departmentUserRoleAssocRepository
					.findByUserRoleRid(userRole);
			if (fetchedData.size() > 0) {
				for (DepartmentUserRoleAssoc departmentUserRoleAssoc : fetchedData) {
					Department department = this
							.findDepartmentByRid(departmentUserRoleAssoc.getDepartmentRid().getDepartmentRid());
					if ("ALL".equals(userRoleRids1.getFilterType())) {
						departments.add(department);
					} else if ("ACT".equals(userRoleRids1.getFilterType())) {
						if ("Y".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else if ("INACT".equals(userRoleRids1.getFilterType())) {
						if ("N".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else {
						return getInvalidFilterTypeMsg();
					}
				}
			}
		}

		List<Department> departmenList = new ArrayList<>(departments);
		if (departmenList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "department");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Departments");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), departmenList);
		}

	}

	@SneakyThrows
	@Override
	public Response getUserRolesBasedOnDepartmentRids(Object departmentRids) {

		CommonFields field = commonUtils.getCommonFields(departmentRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO userRoleRids1 = CommonUtils.extractObject(departmentRids, RidDTO.class);
		DepartmentUserRoleAssoc extractDepartmentUserRoleAssocObj = CommonUtils.extractObject(departmentRids,
				DepartmentUserRoleAssoc.class);
		extractDepartmentUserRoleAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETSDEPTONUSEROL")
						.activityName("Get User Role based on Department RID")
						.activityDescription("To get User Role based on Department RID").build(),
				extractDepartmentUserRoleAssocObj, "CRE");

		if (userRoleRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<UserRole> userRoles = new HashSet<>();
		for (String departmentRid : userRoleRids1.getRids()) {
			Department department = this.findDepartmentByRid(departmentRid);
			List<DepartmentUserRoleAssoc> fetchedAssociations = this.departmentUserRoleAssocRepository
					.findByDepartmentRid(department);
			if (fetchedAssociations.size() > 0) {
				for (DepartmentUserRoleAssoc departmentUserRoleAssoc : fetchedAssociations) {
					UserRole userRole = this
							.findUserRoleByRid(departmentUserRoleAssoc.getUserRoleRid().getUserRoleRid());

					if ("ALL".equals(userRoleRids1.getFilterType())) {
						userRoles.add(userRole);
					} else if ("ACT".equals(userRoleRids1.getFilterType())) {
						if ("Y".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else if ("INACT".equals(userRoleRids1.getFilterType())) {
						if ("N".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else {
						return getInvalidFilterTypeMsg();
					}
				}
			}
		}

		List<UserRole> userRoleList = new ArrayList<>(userRoles);
		if (userRoleList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "user role");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User Roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userRoleList);
		}

	}

	@SneakyThrows
	@Override
	public Response deleteDepartmentUserRoleAssociations(Object departmentUserRoleAssocs) {
		CommonFields field = commonUtils.getCommonFields(departmentUserRoleAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO departmentUserRoleAssocs1 = CommonUtils.extractObject(departmentUserRoleAssocs, RidDTO.class);
		DepartmentUserRoleAssoc extractDepartmentUserRoleAssocsObj = CommonUtils.extractObject(departmentUserRoleAssocs,
				DepartmentUserRoleAssoc.class);
		extractDepartmentUserRoleAssocsObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("DLTDEPTUSROL")
						.activityName("Delete department User Role RID")
						.activityDescription("To delete department user role based on its RID").build(),
				extractDepartmentUserRoleAssocsObj, "UPD");

		if (departmentUserRoleAssocs1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		this.departmentUserRoleAssocRepository.deleteAllById(departmentUserRoleAssocs1.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	private Department findDepartmentByRid(String departmentRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "department");
		return this.departmentRepository.findById(departmentRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private UserRole findUserRoleByRid(String userRoleRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user");
		return this.userRoleRepository.findById(userRoleRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private DepartmentUserRoleAssoc findDepartmentUserRoleAssocByRid(String departmentUserRoleRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Department-Userrole association");
		return this.departmentUserRoleAssocRepository.findById(departmentUserRoleRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private Response getNoInputDataMsg() {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

	@SneakyThrows
	private Response getInvalidFilterTypeMsg() {
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
				.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
	}

}
