//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventHeaderService.java                     //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 18Dec2023            						  //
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
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MessageException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class EventHeaderServiceImpl implements EventHeaderService {

	private final EventHeaderRepository repo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	private MsgConfigResponse msgResp;

	private final ModuleRepository modRepo;
	private final SubModuleRepository subModRepo;
	private final EventsRepository eventRepo;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<EventHeader> content = new ArrayList<>();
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
			EventHeader reqData = mapper.readValue(strReqJson, EventHeader.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840").eventRid(null).userRid(field.getUserRid())
					.activityCode("GETDATA").activityName("Get Data").activityDescription("Get data for Event Header")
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
		List<EventHeader> content = new ArrayList<>();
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
			List<EventHeader> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventHeader>>() {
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
							.activityName("Create Data").activityDescription("Create data for Event Header")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (EventHeader reqDatum : reqData) {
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
		List<EventHeader> content = new ArrayList<>();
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
			List<EventHeader> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventHeader>>() {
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
							.activityName("Update Data").activityDescription("Update data for Event Header")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (EventHeader reqDatum : reqData) {
					EventHeader data = repo.findById(reqDatum.getId()).orElse(null);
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
		List<EventHeader> content = new ArrayList<>();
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
			List<EventHeader> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventHeader>>() {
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
							.activityName("Delete Data").activityDescription("Delete data for Event Header")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			for (EventHeader reqDatum : reqData)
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
		String msg = "Successfully performed validation.";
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
			List<EventHeader> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventHeader>>() {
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
							.activityName("Validate Data").activityDescription("Validate data for Event Header")
							.createUserId(field.getUserRid()).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			return validateData(reqData, httpMethod);
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
	}

	@Override
	public Response validateData(List<EventHeader> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (EventHeader req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (StringUtils.isEmpty(req.getRidModule())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Module");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (modRepo.findById(req.getRidModule()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Module",
									req.getRidModule());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getRidSubModule())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Sub Module");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (subModRepo.findById(req.getRidSubModule()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Sub Module",
									req.getRidSubModule());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getRidEvent())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Event");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (eventRepo.findById(req.getRidEvent()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Event",
									req.getRidEvent());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (Optional.ofNullable(req.getSeqNo()).orElse(0) == 0) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event sequence number");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getStatus())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Status");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create UserID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						break;
					}
					case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidEventHeader())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Header RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repo.findById(req.getRidEventHeader()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Event Header",
									req.getRidEventHeader());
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
								"Please provide valid the HTTP Method for validation. eg. [POST, PATCH] etc..",
								errorList);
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

	public void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}

	@Override
	public Response createEventHeaderRecord(Object object) {
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Created");
		EventHeader savedData = null;
		try {

			CommonFields field = commonUtils.getCommonFieldsWithResp(object);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}
			EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
			// if (ObjectUtils.isEmpty(eventHeaderObj)) {
			// msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
			// return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
			// StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
			// .msgDisplay(msgResp.getDesc()).build());
			// }

			// eventHeaderObj.setCreateUserId(field.getUserRid());
			// commonUtils.auditRecord(
			// Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
			// .eventRid(null).userRid(field.getUserRid()).activityCode("CREDATA")
			// .activityName("Create Data").activityDescription("Create data for Event
			// Header").build(),
			// eventHeaderObj);
			//
			// EventHeader pendingEvent =
			// this.repo.findByRidEventAndBusinessObjectRidAndStatus(
			// eventHeaderObj.getRidEvent(), eventHeaderObj.getBusinessObjectRid(), "PEND");
			//
			// if (pendingEvent != null) {
			// return CommonUtils.failResponse(InternalMsgRespEnum.ERRORDUPRES,
			// StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002077")
			// .msgDisplay("There is already a pending event exists for this business
			// object")
			// .build());
			// }
			//
			// List<EventHeader> eventHeaderList =
			// this.repo.findByRidEventAndBusinessObjectRid(
			// eventHeaderObj.getRidEvent(), eventHeaderObj.getBusinessObjectRid());
			//
			// int defaultSeqNo = 0;
			// int maxSeqNo = eventHeaderList.stream()
			// .map(EventHeader::getSeqNo)
			// .max(Integer::compareTo)
			// .orElse(defaultSeqNo) + 1;
			//
			// eventHeaderObj.setSeqNo(maxSeqNo);
			// eventHeaderObj.setEventCode("CHG");
			// eventHeaderObj.setStatus("PEND");
			// savedData = repo.save(eventHeaderObj.createNewInstance());
			savedData = doCreateEventHeaderRecord(eventHeaderObj, field.getUserRid());
		} catch (MessageException e) {
			return CommonUtils.failResponse(e.getStatus(),
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002077")
							.msgDisplay("There is already a pending event exists for this business object").build());
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("createEventHeaderRecord ended..");
		return CommonUtils.successResponse(msg, savedData);
	}

	@Override
	public EventHeader doCreateEventHeaderRecord(EventHeader eventHeaderObj, String userRid) {
		if (ObjectUtils.isEmpty(eventHeaderObj)) {
			throw new MessageException(InternalMsgRespEnum.ERR, MsgID.SM_MSG_ID_60);
		}

		eventHeaderObj.setCreateUserId(userRid);

		EventHeader pendingEvent = this.repo.findByRidEventAndBusinessObjectRidAndStatus(eventHeaderObj.getRidEvent(),
				eventHeaderObj.getBusinessObjectRid(), "PEND");

		if (pendingEvent != null) {
			throw new MessageException(InternalMsgRespEnum.ERRORDUPRES, "MSG002077");
		}

		List<EventHeader> eventHeaderList = this.repo.findByRidEventAndBusinessObjectRid(eventHeaderObj.getRidEvent(),
				eventHeaderObj.getBusinessObjectRid());

		int defaultSeqNo = 0;
		int maxSeqNo = eventHeaderList.stream().map(EventHeader::getSeqNo).max(Integer::compareTo).orElse(defaultSeqNo)
				+ 1;

		eventHeaderObj.setSeqNo(maxSeqNo);
		eventHeaderObj.setEventCode(StringUtils.getIfBlank(eventHeaderObj.getEventCode(), () -> "CHG"));
		eventHeaderObj.setStatus("PEND");
		EventHeader created = repo.save(eventHeaderObj.createNewInstance());
		log.info("Event header created. Biz: {}. Event: {}", created.getBusinessObjectRid(), created.getRidEvent());
		return created;
	}

	@Override
	public Response getEventsByStatus(JsonNode req) {
		log.info("getEventsByStatus started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<EventHeader> content = new ArrayList<>();
		try {
			String userRid = commonUtils.getUserId(req);

			EventHeader reqData = commonUtils.treeToModel(req, EventHeader.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
							.eventRid(null).userRid(userRid).activityCode("GETDATABYSTATUS")
							.activityName("Get by status").activityDescription("Get data for Event Header by status")
							.createUserId(userRid).createCountry(ipInfo.getCountry())
							.createLocation(ipInfo.getLocation()).createIP(ipInfo.getIpAddress()).build(),
					reqData);

			// Actual logic for this method
			List<String> statusList = Arrays.asList(reqData.getStatus().split(","));
			log.info("Fetch event header by biz object: {}. status: [{}]", reqData.getBusinessObjectRid(),
					Arrays.deepToString(reqData.getStatus().split(",")));
			content = repo.findByBusinessObjectRidAndStatusIn(reqData.getBusinessObjectRid(), statusList);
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
	public EventHeader fetchActiveEventHeaderForBusinessObject(String eventRid, String businessObjectRid) {
		EventHeader eventHeader = this.repo.findByRidEventAndBusinessObjectRidAndStatus(eventRid,
				businessObjectRid, "PEND");
		if (eventHeader != null) {
			log.info("Event Header Exists : " + eventHeader.getRidEventHeader());
			return eventHeader;
		}
		log.info("No Event Header Exists");
		return null;
	}

}