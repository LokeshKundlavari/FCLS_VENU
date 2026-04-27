//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ModulesService.java                 		  //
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
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.finexcore.fcls.usc.data.entity.*;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.WorkflowsRepository;
import com.finexcore.fcls.usc.service.ModuleService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

	private final ModuleRepository repo;
	private final SubModuleRepository subModRepo;
	private final EventsRepository eventRepo;
	private final WorkflowsRepository wfRepo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	private MsgConfigResponse msgResp;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<Modules> content = new ArrayList<>();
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
			Modules reqData = mapper.readValue(strReqJson, Modules.class);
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
					.activityDescription("Get data for Modules")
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
		List<Modules> content = new ArrayList<>();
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
			List<Modules> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Modules>>(){});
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
					.activityDescription("Create data for Modules")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);


			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (Modules reqDatum : reqData) {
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
		List<Modules> content = new ArrayList<>();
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
			List<Modules> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Modules>>(){});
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
					.activityDescription("Update data for Modules")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (Modules reqDatum : reqData) {
					Modules data = repo.findById(reqDatum.getId()).orElse(null);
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
		List<Modules> content = new ArrayList<>();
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
			List<EventHeader> reqData = mapper.readValue(reqDataJson, new TypeReference<List<EventHeader>>(){});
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
					.activityDescription("Delete data for Modules")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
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
			List<Modules> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Modules>>(){});
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
								.msgType(msgResp.getMsgType())
								.msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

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
	public Response validateData(List<Modules> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (Modules req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (StringUtils.isEmpty(req.getModuleCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Module Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repo.existsByModuleCode(req.getModuleCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Module Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getModuleRidCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Module RID code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (repo.existsByModuleRidCode(req.getModuleRidCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Module RID Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getModuleName())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,"Module Name");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getModuleDesc())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Module description");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create UserID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						break;
					}
					case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidModule())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Module RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if(repo.findById(req.getRidModule()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Module", req.getRidModule());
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

	public void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}

	@Override
	public ResponseEntity<Response> moduleDataGroups(Object req) {
		log.info("moduleDataGroups started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		ObjectNode content = JsonNodeFactory.instance.objectNode();
		try {
			String rid = "rid", code = "code", name = "name", desc = "desc";
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return ResponseEntity.internalServerError()
						.body(CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build()));
			}

			Modules reqData = mapper.readValue(strReqJson, Modules.class);
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("GETDATA")
					.activityName("Get Data")
					.activityDescription("Get data for Modules groups")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			List<Modules> module = repo.findAll(Example.of(reqData));

			if (CollectionUtils.isEmpty(module)) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "record");
				msg = msgConfig.getDesc();
			} else {
				ArrayNode modulesArray = JsonNodeFactory.instance.arrayNode();
				ArrayNode subModulesArray = JsonNodeFactory.instance.arrayNode();
				ArrayNode eventsArray = JsonNodeFactory.instance.arrayNode();

				for (Modules mod : module) {
					String ridModule = mod.getRidModule();

					// Create modules array
					ObjectNode modNode = JsonNodeFactory.instance.objectNode();
					modNode.put(rid, ridModule);
					modNode.put(code, mod.getModuleCode());
					modNode.put(name, mod.getModuleName());
					modNode.put(desc, mod.getModuleDesc());
					modulesArray.add(modNode);

					// Create subModules array
					List<SubModules> subModules = subModRepo.findByRidModule(ridModule);
					for (SubModules subModule : subModules) {
						String ridSubModule = subModule.getRidSubModule();
						ObjectNode subModuleNode = JsonNodeFactory.instance.objectNode();
						subModuleNode.put("ridModule", ridModule);

						ObjectNode subModNode = JsonNodeFactory.instance.objectNode();
						subModNode.put(rid, ridSubModule);
						subModNode.put(code, subModule.getSubModuleCode());
						subModNode.put(name, subModule.getSubModuleName());
						subModNode.put(desc, subModule.getSubModuleDesc());

						subModuleNode.set("subModule", subModNode);
						subModulesArray.add(subModuleNode);

						// Create events array
						List<EventsEntity> events = eventRepo.findByRidModuleAndRidSubModule(ridModule, ridSubModule);
						for (EventsEntity event : events) {
							ObjectNode eventNode = JsonNodeFactory.instance.objectNode();
							eventNode.put("ridModule", ridModule);
							eventNode.put("ridSubModule", ridSubModule);

							Optional<Workflows> wf = wfRepo.getDefaultWorkflow(mod, subModule, event);
							if (wf.isPresent()) {
								eventNode.put("ridWorkflow", wf.get().getRidWorkflow());
								eventNode.put("workflowDesc", wf.get().getDesc());
							}

							ObjectNode eventDetailsNode = JsonNodeFactory.instance.objectNode();
							eventDetailsNode.put(rid, event.getRidEvent());
							eventDetailsNode.put(code, event.getEventCode());
							eventDetailsNode.put(name, event.getEventName());
							eventDetailsNode.put(desc, event.getEventDescription());

							eventNode.set("event", eventDetailsNode);
							eventsArray.add(eventNode);
						} //Event loop
					} //SubModule loop
				} //Module loop

				// Create the main object
				content.set("modules", modulesArray);
				content.set("subModules", subModulesArray);
				content.set("events", eventsArray);
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return ResponseEntity.internalServerError().body(CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build()));
		}
		log.info("moduleDataGroups ended..");
		return ResponseEntity.ok(CommonUtils.successResponse(msg, content));
	}

}