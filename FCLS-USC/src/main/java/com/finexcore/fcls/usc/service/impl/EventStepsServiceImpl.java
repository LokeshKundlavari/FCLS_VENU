//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventStepsServiceImpl.java                  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 04Jan2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventSteps;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventStepsRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.EventStepsService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class EventStepsServiceImpl implements EventStepsService {

	private final EventStepsRepository repo;
	private final EventsRepository eventRepo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;

	private MsgConfigResponse msgResp;
	private final IpInformationImpl ipInfo;
	private final EventHeaderService eventHeaderService;
	private final EventChangeDetailRepository eventChangeDetailRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final EventHeaderRepository eventHeaderRepository;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<EventSteps> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			EventSteps reqData = mapper.readValue(strReqJson, EventSteps.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840").eventRid(null).userRid(field.getUserRid())
					.activityCode("GETDATA").activityName("Get Data").activityDescription("Get data for Event Steps")
					.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(), reqData);

			// Actual logic for this method
			content = repo.findAll(Example.of(reqData));
			if (CollectionUtils.isEmpty(content))
				msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_48, "Record");
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("getData ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	@Override
	public Response create(Object req) {
		log.info("create started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Created");
		List<EventSteps> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventSteps>>() {
			});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
							.eventRid(null).userRid(field.getUserRid()).activityCode("CREDATA")
							.activityName("Create Data").activityDescription("Create data for Event Steps")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (EventSteps reqDatum : reqData) {
					reqDatum = reqDatum.createNewInstance();
					reqDatum.setCreateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
					reqDatum.setCreateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
					reqDatum.setCreateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
					reqDatum.setUpdateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
					reqDatum.setUpdateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
					reqDatum.setUpdateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
					repo.save(reqDatum);
					content.add(reqDatum);
				}
			} else
				return val;
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("create ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	@Override
	public Response update(Object req) {
		log.info("update started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Updated");
		List<EventSteps> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventSteps>>() {
			});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
							.eventRid(null).userRid(field.getUserRid()).activityCode("UPDDATA")
							.activityName("Update Data").activityDescription("Update data for Event Steps")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (EventSteps reqDatum : reqData) {
					EventSteps data = repo.findById(reqDatum.getId()).orElse(null);
					if (data != null) {
						CommonUtils.mergeObjects(data, reqDatum);
						CommonUtils.updateAuditFields(data, reqDatum);
						data.setUpdateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
						data.setUpdateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
						data.setUpdateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
						repo.save(data);
						content.add(data);
					}
				}
			} else
				return val;

		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("update ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	@Override
	public Response delete(Object req) {
		log.info("delete started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Deleted");
		List<EventSteps> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventSteps>>() {
			});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
							.eventRid(null).userRid(field.getUserRid()).activityCode("DLTDATA")
							.activityName("Delete Data").activityDescription("Delete data for Event Steps")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			for (EventSteps reqDatum : reqData)
				repo.deleteById(reqDatum.getId());
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("delete ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	@Override
	public Response validate(Object req, String httpMethod) {
		log.info("validate started..");
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventSteps>>() {
			});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
							.eventRid(null).userRid(field.getUserRid()).activityCode("VLDDATA")
							.activityName("Validate Data").activityDescription("Validate data for Event Steps")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			return validateData(reqData, httpMethod);
		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
	}

	@Override
	public Response validateData(List<EventSteps> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (EventSteps req : reqData) {
				switch (httpMethod) {
				case Constants.HTTP_POST: {
					if (StringUtils.isEmpty(req.getStepCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Step Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getStepName())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Step Name");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getStepDesc())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Step Description");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsInputStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Input Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsApprovalStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approval Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsReviewStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Review Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsCustomStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Custom Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getCreateUserId())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create User ID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					break;
				}
				case Constants.HTTP_PATCH: {
					if (StringUtils.isEmpty(req.getRidEventStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Steps RID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (repo.findById(req.getRidEventStep()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Event Step",
								req.getRidEventStep());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getUpdateUserId())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Update User ID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					break;
				}
				default:
					createErrorList("MSG002191",
							"Please provide valid the HTTP Method for validation. eg. [POST, PATCH] etc..", errorList);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("validateData ended..");
		return (errorList.size() <= 0)
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorList);

	}

	private void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(JsonNode jsonNode) {

		String userRid = commonUtils.getUserId(jsonNode);

		EventHeader eventHeaderData = commonUtils.treeToModel(jsonNode, EventHeader.class);

		EventHeader eventHeaderRecord = this.eventHeaderService.doCreateEventHeaderRecord(eventHeaderData, userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMWKTZGNBQ00000013100")
						.eventRid(null).userRid(userRid).activityCode("INITEVSUPD")
						.activityName("Initiate event step update")
						.activityDescription("This api is used to initiate update event steps").build(),
				eventHeaderRecord, "CRE");

		log.info("Event Header RID : " + eventHeaderRecord.getId());

		List<EventDetails> eventDetails = new ArrayList<>();

		EventChangeDetail eventChangeDetail = new EventChangeDetail();
		eventChangeDetail.setObjectPayload(commonUtils.treeToString(jsonNode));
		eventChangeDetail.setEventHeaderRid(eventHeaderRecord.getId());
		CommonUtils.createAuditFields(eventChangeDetail, eventHeaderRecord);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		EventSteps evs = commonUtils.treeToModel(jsonNode.get(Constants.DATA_ENTITY), EventSteps.class);

		log.info("Event step extracted: {}", evs.toString());
//		bank.setUpdateCountry(ipInfo.getCountry(bank.getCreateIP()));
//		bank.setUpdateIP(ipInfo.getIpAddress(bank.getCreateIP()));
//		bank.setUpdateLocation(ipInfo.getLocation(bank.getCreateIP()));
		EventSteps fetchedData = this.repo.findById(eventHeaderRecord.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event step RID"));
//
		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData, evs);
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRecord.getId(),
					eventHeaderRecord.getRidEvent());
			CommonUtils.createAuditFields(eventDetail, eventHeaderRecord);
			eventDetails.add(eventDetail);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		log.info("Initiate event step update completed successfully for business object : {}",
				eventHeaderRecord.getBusinessObjectRid());
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	@Override
	public Response completeUpdate(JsonNode jsonNode) {
		String userRid = commonUtils.getUserId(jsonNode);

		String businessObjectRid = jsonNode.get("businessObjectRid").asText();
		String ridEvent = jsonNode.get("ridEvent").asText();
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();
		if (!eventHeader.getBusinessObjectRid().contains("EVS")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		EventSteps fetchedData = this.repo.findById(eventHeader.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event step RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> eventStepData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			// BANK
			if (!eventDetail.getFieldType().equals("Object")) {
				eventStepData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
		}

		EventSteps evs = CommonUtils.extractObject(eventStepData, EventSteps.class);
		EventSteps mergedData = CommonUtils.mergeObjects(fetchedData, evs);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.repo.save(mergedData);
		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = commonUtils.treeToModel(jsonNode, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Bank update completed successfully for business object : " + businessObjectRid);
		return CommonUtils.successResponse("Updated successfully", null);
	}

}