//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentSubdepartmentAssocServiceImpl	  //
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
import com.finexcore.fcls.usc.data.entity.DepartmentSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.service.DepartmentSubdepartmentAssocService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class DepartmentSubdepartmentAssocServiceImpl implements DepartmentSubdepartmentAssocService {

	private final SubDepartmentRepository subDepartmentRepository;
	private final DepartmentRepository departmentRepository;
	private final DepartmentSubdepartmentAssocRepository departmentSubdepartmentAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@Override
	@SneakyThrows
	public Response createDepartmentSubDepartmentAssociation(Object departmentSubdepartmentAssoc) {
		Map<String, Object> map = CommonUtils.getMap(departmentSubdepartmentAssoc);
		Object departmentSubdepartmentAss = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(departmentSubdepartmentAssoc);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		//Response response = null;//uncomment if needed
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Department-Subdepartment association");

		if (departmentSubdepartmentAss instanceof List<?>) {

			List<DepartmentSubdepartmentAssoc> departmentSubdepartmentAssocResp = new ArrayList<DepartmentSubdepartmentAssoc>();

			for (Object departmentItem : (List<?>) departmentSubdepartmentAss) {
				DepartmentSubdepartmentAssoc extractDepartmentObj = CommonUtils.extractObject(departmentItem,
						DepartmentSubdepartmentAssoc.class);
				extractDepartmentObj.setCreateUserId(userRid);
				DepartmentSubdepartmentAssoc createDepartment = createDepartmentBusinessLogic(extractDepartmentObj);
				departmentSubdepartmentAssocResp.add(createDepartment);
				if (counter == 0) {

					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
									.activityCode("CREDEPTSUBDEPTASSC")
									.activityName("Create Department SubDepartment Association")
									.activityDescription("To create Department SubDepartment association").build(),
							extractDepartmentObj, "CRE");
					counter++;
				}

			}

			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), departmentSubdepartmentAssocResp);

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
	}

	private DepartmentSubdepartmentAssoc createDepartmentBusinessLogic(
			DepartmentSubdepartmentAssoc departmentBranchAssoc) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "department");
		Department department = this.departmentRepository
				.findById(departmentBranchAssoc.getDepartmentRid().getDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "sub-department");
		SubDepartment subDepartment = this.subDepartmentRepository
				.findById(departmentBranchAssoc.getSubDepartmentRid().getSubDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		DepartmentSubdepartmentAssoc fetchedData = this.departmentSubdepartmentAssocRepository
				.findByDepartmentRidAndSubDepartmentRid(department, subDepartment);

		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "department",
					"sub-department");
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		departmentBranchAssoc.setCreateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setCreateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setCreateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
		return this.departmentSubdepartmentAssocRepository.save(departmentBranchAssoc.createNewInstance());
	}

	@Override
	@SneakyThrows
	public Response activateInactivateDeptSubDeptAssociation(Object departmentSubdepartmentReq) {
		Map<String, Object> map = CommonUtils.getMap(departmentSubdepartmentReq);

		CommonFields field = commonUtils.getCommonFields(departmentSubdepartmentReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		DepartmentSubdepartmentAssoc departmentSubdepartmentAssocObj = CommonUtils
				.extractObject(departmentSubdepartmentReq, DepartmentSubdepartmentAssoc.class);
		departmentSubdepartmentAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
				.activityCode("ACTINACTTIMREG")
				.activityName("Activate or Inactivate Department subdepartment Association")
				.activityDescription("To activate or inactivate Department Subdepartment Association based on its RID")
				.build(), departmentSubdepartmentAssocObj, "UPD");
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Department-Subdepartment association");
		DepartmentSubdepartmentAssoc departmentSubdepartmentAssoc = this.departmentSubdepartmentAssocRepository
				.findById(departmentSubdepartmentAssocObj.getDepartmentSubdepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		String isActive = departmentSubdepartmentAssoc.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				departmentSubdepartmentAssoc.setIsActive("Y");
				CommonUtils.updateAuditFields(departmentSubdepartmentAssoc, departmentSubdepartmentAssocObj);
				departmentSubdepartmentAssoc.setUpdateCountry(ipInfo.getCountry(departmentSubdepartmentAssoc.getCreateIP()));
				departmentSubdepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(departmentSubdepartmentAssoc.getCreateIP()));
				departmentSubdepartmentAssoc.setUpdateLocation(ipInfo.getLocation(departmentSubdepartmentAssoc.getCreateIP()));
				this.departmentSubdepartmentAssocRepository.save(departmentSubdepartmentAssoc);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		}

		else if (actType.equals("INACT")) {
			if (isActive.equals("Y")) {
				departmentSubdepartmentAssoc.setIsActive("N");
				CommonUtils.updateAuditFields(departmentSubdepartmentAssoc, departmentSubdepartmentAssocObj);
				departmentSubdepartmentAssoc.setUpdateCountry(ipInfo.getCountry(departmentSubdepartmentAssoc.getCreateIP()));
				departmentSubdepartmentAssoc.setUpdateIP(ipInfo.getIpAddress(departmentSubdepartmentAssoc.getCreateIP()));
				departmentSubdepartmentAssoc.setUpdateLocation(ipInfo.getLocation(departmentSubdepartmentAssoc.getCreateIP()));
				this.departmentSubdepartmentAssocRepository.save(departmentSubdepartmentAssoc);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "inactive");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
	}

	@SneakyThrows
	@Override
	public Response getDepartmentsBasedOnSubDepartmentRids(Object subDepartmentRids) {
		//Map<String, Object> map = CommonUtils.getMap(subDepartmentRids);//uncomment if needed

		CommonFields field = commonUtils.getCommonFields(subDepartmentRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO subDepartmentRids1 = CommonUtils.extractObject(subDepartmentRids, RidDTO.class);
		DepartmentSubdepartmentAssoc extractDepartmentSubdepartmentAssocObj = CommonUtils
				.extractObject(subDepartmentRids, DepartmentSubdepartmentAssoc.class);
		extractDepartmentSubdepartmentAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETDEPTONSUBDEPTRID")
						.activityName("Get Department Based On subdepartment Rids")
						.activityDescription("To Get Department Based On Subdepartment Rid").build(),
				extractDepartmentSubdepartmentAssocObj, "CRE");
		if (subDepartmentRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<Department> departments = new HashSet<>();
		for (String subDepartmentRid : subDepartmentRids1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Subdepartment");
			SubDepartment subDepartment = this.subDepartmentRepository.findById(subDepartmentRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<DepartmentSubdepartmentAssoc> fetchedData = this.departmentSubdepartmentAssocRepository
					.findBySubDepartmentRid(subDepartment);
			if (fetchedData.size() > 0) {
				for (DepartmentSubdepartmentAssoc departmentSubdepartmentAssoc : fetchedData) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"Department");
					Department department = this.departmentRepository
							.findById(departmentSubdepartmentAssoc.getDepartmentRid().getDepartmentRid())
							.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(subDepartmentRids1.getFilterType())) {
						departments.add(department);
					} else if ("ACT".equals(subDepartmentRids1.getFilterType())) {
						if ("Y".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else if ("INACT".equals(subDepartmentRids1.getFilterType())) {
						if ("N".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else {
						return getInvalidFilterTypeMsg();
					}
				}
			}

		}
		List<Department> departmentsList = new ArrayList<>(departments);
		if (departmentsList.isEmpty()) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "departments");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponse(msgConfig3.getDesc(), null);
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
				"Departments based on subdepartment associations");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), departmentsList);
	}

	@SneakyThrows
	@Override
	public Response getSubDepartmentsBasedOnDepartmentRids(Object departmentRids) {

		CommonFields field = commonUtils.getCommonFields(departmentRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO departmentRids1 = CommonUtils.extractObject(departmentRids, RidDTO.class);
		DepartmentSubdepartmentAssoc extractDepartmentSubdepartmentAssocObj = CommonUtils.extractObject(departmentRids,
				DepartmentSubdepartmentAssoc.class);
		extractDepartmentSubdepartmentAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETSUBDEPTONDEPTRID")
						.activityName("Get Branch Based On Department Rids")
						.activityDescription("To Get Branch Based On Department Rid").build(),
				extractDepartmentSubdepartmentAssocObj, "CRE");

		if (departmentRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<SubDepartment> subDepartments = new HashSet<>();
		for (String departmentRid : departmentRids1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
			Department department = this.departmentRepository.findById(departmentRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

			List<DepartmentSubdepartmentAssoc> fetchedData = this.departmentSubdepartmentAssocRepository
					.findByDepartmentRid(department);
			if (fetchedData.size() > 0) {
				for (DepartmentSubdepartmentAssoc departmentSubdepartmentAssoc : fetchedData) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"Sub-Department");
					SubDepartment subDepartment = this.subDepartmentRepository
							.findById(departmentSubdepartmentAssoc.getSubDepartmentRid().getSubDepartmentRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(departmentRids1.getFilterType())) {
						subDepartments.add(subDepartment);
					} else if ("ACT".equals(departmentRids1.getFilterType())) {
						if ("Y".equals(subDepartment.getIsActive())) {
							subDepartments.add(subDepartment);
						}
					} else if ("INACT".equals(departmentRids1.getFilterType())) {
						if ("N".equals(subDepartment.getIsActive())) {
							subDepartments.add(subDepartment);
						}
					} else {
						return getInvalidFilterTypeMsg();
					}
				}
			}
		}
		List<SubDepartment> subDepartmentsList = new ArrayList<>(subDepartments);
		if (subDepartments.isEmpty()) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "subdepartments");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponse(msgConfig3.getDesc(), null);
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
				"Subdepartments based on department associations");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), new ArrayList<>(subDepartmentsList));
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
