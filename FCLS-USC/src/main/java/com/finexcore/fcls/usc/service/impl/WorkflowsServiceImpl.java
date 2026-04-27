//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowService.java                 		  //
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
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.*;
import com.finexcore.fcls.usc.data.model.*;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.*;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.ObjectEventStatusService;
import com.finexcore.fcls.usc.service.WorkflowsService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Example;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowsServiceImpl implements WorkflowsService {

	private final WorkflowsRepository repo;
	private final WorkflowStepsRepository repoStep;
	private final ModuleRepository repoMod;
	private final SubModuleRepository repoSubMod;
	private final EventsRepository repoEvent;
	private final EventHeaderRepository repoEventHeader;
	private final EventStepHistoryRepository repoStepHist;
	private final UsersRepository repoUser;
	private final UserRoleRepository repoRole;
	private final ApprovalMatrixRepository repoAppMatrix;
	private final ApproverRanksRepository repoAppRanks;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;
	
	private MsgConfigResponse msgResp;
	
	private final EventHeaderService eventHeaderService;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;
	
	private final FilterConditionRepository filterConditionRepository;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final ObjectEventStatusService eveStatusService;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<Workflows> content = new ArrayList<>();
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
			Workflows reqData = mapper.readValue(strReqJson, Workflows.class);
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
					.eventRid("")
					.userRid(field.getUserRid())
					.activityCode("GETDATA")
					.activityName("Workflow Data")
					.activityDescription("Get Workflow Data")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry(reqData.getCreateIP()))
					.createLocation(ipInfo.getLocation(reqData.getCreateIP()))
					.createIP(ipInfo.getIpAddress(reqData.getCreateIP()))
					.build(), null);
			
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
		List<Workflows> content = new ArrayList<>();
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
			List<Workflows> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Workflows>>(){});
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
					.subModuleRid("001SUM5I134VIY00000012040")
					.eventRid("001EVEJPXDPNLP00000012810")
					.userRid(field.getUserRid())
					.activityCode("CREDATA")
					.activityName("Create Data")
					.activityDescription("Create data for Workflow")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (Workflows reqDatum : reqData) {
					reqDatum = reqDatum.createNewInstance();
					reqDatum.setCreateUserId(field.getUserRid());
					reqDatum.setCreateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
					reqDatum.setCreateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
					reqDatum.setCreateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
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
		List<Workflows> content = new ArrayList<>();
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
			List<Workflows> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Workflows>>(){});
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
					.subModuleRid("001SUM5I134VIY00000012040")
					.eventRid("001EVEEEKYMZ3800000012330")
					.userRid(field.getUserRid())
					.activityCode("UPDDATA")
					.activityName("Update Data")
					.activityDescription("Update data for Workflow")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (Workflows reqDatum : reqData) {
					Workflows data = repo.findById(reqDatum.getId()).orElse(null);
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
		List<Workflows> content = new ArrayList<>();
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
			List<Workflows> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Workflows>>(){});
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
					.activityDescription("Delete data for Workflow")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			for (Workflows reqDatum : reqData)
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
			List<Workflows> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Workflows>>(){});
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
					.activityDescription("Validate data for Workflow")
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
	public Response validateData(List<Workflows> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (Workflows req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (req.getModule() == null) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Module");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repoMod.findById(req.getModule().getId()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Module", req.getModule().getId());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (req.getSubModule() == null) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of SubModule");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repoSubMod.findById(req.getSubModule().getId()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Sub Module", req.getSubModule().getId());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (req.getEvent() == null) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Event");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repoEvent.findById(req.getEvent().getId()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Event", req.getEvent().getId());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repo.existsByCode(req.getCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Workflow Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create User ID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (Constants.YES.equals(req.getIsDefault()) &&
								repo.getDefaultWorkflow(req.getModule(), req.getSubModule(), req.getEvent()).isPresent()) {
							createErrorList("MSG00000", "Workflow already have active default Workflow for this Event.", errorList);
						}
						break;
					}
					case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidWorkflow())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if(repo.findById(req.getRidWorkflow()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Workflow", req.getRidWorkflow());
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

	@Override
	public ResponseEntity<Response> workflowDataGroupings(Object req) {
		log.info("dataWorkflowGroupings started..");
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
				return ResponseEntity.internalServerError().body(CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build()));
			}
			
			Workflows reqData = mapper.readValue(strReqJson, Workflows.class);
			commonUtils.auditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMHGTCSBLW00000012840").eventRid(null).userRid(field.getUserRid())
					.activityCode("WRFLODATAGRP").activityName("Workflow Data Groupings")
					.activityDescription("Workflow data groupings").build(), reqData);

			List<Workflows> workflow = repo.findAll(Example.of(reqData));

			if (CollectionUtils.isEmpty(workflow)) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "record");
				msg = msgConfig.getDesc();
			} else {
				ArrayNode modulesArray = JsonNodeFactory.instance.arrayNode();
				ArrayNode subModulesArray = JsonNodeFactory.instance.arrayNode();
				ArrayNode eventsArray = JsonNodeFactory.instance.arrayNode();
				List<String> modulesRids = new ArrayList<>();
				List<String> subModulesRids = new ArrayList<>();
				
				for (Workflows wf : workflow) {
					if (wf.getModule() != null) {
						String ridModule = wf.getModule().getRidModule();
						
						// Create modules array
						if (!modulesRids.contains(wf.getModule().getRidModule())) {
							ObjectNode modNode = JsonNodeFactory.instance.objectNode();
							modNode.put(rid, ridModule);
							modNode.put(code, wf.getModule().getModuleCode());
							modNode.put(name, wf.getModule().getModuleName());
							modNode.put(desc, wf.getModule().getModuleDesc());
							modulesArray.add(modNode);
						}
						modulesRids.add(ridModule);

						// Create subModules array
						SubModules subModule = wf.getSubModule();
						String ridSubModule = "";
						if (subModule != null) {
							ridSubModule = subModule.getRidSubModule();
							if (!subModulesRids.contains(wf.getSubModule().getRidSubModule())) {
								ObjectNode subModuleNode = JsonNodeFactory.instance.objectNode();
								subModuleNode.put("ridModule", ridModule);
								
								ObjectNode subModNode = JsonNodeFactory.instance.objectNode();
								subModNode.put(rid, ridSubModule);
								subModNode.put(code, subModule.getSubModuleCode());
								subModNode.put(name, subModule.getSubModuleName());
								subModNode.put(desc, subModule.getSubModuleDesc());

								subModuleNode.set("subModule", subModNode);
								subModulesArray.add(subModuleNode);
							}
							subModulesRids.add(ridSubModule);
						}
						
						// Create events array
						EventsEntity event = wf.getEvent();
						if (event != null) {
							ObjectNode eventNode = JsonNodeFactory.instance.objectNode();
							eventNode.put("ridModule", ridModule);
							eventNode.put("ridSubModule", ridSubModule);
							eventNode.put("ridWorkflow", wf.getRidWorkflow());
							
							ObjectNode eventDetailsNode = JsonNodeFactory.instance.objectNode();
							eventDetailsNode.put(rid, event.getRidEvent());
							eventDetailsNode.put(code, event.getEventCode());
							eventDetailsNode.put(name, event.getEventName());
							eventDetailsNode.put(desc, event.getEventDescription());

							eventNode.set("event", eventDetailsNode);
							eventsArray.add(eventNode);
						}
					}
				}
				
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
		log.info("dataWorkflowGroupings ended..");
		return ResponseEntity.ok(CommonUtils.successResponse(msg, content));
	}
	
	@Override
	public Response workflowStage(Object req) {
		log.info("workflowStage started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Workflow stage performed");
		WorkflowStage content = new WorkflowStage();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			//Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(req);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(field.getMsgId(), field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build());
			}

			//Reading the JSON request and pass it on object class
			String strContentJson = mapper.writeValueAsString(rootNode.get(Constants.DATA_ENTITY));
			if (CommonUtils.isNull(strContentJson))
				strContentJson = Constants.EMPTY_OBJECT;
			WorkflowStageReq reqData = mapper.readValue(strContentJson, WorkflowStageReq.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder()
							.msgType(msgResp.getMsgType())
							.msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
			}
			
			//Validate mandatory fields
			Response val = validateAction(reqData, Constants.METHOD_WF_STAGE);
			if (!CommonUtils.validationResult(val)) return val;
			
			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid(reqData.getRidModule())
					.subModuleRid(reqData.getRidSubModule())
					.eventRid(reqData.getRidEvent())
					.userRid(field.getUserRid())
					.activityCode("GETDATA")
					.activityName("Get Workflow Data")
					.activityDescription("Get the workflow stage")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), null);
			
			//Actual logic for this method
			content.setRidModule(reqData.getRidModule());
			content.setRidSubModule(reqData.getRidSubModule());
			content.setRidEvent(reqData.getRidEvent());
			content.setRidBizObject(reqData.getRidBizObject());
			content.setRidUserRole(reqData.getRidUserRole());
			content.setIsValidApprover(Constants.NO);
			content.setIsCreateEvent(Constants.NO);
			content.setIsFinalUpdate(Constants.NO);
			content.setEventStepAction("");
			content.setEventStepComments("");
			content.setRidEventHeader(reqData.getRidEventHeader());
			//Check if there's Workflow configured for this event
			Modules module = new Modules();
			module.setRidModule(reqData.getRidModule());
			SubModules subModule = new SubModules();
			subModule.setRidModule(reqData.getRidModule());
			subModule.setRidSubModule(reqData.getRidSubModule());
			EventsEntity event = new EventsEntity();
			event.setRidEvent(reqData.getRidEvent());
			String wfRid = reqData.getRidWorkflow();
			String eventCode = "";
			if (StringUtils.isEmpty(wfRid)) {
				Optional<Workflows> wf = repo.getDefaultWorkflow(module, subModule, event);
				if (wf.isPresent()) {
					wfRid = wf.get().getRidWorkflow();
					eventCode = wf.get().getEvent().getEventCode();
				}
			}

			if (StringUtils.isNotEmpty(wfRid)) {
				content.setIsCreateEvent(Constants.EVENT_CREATE.equals(eventCode) ? "Y" : "N");
				content.setRidWorkflow(wfRid);
				content = getWorkflowStepDetails(content, field.getUserRid());
				content.setAlreadyCreateCompleted("N");
				
				EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(reqData.getRidEvent(), reqData.getRidBizObject());
				if(eventHeader!=null) {
					List<EventStepHistory> eventStepHistoryRecords = repoStepHist.findByEventHeaderRid(eventHeader.getRidEventHeader());
					for(EventStepHistory eventStepHistory : eventStepHistoryRecords) {
						WorkflowSteps workflowStepRecord = this.repoStep.findById(eventStepHistory.getRidEventStep()).orElse(null);
						if(workflowStepRecord != null && "Y".equals( workflowStepRecord.getIsInitialStep())) {
							content.setAlreadyCreateCompleted("Y");
							break;
						}
					}
				}
				
				
				
			} else {
				//FIXME msgConfig: to send the correct message via msgConfig
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder()
						.msgType(Constants.WARNING)
						.msgCodeId("MSG00000")
						.msgDisplay("The workflow for this event doesn't exist. Please check.")
						.build());
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			//FIXME msgConfig: to send the correct message
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder()
					.msgType(Constants.ERROR)
					.msgCodeId("MSG00000")
					.msgDisplay(InternalMsgRespEnum.ERR.getDesc())
					.build());
		}
		log.info("workflowStage ended..");
		return CommonUtils.successResponse(msg, content);
	}

	public WorkflowStage getWorkflowStepDetails(WorkflowStage content, String userRid) {
		List<WorkflowStageSteps> workflowSteps = new ArrayList<>();
		
		Optional<EventHeader> eveHeader;
		if(content.getRidEventHeader() != null && !content.getRidEventHeader().isBlank()) {
			eveHeader = repoEventHeader.findById(content.getRidEventHeader());
		}else {
			eveHeader = repoEventHeader
					.findFirstByRidEventAndBusinessObjectRidOrderBySeqNoDesc(content.getRidEvent(), content.getRidBizObject());
		}
		
		List<WorkflowSteps> wfSteps = repoStep.findByRidWorkflowOrderByOrderNo(content.getRidWorkflow());
		wfSteps.forEach(e -> {
			String createUserRid = "";
			List<String> processorUsers = new ArrayList<>();
			//boolean isInitialStep = Constants.YES.equals(e.getIsInitialStep());
			boolean isFirstStep = e.getOrderNo() != null && e.getOrderNo() <= 1;
			boolean isFinalStep = Constants.YES.equals(e.getIsFinalStep());

			WorkflowStageSteps wfStep = new WorkflowStageSteps();
			wfStep.setOrderNo(e.getOrderNo());
			wfStep.setRid(e.getRidWorkflowSteps());
			wfStep.setCode(e.getStepCode());
			wfStep.setName(e.getStepName());
			wfStep.setStatus(isFirstStep ? Constants.STATUS_CURR : Constants.STATUS_PEND);

			if (eveHeader.isPresent()) {
				Optional<EventStepHistory> histHeader = repoStepHist
						.findFirstByEventHeaderRidAndRidEventStepOrderByCreateTimeStampDesc(
								eveHeader.get().getRidEventHeader(), e.getRidWorkflowSteps());

				if(histHeader.isPresent()) {
					EventStepHistory hist = histHeader.get();
					wfStep.setComments(hist.getStepComments());
					if(Constants.STATUS_APRVD.equals(hist.getStepAction())
							|| Constants.STATUS_COMP.equals(hist.getStepAction()))
						wfStep.setStatus(Constants.STATUS_COMP);
					else if(!Constants.STATUS_REJCD.equals(hist.getStepAction()))
						wfStep.setStatus(Constants.STATUS_CURR);

					//User details
					WorkflowStageUser userDetails = new WorkflowStageUser();
					if(hist.getUser() != null) {
						UsersEntity user = hist.getUser();
						userDetails.setUserRid(user.getUserRid());
						userDetails.setUserId(user.getUserId());
						userDetails.setUserFullName(user.getUserFirstName() + " " +user.getUserLastName());

						if (isFirstStep)
							createUserRid = user.getUserRid();
						else if(!Constants.STATUS_PEND.equals(hist.getStepAction()))
							processorUsers.add(user.getUserRid());
					}

					//Role details
					Optional<UserRole> role = repoRole
							.findByIdAndIsActive(hist.getRidUserRole(), Constants.YES);
					if (role.isPresent()) {
						userDetails.setRole(role.get().getUserRoleName());
						userDetails.setRank(role.get().getUserRoleGrade());
					}

					wfStep.setUserDetails(userDetails);
					wfStep.setDateTime(CommonUtils.formattedDateTime(hist.getCreateTimeStamp(), Constants.DATE_FORMAT_TIME));
				}
			}

			workflowSteps.add(wfStep);

			//start: Check if the current user is eligible for current approval step
			if (!Constants.YES.equals(content.getIsAutomateWorkflow())) {
//				log.info("......is first step ::: {}, {} - {}", isValidApprover,rank, appMatrix.getApproverGrade());
				if (!isFirstStep && Constants.STATUS_CURR.equals(wfStep.getStatus())) {
					Optional<UserRole> role = repoRole
							.findByIdAndIsActive(content.getRidUserRole(), Constants.YES);
					int rank = role.map(UserRole::getUserRoleGrade).orElse(0);

					//fetch the approval matrix
					ApprovalMatrix appMatrix = repoAppMatrix
							.findFirstByRidSubModuleAndRidEventStep(content.getRidSubModule(), e.getRidWorkflowSteps());
					if (appMatrix != null) {
						boolean isValidApprover = false;

						//To allow the creator to perform approval if CreatorApprove is true
						isValidApprover = (Constants.YES.equals(appMatrix.getIsCreatorApprove())
								&& userRid.equals(createUserRid));

						//To allow any processor to perform approval if ProcessorApprove is true
						isValidApprover = (Constants.YES.equals(appMatrix.getIsProcessorApprove())
								&& processorUsers.contains(userRid));

						//If still not allowed to allow user if the grade is valid
						if (!isValidApprover)
							isValidApprover = (rank == appMatrix.getApproverGrade());

						//If it's sequential, override the first check
						if (Constants.YES.equals(appMatrix.getIsSequentialApproval())) {
							//If it's sequential then compare the grade from Approver Ranks
							isValidApprover = false;
							List<ApproverRanks> appRanks = repoAppRanks
									.findByRidApprovalMatrix(appMatrix.getRidApprovalMatrix());
							for (ApproverRanks ar : appRanks)
								if (rank >= ar.getApproverRankNo()) {
									isValidApprover = true;
									break;
								}
						}

						content.setIsValidApprover(isValidApprover ? Constants.YES : Constants.NO);

					}//ApprovalMatrix end
				} else if (isFirstStep && Constants.STATUS_CURR.equals(wfStep.getStatus())) {
					//In creation step, allow users
					content.setIsValidApprover(Constants.YES);
					content.setEventStepAction(Constants.STATUS_APRVD);
					content.setEventStepComments("system approve for creation");
				} else if (isFinalStep && Constants.STATUS_COMP.equals(wfStep.getStatus())) {
					content.setIsValidApprover(Constants.NO);
					content.setEventStepAction(Constants.STATUS_COMP);
					content.setEventStepComments("system note: workflow is completed");
				}
			}
			//end: is current user is eligible for current approval step


			//start: To check if the current step is the final step
			if (Constants.STATUS_CURR.equals(wfStep.getStatus())) {
				//if current status is final step or the next step is final with no successor
				if (Constants.YES.equals(e.getIsFinalStep())) {
					content.setIsFinalUpdate(Constants.YES);
				} else {
					Optional<WorkflowSteps> nextStep = repoStep.findById(e.getSuccessorStepRid());
					content.setIsFinalUpdate((nextStep.isPresent()
							&& Constants.YES.equals(nextStep.get().getIsFinalStep())
							&& (nextStep.get().getSuccessorStepRid() == null
							|| nextStep.get().getSuccessorStepRid().isEmpty()
							|| "null".equals(nextStep.get().getSuccessorStepRid())))
							? "Y" : "N");//SuccessorStepRid should be empty or null
				}
			}
			//end: check if final step

		});//Workflow steps end
		content.setWorkflowStageSteps(workflowSteps);
		return content;
	}

	@Override
	public ResponseEntity<Response> workflowAction(Object req) {
		log.info("workflowAction started..");
		//String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Workflow action performed");
		Response resp = new Response();
		WorkflowAction content = new WorkflowAction();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFieldsWithResp(req);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(field.getMsgId(), field.getMsg());
				return ResponseEntity.internalServerError()
						.body(CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder()
						.msgType(msgResp.getMsgType())
						.msgCodeId(msgResp.getId())
						.msgDisplay(msgResp.getDesc()).build()));
			}

			String strContentJson = mapper.writeValueAsString(rootNode.get(Constants.DATA_ENTITY));
			if (CommonUtils.isNull(strContentJson))
				strContentJson = Constants.EMPTY_OBJECT;
			WorkflowStage reqData = mapper.readValue(strContentJson, WorkflowStage.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return ResponseEntity.internalServerError()
						.body(CommonUtils.failResponse(InternalMsgRespEnum.ERR,
								StatusRespError.builder()
								.msgType(msgResp.getMsgType())
								.msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build()));
			}
			
			//Validation
			Response val = validateAction(reqData, Constants.METHOD_WF_ACTION);
			if (!CommonUtils.validationResult(val)) 
				return ResponseEntity.badRequest().body(val);
			
			//For Change Event, to check if allowed to perform Edit/Update
