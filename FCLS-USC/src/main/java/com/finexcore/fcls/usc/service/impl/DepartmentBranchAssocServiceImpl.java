//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentBranchAssocServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentBranchAssoc;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentBranchAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.service.DepartmentBranchAssocService;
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
public class DepartmentBranchAssocServiceImpl implements DepartmentBranchAssocService {

	private final BranchRepository branchRepository;
	private final DepartmentRepository departmentRepository;
	private final DepartmentBranchAssocRepository departmentBranchAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@Override
	@SneakyThrows
	public Response activateInactivateDepartmentBranchAssociation(Object departmentBranchAssocReq) {
		Map<String, Object> map = CommonUtils.getMap(departmentBranchAssocReq);
		CommonFields field = commonUtils.getCommonFields(departmentBranchAssocReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		DepartmentBranchAssoc departmentBranchAssociationObj = CommonUtils.extractObject(departmentBranchAssocReq,
				DepartmentBranchAssoc.class);
		departmentBranchAssociationObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
				.activityCode("ACTINACTTIMREG").activityName("Activate or Inactivate Department Branch Association")
				.activityDescription("To activate or inactivate Department Branch Association based on its RID")
				.build(), departmentBranchAssociationObj, "UPD");
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Department-Branch Association");
		DepartmentBranchAssoc departmentBranchAssoc = this.departmentBranchAssocRepository
				.findById(departmentBranchAssociationObj.getDepartmentBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		String isActive = departmentBranchAssoc.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				departmentBranchAssoc.setIsActive("Y");
				CommonUtils.updateAuditFields(departmentBranchAssoc, departmentBranchAssociationObj);
				departmentBranchAssoc.setUpdateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
				departmentBranchAssoc.setUpdateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
				departmentBranchAssoc.setUpdateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
				this.departmentBranchAssocRepository.save(departmentBranchAssoc);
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
				departmentBranchAssoc.setIsActive("N");
				CommonUtils.updateAuditFields(departmentBranchAssoc, departmentBranchAssociationObj);
				departmentBranchAssoc.setUpdateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
				departmentBranchAssoc.setUpdateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
				departmentBranchAssoc.setUpdateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
				this.departmentBranchAssocRepository.save(departmentBranchAssoc);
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

	@Override
	@SneakyThrows
	public Response createDepartmentBranchAssociation(Object departmentBranchAssocs) {

		Map<String, Object> map = CommonUtils.getMap(departmentBranchAssocs);
		Object departmentBranchAss = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(departmentBranchAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Department-Branch association");

		if (departmentBranchAss instanceof List<?>) {
			List<DepartmentBranchAssoc> departmentResp = new ArrayList<DepartmentBranchAssoc>();
			for (Object departmentItem : (List<?>) departmentBranchAss) {
				DepartmentBranchAssoc extractDepartmentObj = CommonUtils.extractObject(departmentItem,
						DepartmentBranchAssoc.class);
				extractDepartmentObj.setCreateUserId(userRid);
				DepartmentBranchAssoc createDepartment = createDepartmentBusinessLogic(extractDepartmentObj);
				if (counter == 0) {

					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
									.activityCode("CREDEPTBRNASSC").activityName("Create Department Branch Association")
									.activityDescription("To create Department Branch association").build(),
							extractDepartmentObj, "CRE");
					counter++;
				}
				departmentResp.add(createDepartment);
			}

			return CommonUtils.successResponseList(msgConfig.getDesc(), departmentResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
	}

	private DepartmentBranchAssoc createDepartmentBusinessLogic(DepartmentBranchAssoc departmentBranchAssoc) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
		Branch branch = this.branchRepository.findById(departmentBranchAssoc.getBranchRid().getBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "department");
		Department department = this.departmentRepository
				.findById(departmentBranchAssoc.getDepartmentRid().getDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		DepartmentBranchAssoc fetchedData = this.departmentBranchAssocRepository.findByBranchRidAndDepartmentRid(branch,
				department);

		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "branch",
					"department");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}
		departmentBranchAssoc.setCreateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setCreateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setCreateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateCountry(ipInfo.getCountry(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateIP(ipInfo.getIpAddress(departmentBranchAssoc.getCreateIP()));
		departmentBranchAssoc.setUpdateLocation(ipInfo.getLocation(departmentBranchAssoc.getCreateIP()));
		DepartmentBranchAssoc savedData = this.departmentBranchAssocRepository
				.save(departmentBranchAssoc.createNewInstance());
		return savedData;

	}

	@SneakyThrows
	@Override
	public Response getBranchBasedOnDepartmentRids(Object departmentRids) {

		CommonFields field = commonUtils.getCommonFields(departmentRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO departmentRids1 = CommonUtils.extractObject(departmentRids, RidDTO.class);
		DepartmentBranchAssoc extractDepartmentBranchAssocObj = CommonUtils.extractObject(departmentRids,
				DepartmentBranchAssoc.class);
		extractDepartmentBranchAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETSBRNONDEPTRID")
						.activityName("Get Branch Based On Department Rids")
						.activityDescription("To Get Branch Based On Department Rid").build(),
				extractDepartmentBranchAssocObj, "CRE");

		if (departmentRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<Branch> departments = new HashSet<>();
		for (String departmentRid : departmentRids1.getRids()) {
			Department department = this.findDepartmentByRid(departmentRid);
			List<DepartmentBranchAssoc> fetchedAssociations = this.departmentBranchAssocRepository
					.findByDepartmentRid(department);
			if (fetchedAssociations.size() > 0) {
				for (DepartmentBranchAssoc departmentBranchAssoc : fetchedAssociations) {
					Branch branch = this.findBranchByRid(departmentBranchAssoc.getBranchRid().getBranchRid());

					if ("ALL".equals(departmentRids1.getFilterType())) {
						departments.add(branch);
					} else if ("ACT".equals(departmentRids1.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							departments.add(branch);
						}
					} else if ("INACT".equals(departmentRids1.getFilterType())) {
						if ("N".equals(branch.getIsActive())) {
							departments.add(branch);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<Branch> departmentsList = new ArrayList<>(departments);
		if (departmentsList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Branches");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		}
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
				"Branches based on department associations");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponseList(msgConfig2.getDesc(), new ArrayList<>(departmentsList));

	}

	@SneakyThrows
	@Override
	public Response getDepartmentsBasedOnBranchRids(Object branchRids) {
		CommonFields field = commonUtils.getCommonFields(branchRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO branchRid1 = CommonUtils.extractObject(branchRids, RidDTO.class);
		DepartmentBranchAssoc extractDepartmentBranchAssocObj = CommonUtils.extractObject(branchRids,
				DepartmentBranchAssoc.class);
		extractDepartmentBranchAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETSDEPTONBRNRID")
						.activityName("Get Department Based On Branch Rids")
						.activityDescription("To Get Department Based On Branch Rid").build(),
				extractDepartmentBranchAssocObj, "CRE");
		if (branchRid1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<Department> departments = new HashSet<>();
		for (String branchRid : branchRid1.getRids()) {
			Branch branch = this.findBranchByRid(branchRid);
			List<DepartmentBranchAssoc> fetchedAssociations = this.departmentBranchAssocRepository
					.findByBranchRid(branch);
			if (fetchedAssociations.size() > 0) {
				for (DepartmentBranchAssoc departmentBranchAssoc : fetchedAssociations) {
					Department department = this
							.findDepartmentByRid(departmentBranchAssoc.getDepartmentRid().getDepartmentRid());

					if ("ALL".equals(branchRid1.getFilterType())) {
						departments.add(department);
					} else if ("ACT".equals(branchRid1.getFilterType())) {
						if ("Y".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else if ("INACT".equals(branchRid1.getFilterType())) {
						if ("N".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<Department> departmentList = new ArrayList<>(departments);
		if (departmentList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "departments");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"Departments based on branch associations");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), departmentList);
		}

	}

	@SneakyThrows
	@Override
	public Response deleteDepartmentBranchAssociations(Object departmentBranchAssocRids) {
		CommonFields field = commonUtils.getCommonFields(departmentBranchAssocRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO departmentBranchAssocRids1 = CommonUtils.extractObject(departmentBranchAssocRids, RidDTO.class);
		DepartmentBranchAssoc extractDepartmentBranchAssocObj = CommonUtils.extractObject(departmentBranchAssocRids,
				DepartmentBranchAssoc.class);
		extractDepartmentBranchAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("DLTSDEPTBRN")
						.activityName("Delete Department Branch Association")
						.activityDescription("To delete Department Branch Association based on RID").build(),
				extractDepartmentBranchAssocObj, "UPD");
		if (departmentBranchAssocRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted records");
		this.departmentBranchAssocRepository.deleteAllById(departmentBranchAssocRids1.getRids());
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
	private Branch findBranchByRid(String branchRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
		return this.branchRepository.findById(branchRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
	}

	@SneakyThrows
	private DepartmentBranchAssoc findDepartmentBranchAssocByRid(String departmentBranchAssocRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"department-branch association");
		return this.departmentBranchAssocRepository.findById(departmentBranchAssocRid)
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
}
