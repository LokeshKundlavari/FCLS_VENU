//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleDefinitionServiceImpl					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 22 May 2024          						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.RuleCondition;
import com.finexcore.fcls.usc.data.entity.RuleDefinition;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RuleEngineInquireDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventStepsRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.RuleConditionRepository;
import com.finexcore.fcls.usc.repository.RuleDefinitionRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.RuleDefinitionService;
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
public class RuleDefinitionServiceImpl implements RuleDefinitionService {

	private final RuleDefinitionRepository ruleDefinitionRepository;
	private final RuleConditionRepository ruleConditionRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;

	private final FilterConditionRepository filterConditionRepository;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;

	private final EventHeaderService eventHeaderService;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;
	private final ModuleRepository moduleRepository;
	private final SubModuleRepository subModuleRepository;
	private final EventStepsRepository eventStepsRepository;

	@Override
	public Response createRule(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		Response validate = this.validate(object);
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validate);
		if (checkForErrors != null) {
			return checkForErrors;
		}
		String userRid = field.getUserRid();
		Map<String, Object> map = CommonUtils.getMap(object);
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUM9JYI0VZV00000012810").eventRid(null).userRid(userRid).activityCode("CRERULE")
				.activityName("Create Rule").activityDescription("This api is used to create a rule").build(),
				auditObject, "CRE");

		RuleEngineInquireDTO ruleEngineInquireDTO = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				RuleEngineInquireDTO.class);
		CommonUtils.createAuditFields(ruleEngineInquireDTO.getRuleDefinition(), auditObject);
		ruleEngineInquireDTO.getRuleDefinition()
				.setIsActive(CommonUtils.defaultIfEmpty(ruleEngineInquireDTO.getRuleDefinition().getIsActive(), "Y"));
		RuleDefinition savedData = this.ruleDefinitionRepository
				.save(ruleEngineInquireDTO.getRuleDefinition().createNewInstance());

		List<RuleCondition> ruleConditions = new ArrayList<>();
		for (RuleCondition ruleCondition : ruleEngineInquireDTO.getRuleConditions()) {
			CommonUtils.createAuditFields(ruleCondition, auditObject);
			RuleCondition newInstance = ruleCondition.createNewInstance();
			newInstance.setRuleDefinitionRid(savedData.getRuleDefinitionRid());
			ruleConditions.add(newInstance);
		}

		this.ruleConditionRepository.saveAll(ruleConditions);

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Rule");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), savedData);
	}

	@Override
	public Response getRuleInquireData(Object object) {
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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM9JYI0VZV00000012810")
						.eventRid(null).userRid(userRid).activityCode("GETRULINQ").activityName("Get rule inquire data")
						.activityDescription("This api is used to get the rule inquire data").build(),
				auditObject, "CRE");

		RuleEngineInquireDTO ruleEngineInquireDTO = new RuleEngineInquireDTO();

		Map<String, Object> map = CommonUtils.getMap(object);
		String ruleDefinitionRid = (String) map.get("ruleDefinitionRid");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Rule Definition");
		RuleDefinition ruleDefinition = this.ruleDefinitionRepository.findById(ruleDefinitionRid)
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						msgConfig1.getId(), msgConfig1.getDesc()));
		
		//Set module name
		if(StringUtils.isBlank(ruleDefinition.getModuleName()) && ruleDefinition.getModuleRid() != null) {
			this.moduleRepository.findById(ruleDefinition.getModuleRid())
			.ifPresent(m -> {
				ruleDefinition.setModuleName(m.getModuleName());
				ruleDefinition.setModuleCode(m.getModuleCode());
			});
		}
		//Set sub module name
		if(StringUtils.isBlank(ruleDefinition.getSubModuleName()) && ruleDefinition.getSubModuleRid() != null) {
			this.subModuleRepository.findById(ruleDefinition.getSubModuleRid())
			.ifPresent(s -> {
				ruleDefinition.setSubModuleName(s.getSubModuleName());
				ruleDefinition.setSubModuleCode(s.getSubModuleCode());
			});
		}
		//Set event name
		if(StringUtils.isBlank(ruleDefinition.getEventName()) && ruleDefinition.getEventRid() != null) {
			this.eventsRepository.findById(ruleDefinition.getEventRid())
			.ifPresent(s -> ruleDefinition.setEventName(s.getEventName()));
		}		
		//Set event step name
		if(StringUtils.isBlank(ruleDefinition.getEventStepName()) && ruleDefinition.getEventStepRid() != null) {
			this.eventStepsRepository.findById(ruleDefinition.getEventStepRid())
			.ifPresent(s -> ruleDefinition.setEventStepName(s.getStepName()));
		}			

		List<RuleCondition> ruleConditions = this.ruleConditionRepository
				.findByRuleDefinitionRidOrderByConditionSequenceAsc(ruleDefinitionRid);

		ruleEngineInquireDTO.setRuleDefinition(ruleDefinition);
		ruleEngineInquireDTO.setRuleConditions(ruleConditions);

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Rule data fetched");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), ruleEngineInquireDTO);
	}

	@Override
	public Response getFilteredRuleDefinitions(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg = "Fetched the rule definition filtered data successfully";
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM9JYI0VZV00000012810")
						.eventRid(null).userRid(userRid).activityCode("RULEFLTDTA")
						.activityName("Fetch rule definition filtered data")
						.activityDescription("This api is used to fetch the filtered data of rule definitions").build(),
				audit, "CRE");

		List<RuleDefinition> entireData = this.ruleDefinitionRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<RuleDefinition> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<RuleDefinition> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = ruleDefinitionRepository.findAll(filterEvaluator.buildSpecification());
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
			log.info("Fetched the rule definition data successfully");
			return CommonUtils.successResponseList("Fetched the rule definition data successfully", entireData);
		}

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
		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM9JYI0VZV00000012810")
								.eventRid(null).userRid(field.getUserRid()).activityCode("UPDRULSTAT")
								.activityName("Update rule definition object status")
								.activityDescription(
										"This api is used to update rule definition business object status")
								.build(),
						auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		RuleDefinition ruleDefinition = this.ruleDefinitionRepository.findById(obj.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Rule Definition RID"));

		ruleDefinition.setMainStatus(obj.getMainStatus());
		ruleDefinition.setSubStatus(obj.getSubStatus());
		this.ruleDefinitionRepository.save(ruleDefinition);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}
		log.info("Rule Definition status updated successfully");
		return CommonUtils.successResponse("Rule Definition status updated successfully", null);

	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(field.getUserRid());
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM9JYI0VZV00000012810")
						.eventRid(null).userRid(field.getUserRid()).activityCode("INTRULUPD")
						.activityName("Update rule definition")
						.activityDescription("This api is used to initiate the rule update").build(),
				auditObject, "CRE");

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

		String objectString = objectMapper.writeValueAsString(object);
		EventChangeDetail eventChangeDetail = new EventChangeDetail();
		eventChangeDetail.setObjectPayload(objectString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		List<EventDetails> eventDetails = new ArrayList<>();

		RuleEngineInquireDTO newDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				RuleEngineInquireDTO.class);

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Rule Definition");

		RuleDefinition ruleDefinitionData = this.ruleDefinitionRepository
				.findById(newDto.getRuleDefinition().getRuleDefinitionRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						msgConfig1.getId(), msgConfig1.getDesc()));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(ruleDefinitionData,
				newDto.getRuleDefinition());

		for (FieldChangeDTO fieldChangedDto : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(fieldChangedDto, eventHeaderRid,
					eventHeader.getRidEvent());
			eventDetails.add(eventDetail);
		}

		List<RuleCondition> oldRuleConditionData = this.ruleConditionRepository
				.findByRuleDefinitionRid(ruleDefinitionData.getRuleDefinitionRid());

		List<String> newRids = newDto.getRuleConditions().stream().filter(each -> each.getRuleConditionRid() != null)
				.map(each -> each.getRuleConditionRid()).collect(Collectors.toList());
		List<String> oldRids = oldRuleConditionData.stream().map(each -> each.getRuleConditionRid())
				.collect(Collectors.toList());

		for (RuleCondition ruleCondition : newDto.getRuleConditions()) {
			if (CommonUtils.checkIfEmpty(ruleCondition.getRuleConditionRid())) {
				// create
				String jsonString = objectMapper.writeValueAsString(ruleCondition);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Rule Condition", null,
						jsonString, "Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			} else {
				// update
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
						"Rule Condition");

				RuleCondition oldCondition = this.ruleConditionRepository.findById(ruleCondition.getRuleConditionRid())
						.orElseThrow(() -> new CustomException(msgConfig2.getMsgType(), "No Resource Found Exception",
								msgConfig2.getId(), msgConfig2.getDesc()));
				List<FieldChangeDTO> changedConditionData = commonUtils.identifyModifiedFields(oldCondition,
						ruleCondition);
				if (changedConditionData.isEmpty()) {
					continue;
				}

				String oldString = objectMapper.writeValueAsString(oldCondition);
				String newString = objectMapper.writeValueAsString(ruleCondition);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Rule Condition", oldString,
						newString, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);

			}

		}
		List<String> deletedConditionRids = oldRids.stream().filter(each -> !newRids.contains(each))
				.collect(Collectors.toList());
		for (RuleCondition old : oldRuleConditionData) {
			if (deletedConditionRids.contains(old.getRuleConditionRid())) {
				String jsonString = objectMapper.writeValueAsString(old);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Rule Condition", jsonString,
						null, "Object", "DELETE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
		}
		if (eventDetails.isEmpty()) {
			log.info("No changes found");
			this.eventHeaderRepository.delete(eventHeader);
			return CommonUtils.successResponse("No changes found", null);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		log.info("Successful");
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	@SneakyThrows
	@Override
	public Response completeUpdate(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();

		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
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
		if (!eventHeader.getBusinessObjectRid().contains("RUD")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
			throw new CustomException(msgConfig.getMsgType(), "Something went wrong", msgConfig.getId(),
					msgConfig.getDesc());
		}
		RuleDefinition ruleDefinition = this.ruleDefinitionRepository.findById(eventHeader.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Rule Definition RID"));
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> ruleDefinitionData = new HashMap<>();

		for (EventDetails eventDetail : eventDetails) {
			if (!eventDetail.getFieldType().equals("Object")) {
				ruleDefinitionData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			} else {
				if (eventDetail.getOperationType().equals("DELETE")) {
					RuleCondition newCondition = objectMapper.readValue(eventDetail.getFieldValueOld(),
							RuleCondition.class);
					this.ruleConditionRepository.delete(newCondition);
					continue;
				}
				RuleCondition newCondition = objectMapper.readValue(eventDetail.getFieldValueNew(),
						RuleCondition.class);
				CommonUtils.moveCreateFieldsToUpdate(newCondition, eventHeader);
				newCondition.setRuleDefinitionRid(ruleDefinition.getRuleDefinitionRid());
				if (eventDetail.getOperationType().equals("UPDATE")) {
					this.ruleConditionRepository.save(newCondition);
				} else {
					this.ruleConditionRepository.save(newCondition.createNewInstance());
				}
			}
		}
		RuleDefinition ruleDefinitionUpdatedObj = CommonUtils.extractObject(ruleDefinitionData, RuleDefinition.class);
		RuleDefinition updatedRuleDefinition = CommonUtils.mergeObjects(ruleDefinition, ruleDefinitionUpdatedObj);
		CommonUtils.moveCreateFieldsToUpdate(updatedRuleDefinition, eventHeader);
		this.ruleDefinitionRepository.save(updatedRuleDefinition);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(field.getUserRid());
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Updated successfully");
		return CommonUtils.successResponse("Updated successfully", null);
	}

	@SneakyThrows
	@Override
	public Response compareObjects(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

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
		audit.setCreateUserId(field.getUserRid());
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUM8HITU49A00000012220").eventRid(null).userRid(field.getUserRid())
				.activityCode("COMPRULUPD").activityName("Complete rule update")
				.activityDescription("This api is used to complete the rule update").build(), audit, "CRE");
		map.put("ruleDefinitionRid", eventHeader.getBusinessObjectRid());
		Object ruleInquireDataOld = this.getRuleInquireData(CommonUtils.getObjectFromMap(map)).getContent().get(0);

		result.put("old", ruleInquireDataOld);
		EventChangeDetail eventChangeDetail = this.eventChangeDetailRepository.findByEventHeaderRid(eventHeaderRid);
		if (eventChangeDetail != null) {
			Object payload = objectMapper.readValue(eventChangeDetail.getObjectPayload(), Object.class);
			Map<String, Object> map1 = CommonUtils.getMap(payload);
			RuleEngineInquireDTO ruleInquireDataNew = CommonUtils.extractObject(map1.get(Constants.DATA_ENTITY),
					RuleEngineInquireDTO.class);
			result.put("new", ruleInquireDataNew);
		}
		log.info("Fetched sucessfully");
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

	}

	@Override
	public Response validate(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(field.getUserRid());
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUM8HITU49A00000012220")
						.eventRid(null).userRid(field.getUserRid()).activityCode("VALDRULE")
						.activityName("Validate Rule").activityDescription("This api is used to validate rule").build(),
				audit, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);
		RuleEngineInquireDTO ruleInquireDTO = CommonUtils.extractObject(map.get("content"), RuleEngineInquireDTO.class);

		RuleDefinition ruleDefinition = ruleInquireDTO.getRuleDefinition();

		List<StatusRespError> errorBuild = new ArrayList<>();

		if (CommonUtils.checkIfEmpty(ruleDefinition.getRuleDefinitionName())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Rule definition name");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(ruleDefinition.getModuleRid())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Module RID");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(ruleDefinition.getSubModuleRid())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Submodule RID");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(ruleDefinition.getEventRid())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Event RID");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(ruleDefinition.getOutputType())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Output type");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}

		if (CommonUtils.checkIfEmpty(ruleDefinition.getRulePattern())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Rule Pattern");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}

		if (!CommonUtils.checkIfEmpty(ruleDefinition.getOutputType()) && !ruleDefinition.getOutputType().equals("WFL")
				&& CommonUtils.checkIfEmpty(ruleDefinition.getEventStepRid())) {

			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Event Step RID");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}

		for (RuleCondition ruleCondition : ruleInquireDTO.getRuleConditions()) {

			if (CommonUtils.checkIfEmpty(ruleCondition.getCompareValueFrom())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075").msgDisplay(
						"Compare value field cannot be empty for condition " + ruleCondition.getConditionSequence())
						.build());
			}
			if (ruleCondition.getFieldType() == null
					|| CommonUtils.checkIfEmpty(ruleCondition.getFieldType().toString())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
						.msgDisplay("Field type cannot be empty for condition " + ruleCondition.getConditionSequence())
						.build());
			}
			if (ruleCondition.getOperator() == null
					|| CommonUtils.checkIfEmpty(ruleCondition.getOperator().toString())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
						.msgDisplay("Operator cannot be empty for condition " + ruleCondition.getConditionSequence())
						.build());
			}

		}
		log.error("Validation Errors : {}", errorBuild);
		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

}