//			if (!Constants.YES.equals(reqData.getIsCreateEvent())
//					&& !Constants.YES.equals(reqData.getIsAllowedToUpdate())) {
//				//FIXME msgConfig: to send the correct message via msgConfig
//				return ResponseEntity.ok().body(
//						CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
//						StatusRespError.builder()
//						.msgType(Constants.WARNING)
//						.msgCodeId("MSG00000")
//						.msgDisplay("Not allowed to perform update. There's current event that is not active.")
//						.build()));
//			}
			
			//To proceed with actual process, to check the user role if eligible
			if (!Constants.YES.equals(reqData.getIsValidApprover())){
				//FIXME msgConfig: to send the correct message via msgConfig
				return ResponseEntity.ok().body(
						CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder()
						.msgType(Constants.WARNING)
						.msgCodeId("MSG00000")
						.msgDisplay("User Role is not eligible to be approver. Please check your current user role.")
						.build()));
			}

			//Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid(reqData.getRidModule())
					.subModuleRid(reqData.getRidSubModule())
					.eventRid(reqData.getRidEvent())
					.userRid(field.getUserRid())
					.activityCode("WFLWACT")
					.activityName("Workflow Action")
					.activityDescription("Perform workflow action")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), null);
			
			//Actual logic for this method
			if (Constants.YES.equals(reqData.getIsAutomateWorkflow())) {
				//WorkflowStage wfStageResp = getWorkflowStepDetails(reqData, field.getUserRid());
				WorkflowStage wfStageReq = new WorkflowStage();
				wfStageReq = reqData;
				wfStageReq.setEventStepAction(Constants.STATUS_APRVD);
				wfStageReq.setEventStepComments("System workflow automation process");

				List<WorkflowSteps> wfSteps = repoStep.findByRidWorkflowOrderByOrderNo(wfStageReq.getRidWorkflow());
				for (WorkflowSteps e : wfSteps) {
					WorkflowStageSteps wfStep = new WorkflowStageSteps();
					wfStep.setOrderNo(e.getOrderNo());
					wfStep.setRid(e.getRidWorkflowSteps());
					wfStep.setCode(e.getStepCode());
					wfStep.setStatus(Constants.STATUS_CURR);
					wfStep.setComments(e.getStepCode()+ ": system workflow automation process");
					WorkflowStageUser userDetails = new WorkflowStageUser();
					userDetails.setUserRid(field.getUserRid());
					wfStep.setUserDetails(userDetails);
					wfStageReq.setWorkflowStageSteps(Collections.singletonList(wfStep));

					if (e.getStepCode().equals(reqData.getAutomateWorkflowStepEnd())
						|| (Constants.YES.equals(e.getIsFinalStep()) && CommonUtils.isNull(e.getSuccessorStepRid())))
						break;
					else
						resp = processWorkflow(reqData, field.getUserRid());
				}
			} else {
				resp = processWorkflow(reqData, field.getUserRid());
			}

		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return ResponseEntity.internalServerError()
					.body(CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder()
					.msgType(Constants.ERROR)
					.msgCodeId("MSG00000")
					.msgDisplay(msg)
					.build()));
		}
		log.info("workflowAction ended..");
		//return ResponseEntity.ok(CommonUtils.successResponse(msg, content));
		return ResponseEntity.ok(resp);
	}

	@SneakyThrows
	public Response processWorkflow(WorkflowStage reqData, String userRid) {
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Workflow action performed");
		WorkflowAction content = new WorkflowAction();

		content.setRidBizObject(reqData.getRidBizObject());
		Optional<EventsEntity> event = repoEvent.findById(reqData.getRidEvent());
		Optional<WorkflowStageSteps> currStep = reqData.getWorkflowStageSteps()
				.stream().filter(e -> Constants.STATUS_CURR.equals(e.getStatus())).findFirst();
		if (currStep.isPresent()) {
			Optional<WorkflowSteps> stepExist = repoStep.findById(currStep.get().getRid());
			if (stepExist.isPresent()) {

				WorkflowSteps step = stepExist.get();
				//Optional<EventsEntity> event = repoEvent.findById(reqData.getRidEvent());
				String eventCode = event.isPresent() ? event.get().getEventCode() : "";

				EventHeader eveHeader = new EventHeader();
				eveHeader.setRidModule(reqData.getRidModule());
				eveHeader.setRidSubModule(reqData.getRidSubModule());
				eveHeader.setRidEvent(reqData.getRidEvent());
				eveHeader.setBusinessObjectRid(reqData.getRidBizObject());
				eveHeader.setEventCode(eventCode);
				Optional<EventHeader> header = Optional
						.of(repoEventHeader.findAll(Example.of(eveHeader)))
						.flatMap(list -> list.stream()
								.max(Comparator.comparing(EventHeader::getSeqNo))
								.map(Optional::ofNullable))
						.orElse(null);
				EventsEntity eventRecord = this.repoEvent.findById(reqData.getRidEvent()).orElse(null);

				if (Constants.YES.equals(eventRecord.getEventInitial())
						&& Constants.YES.equals(step.getIsInitialStep())) {

                    if (header != null) {
						if (!Constants.STATUS_PEND.equals(header.get().getStatus())) {
							eveHeader.setStatus(Constants.STATUS_PEND);
							eveHeader.setSeqNo(header.get().getSeqNo() + 1);
							eveHeader.setCreateUserId(userRid);
							eveHeader.setCreateCountry(ipInfo.getCountry());
							eveHeader.setCreateLocation(ipInfo.getLocation());
							eveHeader.setCreateIP(ipInfo.getIpAddress());
							eveHeader = eveHeader.createNewInstance();
							repoEventHeader.save(eveHeader);
						} else {
							eveHeader = header.get();
						}
					} else {
						eveHeader.setStatus(Constants.STATUS_PEND);
						eveHeader.setSeqNo(1);
						eveHeader.setCreateUserId(userRid);
						eveHeader.setCreateCountry(ipInfo.getCountry());
						eveHeader.setCreateLocation(ipInfo.getLocation());
						eveHeader.setCreateIP(ipInfo.getIpAddress());
						eveHeader = eveHeader.createNewInstance();
						repoEventHeader.save(eveHeader);
					}

				} else {

					if (header == null) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Event Header Data");
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
										StatusRespError.builder()
												.msgType(msgResp.getMsgType())
												.msgCodeId(msgResp.getId())
												.msgDisplay(msgResp.getDesc()).build());
					}

					eveHeader = header.get();
					if (Constants.EVENT_CREATE.equals(eventCode)
							&& Constants.YES.equals(step.getIsFinalStep())) {
						//Updating to active once it is final step
						eveHeader.setRidEvent(header.get().getRidEvent());
						eveHeader.setStatus(Constants.STATUS_ACTIVE);
						eveHeader.setUpdateUserId(userRid);
						eveHeader.setUpdateCountry(ipInfo.getCountry());
						eveHeader.setUpdateLocation(ipInfo.getLocation());
						eveHeader.setUpdateIP(ipInfo.getIpAddress());
						CommonUtils.mergeObjects(header, eveHeader);
						repoEventHeader.save(eveHeader);
					}

				}

				//Process the current workflow step
				Optional<UsersEntity> ue = repoUser.findById(userRid);
				Optional<UserRole> r = repoRole
						.findByIdAndIsActive(reqData.getRidUserRole(), Constants.YES);

				EventStepHistory history = new EventStepHistory();
				history.setRidEvent(reqData.getRidEvent());
				history.setRidWorkflow(reqData.getRidWorkflow());
				history.setRidEventStep(step.getRidWorkflowSteps());
				history.setEventHeaderRid(eveHeader.getRidEventHeader());
				history.setUser(ue.orElse(null));
				history.setRidUserRole(r.isPresent() ? r.get().getUserRoleRid() : "");
				history.setStepAction(reqData.getEventStepAction());
				history.setStepComments(reqData.getEventStepComments());
				history.setCreateUserId(userRid);
				history.setCreateCountry(ipInfo.getCountry());
				history.setCreateLocation(ipInfo.getLocation());
				history.setCreateIP(ipInfo.getIpAddress());
				history = history.createNewInstance();
				repoStepHist.save(history);
				log.info("saved current step hist: {}, {}", step.getStepCode(), reqData.getEventStepAction());

				//Process the next workflow step
				String mainStatus = Constants.STATUS_INACTIVE, subStatus = "";
				boolean isFinal = false;
				boolean isApproved = Constants.STATUS_APRVD.equals(reqData.getEventStepAction());
				String stepCode = step.getStepCode();
				String nextStepRid = isApproved ? step.getSuccessorStepRid() : step.getPredStepRid();

				Optional<WorkflowSteps> nextStepExist = repoStep.findById(nextStepRid);
				if (nextStepExist.isPresent()) {
					//wait for 1 sec before processing next  step:
					Thread.sleep(1000);
					WorkflowSteps next = nextStepExist.get();
					isFinal = Constants.YES.equals(next.getIsFinalStep())
							&& CommonUtils.isNull(next.getSuccessorStepRid());

					if (!isApproved)
						stepCode = next.getStepCode();

					history.setRidEventStep(next.getRidWorkflowSteps());
					history.setStepComments(next.getStepCode() +": system generated for next step");
					history.setStepAction(isFinal ? Constants.STATUS_COMP : Constants.STATUS_PEND);
					history = history.createNewInstance();
					repoStepHist.save(history);
					log.info("saved next step hist: {}, {}", next.getStepCode(), history.getStepComments());

					if (isFinal) {
						stepCode = next.getStepCode();
						if (Constants.EVENT_CREATE.equals(eventCode)) {
							//Updating to active just in case the next step is the complete step
							eveHeader.setRidEventHeader(eveHeader.getRidEventHeader());
							eveHeader.setStatus(Constants.STATUS_ACTIVE);
							eveHeader.setUpdateUserId(userRid);
							eveHeader.setUpdateCountry(ipInfo.getCountry());
							eveHeader.setUpdateLocation(ipInfo.getLocation());
							eveHeader.setUpdateIP(ipInfo.getIpAddress());
							CommonUtils.mergeObjects(header, eveHeader);
							repoEventHeader.save(eveHeader);
						}

					}
				}

				// Identify the statuses: new approach by Charm @07June2024
				Optional<Workflows> wf = repo.findById(step.getRidWorkflow());
				if (wf.isPresent()) {
					ObjectEventStatus objStatus = eveStatusService.getStatusByStep(wf.get().getModule().getModuleCode(),
							wf.get().getSubModule().getSubModuleCode(), stepCode);
					if (objStatus != null) {
						mainStatus = objStatus.getObjectMainStatusCode();
						subStatus = objStatus.getObjectSubStatusCode();
					} else {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Status");
						return CommonUtils.failResponse(InternalMsgRespEnum.NORECORD,
										StatusRespError.builder()
												.msgType(msgResp.getMsgType())
												.msgCodeId(msgResp.getId())
												.msgDisplay(msgResp.getDesc()).build());
					}
				}

				content.setMainStatus(mainStatus);
				content.setSubStatus(subStatus);

				//Perform update statuses
				//To remove the toUpdate if UI remove the update statuses
				boolean toUpdate = (!Constants.YES.equals(step.getIsInitialStep()) && !isFinal);
				if ((Constants.YES.equals(reqData.getIsAutomateWorkflow()) || toUpdate)
						&& Constants.YES.equals(reqData.getIsCreateEvent())) {
					commonUtils.updateBusinessObjectStatusAutomatically(
							reqData.getRidBizObject(), mainStatus, subStatus);
				}

			} //Workflow Step end
		} //Request body Workflow Stage details end
		return CommonUtils.successResponse(msg, content);
	}

	public Response validateAction(Object req, String methodName) {
		log.info("validateAction started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			if (ObjectUtils.isEmpty(map.get("ridSubModule"))) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Sub Module");
				createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
			}
			if (ObjectUtils.isEmpty(map.get("ridEvent"))) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Event");
				createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
			}
			if (ObjectUtils.isEmpty(map.get("ridUserRole"))) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of User Role");
				createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
			}

            if (methodName.equals(Constants.METHOD_WF_ACTION)) {
                if (ObjectUtils.isEmpty(map.get("workflowStageSteps"))) {
                    //FIXME msgConfig: to send the correct message via msgConfig
                    return CommonUtils.failResponse(InternalMsgRespEnum.FAIL,
                            StatusRespError.builder()
                                    .msgType(Constants.WARNING)
                                    .msgCodeId("MSG00000")
                                    .msgDisplay("Cannot find the current workflow details. Please contact adminitrator.")
                                    .build());
                }
                //To add method if there's new validation
            }
		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception occur in validateAction: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("validateAction ended..");
		return (errorList.size() <= 0)
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"), new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorList);
	}

	@Override
	public Response getWorkflowInquireData(Object object) {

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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMHGTCSBLW00000012840")
						.eventRid(null).userRid(userRid).activityCode("GETWORFINQ").activityName("Get workflow inquire data")
						.activityDescription("This api is used to get the workflow inquire data").build(),
				auditObject, "CRE");

		WorkflowInquireDTO workflowInquireDTO = new WorkflowInquireDTO();

		Map<String, Object> map = CommonUtils.getMap(object);
		String workflowRid = (String) map.get("workflowRid");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Workflow");
		Workflows workflow = this.repo.findById(workflowRid)
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						msgConfig1.getId(), msgConfig1.getDesc()));

		workflowInquireDTO.setWorkflow(workflow);
		workflowInquireDTO.setWorkflowSteps(this.repoStep.findByRidWorkflow(workflow.getRidWorkflow()));

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Workflow inquire data fetched");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), workflowInquireDTO);
	}

	@Override
	public Response getFilteredWorkflows(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg = "Fetched the workflow filtered data successfully";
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

		List<Workflows> entireData = this.repo.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Workflows> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Workflows> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = repo.findAll(filterEvaluator.buildSpecification());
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
			log.info("Fetched the workflow data successfully");
			return CommonUtils.successResponseList("Fetched the workflow data successfully", entireData);
		}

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

		WorkflowInquireDTO newDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), WorkflowInquireDTO.class);

		Workflows workflow = this.repo.findById(newDto.getWorkflow().getRidWorkflow()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Workflow RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(workflow, newDto.getWorkflow());
		for (FieldChangeDTO changedField : changedUserData) {
			if (changedField.getFieldType().equals("Modules")) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject(changedField.getFieldName(),
						workflow.getModule().getRidModule(), newDto.getWorkflow().getModule().getRidModule(),
						changedField.getFieldType(), "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			} else if (changedField.getFieldType().equals("SubModules")) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject(changedField.getFieldName(),
						workflow.getSubModule().getRidSubModule(),
						newDto.getWorkflow().getSubModule().getRidSubModule(), changedField.getFieldType(), "UPDATE",
						eventHeaderRid, eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			}

			else if (changedField.getFieldType().equals("EventsEntity")) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject(changedField.getFieldName(),
						workflow.getEvent().getRidEvent(), newDto.getWorkflow().getEvent().getRidEvent(),
						changedField.getFieldType(), "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			} else {
				EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(changedField, eventHeaderRid,
						eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			}

		}
		List<WorkflowSteps> oldWorkflowStepsData = this.repoStep.findByRidWorkflow(workflow.getRidWorkflow());

		List<String> newRids = newDto.getWorkflowSteps().stream().filter(each -> each.getRidWorkflowSteps() != null)
				.map(each -> each.getRidWorkflowSteps()).collect(Collectors.toList());
		List<String> oldRids = oldWorkflowStepsData.stream().map(each -> each.getRidWorkflowSteps())
				.collect(Collectors.toList());

		for (WorkflowSteps workflowStep : newDto.getWorkflowSteps()) {
			if (CommonUtils.checkIfEmpty(workflowStep.getRidWorkflowSteps())) {
				// create
				String jsonString = objectMapper.writeValueAsString(workflowStep);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Workflow Step", null,
						jsonString, "Object", "CREATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			} else {
				// update
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
						"Workflow Step");

				WorkflowSteps oldWorkflowStep = this.repoStep.findById(workflowStep.getRidWorkflowSteps())
						.orElseThrow(() -> new CustomException(msgConfig2.getMsgType(), "No Resource Found Exception",
								msgConfig2.getId(), msgConfig2.getDesc()));
				List<FieldChangeDTO> changedData = commonUtils.identifyModifiedFields(oldWorkflowStep, workflowStep);
				if (changedData.isEmpty()) {
					continue;
				}

				String oldString = objectMapper.writeValueAsString(oldWorkflowStep);
				String newString = objectMapper.writeValueAsString(workflowStep);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Workflow Step", oldString,
						newString, "Object", "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);

			}

		}
		List<String> deletedConditionRids = oldRids.stream().filter(each -> !newRids.contains(each))
				.collect(Collectors.toList());
		for (WorkflowSteps old : oldWorkflowStepsData) {
			if (deletedConditionRids.contains(old.getRidWorkflowSteps())) {
				String jsonString = objectMapper.writeValueAsString(old);
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject("Workflow Step", jsonString,
						null, "Object", "DELETE", eventHeaderRid, eventHeader.getRidEvent());
				eventDetails.add(eventDetail);
			}
		}

		this.eventDetailsRepository.saveAll(eventDetails);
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
		if (!eventHeader.getBusinessObjectRid().contains("WOR")) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
			throw new CustomException(msgConfig.getMsgType(), "Something went wrong", msgConfig.getId(),
					msgConfig.getDesc());
		}
		Workflows workflow = this.repo.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Workflow RID"));
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> workflowData = new HashMap<>();

		for (EventDetails eventDetail : eventDetails) {
			if (!eventDetail.getFieldType().equals("Object")  && !eventDetail.getFieldName().equals("module") && !eventDetail.getFieldName().equals("subModule") && !eventDetail.getFieldName().equals("event")) {
				workflowData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

			else if (eventDetail.getFieldName().equals("module")) {
				Modules module = this.repoMod.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid Module RID"));
				workflowData.put(eventDetail.getFieldName(), module);
			} else if (eventDetail.getFieldName().equals("subModule")) {
				SubModules subModule = this.repoSubMod.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid Submodule RID"));
				workflowData.put(eventDetail.getFieldName(), subModule);
			} else if (eventDetail.getFieldName().equals("event")) {
				EventsEntity event = this.repoEvent.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid Event RID"));
				workflowData.put(eventDetail.getFieldName(), event);
			}

			else {
				if (eventDetail.getOperationType().equals("DELETE")) {
					WorkflowSteps newWorkflowStep = objectMapper.readValue(eventDetail.getFieldValueOld(),
							WorkflowSteps.class);
					this.repoStep.delete(newWorkflowStep);
					continue;
				}
				WorkflowSteps newWorkflowStep = objectMapper.readValue(eventDetail.getFieldValueNew(),
						WorkflowSteps.class);
				CommonUtils.moveCreateFieldsToUpdate(newWorkflowStep, eventHeader);
				newWorkflowStep.setRidWorkflow(workflow.getRidWorkflow());
				
				if (eventDetail.getOperationType().equals("UPDATE")) {
					this.repoStep.save(newWorkflowStep);
				} else {
					this.repoStep.save(newWorkflowStep.createNewInstance());
				}
			}
		}
		Workflows workflowUpdatedObj = CommonUtils.extractObject(workflowData, Workflows.class);
		Workflows updatedWorkflow = CommonUtils.mergeObjects(workflow, workflowUpdatedObj);
		CommonUtils.moveCreateFieldsToUpdate(updatedWorkflow, eventHeader);
		this.repo.save(updatedWorkflow);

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
		map.put("workflowRid", eventHeader.getBusinessObjectRid());
		Object workflowInquireDataOld = this.getWorkflowInquireData(CommonUtils.getObjectFromMap(map)).getContent()
				.get(0);

		result.put("old", workflowInquireDataOld);
		EventChangeDetail eventChangeDetail = this.eventChangeDetailRepository.findByEventHeaderRid(eventHeaderRid);
		if (eventChangeDetail != null) {
			Object payload = objectMapper.readValue(eventChangeDetail.getObjectPayload(), Object.class);
			Map<String, Object> map1 = CommonUtils.getMap(payload);
			WorkflowInquireDTO workflowInquireDataNew = CommonUtils.extractObject(map1.get(Constants.DATA_ENTITY),
					WorkflowInquireDTO.class);
			result.put("new", workflowInquireDataNew);
		}
		log.info("Fetched sucessfully");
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
		Workflows workflow = this.repo.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Workflow RID"));

		workflow.setMainStatus(obj.getMainStatus());
		workflow.setSubStatus(obj.getSubStatus());
		this.repo.save(workflow);

		EventsEntity event = this.repoEvent.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}
		log.info("Workflow status updated successfully");
		return CommonUtils.successResponse("Workflow status updated successfully", null);

	}
	
	
	private EventHeader fetchActiveEventHeaderForBusinessObject(String eventRid, String businessObjectRid) {
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(eventRid,
				businessObjectRid, "PEND");
		if (eventHeader != null) {
			log.info("Event Header Exists : " + eventHeader.getRidEventHeader());
			return eventHeader;
		}
		log.info("No Event Header Exists");
		return null;
	}

}
