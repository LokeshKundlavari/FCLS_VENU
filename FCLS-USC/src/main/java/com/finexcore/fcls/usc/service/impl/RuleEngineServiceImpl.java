//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleEngineServiceImpl						  //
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.AbsoluteRelative;
import com.finexcore.fcls.usc.data.AttributeType;
import com.finexcore.fcls.usc.data.DateAbbreviation;
import com.finexcore.fcls.usc.data.DateRelativeTo;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.Modules;
import com.finexcore.fcls.usc.data.entity.NoticeTemplate;
import com.finexcore.fcls.usc.data.entity.RuleCondition;
import com.finexcore.fcls.usc.data.entity.RuleDefinition;
import com.finexcore.fcls.usc.data.entity.StepOutputCategory;
import com.finexcore.fcls.usc.data.entity.StepOutputType;
import com.finexcore.fcls.usc.data.entity.SubModules;
import com.finexcore.fcls.usc.data.entity.Workflows;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RuleEngineOutputDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.data.types.RulesCompare;
import com.finexcore.fcls.usc.data.types.RulesOperator;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.repository.RuleConditionRepository;
import com.finexcore.fcls.usc.repository.RuleDefinitionRepository;
import com.finexcore.fcls.usc.repository.StepOutputCategoryRepository;
import com.finexcore.fcls.usc.repository.StepOutputTypeRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.WorkflowStepsRepository;
import com.finexcore.fcls.usc.repository.WorkflowsRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.RuleEngineService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleEngineServiceImpl implements RuleEngineService {

	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final PropertiesConfig prop;

	private final WorkflowStepsRepository workflowStepsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;
	private final EventHeaderRepository eventHeaderRepository;
	private final RuleDefinitionRepository ruleDefinitionRepository;
	private final RuleConditionRepository ruleConditionRepository;
	private final WorkflowsRepository workflowsRepository;
	private final ModuleRepository moduleRepository;
	private final SubModuleRepository subModuleRepository;
	private final EventsRepository eventsRepository;
	private final NoticeTemplateRepository noticeTemplateRepository;
	private final StepOutputCategoryRepository stepOutputCategoryRepository;
	private final StepOutputTypeRepository stepOutputTypeRepository;

	private final String dateFormatter = "yyyy-MM-dd";
	private final String dateTimeFormatter = "yyyy-MM-dd'T'HH:mm:ss.SSS";

	@Override
	@SneakyThrows
	public Response callRuleEngine(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUM9JYI0VZV00000012810").eventRid(null).userRid(userRid).activityCode("CALRULENGN")
				.activityName("Call Rule Engine").activityDescription("This api is used to call rule engine").build(),
				auditObject, "CRE");
		Response validate = this.validate(object);
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validate);
		if (checkForErrors != null) {
			log.error("Error in rule engine request");
			return checkForErrors;
		}

		Map<String, Object> map = CommonUtils.getMap(object);

		String moduleRid = (String) map.get("ridModule");
		String subModuleRid = (String) map.get("ridSubModule");
		String eventRid = (String) map.get("ridEvent");
		String workflowStepRid = (String) map.get("workflowStepRid");
		String isPayload = (String) map.get("isPayload");
		String isChangeEvent = (String) map.get("isChangeEvent");
		String businessObjectRid = (String) map.get("businessObjectRid");
		String outputType = (String) map.get("outputType");

		log.info("isPayload : " + isPayload + " ,isChangeEvent : " + isChangeEvent + " , outputType : " + outputType
				+ " , workflowStepRid : " + workflowStepRid);
		Map<String, Object> payloadMap = null;
		String eventHeaderRid = null;
		String eventStepRid = null;
		List<RuleEngineOutputDTO> result = new ArrayList<>();

		if (!CommonUtils.checkIfEmpty(workflowStepRid)) {
			eventStepRid = this.workflowStepsRepository.findEventStepRid(workflowStepRid);
		}

		if (isPayload.equals("Y")) {
			payloadMap = CommonUtils.getStringMapFromObject(object);
		}

		else if (isChangeEvent.equals("N") && !CommonUtils.checkIfEmpty(businessObjectRid)) {
			payloadMap = commonUtils.fetchBusinessObjectMap(businessObjectRid);
		}

		else if (isChangeEvent.equals("Y")) {

			if (!CommonUtils.checkIfEmpty(businessObjectRid)) {
				EventHeader pendingEvent = this.eventHeaderRepository
						.findByRidEventAndBusinessObjectRidAndStatus(eventRid, businessObjectRid, "PEND");
				if (pendingEvent != null) {
					eventHeaderRid = pendingEvent.getRidEventHeader();

					EventChangeDetail eventChangeDetail = this.eventChangeDetailRepository
							.findByEventHeaderRid(eventHeaderRid);
					Object extractedPayload = objectMapper.readValue(eventChangeDetail.getObjectPayload(),
							Object.class);

					payloadMap = CommonUtils.getStringMapFromObject(extractedPayload);
				} else {
					log.error("Failed to identify the event header rid");
					return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES,
							StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG000")
									.msgDisplay("Failed to identify the event header rid").build());
				}
			} else {
				log.error("No business object rid found. Please check the input request");
				return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES,
						StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG000")
								.msgDisplay("No business object rid found. Please check the input request").build());
			}
		}
		log.info("payloadMap : {}", payloadMap);
		List<RuleDefinition> ruleDefinitions = new ArrayList<>();

		if (outputType.equals("WFL")) {
			ruleDefinitions = this.ruleDefinitionRepository
					.findByEventRidAndEventStepRidAndOutputTypeAndIsActive(eventRid, null, outputType, "Y");
		} else if (!CommonUtils.checkIfEmpty(eventStepRid)) {
			ruleDefinitions = this.ruleDefinitionRepository
					.findByEventRidAndEventStepRidAndOutputTypeAndIsActive(eventRid, eventStepRid, outputType, "Y");
		} else {
			log.error("No event step rid found");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder()
					.msgType(Constants.ERROR).msgCodeId("MSG000").msgDisplay("No event step rid found").build());
		}

		log.info("RuleDefinitions Count : " + ruleDefinitions.size());

		if (ruleDefinitions.isEmpty()) {
			log.info("No Rule Definitions found");
			return CommonUtils.successResponse("No Rule Definitions found", null);
		}

		boolean atleastOneEvaluated = false;
		for (RuleDefinition ruleDefinition : ruleDefinitions) {
			if (ruleDefinitionEvaluator(ruleDefinition, payloadMap)) {
				result.add(RuleEngineOutputDTO.builder().ruleDefinitionRid(ruleDefinition.getRuleDefinitionRid())
						.outputType(outputType).outputRid(ruleDefinition.getOutputRid()).ruleSatisfied(true)
						.carryForward(ruleDefinition.getCarryForward()).build());
				atleastOneEvaluated = true;
				if (outputType.equals("WFL") || outputType.equals("BOOLEAN")) {
					log.info("One rule satisfied , existing the loop");
					break;
				}
			}
		}
		if (!atleastOneEvaluated) {
			if (outputType.equals("WFL")) {
				return handleNoWorkflowRuleSatisfied(moduleRid, subModuleRid, eventRid);
			} else {
				log.error("No rule satisfied");
				return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder()
						.msgType(Constants.ERROR).msgCodeId("MSG000").msgDisplay("No rule satisfied").build());
			}

		}
		log.info("Result : " + result);
		for (RuleEngineOutputDTO ruleEngineOutputDTO : result) {
			if (ruleEngineOutputDTO.getOutputType().equals("WFL")) {
				Workflows workflow = this.workflowsRepository.findById(ruleEngineOutputDTO.getOutputRid()).orElse(null);
				if (workflow != null) {
					ruleEngineOutputDTO.setActualData(workflow);
				}
			}
			if (ruleEngineOutputDTO.getOutputType().equals("ADV")) {
				NoticeTemplate noticeTemplate = this.noticeTemplateRepository
						.findById(ruleEngineOutputDTO.getOutputRid()).orElse(null);
				if (noticeTemplate != null) {
					ruleEngineOutputDTO.setActualData(noticeTemplate);
					StepOutputType stepOutputType = this.stepOutputTypeRepository
							.findById(noticeTemplate.getStepOutputTypeRid()).orElse(null);
					if (stepOutputType != null) {
						Map<String, Object> map2 = CommonUtils.getMap(noticeTemplate);
						map2.put("isBorrowerNotice", stepOutputType.getBorrowerIndicator());
						map2.put("isLenderNotice", stepOutputType.getLenderIndicator());
						Object data = CommonUtils.getObjectFromMap(map2);
						ruleEngineOutputDTO.setActualData(data);
					}

				}
			}
		}
		return CommonUtils.successResponseList("Rule Satisfied", result);

	}

	private Response validate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String moduleRid = (String) map.get("ridModule");
		String subModuleRid = (String) map.get("ridSubModule");
		String eventRid = (String) map.get("ridEvent");
		String isPayload = (String) map.get("isPayload");
		String isChangeEvent = (String) map.get("isChangeEvent");
		String outputType = (String) map.get("outputType");

		List<StatusRespError> errorBuild = new ArrayList<>();

		if (CommonUtils.checkIfEmpty(moduleRid)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Module Rid");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(subModuleRid)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Sub Module Rid");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(eventRid)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Event Rid");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}

		if (CommonUtils.checkIfEmpty(isPayload)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Payload Indicator");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(isChangeEvent)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Change Event Indicator");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(outputType)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Output Type");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (!CommonUtils.checkIfEmpty(moduleRid) && !CommonUtils.checkIfEmpty(subModuleRid)
				&& !CommonUtils.checkIfEmpty(eventRid)) {
			boolean validateEvent = this.validateEvent(moduleRid, subModuleRid, eventRid);
			if (!validateEvent) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_69, "event",
						"submodule");
				errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
						.msgDisplay(msgConfig.getDesc()).build());

			}
		}
		log.error("Validation Errors : {}", errorBuild);
		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);

	}

	public boolean validateEvent(String moduleRid, String subModuleRid, String eventRid) {
		return this.eventsRepository.existsByRidModuleAndRidSubModuleAndRidEvent(moduleRid, subModuleRid, eventRid);
	}

	private Response handleNoWorkflowRuleSatisfied(String moduleRid, String subModuleRid, String eventRid) {

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Module");
		Modules module = this.moduleRepository.findById(moduleRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Module");
		SubModules subModule = this.subModuleRepository.findById(subModuleRid)
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Module");
		EventsEntity event = this.eventsRepository.findById(eventRid)
				.orElseThrow(() -> new CustomException(msgConfig2.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig2.getDesc()));

		Workflows defaultWorkflow = this.workflowsRepository
				.findByModuleAndSubModuleAndEventAndIsDefaultAndIsActive(module, subModule, event, "Y", "Y");

		if (defaultWorkflow != null) {
			List<RuleEngineOutputDTO> result = new ArrayList<>();
			result.add(RuleEngineOutputDTO.builder().ruleDefinitionRid("DEFAULT WORKFLOW").outputType("WFL")
					.outputRid(defaultWorkflow.getRidWorkflow()).ruleSatisfied(true).carryForward(null).build());

			for (RuleEngineOutputDTO ruleEngineOutputDTO : result) {
				if (ruleEngineOutputDTO.getOutputType().equals("WFL")) {
					Workflows workflow = this.workflowsRepository.findById(ruleEngineOutputDTO.getOutputRid())
							.orElse(null);
					if (workflow != null) {
						ruleEngineOutputDTO.setActualData(workflow);
					}
				}
			}
			log.info("Result : {} " + result);

			return CommonUtils.successResponseList("Default workflow applied", result);
		} else {
			log.error("No default workflow found");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder()
					.msgType(Constants.ERROR).msgCodeId("MSG000").msgDisplay("No default workflow found").build());
		}

	}

	@Override
	public boolean ruleDefinitionEvaluator(RuleDefinition ruleDefinition, Map<String, Object> businessObjectData) {
		List<RuleCondition> ruleConditions = this.ruleConditionRepository
				.findByRuleDefinitionRidOrderByConditionSequenceAsc(ruleDefinition.getRuleDefinitionRid());

		if (ruleConditions.isEmpty() || ruleDefinition.getRulePattern() == null
				|| ruleDefinition.getRulePattern().isEmpty()) {
			log.info("No conditions found");
			return false;
		}
		if (ruleConditions.size() == 1) {
			log.info("Only one condition");
			return ruleConditionEvaluator(ruleConditions.get(0), businessObjectData);
		} else {
			String rulePattern = ruleDefinition.getRulePattern();
			if (!CommonUtils.checkIfEmpty(rulePattern)) {
				Map<Integer, String> ruleConditionResultMap = new HashMap<>();
				for (RuleCondition ruleConditioni : ruleConditions)
					ruleConditionResultMap.put(ruleConditioni.getConditionSequence(),
							Boolean.TRUE.equals(ruleConditionEvaluator(ruleConditioni, businessObjectData)) ? "true"
									: "false");

				ruleConditionResultMap.forEach((i, j) -> log.info(i + " " + j));

				for (Map.Entry<Integer, String> entry : ruleConditionResultMap.entrySet())
					rulePattern = rulePattern.replace(entry.getKey().toString(), entry.getValue());
				log.info("rulePattern After Replacing " + rulePattern);

				ExpressionParser parser = new SpelExpressionParser();
				Expression exp = parser.parseExpression(rulePattern);

				boolean result = (Boolean) exp.getValue();
				log.info("Rule result is " + result);
				return result;
			}
		}

		return false;
	}

	@Override
	public boolean ruleConditionEvaluator(RuleCondition ruleCondition, Map<String, Object> objectsvalfieldMap) {

		String ruleField = ruleCondition.getCompareValueFrom();

		Object fieldTxnValue = null;
		objectsvalfieldMap.forEach((x, y) -> {
			log.info(x + ", " + ((null != y) ? y.toString() : "null"));
		});

		fieldTxnValue = objectsvalfieldMap.get(ruleField);

		if (null == fieldTxnValue)
			return Boolean.FALSE;

		RulesCompare compare = ruleCondition.getCompareCategory();
		String comparetoEventField = ruleCondition.getCompareValueTo();
		AttributeType fieldType = ruleCondition.getFieldType();
		RulesOperator operator = ruleCondition.getOperator();

		log.info("ruleField " + ruleField);
		log.info("fieldTxnValue " + fieldTxnValue);
		log.info("Attribute Type : " + ruleCondition.getFieldType());
		log.info("RulesOperator : " + ruleCondition.getOperator());

		if (AttributeType.Code.equals(fieldType) || AttributeType.Text.equals(fieldType)
				|| AttributeType.RID.equals(fieldType)) {
			String specificValue = null;
			if (RulesCompare.CF.equals(compare)) {
				Object object = objectsvalfieldMap.get(comparetoEventField);
				if (object == null || object.toString().isBlank()) {
					return false;
				} else {
					specificValue = (String) object;
				}
			} else {
				specificValue = ruleCondition.getCompareSpecificValue();
				if (specificValue == null || specificValue.isBlank()) {
					return false;
				}
			}

			log.info(RulesCompare.CF.equals(compare) ? "Child Field Value: " + specificValue
					: "Specific Value: " + specificValue);

			String strFieldTxnValue = ((String) fieldTxnValue).trim();
			if (strFieldTxnValue.isBlank())
				return false;

			log.info("FieldTxnValue : " + strFieldTxnValue);

			switch (operator) {
			case EQ:
				return specificValue.equals(strFieldTxnValue);
			case NOTEQ:
				return !specificValue.equals(strFieldTxnValue);
			case CONTS:
				return strFieldTxnValue.contains(specificValue);
			case NOTCT:
				return !strFieldTxnValue.contains(specificValue);
			case IN:
			case NOTIN:
				List<String> specificValueItems = Arrays.asList(specificValue.split(",")).stream().map(String::trim)
						.collect(Collectors.toList());
				return (operator == RulesOperator.IN) == specificValueItems.contains(strFieldTxnValue);
			case STRTW:
				return strFieldTxnValue.startsWith(specificValue);
			case NSTRW:
				return !strFieldTxnValue.startsWith(specificValue);
			case ENDSW:
				return strFieldTxnValue.endsWith(specificValue);
			case NENDW:
				return !strFieldTxnValue.endsWith(specificValue);
			case LNEQ:
				return strFieldTxnValue.length() == Integer.parseInt(specificValue);
			case LNNEQ:
				return strFieldTxnValue.length() != Integer.parseInt(specificValue);
			case REGEX:
				return strFieldTxnValue.matches(specificValue);
			default:
				return false;
			}
		} else if (AttributeType.Number.equals(fieldType)) {

			Integer intFieldTxnValue = null;
			try {
				intFieldTxnValue = Integer.valueOf(fieldTxnValue.toString());
			} catch (NumberFormatException e) {
				e.printStackTrace();
				log.error("Error in parsing the number to an integer : " + e.getMessage());
				return false;
			}

			if (intFieldTxnValue == null) {
				return false;
			}
			log.info("FieldTxnValue : " + intFieldTxnValue);

			if (RulesOperator.BW.equals(operator) || RulesOperator.NOTBW.equals(operator)) {
				Integer lb = null;
				Integer ub = null;
				String specificValue = ruleCondition.getCompareSpecificValue();
				String[] split = specificValue.split(",");

				if (split.length == 2) {
					int l1 = Integer.parseInt(split[0].trim());
					int l2 = Integer.parseInt(split[1].trim());
					lb = Math.min(l1, l2);
					ub = Math.max(l1, l2);
				}
				log.info("lower specific value : " + lb + ", upper specific value : " + ub);

				if (RulesOperator.BW.equals(operator)) {
					return intFieldTxnValue >= lb && intFieldTxnValue <= ub;
				} else {
					return intFieldTxnValue < lb || intFieldTxnValue > ub;
				}

			} else {

				Integer intspecificValue = null;

				try {
					if (RulesCompare.CF.equals(compare)) {
						Object object = objectsvalfieldMap.get(comparetoEventField);
						if (object == null || object.toString().isBlank()) {
							return false;
						} else {
							intspecificValue = Integer.valueOf(object.toString());
						}
					} else {
						intspecificValue = Integer.valueOf(ruleCondition.getCompareSpecificValue());
						if (intspecificValue == null) {
							return false;
						}
					}
				} catch (NumberFormatException e) {
					e.printStackTrace();
					log.error("Error in parsing the number to an integer: " + e.getMessage());
					return false;
				}
				log.info("SpecificValue : " + intspecificValue);

				switch (operator) {
				case EQ:
					return intspecificValue.equals(intFieldTxnValue);
				case NOTEQ:
					return !intspecificValue.equals(intFieldTxnValue);
				case GT:
					return intFieldTxnValue > intspecificValue;
				case NOTGT:
					return !(intFieldTxnValue > intspecificValue);
				case GTE:
					return intFieldTxnValue >= intspecificValue;
				case NOTGTE:
					return !(intFieldTxnValue >= intspecificValue);
				case NOTLTE:
					return !(intFieldTxnValue <= intspecificValue);
				case LT:
					return intFieldTxnValue < intspecificValue;
				case NOTLT:
					return !(intFieldTxnValue < intspecificValue);
				case LTE:
					return intFieldTxnValue <= intspecificValue;
				default:
					return false;
				}

			}

		} else if (AttributeType.Amount.equals(fieldType)) {
			BigDecimal bdFieldTxnValue = null;
			try {
				bdFieldTxnValue = this.convertToBigDecimal(fieldTxnValue);
			} catch (IllegalArgumentException e) {
				e.printStackTrace();
				log.error("Error in parsing the number to an integer: " + e.getMessage());
				return false;
			}
			log.info("FieldTxnValue : " + bdFieldTxnValue);

			if (RulesOperator.BW.equals(operator) || RulesOperator.NOTBW.equals(operator)) {
				BigDecimal lb = null;
				BigDecimal ub = null;
				String specificValue = ruleCondition.getCompareSpecificValue();
				String[] split = specificValue.split(",");

				if (split.length == 2) {
					BigDecimal l1 = new BigDecimal(split[0].trim());
					BigDecimal l2 = new BigDecimal(split[1].trim());
					lb = l1.min(l2);
					ub = l1.max(l2);
					log.info("lower specific value : " + lb + ", upper specific value : " + ub);

				}

				if (RulesOperator.BW.equals(operator)) {
					return bdFieldTxnValue.compareTo(lb) >= 0 && bdFieldTxnValue.compareTo(ub) <= 0;
				} else {
					return bdFieldTxnValue.compareTo(lb) < 0 || bdFieldTxnValue.compareTo(ub) > 0;
				}
			} else {

				BigDecimal bigDecimalSpecificValue = null;

				try {
					if (RulesCompare.CF.equals(compare)) {
						Object object = objectsvalfieldMap.get(comparetoEventField);
						if (object == null || object.toString().isBlank()) {
							return false;
						} else {
							bigDecimalSpecificValue = this.convertToBigDecimal(object);
						}
					} else {
						bigDecimalSpecificValue = new BigDecimal(ruleCondition.getCompareSpecificValue());
					}
				} catch (NumberFormatException | NullPointerException e) {
					e.printStackTrace();
					log.error("Error in parsing the number to an integer: " + e.getMessage());
					return false;
				}
				log.info("SpecificValue : " + bigDecimalSpecificValue);

				switch (operator) {
				case EQ:
					return bdFieldTxnValue.equals(bigDecimalSpecificValue);
				case NOTEQ:
					return !bdFieldTxnValue.equals(bigDecimalSpecificValue);
				case GT:
					return bdFieldTxnValue.compareTo(bigDecimalSpecificValue) > 0;
				case NOTGT:
					return !(bdFieldTxnValue.compareTo(bigDecimalSpecificValue) > 0);
				case GTE:
					return bdFieldTxnValue.compareTo(bigDecimalSpecificValue) >= 0;
				case NOTGTE:
					return !(bdFieldTxnValue.compareTo(bigDecimalSpecificValue) >= 0);
				case LT:
					return bdFieldTxnValue.compareTo(bigDecimalSpecificValue) < 0;
				case NOTLT:
					return !(bdFieldTxnValue.compareTo(bigDecimalSpecificValue) < 0);
				case LTE:
					return bdFieldTxnValue.compareTo(bigDecimalSpecificValue) <= 0;
				case NOTLTE:
					return !(bdFieldTxnValue.compareTo(bigDecimalSpecificValue) <= 0);
				default:
					return false;
				}

			}

		} else if (AttributeType.Date.equals(fieldType)) {

			LocalDate ldFieldTxnValue = null;
			try {
				ldFieldTxnValue = convertToLocalDate(fieldTxnValue);
			} catch (DateTimeParseException e) {
				log.error("Error in parsing the Date");
				e.printStackTrace();
				return false;
			}

			log.info("ldFieldTxnValue : " + ldFieldTxnValue);

			LocalDate drtValueDate = null;

			AbsoluteRelative absoluteRelative = ruleCondition.getAbsoluteRelative();
			Integer dateAbbreviationNo = ruleCondition.getDateAbbreviationNo();
			DateAbbreviation dateAbbreviation = ruleCondition.getDateAbbreviation();
			DateRelativeTo dateRelativeToF = ruleCondition.getDateRelativeTo();

			if (RulesOperator.BW.equals(operator) || RulesOperator.NOTBW.equals(operator)) {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormatter);
				String specificValue = ruleCondition.getCompareSpecificValue();
				String[] split = specificValue.split(",");

				if (split.length != 2) {
					return false;
				}

				LocalDate dt1 = LocalDate.parse(split[0].trim(), formatter);
				LocalDate dt2 = LocalDate.parse(split[1].trim(), formatter);
				LocalDate lb = dt1.isBefore(dt2) ? dt1 : dt2;
				LocalDate ub = dt1.isAfter(dt2) ? dt1 : dt2;

				if (AbsoluteRelative.R.equals(absoluteRelative)) {
					lb = this.getAbbrivatedDate(dateAbbreviation, dateAbbreviationNo, lb);
					ub = this.getAbbrivatedDate(dateAbbreviation, dateAbbreviationNo, ub);

				}
				log.info("lower specific value : " + lb + ", upper specific value : " + ub);

				if (RulesOperator.BW.equals(operator)) {
					return ldFieldTxnValue.isEqual(lb) || ldFieldTxnValue.isEqual(ub)
							|| (ldFieldTxnValue.isAfter(lb) && ldFieldTxnValue.isBefore(ub));
				} else {
					return ldFieldTxnValue.isBefore(lb) || ldFieldTxnValue.isAfter(ub);
				}
			}

			switch (dateRelativeToF) {
			case CBD:
				drtValueDate = prop.getCurrentBusinessDate();
				break;
			case SPD:
				drtValueDate = prop.getSpotDate();
				break;
			case CF:
				drtValueDate = convertToLocalDate(objectsvalfieldMap.get(comparetoEventField));
				break;
			case SV:
				drtValueDate = convertToLocalDate(ruleCondition.getCompareSpecificValue());
				break;
			default:
				break;
			}

			if (drtValueDate == null) {
				return false;
			}

			if (AbsoluteRelative.R.equals(absoluteRelative)) {
				drtValueDate = this.getAbbrivatedDate(dateAbbreviation, dateAbbreviationNo, drtValueDate);
			}

			log.info("drtValueDate : " + drtValueDate);

			switch (operator) {
			case EQ:
				return ldFieldTxnValue.equals(drtValueDate);
			case NOTEQ:
				return !ldFieldTxnValue.equals(drtValueDate);
			case BF:
				return ldFieldTxnValue.isBefore(drtValueDate);
			case AF:
				return ldFieldTxnValue.isAfter(drtValueDate);
			default:
				return false;
			}

		}

		else if (AttributeType.DateTime.equals(fieldType)) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateTimeFormatter);
			LocalDateTime timestampFieldTxnValue = null;
			try {
				timestampFieldTxnValue = convertToLocalDateTime(fieldTxnValue);
			} catch (Exception e) {
				log.error("Error in parsing the Timestamp");
				e.printStackTrace();
				return false;
			}
			log.info("timestampFieldTxnValue : " + timestampFieldTxnValue);

			if (RulesOperator.BW.equals(operator) || RulesOperator.NOTBW.equals(operator)) {
				LocalDateTime lb = null;
				LocalDateTime ub = null;
				String specificValue = ruleCondition.getCompareSpecificValue();
				String[] split = specificValue.split(",");

				if (split.length == 2) {
					LocalDateTime dt1 = LocalDateTime.parse(split[0].trim(), formatter);
					LocalDateTime dt2 = LocalDateTime.parse(split[1].trim(), formatter);
					lb = dt1.isBefore(dt2) ? dt1 : dt2;
					ub = dt1.isAfter(dt2) ? dt1 : dt2;
				}
				log.info("lower specific value : " + lb + ", upper specific value : " + ub);

				if (RulesOperator.BW.equals(operator)) {
					return timestampFieldTxnValue.isEqual(lb) || timestampFieldTxnValue.isEqual(ub)
							|| (timestampFieldTxnValue.isAfter(lb) && timestampFieldTxnValue.isBefore(ub));
				} else {
					return timestampFieldTxnValue.isBefore(lb) || timestampFieldTxnValue.isAfter(ub);
				}
			}

			LocalDateTime specificValue = null;

			try {
				if (RulesCompare.CF.equals(compare)) {
					Object object = objectsvalfieldMap.get(comparetoEventField);
					if (object == null || object.toString().isBlank()) {
						return false;
					} else {
						specificValue = LocalDateTime.parse(adjustMilliseconds(object.toString()), formatter);
					}
				} else {
					specificValue = LocalDateTime.parse(ruleCondition.getCompareSpecificValue(), formatter);
				}
			} catch (NumberFormatException | NullPointerException e) {
				e.printStackTrace();
				log.error("Error in parsing the number to an integer: " + e.getMessage());
				return false;
			}
			log.info("SpecificValue : " + specificValue);

			if (RulesOperator.EQ.equals(operator)) {
				return specificValue.isEqual(timestampFieldTxnValue);
			} else if (RulesOperator.NOTEQ.equals(operator)) {
				return !specificValue.isEqual(timestampFieldTxnValue);
			} else if (RulesOperator.BF.equals(operator)) {
				return timestampFieldTxnValue.isBefore(specificValue);
			} else if (RulesOperator.AF.equals(operator)) {
				return timestampFieldTxnValue.isAfter(specificValue);
			}
		}

		return Boolean.FALSE;

	}

	private LocalDate getAbbrivatedDate(DateAbbreviation dateAbbreviation, Integer dateAbbreviationNo,
			LocalDate drtValueDate) {
		if (dateAbbreviation == null || dateAbbreviationNo == null || dateAbbreviationNo < 0
				|| dateAbbreviation.toString().isBlank()) {
			return drtValueDate;
		}

		switch (dateAbbreviation) {
		case D:
			return drtValueDate.plusDays(dateAbbreviationNo);
		case M:
			return drtValueDate.plusMonths(dateAbbreviationNo);
		case Y:
			return drtValueDate.plusYears(dateAbbreviationNo);
		case W:
			return drtValueDate.plusWeeks(dateAbbreviationNo);
		case T:
			return LocalDate.now();
		default:
			return drtValueDate;
		}
	}

	/**
	 * Modified By : G Kishore Kumar || Date : Oct 2023 || Description:The method
	 * converts an object to a BigDecimal by handling different data types such as
	 * BigDecimal, Integer, Long, Float, and Double. If the provided object is of an
	 * unsupported type, it throws an IllegalArgumentExceptions null
	 **/

	private BigDecimal convertToBigDecimal(Object value) {
		if (value instanceof BigDecimal) {
			return (BigDecimal) value;
		} else if (value instanceof Integer) {
			return new BigDecimal((Integer) value);
		} else if (value instanceof Long) {
			return new BigDecimal((Long) value);
		} else if (value instanceof Float) {
			return new BigDecimal((Float) value);
		} else if (value instanceof Double) {
			return new BigDecimal((Double) value);
		} else {
			throw new IllegalArgumentException("Unsupported type for fieldTxnValue");
		}
	}

	/**
	 * Modified By : G Kishore Kumar || Date : Oct 2023 || Description:The method
	 * converts an object, either a LocalDateTime or a string in a specific format,
	 * into a LocalDateTime. If the provided object isn't convertible, it returns
	 * null
	 **/
	private LocalDateTime convertToLocalDateTime(Object value) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateTimeFormatter);
		if (value instanceof LocalDateTime) {
			return (LocalDateTime) value;
		} else if (value instanceof String) {
			return LocalDateTime.parse((String) value, formatter);
		}
		return null;
	}

	private LocalDate convertToLocalDate(Object value) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormatter);

		if (value instanceof LocalDate) {
			return (LocalDate) value;
		} else if (value instanceof Date) {
			Date date = (Date) value;
			Instant instant = date.toInstant();
			return instant.atZone(ZoneId.systemDefault()).toLocalDate();
		} else if (value instanceof String) {
			return LocalDate.parse((String) value, formatter);
		}
		return null;
	}

	private String adjustMilliseconds(String dateTime) {
		int dotIndex = dateTime.indexOf('.');
		if (dotIndex != -1) {
			int endIndex = dotIndex + 4;
			if (endIndex < dateTime.length()) {
				return dateTime.substring(0, endIndex);
			}
		}
		return dateTime;
	}

	@Override
	public Response retrieveEventOutputTypes(Object object) {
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
						.eventRid(null).userRid(userRid).activityCode("RETEVTOUTS")
						.activityName("Retrive event output types")
						.activityDescription("This api is used to retrieve event output types").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventRid = (String) map.get("eventRid");

		Set<String> outputCodes = new HashSet<>();
		List<StepOutputCategory> result = new ArrayList<>();
		List<RuleDefinition> ruleDefinitions = this.ruleDefinitionRepository
				.findByEventRidAndEventStepRidIsNotNull(eventRid);
		if (!ruleDefinitions.isEmpty()) {
			ruleDefinitions.forEach(each -> outputCodes.add(each.getOutputType()));
		}
		for (String outputCode : outputCodes) {
			StepOutputCategory output = this.stepOutputCategoryRepository.findByOutputCategoryCode(outputCode);
			result.add(output);

		}
		return CommonUtils.successResponseList("Fetched Successfully", result);
	}

}
