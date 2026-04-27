//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventsEntityService.java                    //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 18Dec2023            						  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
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
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.service.EventsService;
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
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class EventsServiceImpl implements EventsService {

	private final EventsRepository repo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final ModuleRepository repoMod;
	private final SubModuleRepository repoSubMod;
	
	private MsgConfigResponse msgResp;
	private final IpInformationImpl ipInfo;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<EventsEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			
			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Reading the JSON request and pass it on entity
			EventsEntity reqData = mapper.readValue(strReqJson, EventsEntity.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("GETDATA")
					.activityName("Get Data")
					.activityDescription("Get data for Events")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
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
		List<EventsEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			
			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventsEntity> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventsEntity>>(){});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("CREDATA")
					.activityName("Create Data")
					.activityDescription("Create data for Events")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (EventsEntity reqDatum : reqData) {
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
			} else return val;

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
		List<EventsEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			
			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventsEntity> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventsEntity>>(){});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("UPDDATA")
					.activityName("Update Data")
					.activityDescription("Update data for Events")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (EventsEntity reqDatum : reqData) {
					EventsEntity data = repo.findById(reqDatum.getId()).orElse(null);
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
			} else return val;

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
		List<EventsEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			
			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventsEntity> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventsEntity>>(){});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("DLTDATA")
					.activityName("Delete Data")
					.activityDescription("Delete data for Events")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			for (EventsEntity reqDatum : reqData)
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
			
			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Reading the JSON request and pass it on entity
			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
			String reqDataJson = mapper.writeValueAsString(contentNode);
			List<EventsEntity> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventsEntity>>(){});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("VLDDATA")
					.activityName("Validate Data")
					.activityDescription("Validate data for Events")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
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
	public Response validateData(List<EventsEntity> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (EventsEntity req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (StringUtils.isEmpty(req.getRidModule())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Module");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repoMod.findById(req.getRidModule()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Module", req.getRidModule());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getRidSubModule())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Sub Module");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repoSubMod.findById(req.getRidSubModule()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Sub Module", req.getRidSubModule());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventName())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Name");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventDescription())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Description");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventInitial())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Initial Event [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getEventCustom())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Custom Event [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create User ID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						break;
					} case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidEvent())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if(repo.findById(req.getRidEvent()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Event", req.getRidEvent());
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
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"), new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorList);
	}

	private void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}

}