//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : GlobalParamterServiceImpl					  //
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.GlobalParameter;
import com.finexcore.fcls.usc.data.entity.GlobalParameterValue;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.GlobalParameterDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.GlobalParameterRepository;
import com.finexcore.fcls.usc.repository.GlobalParameterValueRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.GlobalParameterService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GlobalParamterServiceImpl implements GlobalParameterService {

	private final GlobalParameterRepository globalParameterRepository;
	private final GlobalParameterValueRepository globalParameterValueRepository;
	private final BranchRepository branchRepository;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;
	private final EventDetailsRepository eventDetailsRepository;

	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final FilterConditionRepository filterConditionRepository;

	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final EventHeaderService eventHeaderService;

	@Override
	public Response createGlobalParameters(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("CREGLOBPAR")
						.activityName("Create Global Parameters")
						.activityDescription("This api is used to call create global parameters").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);
		Object globalParameters = map.get(Constants.DATA_ENTITY);

		if (globalParameters instanceof List<?>) {
			List<GlobalParameter> result = new ArrayList<GlobalParameter>();
			for (Object globalParameterObj : (List<?>) globalParameters) {

				GlobalParameter globalParameter = CommonUtils.extractObject(globalParameterObj, GlobalParameter.class);
				GlobalParameter fetchedData = this.globalParameterRepository.findByModuleRidAndParameterCode(
						globalParameter.getModuleRid(), globalParameter.getParameterCode());
				if (fetchedData != null) {
					StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG000")
							.msgDisplay("This module already contians global parameter with the code :  "
									+ fetchedData.getParameterCode())
							.build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERRORDUPRES, errorBuild);
				}
				CommonUtils.createAuditFields(globalParameter, auditObject);
				result.add(this.globalParameterRepository.save(globalParameter.createNewInstance()));
			}
			log.info("Global parameters created successfully");
			return CommonUtils.successResponseList("Global parameters created successfully", result);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	@Override
	public Response getGlobalParametersInquireData(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("GETGLOBPAR")
						.activityName("Get Global Parameters")
						.activityDescription("This api is used to get all global parameters").build(),
				auditObject, "CRE");

		List<GlobalParameter> all = this.globalParameterRepository.findAll();
		return CommonUtils.successResponseList("Global parameters fetched successfully", all);

	}

	@Override
	public Response getGlobalValuesInquireData(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM1PB99QZJ00000012320")
						.eventRid(null).userRid(userRid).activityCode("GETGLOBVAL")
						.activityName("Get global values of a global parameter")
						.activityDescription("This api is used to get all global values of a global parameter").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String globalParameterRid = (String) map.get("globalParameterRid");
		List<GlobalParameterDTO> result = new ArrayList<>();
		List<GlobalParameterValue> fetchedData = this.globalParameterValueRepository
				.findByGlobalParameterRid(globalParameterRid);
		for (GlobalParameterValue globalParameterValue : fetchedData) {
			GlobalParameterDTO object2 = new GlobalParameterDTO();
			CommonUtils.copyMatchingFields(globalParameterValue, object2);

			Map<String, String> branchData = extractBranchName(object2.getBranchRid());
			if (branchData != null) {
				object2.setBranchCode(branchData.get("branchCode"));
				object2.setBranchName(branchData.get("branchName"));
			}

			result.add(object2);
		}

		return CommonUtils.successResponseList("Global parameter values fetched successfully", result);

	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		List<EventDetails> eventDetails = new ArrayList<>();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						msgConfig.getId(), msgConfig.getDesc()));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(userRid).activityCode("INITGLPUPD")
						.activityName("Initiate glbal parameter values update")
						.activityDescription("This api is used to initiate update global parameter values").build(),
				eventHeader, "CRE");

		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail = new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		map.put("globalParameterRid", eventHeader.getBusinessObjectRid());

		List<GlobalParameterDTO> newGlobalParameters = CommonUtils.extractListOfObjects(map.get(Constants.DATA_ENTITY),
				GlobalParameterDTO.class);

		List<GlobalParameterDTO> oldGlobalParameters = CommonUtils.extractListOfObjects(
				this.getGlobalValuesInquireData(CommonUtils.getObjectFromMap(map)).getContent(),
				GlobalParameterDTO.class);

		List<GlobalParameterDTO> newData = newGlobalParameters.stream()
				.filter(each -> CommonUtils.checkIfEmpty(each.getGlobalParameterValueRid()))
				.collect(Collectors.toList());
		List<GlobalParameterDTO> deletedData = oldGlobalParameters.stream()
				.filter(oldParam -> CommonUtils.subtractLists(newGlobalParameters, newData).stream()
						.noneMatch(newParam -> newParam.getGlobalParameterValueRid()
								.equals(oldParam.getGlobalParameterValueRid())))
				.collect(Collectors.toList());

		List<GlobalParameterDTO> updatedData = CommonUtils
				.subtractLists(CommonUtils.subtractLists(newGlobalParameters, newData), deletedData);

		for (GlobalParameterDTO globalParameterDTO : newData) {
			GlobalParameterValue object3 = CommonUtils.extractObject(globalParameterDTO, GlobalParameterValue.class);
			String stringJson = objectMapper.writeValueAsString(object3);
			EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Global Parameter Values", null,
					stringJson, "Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		for (GlobalParameterDTO globalParameterDTO : deletedData) {
			GlobalParameterValue object3 = CommonUtils.extractObject(globalParameterDTO, GlobalParameterValue.class);
			String stringJson = objectMapper.writeValueAsString(object3);
			EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Global Parameter Values",
					stringJson, null, "Object", "DELETE", eventHeaderRid, eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		for (GlobalParameterDTO globalParameterDTO : updatedData) {
			GlobalParameterValue object3 = CommonUtils.extractObject(globalParameterDTO, GlobalParameterValue.class);
			String oldJson = objectMapper.writeValueAsString(object3);

			GlobalParameterValue newGlobal = this.globalParameterValueRepository
					.findById(object3.getGlobalParameterValueRid()).orElse(null);
			String newJson = objectMapper.writeValueAsString(newGlobal);

			List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(object3, newGlobal);
			if (!changedUserData.isEmpty()) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Global Parameter Values",
						oldJson, newJson, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}

		}

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	@SneakyThrows
	@Override
	public Response completeUpdate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");

		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"Event header record");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("GLP")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
			throw new CustomException(msgConfig.getMsgType(), "Something went wrong", msgConfig.getId(),
					msgConfig.getDesc());
		}
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();

		for (EventDetails eventDetail : eventDetails) {

			if ("DELETE".equals(eventDetail.getOperationType())) {
				GlobalParameterValue globalParameterValue = objectMapper.readValue(eventDetail.getFieldValueOld(),
						GlobalParameterValue.class);
				this.globalParameterValueRepository.delete(globalParameterValue);
			} else {

				GlobalParameterValue globalParameterValue = objectMapper.readValue(eventDetail.getFieldValueNew(),
						GlobalParameterValue.class);
				if ("CREATE".equals(eventDetail.getOperationType())) {
					CommonUtils.createAuditFields(globalParameterValue, eventHeader);
					this.globalParameterValueRepository.save(globalParameterValue.createNewInstance());
				}

				else {
					CommonUtils.moveCreateFieldsToUpdate(globalParameterValue, eventHeader);
					this.globalParameterValueRepository.save(globalParameterValue);
				}

			}

		}
		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(field.getUserRid());
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		return CommonUtils.successResponse("Updated successfully", null);
	}

	@SneakyThrows
	@Override
	public Response comapreObjects(Object object) {

		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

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
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(userRid).activityCode("COMPGLPDAT")
				.activityName("Compare data of global parameter values change event")
				.activityDescription("This api is used to compare data of global parameter values change event")
				.build(), audit, "CRE");

		map.put("globalParameterRid", eventHeader.getBusinessObjectRid());
		Object globalParamterValuesDataOld = this.getGlobalValuesInquireData(CommonUtils.getObjectFromMap(map))
				.getContent();

		result.put("old", globalParamterValuesDataOld);

		EventChangeDetail eventChangeDetail = this.eventChangeDetailRepository.findByEventHeaderRid(eventHeaderRid);

		if (eventChangeDetail != null) {
			Object objectFromPayload = objectMapper.readValue(eventChangeDetail.getObjectPayload(), Object.class);
			Map<String, Object> payloadMap = CommonUtils.getMap(objectFromPayload);
			List<GlobalParameterDTO> newGlobalParameters = CommonUtils
					.extractListOfObjects(payloadMap.get(Constants.DATA_ENTITY), GlobalParameterDTO.class);

			for (GlobalParameterDTO globalParameterValue : newGlobalParameters) {

				if (globalParameterValue.getBranchRid() != null) {
					Map<String, String> branchData = extractBranchName(globalParameterValue.getBranchRid());
					if (branchData != null) {
						globalParameterValue.setBranchCode(branchData.get("branchCode"));
						globalParameterValue.setBranchName(branchData.get("branchName"));
					}
				}

			}

			result.put("new", newGlobalParameters);
		}

		return CommonUtils.successResponseMap("Fetched sucessfully", result);

	}

	private Map<String, String> extractBranchName(String branchRid) {
		return branchRepository.findById(branchRid)
				.map(branch -> Map.of("branchCode", branch.getBranchCode(), "branchName", branch.getBranchName()))
				.orElse(null);
	}

	@Override
	public String extractGlobalParameter(String parameterCode, String moduleRid, String branchRid) {

		GlobalParameter globalParameter = this.globalParameterRepository.findByModuleRidAndParameterCode(moduleRid,
				parameterCode);
		if (globalParameter == null) {
			return null;
		}

		if (branchRid != null) {
			GlobalParameterValue fetchedData = this.globalParameterValueRepository
					.findByGlobalParameterRidAndBranchRid(globalParameter.getGlobalParameterRid(), branchRid);
			if (fetchedData != null) {
				log.info("Identified branch specific global parameter value of : " + globalParameter.getParameterCode()
						+ " is : " + fetchedData.getCustomValue());
				return fetchedData.getCustomValue();
			}

		}

		GlobalParameterValue applyAllBranches = this.globalParameterValueRepository
				.findByGlobalParameterRidAndApplyAllBranches(globalParameter.getGlobalParameterRid(), "Y");
		if (applyAllBranches != null) {
			log.info("Identified global parameter value of : " + globalParameter.getParameterCode() + " is : "
					+ applyAllBranches.getCustomValue() + " which is applied for all the branches");

			return applyAllBranches.getCustomValue();

		}
		log.info("Identified global parameter value of : " + globalParameter.getParameterCode() + " is : "
				+ globalParameter.getDefaultValue());
		return globalParameter.getDefaultValue();

	}

	@Override
	public Response getFilteredGlobalParameters(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg = "Fetched the banks filtered data successfully";
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid).activityCode("GLPFLTDTA")
				.activityName("Fetch global parameters filtered data")
				.activityDescription("This api is used to fetch the filtered data of global parameters").build(),
				userFilter, "CRE");

		List<GlobalParameter> entireData = this.globalParameterRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<GlobalParameter> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<GlobalParameter> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = globalParameterRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				log.info(msg);
				return CommonUtils.successResponseList(msg, filterEntities);
			}
			log.info(msg);
			return CommonUtils.successResponseList(msg, filteredData);

		} else {
			log.info("Fetched the global parameters data successfully");
			return CommonUtils.successResponse("Fetched the global parameters data successfully", entireData);
		}

	}
}
