//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentServiceImpl						  //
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentBranchAssoc;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.AssociationActiveDTO;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.DepartmentInquireDTO;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentBranchAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.TeamDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.DepartmentService;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class DepartmentServiceImpl implements DepartmentService {

	private final BankRepository bankRepository;
	private final DepartmentRepository departmentRepository;
	private final MsgConfigService msgService;

	private final UserDepartmentAssocRepository userDepartmentAssocRepository;
	private final TeamDepartmentAssocRepository teamDepartmentAssocRepository;
	private final DepartmentUserRoleAssocRepository departmentUserRoleAssocRepository;
	private final DepartmentBranchAssocRepository departmentBranchAssocRepository;
	private final DepartmentSubdepartmentAssocRepository departmentSubdepartmentAssocRepository;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final BranchRepository branchRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;

	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Override
	@SneakyThrows
	public Response createDepartment(Object department) {
		Map<String, Object> map = CommonUtils.getMap(department);
		Object departments = map.get(Constants.DATA_ENTITY);
		CommonFields field = commonUtils.getCommonFields(department);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		Response validateResult = this.validateDepartment(department);
		if (validateResult.getStatusResponse().isSuccess()) {
			if (departments instanceof List<?>) {
				List<Department> departmentResp = new ArrayList<Department>();
				for (Object departmentItem : (List<?>) departments) {

					Department extractDepartmentObj = CommonUtils.extractObject(departmentItem, Department.class);
					extractDepartmentObj.setCreateUserId(userRid);
					Department createDepartment = createDepartmentBusinessLogic(extractDepartmentObj);
					departmentResp.add(createDepartment);
					if (counter == 0) {

						commonUtils.createAuditRecord(
								Audit.builder().moduleRid("001MODZDCLBT3100000012080")
										.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
										.activityCode("CRETDEPT").activityName("Create Department")
										.activityDescription("To create a new Department").build(),
								extractDepartmentObj, "CRE");
						counter++;
					}
				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Department");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), departmentResp);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
			}
		}
		return validateResult;
	}

	private Department createDepartmentBusinessLogic(Department department1) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		Bank bank = this.bankRepository.findById(department1.getBankRid().getBankRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		Department fetchedData = this.departmentRepository.findByBankRidAndDepartmentCode(bank,
				department1.getDepartmentCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
					"department");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_37,
					msgConfig1.getDesc());
		}
		// @This is the temporary fox for configuration ,Charm will fix
		department1.setConfigurationRid("CH00000016");;
		department1.setCreateCountry(ipInfo.getCountry());
		department1.setCreateIP(ipInfo.getIpAddress());
		department1.setCreateLocation(ipInfo.getLocation());
		department1.setUpdateCountry(ipInfo.getCountry());
		department1.setUpdateIP(ipInfo.getIpAddress());
		department1.setUpdateLocation(ipInfo.getLocation());
		return departmentRepository.save(department1.createNewInstance());
	}

	@Override
	@SneakyThrows
	public Response activateInactivateDepartment(Object departmentReq) {
		Map<String, Object> map = CommonUtils.getMap(departmentReq);
		CommonFields field = commonUtils.getCommonFields(departmentReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		Department departmentBranchAssociationObj = CommonUtils.extractObject(departmentReq, Department.class);
		departmentBranchAssociationObj.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTDEPT")
						.activityName("Activate or Inactivate Department")
						.activityDescription("To activate or inactivate Department based on its RID").build(),
				departmentBranchAssociationObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
		Department department = this.departmentRepository.findById(departmentBranchAssociationObj.getDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		String isActive = department.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				department.setIsActive("Y");
				CommonUtils.updateAuditFields(department, departmentBranchAssociationObj);
				department.setUpdateCountry(ipInfo.getCountry());
				department.setUpdateIP(ipInfo.getIpAddress());
				department.setUpdateLocation(ipInfo.getLocation());
				this.departmentRepository.save(department);
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);

			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		}

		else if (actType.equals("INACT")) {

			Response response = checkAssociations(department);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;
			else {

				if (isActive.equals("Y")) {
					department.setIsActive("N");
					CommonUtils.updateAuditFields(department, departmentBranchAssociationObj);
					department.setUpdateCountry(ipInfo.getCountry());
					department.setUpdateIP(ipInfo.getIpAddress());
					department.setUpdateLocation(ipInfo.getLocation());
					this.departmentRepository.save(department);

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				} else {

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "inactive");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				}
			}
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	@Override
	@SneakyThrows
	public Response getAllDepartmentsByBankRid(Object bankRids) {

		CommonFields field = commonUtils.getCommonFields(bankRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO bankRids1 = CommonUtils.extractObject(bankRids, RidDTO.class);
		Department extractDepartmentObj = CommonUtils.extractObject(bankRids, Department.class);
		extractDepartmentObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("GETSDEPTONBNKID")
						.activityName("Get department based on bank RID")
						.activityDescription("To get department based on bank RID").build(),
				extractDepartmentObj, "CRE");

		if (bankRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<Department> departments = new HashSet<>();
		for (String bankRid : bankRids1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
			Bank bank = this.bankRepository.findById(bankRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<Department> fetchedDepartments = this.departmentRepository.findByBankRid(bank);
			if (fetchedDepartments.size() > 0) {
				for (Department department : fetchedDepartments) {
					if ("ALL".equals(bankRids1.getFilterType())) {
						departments.add(department);
					} else if ("ACT".equals(bankRids1.getFilterType())) {
						if ("Y".equals(department.getIsActive())) {
							departments.add(department);
						}
					} else if ("INACT".equals(bankRids1.getFilterType())) {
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
		List<Department> departmentsList = new ArrayList<>(departments);
		if (departmentsList.isEmpty()) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "departments");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponse(msgConfig3.getDesc(), null);
		}

		else {

			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Departments");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponseList(msgConfig3.getDesc(), departmentsList);
		}

	}

	public Response checkAssociations(Department department) {

		if (!this.userDepartmentAssocRepository.findByDepartmentRid(department).isEmpty()) {
			return messageConstruct("User-Department", "Department", MsgID.SM_MSG_ID_68);
		} else if (!teamDepartmentAssocRepository.findByDepartmentRid(department).isEmpty()) {
			return messageConstruct("Team-Department", "Department", MsgID.SM_MSG_ID_68);
		} else if (!departmentUserRoleAssocRepository.findByDepartmentRid(department).isEmpty()) {
			return messageConstruct("Department-UserRole", "Department", MsgID.SM_MSG_ID_68);
		} else if (!departmentBranchAssocRepository.findByDepartmentRid(department).isEmpty()) {
			return messageConstruct("Department-Branch", "Department", MsgID.SM_MSG_ID_68);
		} else if (!departmentSubdepartmentAssocRepository.findByDepartmentRid(department).isEmpty()) {
			return messageConstruct("Department-SubDepartment", "Department", MsgID.SM_MSG_ID_68);
		}

		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
	}

	public Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " and " + message2 + " associations exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);

	}

	@Override
	public Response getAllDepartments(Object department) {
		Map<String, Object> map = CommonUtils.getMap(department);

		CommonFields field = commonUtils.getCommonFields(department);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String filterType = (String) map.get("filterType");

		Department departmentObj = CommonUtils.extractObject(department, Department.class);
		departmentObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("GETTIMRGN").activityName("Get all Departments")
						.activityDescription("To get all Departments based on its FilterType").build(),
				departmentObj, "CRE");

		List<Department> departments = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			departments = this.departmentRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			departments = this.departmentRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			departments = this.departmentRepository.findByIsActive("N");
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
					.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (departments.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "departments");
			log.error(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Departments");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponseList(msgConfig3.getDesc(), departments);
		}

	}

	@Override
	@SneakyThrows
	public Response validateDepartment(Object department) {
		Map<String, Object> map = CommonUtils.getMap(department);
		Object Departments = map.get(Constants.DATA_ENTITY);
		CommonFields field = commonUtils.getCommonFields(department);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		List<StatusRespError> errorBuild = new ArrayList<>();

		if (Departments instanceof List<?>) {

			for (Object departmentItem : (List<?>) Departments) {
				Department departmentObj = CommonUtils.extractObject(departmentItem, Department.class);
				departmentObj.setCreateUserId(userRid);
				if (counter == 0) {

					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
							.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
							.activityCode("VALSDEPT").activityName("Validate Department")
							.activityDescription("To validate a new Department").build(), departmentObj, "CRE");
					counter++;
				}

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
				Bank bank = this.bankRepository.findById(departmentObj.getBankRid().getBankRid())
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				Department fetchedData = this.departmentRepository.findByBankRidAndDepartmentCode(bank,
						departmentObj.getDepartmentCode());
				if (fetchedData != null && CommonUtils.checkIfEmpty(departmentObj.getDepartmentRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
							"department");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
					log.error("Error occurred : {}", errorBuild);
				}
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
			log.error("Error occurred : {}", errorBuild);
		}

		if (errorBuild.size() == 0) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
		}
	}

	@SneakyThrows
	private Response getNoInputDataMsg() {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

	@Override
	public Response getDepartmentInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig2.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig2.getDesc());
		}
		String departmentRid = (String) map.get("departmentRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Department departmentObj = CommonUtils.extractObject(object, Department.class);
		departmentObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("DEPTINQDTA")
						.activityName("Fetch department inquire data")
						.activityDescription("This api is used to fetch the inquire data of department").build(),
				departmentObj, "CRE");

		DepartmentInquireDTO obj = new DepartmentInquireDTO();
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department");
		Department department = this.departmentRepository.findById(departmentRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		List<DepartmentBranchAssoc> fetchedData = this.departmentBranchAssocRepository.findByDepartmentRid(department);

		for (DepartmentBranchAssoc departmentBranchAssoc : fetchedData) {
			obj.getBranches().add(AssociationActiveDTO.<Branch>builder().object(departmentBranchAssoc.getBranchRid())
					.isActive(departmentBranchAssoc.getIsActive()).build());
		}
		obj.setDepartment(department);
		log.info("Department inquire data fetched successfully");
		return CommonUtils.successResponse("Department inquire data fetched successfully", obj);
	}

	@Override
	public Response getFilteredDepartments(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("DEPTFLTDTA")
						.activityName("Fetch department filtered data")
						.activityDescription("This api is used to fetch the filtered data of department").build(),
				userFilter, "CRE");

		List<Department> entireData = this.departmentRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Department> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Department> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = departmentRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the departments filtered data successfully",
						filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the departments filtered data successfully", filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the departments data successfully", entireData);
		}
	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		List<EventDetails> eventDetails = new ArrayList<>();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");
		
		log.info("Event Header RID : "+eventHeaderRid);

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("INITDPTUPD")
						.activityName("Initiate department update")
						.activityDescription("This api is used to initiate update department").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String departmentRid = eventHeader.getBusinessObjectRid();
		
		log.info("Department RID : "+departmentRid);
		
		DepartmentInquireDTO departmentInquireNewDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				DepartmentInquireDTO.class);

		Department fetchedData = this.departmentRepository.findById(departmentRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Department RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData,
				departmentInquireNewDto.getDepartment());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = null;
			if (field.getFieldType().equals("Bank")) {

				eventDetail = CommonUtils.prepareNoStatusEventDetailObject(field.getFieldName(),
						fetchedData.getBankRid().getBankRid(),
						departmentInquireNewDto.getDepartment().getBankRid().getBankRid(), field.getFieldType(),
						"UPDATE", eventHeaderRid, eventHeader.getRidEvent());
			} else {
				eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
						eventHeader.getRidEvent());

			}
			eventDetails.add(eventDetail);
		}

		// BRANCHES
		List<DepartmentBranchAssoc> branchesData = this.departmentBranchAssocRepository
				.findByDepartmentRid(fetchedData);

		Map<String, String> newBranchMap = new HashMap<>();
		departmentInquireNewDto.getBranches().stream()
				.forEach(each -> newBranchMap.put(each.getObject().getBranchRid(), each.getIsActive()));

		for (Map.Entry<String, String> each : newBranchMap.entrySet()) {
			boolean matched = false;
			for (DepartmentBranchAssoc departmentBranchAssoc : branchesData) {
				if (departmentBranchAssoc.getBranchRid().getBranchRid().equals(each.getKey())
						&& departmentBranchAssoc.getIsActive().equals(each.getValue())) {
					matched = true;
					break;
				} else if (departmentBranchAssoc.getBranchRid().getBranchRid().equals(each.getKey())) {
					if (!departmentBranchAssoc.getIsActive().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
								departmentBranchAssoc.getBranchRid().getBranchRid(),
								departmentBranchAssoc.getIsActive(), each.getKey(), each.getValue(), eventHeaderRid,
								eventHeader.getRidEvent(), "UPDATE", departmentBranchAssoc.getDepartmentBranchRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);
			}
		}

		branchesData.stream().forEach(each -> {
			if (!newBranchMap.containsKey(each.getBranchRid().getBranchRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
						each.getBranchRid().getBranchRid(), each.getIsActive(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getDepartmentBranchRid());
				eventDetails.add(eventDetail);
			}
		});

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	@Override
	public Response completeUpdate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");

		String userRid = appConfig.convertUserIdToUserRid(userId);
		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");

		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Event header record");
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("DEP")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		Department fetchedData = this.departmentRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Department RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> departmentData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			if (!eventDetail.getFieldType().equals("Object")) {
				if (eventDetail.getFieldName().equals("bankRid")) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
					Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
							.orElseThrow(() -> new CustomException(msgResp.getMsgType(), "No Resource Found  Exception", msgResp.getId(),
									msgResp.getDesc()));
					departmentData.put(eventDetail.getFieldName(), bank);
				} else {
					departmentData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
				}
			} else {
				if (eventDetail.getOperationType().equals("DELETE")) {
					String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
					this.departmentBranchAssocRepository.deleteById(associationRid);
				}

				else if (eventDetail.getOperationType().equals("CREATE")) {
					Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
							"departmentRid", fetchedData, "isActive");
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
					Branch branch = this.branchRepository.findById(preparedMap.get("branchRid").toString())
							.orElseThrow(() -> new CustomException(msgResp.getMsgType(), "No Resource Found Exception", msgResp.getId(),
									msgResp.getDesc()));
					preparedMap.put("branchRid", branch);
					DepartmentBranchAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
							DepartmentBranchAssoc.class);
					CommonUtils.createAuditFields(preparedObject, eventHeader);
					this.departmentBranchAssocRepository.save(preparedObject.createNewInstance());
				}

				else if (eventDetail.getOperationType().equals("UPDATE")) {
					Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Department branch Association");
					DepartmentBranchAssoc departmentBranch = this.departmentBranchAssocRepository
							.findById(preparedMap.get("associationRid")).orElseThrow(() -> new CustomException(msgResp.getMsgType(),
									"No Resource Found Exception", msgResp.getId() , msgResp.getDesc()));
					departmentBranch.setIsActive(preparedMap.get("status"));
					CommonUtils.moveCreateFieldsToUpdate(departmentBranch, eventHeader);
					this.departmentBranchAssocRepository.save(departmentBranch);
				}
			}
		}
		Department departmentObj = CommonUtils.extractObject(departmentData, Department.class);
		Department mergedData = CommonUtils.mergeObjects(fetchedData, departmentObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.departmentRepository.save(mergedData);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);

		return CommonUtils.successResponse("Updated successfully", null);
	}

	@Override
	public Response compareObjects(Object object) {

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
						.activityDescription("This api is used to initiate update bank").build(),
				audit, "CRE");

		map.put("departmentRid", eventHeader.getBusinessObjectRid());

		Object departmentInquireDataOld = this.getDepartmentInquireData(CommonUtils.getObjectFromMap(map)).getContent()
				.get(0);
		result.put("old", departmentInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		DepartmentInquireDTO departmentInquireDataNew = new DepartmentInquireDTO();
		Map<String, Object> departmentData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			if (!eventDetail.getFieldType().equals("Object")) {
				if (eventDetail.getFieldType().equals("Bank")) {
					Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
									"Invalid Bank RID"));
					departmentData.put(eventDetail.getFieldName(), bank);
				} else {
					departmentData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
				}
			} else {
				AssociationActiveDTO<Branch> data = CommonUtils.handleEntityEvent(eventDetail, Branch.class,
						"branchRid", "isActive", "status", branchRepository);
				if (data != null) {
					departmentInquireDataNew.getBranches().add(data);
				}

			}

		}
		Department departmentObj = CommonUtils.extractObject(departmentData, Department.class);
		departmentInquireDataNew.setDepartment(departmentObj);
		result.put("new", departmentInquireDataNew);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

	}

	@Override
	public Response createDepartmentBasedOnDTO(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		Department auditObject = CommonUtils.extractObject(object, Department.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid).activityCode("CREDEPDTO")
				.activityName("Create Department").activityDescription("This api is used to create department").build(),
				auditObject, "CRE");

		DepartmentInquireDTO departmentInquireDTO = CommonUtils.extractObject(map.get("content"),
				DepartmentInquireDTO.class);

		Response validateDepartment = this.validateDepartmentData(departmentInquireDTO.getDepartment(), "CREATE");
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validateDepartment);
		if (checkForErrors != null) {
			return checkForErrors;
		}

		Department savedData = this.departmentRepository.save(departmentInquireDTO.getDepartment().createNewInstance());

		Response validateBranches = this.validateBranchData(departmentInquireDTO.getBranches(), "CREATE", savedData);
		Response checkForErrors1 = commonUtils.checkForErrors(field.getSuppressWarnings(), validateBranches);
		if (checkForErrors1 != null) {
			return checkForErrors1;
		}

		for (AssociationActiveDTO<Branch> data : departmentInquireDTO.getBranches()) {
			DepartmentBranchAssoc obj = new DepartmentBranchAssoc();
			obj.setDepartmentRid(savedData);
			obj.setBranchRid(data.getObject());
			obj.setIsActive(data.getIsActive());
			this.departmentBranchAssocRepository.save(obj.createNewInstance());
		}

		return CommonUtils.successResponse("Department created successfully", savedData);

	}

	// Only for backend purpose
	private Response validateDepartmentData(Department department, String methodName) {
		List<StatusRespError> errorBuild = new ArrayList<>();
		switch (methodName) {
		case "CREATE":
			if (CommonUtils.checkIfEmpty(department.getDepartmentCode())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
						.msgDisplay("Department code cannot be empty").build());
			}
			if (CommonUtils.checkIfEmpty(department.getBankRid().getBankRid())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
						.msgDisplay("Bank cannot be empty").build());
			}
			Bank bank = this.bankRepository.findById(department.getBankRid().getBankRid()).orElseThrow(
					() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Bank RID"));
			Department fetchedData = this.departmentRepository.findByBankRidAndDepartmentCode(bank,
					department.getDepartmentCode());
			if (fetchedData != null) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
						"department");
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId(MsgID.SM_MSG_ID_37)
						.msgDisplay(msgConfig1.getDesc()).build());
			}
			break;
		case "UPDATE":
			break;
		default:
			break;
		}
		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	// Only for backend purpose
	private Response validateBranchData(List<AssociationActiveDTO<Branch>> branches, String methodName,
			Department department) {
		List<StatusRespError> errorBuild = new ArrayList<>();

		switch (methodName) {
		case "CREATE":
			for (AssociationActiveDTO<Branch> branch1 : branches) {
				Branch branch = branch1.getObject();
				if (CommonUtils.checkIfEmpty(branch.getBranchRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Branch RID cannot be empty").build());
				}

				DepartmentBranchAssoc existsAssociation = this.departmentBranchAssocRepository
						.findByBranchRidAndDepartmentRid(branch, department);
				if (existsAssociation != null) {
					errorBuild
							.add(StatusRespError
									.builder().msgType("ERROR").msgCodeId("MSG002038").msgDisplay("This branch : "
											+ branch.getBranchCode() + " already associated with the department")
									.build());
				}

			}
			break;

		case "UPDATE":
			// Implement update case if needed
			break;

		default:
			// Handle default case if needed
			break;
		}

		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	@Override
	public Response updateBusinessObjectStatus(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setUpdateUserId(field.getUserRid());
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDDEPSTAT")
						.activityName("Update department business object status")
						.activityDescription("This api is used to update department business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		Department department = this.departmentRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Department RID"));

		department.setMainStatus(obj.getMainStatus());
		department.setSubStatus(obj.getSubStatus());
		this.departmentRepository.save(department);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Department status updated successfully", null);

	}

}
