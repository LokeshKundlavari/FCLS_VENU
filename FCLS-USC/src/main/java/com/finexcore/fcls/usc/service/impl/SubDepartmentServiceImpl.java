//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubDepartmentServiceImpl					  //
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.AssociationActiveDTO;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.SubDepartmentInquireDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.SubdepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TeamSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.SubDepartmentService;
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
public class SubDepartmentServiceImpl implements SubDepartmentService {

	private final SubDepartmentRepository subDepartmentRepository;

	private final UserSubdepartmentAssocRepository userSubdepartmentAssocRepository;
	private final TeamSubdepartmentAssocRepository teamSubdepartmentAssocRepository;
	private final SubdepartmentUserRoleAssocRepository subdepartmentUserRoleAssocRepository;
	private final DepartmentSubdepartmentAssocRepository departmentSubdepartmentAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final DepartmentRepository departmentRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Override
	@SneakyThrows
	public Response createSubDepartment(Object subDepartment) {
		Map<String, Object> map = CommonUtils.getMap(subDepartment);
		Object subDepartments = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);		
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Sub Department");
		if (subDepartments instanceof List<?>) {
			List<SubDepartment> subDepartmentResp = new ArrayList<SubDepartment>();
			for (Object subDepartmentItem : (List<?>) subDepartments) {
				SubDepartment subDepartmentObj = CommonUtils.extractObject(subDepartmentItem, SubDepartment.class);
				subDepartmentObj.setCreateUserId(userRid);
				SubDepartment createsubDepartment1 = createSubDepartmentBusinessLogic(subDepartmentObj);
				subDepartmentResp.add(createsubDepartment1);
				if (counter == 0) {

					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMW3XBJW4M00000012600").eventRid(null).userRid(userRid)
									.activityCode("CRETSDEPT").activityName("Create Sub-department")
									.activityDescription("To create a new subdepartment").build(),
							subDepartments, "CRE");
					counter++;
				}
			}
			return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig1.getDesc());
		}

	}

	private SubDepartment createSubDepartmentBusinessLogic(SubDepartment subDepartment1) {
		subDepartment1 = subDepartment1.createNewInstance();
		SubDepartment fetchedData = this.subDepartmentRepository
				.findBySubDepartmentCode(subDepartment1.getSubDepartmentCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
					"Subdepartment code");

			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_42,
					msgConfig.getDesc());
		}
		// @This is the temporary fox for configuration ,Charm will fix
		subDepartment1.setConfigurationRid("CH00000017");
		subDepartment1.setCreateCountry(ipInfo.getCountry());
		subDepartment1.setCreateIP(ipInfo.getIpAddress());
		subDepartment1.setCreateLocation(ipInfo.getLocation());
		subDepartment1.setUpdateCountry(ipInfo.getCountry());
		subDepartment1.setUpdateIP(ipInfo.getIpAddress());
		subDepartment1.setUpdateLocation(ipInfo.getLocation());
		return (subDepartmentRepository.save(subDepartment1));
	}

	@SneakyThrows
	@Override
	public Response getAllSubDepartments(Object subDepartment) {
		Map<String, Object> map = CommonUtils.getMap(subDepartment);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		SubDepartment subdepartmentObj = CommonUtils.extractObject(subDepartment, SubDepartment.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		subdepartmentObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("GETALLSDEPT")
						.activityName("Get all SubDepartments")
						.activityDescription("To get all subDepartments based on its RID").build(),
				subdepartmentObj, "CRE");

		List<SubDepartment> subDepartmentList = new ArrayList<SubDepartment>();
		if ("ALL".equals(filterType)) {
			subDepartmentList = this.subDepartmentRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			subDepartmentList = this.subDepartmentRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			subDepartmentList = this.subDepartmentRepository.findByIsActive("N");
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (subDepartmentList.isEmpty()) {

			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Subdepartments");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {

			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Subdepartments");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentList);
		}

	}

	@Override
	@SneakyThrows
	public Response activateOrInactivateSubdepartment(Object subDepartmentObject) {
		Map<String, Object> map = CommonUtils.getMap(subDepartmentObject);

		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String actType = (String) map.get("actType");
		SubDepartment subDepartmentObj = CommonUtils.extractObject(subDepartmentObject, SubDepartment.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		subDepartmentObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTSDEPT")
						.activityName("Activate or Inactivate Sub-Department")
						.activityDescription("To activate or inactivate subdepartment based on its RID").build(),
				subDepartmentObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Sub-Department");
		SubDepartment subDepartment = this.subDepartmentRepository.findById(subDepartmentObj.getSubDepartmentRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		String isActive = subDepartment.getIsActive();
		if ("ACT".equals(actType)) {
			if ("N".equals(isActive)) {
				subDepartment.setIsActive("Y");
				CommonUtils.updateAuditFields(subDepartment, subDepartmentObj);
				subDepartment.setUpdateCountry(ipInfo.getCountry());
				subDepartment.setUpdateIP(ipInfo.getIpAddress());
				subDepartment.setUpdateLocation(ipInfo.getLocation());
				this.subDepartmentRepository.save(subDepartment);

				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			} else {

				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		} else if ("INACT".equals(actType)) {

			Response response = checkAssociations(subDepartment);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;

			else {
				if ("Y".equals(isActive)) {
					subDepartment.setIsActive("N");
					CommonUtils.updateAuditFields(subDepartment, subDepartmentObj);
					subDepartment.setUpdateCountry(ipInfo.getCountry());
					subDepartment.setUpdateIP(ipInfo.getIpAddress());
					subDepartment.setUpdateLocation(ipInfo.getLocation());
					this.subDepartmentRepository.save(subDepartment);

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				} else {

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
					log.info(msgConfig1.getDesc());
					return CommonUtils.successResponse(msgConfig1.getDesc(), null);
				}
			}
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
	}

	public Response checkAssociations(SubDepartment subDepartment) {
		if (!this.userSubdepartmentAssocRepository.findBySubDepartmentRid(subDepartment).isEmpty()) {
			return messageConstruct("User-SubDepartment", "SubDepartment", MsgID.SM_MSG_ID_68);
		} else if (!this.teamSubdepartmentAssocRepository.findBySubDepartmentRid(subDepartment).isEmpty()) {
			return messageConstruct("Team-SubDepartment", "SubDepartment", MsgID.SM_MSG_ID_68);
		} else if (!this.subdepartmentUserRoleAssocRepository.findBySubDepartmentRid(subDepartment).isEmpty()) {
			return messageConstruct("SubDepartment-UserRole", "SubDepartment", MsgID.SM_MSG_ID_68);
		} else if (!this.departmentSubdepartmentAssocRepository.findBySubDepartmentRid(subDepartment).isEmpty()) {
			return messageConstruct("SubDepartment-Branch", "SubDepartment", MsgID.SM_MSG_ID_68);
		}
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_36, "association", "team");
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}

	public Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " Associations Exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);
	}

	@Override
	@SneakyThrows
	public Response validateSubDepartment(Object subDepartment) {
		Map<String, Object> map = CommonUtils.getMap(subDepartment);
		Object subDepartments = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		List<StatusRespError> errorBuild = new ArrayList<>();
		List<SubDepartment> subDepartmentResp = new ArrayList<SubDepartment>();

		if (subDepartments instanceof List<?>) {

			for (Object subDepartmentItem : (List<?>) subDepartments) {
				SubDepartment subDepartmentObj = CommonUtils.extractObject(subDepartmentItem, SubDepartment.class);
				subDepartmentObj.setCreateUserId(userRid);
				if (counter == 0) {

					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMW3XBJW4M00000012600").eventRid(null).userRid(userRid)
									.activityCode("VALSDEPT").activityName("Validate Sub-department")
									.activityDescription("To validate a new subdepartment").build(),
							subDepartmentObj, "CRE");
					counter++;
				}


				SubDepartment fetchedData = this.subDepartmentRepository
						.findBySubDepartmentCode(subDepartmentObj.getSubDepartmentCode());
				if (fetchedData != null && CommonUtils.checkIfEmpty(subDepartmentObj.getSubDepartmentRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
							"Subdepartment code");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
				}
				subDepartmentResp.add(fetchedData);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

//		if (errorBuild.size() == 0) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
//			return CommonUtils.successResponseList(msgConfig.getDesc(), subDepartmentResp);
//		} else {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "validation");
//	    	log.info(msgConfig.getDesc());
//	    	return CommonUtils.failResponseList(msgConfig.getDesc(), errorBuild);
//		}
		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"), new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	@Override
	public Response getSubdepartmentInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subDepartmentRid = (String) map.get("subDepartmentRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		SubDepartment subDepartmentObj = CommonUtils.extractObject(object, SubDepartment.class);
		subDepartmentObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(userRid).activityCode("SBDTINQDTA")
						.activityName("Fetch subdepartment inquire data")
						.activityDescription("This api is used to fetch the inquire data of subdepartment").build(),
				subDepartmentObj, "CRE");

		SubDepartment subDepartment = this.subDepartmentRepository.findById(subDepartmentRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002050",
						"Invalid Sub-Department Rid"));
		SubDepartmentInquireDTO obj = new SubDepartmentInquireDTO();
		List<DepartmentSubdepartmentAssoc> fetchedData = this.departmentSubdepartmentAssocRepository
				.findBySubDepartmentRid(subDepartment);
		for (DepartmentSubdepartmentAssoc departmentSubdepartmentAssoc : fetchedData) {
			obj.getDepartments()
					.add(AssociationActiveDTO.<Department>builder()
							.object(departmentSubdepartmentAssoc.getDepartmentRid())
							.isActive(departmentSubdepartmentAssoc.getIsActive()).build());
		}
		obj.setSubDepartment(subDepartment);
		log.info("Subdepartment inquire data fetched successfully");
		return CommonUtils.successResponse("Subdepartment inquire data fetched successfully", obj);
	}

	@Override
	public Response getFilteredSubdepartments(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(userRid).activityCode("SUBDEFTDTA")
						.activityName("Fetch subdepartment filtered data")
						.activityDescription("This api is used to fetch the filtered data of subdepartment").build(),
				userFilter, "CRE");

		List<SubDepartment> entireData = this.subDepartmentRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<SubDepartment> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<SubDepartment> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = subDepartmentRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the subdepartments filtered data successfully",
						filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the subdepartments filtered data successfully",
					filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the subdepartments data successfully", entireData);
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

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(userRid).activityCode("INITSBDUPD")
						.activityName("Initiate subdepartment update")
						.activityDescription("This api is used to initiate update subdepartment").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String subDepartmentRid = eventHeader.getBusinessObjectRid();
		SubDepartmentInquireDTO subDepartmentInquireNewDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				SubDepartmentInquireDTO.class);

		SubDepartment fetchedData = this.subDepartmentRepository.findById(subDepartmentRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Subdepartment RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData,
				subDepartmentInquireNewDto.getSubDepartment());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		// DEPARTMENT
		List<DepartmentSubdepartmentAssoc> departmentsData = this.departmentSubdepartmentAssocRepository
				.findBySubDepartmentRid(fetchedData);

		Map<String, String> newDepartmentMap = new HashMap<>();
		subDepartmentInquireNewDto.getDepartments().stream()
				.forEach(each -> newDepartmentMap.put(each.getObject().getDepartmentRid(), each.getIsActive()));

		for (Map.Entry<String, String> each : newDepartmentMap.entrySet()) {
			boolean matched = false;
			for (DepartmentSubdepartmentAssoc departmentSubDepartmentAssoc : departmentsData) {
				if (departmentSubDepartmentAssoc.getDepartmentRid().getDepartmentRid().equals(each.getKey())
						&& departmentSubDepartmentAssoc.getIsActive().equals(each.getValue())) {
					matched = true;
					break;
				} else if (departmentSubDepartmentAssoc.getDepartmentRid().getDepartmentRid().equals(each.getKey())) {
					if (!departmentSubDepartmentAssoc.getIsActive().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid",
								departmentSubDepartmentAssoc.getDepartmentRid().getDepartmentRid(),
								departmentSubDepartmentAssoc.getIsActive(), each.getKey(), each.getValue(),
								eventHeaderRid, eventHeader.getRidEvent(), "UPDATE",
								departmentSubDepartmentAssoc.getDepartmentSubdepartmentRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid", null,
						null, each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE",
						null);
				eventDetails.add(eventDetail);
			}
		}

		departmentsData.stream().forEach(each -> {
			if (!newDepartmentMap.containsKey(each.getDepartmentRid().getDepartmentRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("department", "departmentRid",
						each.getDepartmentRid().getDepartmentRid(), each.getIsActive(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getDepartmentSubdepartmentRid());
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
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("SBD")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		SubDepartment fetchedData = this.subDepartmentRepository.findById(eventHeader.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Subdepartment RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> subDepartmentData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			if (!eventDetail.getFieldType().equals("Object")) {
				subDepartmentData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			} else {
				if (eventDetail.getOperationType().equals("DELETE")) {
					String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
					this.departmentSubdepartmentAssocRepository.deleteById(associationRid);
				}

				else if (eventDetail.getOperationType().equals("CREATE")) {
					Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
							"subDepartmentRid", fetchedData, "isActive");
					Department department = this.departmentRepository
							.findById(preparedMap.get("departmentRid").toString())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
									"Invalid department RID"));
					preparedMap.put("departmentRid", department);
					DepartmentSubdepartmentAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
							DepartmentSubdepartmentAssoc.class);
					CommonUtils.createAuditFields(preparedObject, eventHeader);
					this.departmentSubdepartmentAssocRepository.save(preparedObject.createNewInstance());
				}

				else if (eventDetail.getOperationType().equals("UPDATE")) {
					Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
					DepartmentSubdepartmentAssoc departmentSubDepartment = this.departmentSubdepartmentAssocRepository
							.findById(preparedMap.get("associationRid"))
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
									"Invalid department-subdepartment Association RID"));
					departmentSubDepartment.setIsActive(preparedMap.get("status"));
					CommonUtils.moveCreateFieldsToUpdate(departmentSubDepartment, eventHeader);
					this.departmentSubdepartmentAssocRepository.save(departmentSubDepartment);
				}
			}
		}
		SubDepartment subDepartmentObj = CommonUtils.extractObject(subDepartmentData, SubDepartment.class);
		SubDepartment mergedData = CommonUtils.mergeObjects(fetchedData, subDepartmentObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.subDepartmentRepository.save(mergedData);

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

		map.put("subDepartmentRid", eventHeader.getBusinessObjectRid());

		Object subDepartmentInquireDataOld = this.getSubdepartmentInquireData(CommonUtils.getObjectFromMap(map))
				.getContent().get(0);
		result.put("old", subDepartmentInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		SubDepartmentInquireDTO subDepartmentInquireDataNew = new SubDepartmentInquireDTO();
		Map<String, Object> subDepartmentData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			if (!eventDetail.getFieldType().equals("Object")) {
				subDepartmentData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			} else {
				AssociationActiveDTO<Department> data = CommonUtils.handleEntityEvent(eventDetail, Department.class,
						"departmentRid", "isActive", "status", departmentRepository);
				if (data != null) {
					subDepartmentInquireDataNew.getDepartments().add(data);
				}

			}

		}
		SubDepartment subDepartmentObj = CommonUtils.extractObject(subDepartmentData, SubDepartment.class);
		subDepartmentInquireDataNew.setSubDepartment(subDepartmentObj);
		result.put("new", subDepartmentInquireDataNew);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDSBDSTAT")
						.activityName("Update subdepartment business object status")
						.activityDescription("This api is used to update subdepartment business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		SubDepartment subDepartment = this.subDepartmentRepository.findById(obj.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Subdepartment RID"));

		subDepartment.setMainStatus(obj.getMainStatus());
		subDepartment.setSubStatus(obj.getSubStatus());
		this.subDepartmentRepository.save(subDepartment);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Subdepartment status updated successfully", null);
	}

	@Override
	public Response createSubDepartmentBasedOnDTO(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		SubDepartment auditObject = CommonUtils.extractObject(object, SubDepartment.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMW3XBJW4M00000012600")
						.eventRid(null).userRid(userRid).activityCode("CRESDEPDTO").activityName("Create Subdepartment")
						.activityDescription("This api is used to create subdepartment").build(),
				auditObject, "CRE");

		SubDepartmentInquireDTO subDepartmentInquireDTO = CommonUtils.extractObject(map.get("content"),
				SubDepartmentInquireDTO.class);

		Response validateSubDepartment = this.validateSubDepartmentData(subDepartmentInquireDTO.getSubDepartment(),
				"CREATE");
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validateSubDepartment);
		if (checkForErrors != null) {
			return checkForErrors;
		}
		CommonUtils.createAuditFields(subDepartmentInquireDTO.getSubDepartment(), auditObject);
		SubDepartment savedData = this.subDepartmentRepository
				.save(subDepartmentInquireDTO.getSubDepartment().createNewInstance());

		Response validateDepartment = this.validateDepartmentData(subDepartmentInquireDTO.getDepartments(), "CREATE",
				savedData);
		Response checkForErrors1 = commonUtils.checkForErrors(field.getSuppressWarnings(), validateDepartment);
		if (checkForErrors1 != null) {
			return checkForErrors1;
		}

		List<DepartmentSubdepartmentAssoc> associationData=new ArrayList<>();
		for (AssociationActiveDTO<Department> data : subDepartmentInquireDTO.getDepartments()) {
			DepartmentSubdepartmentAssoc obj = new DepartmentSubdepartmentAssoc();
			obj.setDepartmentRid(data.getObject());
			obj.setSubDepartmentRid(savedData);
			obj.setIsActive(data.getIsActive());
			CommonUtils.createAuditFields(obj, auditObject);
			associationData.add(obj.createNewInstance());
		}
		this.departmentSubdepartmentAssocRepository.saveAll(associationData);
		map.put("subDepartmentRid", savedData.getSubDepartmentRid());
		return CommonUtils.successResponse("Subdepartment created successfully", this.getSubdepartmentInquireData(CommonUtils.getObjectFromMap(map)).getContent().get(0));

	}

	private Response validateSubDepartmentData(SubDepartment subDepartment, String methodName) {
		List<StatusRespError> errorBuild = new ArrayList<>();
		switch (methodName) {
		case "CREATE":
			if (CommonUtils.checkIfEmpty(subDepartment.getSubDepartmentCode())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
						.msgDisplay("Subdepartment code cannot be empty").build());
			}
			if (!CommonUtils.checkIfEmpty(subDepartment.getSubDepartmentCode())) {
				SubDepartment fetchedData = this.subDepartmentRepository
						.findBySubDepartmentCode(subDepartment.getSubDepartmentCode());
				if (fetchedData != null) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002042")
							.msgDisplay("This subdepartment already exists").build());
				}
			}

			break;
		default:
			break;
		}
		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	private Response validateDepartmentData(List<AssociationActiveDTO<Department>> departments, String methodName,
			SubDepartment subDepartment) {
		List<StatusRespError> errorBuild = new ArrayList<>();

		switch (methodName) {
		case "CREATE":
			for (AssociationActiveDTO<Department> department1 : departments) {
				Department department = department1.getObject();
				if (CommonUtils.checkIfEmpty(department.getDepartmentRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Department RID cannot be empty").build());
				}

				DepartmentSubdepartmentAssoc existsAssociation = this.departmentSubdepartmentAssocRepository
						.findByDepartmentRidAndSubDepartmentRid(department, subDepartment);
				if (existsAssociation != null) {
					errorBuild.add(StatusRespError
							.builder().msgType("ERROR").msgCodeId("MSG002079").msgDisplay("This department : "
									+ department.getDepartmentCode() + " already associated with the subdepartment")
							.build());
				}

			}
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

}
