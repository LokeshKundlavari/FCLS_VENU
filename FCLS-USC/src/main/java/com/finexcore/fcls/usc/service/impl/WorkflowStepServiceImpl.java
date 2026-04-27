//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowStepService.java                    //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 20Dec2023            						  //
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
import com.finexcore.fcls.usc.data.entity.*;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.*;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.WorkflowStepService;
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

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class WorkflowStepServiceImpl implements WorkflowStepService {

	private final WorkflowStepsRepository repo;
	private final WorkflowsRepository wfRepo;
	private final ApprovalMatrixRepository appMatrixRepo;
	private final ApproverRanksRepository appRanksRepo;
	private final EventStepsRepository eventStepRepo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	
	private MsgConfigResponse msgResp;
	private final IpInformationImpl ipInfo;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<WorkflowSteps> content = new ArrayList<>();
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
			WorkflowSteps reqData = mapper.readValue(strReqJson, WorkflowSteps.class);			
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
					.activityName("Get Workflow Step Data")
					.activityDescription("Get data for Workflow steps")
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
		List<WorkflowSteps> content = new ArrayList<>();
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
			List<WorkflowSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<WorkflowSteps>>() {
			});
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
					.activityName("Create Workflow Steps")
					.activityDescription("Create data for Workflow Steps")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				content = createWfSteps(reqData);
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

	public List<WorkflowSteps> createWfSteps(List<WorkflowSteps> reqData) {
		List<WorkflowSteps> content = new ArrayList<>();
		Map<String, String> codeRids = new HashMap<>();
		List<WorkflowSteps> newReqData = new ArrayList<>();

		//To assign RID for each data
		for (WorkflowSteps ws : reqData) {
			ws = ws.createNewInstance();
			codeRids.put(ws.getStepCode(), ws.getRidWorkflowSteps());
			newReqData.add(ws);
		}

		//To save the data with the RIDs for the Predecessor and Successor steps
		for (WorkflowSteps ws : newReqData) {
			ws.setPredStepRid(codeRids.get(ws.getPredStepCode()));
			ws.setSuccessorStepRid(codeRids.get(ws.getSuccessorStepCode()));
			ws.setIsActive("Y");
			ws.setCreateCountry(ipInfo.getCountry(ws.getCreateIP()));
			ws.setCreateIP(ipInfo.getIpAddress(ws.getCreateIP()));
			ws.setCreateLocation(ipInfo.getLocation(ws.getCreateIP()));
			repo.save(ws);
			content.add(ws);
		}

		return content;
	}

	@Override
	public Response update(Object req) {
		log.info("update started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Updated");
		List<WorkflowSteps> content = new ArrayList<>();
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
			List<WorkflowSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<WorkflowSteps>>(){});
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
					.activityName("Update Workflow Step Data")
					.activityDescription("Update data for Workflow steps")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {

				/*
				 * Note by Charm @10Sept2024
				 *
				 * When updating the workflow, if there's changes in Workflow Steps then
				 * to create new Workflow with the new steps and clone the old Workflow.
				 * The old workflow will be now inactive.
				 *
				 * */


				//To compare the current and new Workflow Steps
				boolean toUpdate = false;
				String workflowRid = "", country = "", location = "", ip = "", newWfRid = "";
				if (!reqData.isEmpty() && reqData.get(0) != null
					&& !reqData.get(0).getRidWorkflow().isEmpty()) {
					workflowRid = reqData.get(0).getRidWorkflow();
					country = ipInfo.getCountry(reqData.get(0).getCreateIP());
					location = ipInfo.getLocation(reqData.get(0).getCreateIP());
					ip = ipInfo.getIpAddress(reqData.get(0).getCreateIP());

					List<WorkflowSteps> currentSteps = repo.findByRidWorkflowOrderByOrderNo(workflowRid);

					Map<String, WorkflowSteps> newStepsMap = reqData.stream()
							.collect(Collectors.toMap(WorkflowSteps::getRidWorkflowSteps, step -> step));

					//If not same size then immediately to perform update
					toUpdate = !(currentSteps.size() == reqData.size());

					if (!toUpdate) {
						for (WorkflowSteps currentStep : currentSteps) {
							WorkflowSteps newStep = newStepsMap.get(currentStep.getRidWorkflowSteps());

							if (newStep != null) {
								// Compare current and new workflow steps
								toUpdate = compareToUpdate(currentStep, newStep);

								if (toUpdate)
									break;
							}
						}
					}

				}

				//To get the step code of Predecessor and Successor for each data
				//Map<String, String> stepCodes = reqData.stream()
				//		.collect(Collectors.toMap(WorkflowSteps::getRidWorkflowSteps,
				//				WorkflowSteps::getStepCode));

				List<WorkflowSteps> newWfSteps = new ArrayList<>();
				Optional<Workflows> findCurrWf = wfRepo.findById(workflowRid);
				Workflows newWf = new Workflows();

				boolean newWfCreated = false;
				for (WorkflowSteps reqDatum : reqData) {
					WorkflowSteps data = repo.findById(reqDatum.getId()).orElse(null);
					if (data != null) {

						if (toUpdate) {
							//Collect the new data with new RIDs

							if (!newWfCreated) {
								//Create new Workflow for the new Workflow Steps
								if (findCurrWf.isPresent()) {
									Workflows oldWf = findCurrWf.get();
									newWf = oldWf.createNewInstance();
									newWfRid = newWf.getRidWorkflow();
									newWf.setCreateUserId(field.getUserRid());
									newWf.setCreateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
									newWf.setCreateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
									newWf.setCreateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
									wfRepo.save(newWf);
									newWfCreated = true;
								}
							}
							//To assign new RIDs during creation
							reqDatum.setRidWorkflowSteps(null);
							reqDatum.setPredStepRid(null);
							reqDatum.setSuccessorStepRid(null);
							reqDatum.setRidWorkflow(newWfRid);
							newWfSteps.add(reqDatum);

							//To inactivate the current Workflow Steps
							data.setIsActive(Constants.NO);
							data.setUpdateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
							data.setUpdateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
							data.setUpdateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
							repo.save(data);
						} else {
							CommonUtils.mergeObjects(data, reqDatum);
							CommonUtils.updateAuditFields(data, reqDatum);
							data.setUpdateCountry(ipInfo.getCountry(reqDatum.getCreateIP()));
							data.setUpdateIP(ipInfo.getIpAddress(reqDatum.getCreateIP()));
							data.setUpdateLocation(ipInfo.getLocation(reqDatum.getCreateIP()));
							repo.save(data);
							content.add(data);
						}

					}
				}

				if (toUpdate) {
					if (findCurrWf.isPresent()) {
						Workflows oldWf = findCurrWf.get();

						//To validate before proceeding to creation
						if (!CommonUtils.validationResult(validateData(newWfSteps, Constants.HTTP_POST)))
							return val;

						//Proceed to create the set of Workflow Steps
						content = createWfSteps(newWfSteps);

						//To deactivate the old Workflow
						oldWf.setIsActive(Constants.NO);
						oldWf.setUpdateUserId(field.getUserRid());
						oldWf.setUpdateCountry(country);
						oldWf.setUpdateLocation(location);
						oldWf.setUpdateIP(ip);
						wfRepo.save(oldWf);


						//To create new Approval Matrix for the new Workflow
						List<ApprovalMatrix> appMatrixList = appMatrixRepo.findByRidWorkflow(workflowRid);
						for (ApprovalMatrix appMatrix : appMatrixList) {
							if (appMatrix != null) {
								//Create new Approval Matrix for new Workflow
								ApprovalMatrix newAppMatrix = appMatrix.createNewInstance();
								newAppMatrix.setRidWorkflow(newWfRid);
								newAppMatrix.setCreateUserId(field.getUserRid());
								newAppMatrix.setCreateCountry(country);
								newAppMatrix.setCreateLocation(location);
								newAppMatrix.setCreateIP(ip);
								appMatrixRepo.save(newAppMatrix);


								//To create new Approve Ranks for the new Workflow
								List<ApproverRanks> appRanksList = appRanksRepo
										.findByRidApprovalMatrix(appMatrix.getRidApprovalMatrix());
								for (ApproverRanks appRank : appRanksList) {
									ApproverRanks newAppRank = appRank.createNewInstance();
									newAppRank.setRidApprovalMatrix(newAppMatrix.getRidApprovalMatrix());
									newAppRank.setCreateUserId(field.getUserRid());
									newAppRank.setCreateCountry(country);
									newAppRank.setCreateLocation(location);
									newAppRank.setCreateIP(ip);
									appRanksRepo.save(newAppRank);
								}

							}
						}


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
		List<WorkflowSteps> content = new ArrayList<>();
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
			List<WorkflowSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<WorkflowSteps>>(){});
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
					.activityName("Delete Workflow Step Data")
					.activityDescription("Delete data for Workflow steps")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			for (WorkflowSteps reqDatum : reqData)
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
			List<WorkflowSteps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<WorkflowSteps>>(){});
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
					.activityDescription("Validate data for Workflow Steps")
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
	public Response validateData(List<WorkflowSteps> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			Set<String> stepCodes = new HashSet<>();
			boolean wfRidExist = false;
			for (WorkflowSteps req : reqData) {
				switch (httpMethod) {
				case Constants.HTTP_POST: {
					if (StringUtils.isEmpty(req.getRidWorkflow())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow RID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else {
						Optional<Workflows> wf = wfRepo.findById(req.getRidWorkflow());
						if (wf.isPresent()) {
							if (Constants.YES.equals(wf.get().getIsActive())
									&& repo.existsByRidWorkflow(req.getRidWorkflow())) {
								if (!wfRidExist)
									createErrorList("MSG00000", "Workflow ["+wf.get().getName()
											+"] already have Workflow Steps. Please check.", errorList);

								wfRidExist = true;
							}
						} else {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Workflow", req.getRidWorkflow());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
					}
					if (StringUtils.isEmpty(req.getStepCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Step Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (!stepCodes.add(req.getStepCode())) {
						createErrorList("MSG00000", "Duplicate Workflow Step Code found. Workflow Step Code should be unique in specific workflow.", errorList);
					}
					if (StringUtils.isEmpty(req.getRidEventStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Step RID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (req.getOrderNo() == null || req.getOrderNo() <= 0) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Order No");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getStepName())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Step Name");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getStepDesc())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Step Description");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsInitialStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Initial Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsFinalStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Final Step [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getCreateUserId())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "User ID creator");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					break;
				}
				case Constants.HTTP_PATCH: {
					if (StringUtils.isEmpty(req.getRidWorkflowSteps())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Step RID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if(repo.findById(req.getRidWorkflowSteps()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Workflow Step", req.getRidWorkflowSteps());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getUpdateUserId())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Update User ID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					break;
				}
				default:
					createErrorList("MSG00000",
							"Please provide valid the HTTP Method for validation. eg. [POST, PATCH] etc..", errorList);
				}
			}
			
			//Additional validation for creation
			if (httpMethod.equals(Constants.HTTP_POST)) {
				
				//To check if the orderNo is correct
				if (!isOrderNoInContinuousOrder(reqData)) {
					msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_91, "Order Number");
					createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
				}
				
				//To check if the Predecessor and Successor steps are correct
				for (WorkflowSteps req : reqData) {
					if (StringUtils.isNotBlank(req.getPredStepCode())
							&& !stepCodes.contains(req.getPredStepCode())) {
						createErrorList("MSG00000", "For the Workflow Step name ["
							+req.getStepName()+"] the Predecessor Step Code ["+req.getPredStepCode()
							+"] don't exist in this set of Workflow Steps. Please check.", errorList);
					}
					if (StringUtils.isNotBlank(req.getSuccessorStepCode())
							&& !stepCodes.contains(req.getSuccessorStepCode())) {
						createErrorList("MSG00000", "For the Workflow Step name ["
							+req.getStepName()+"] the Successor Step Code ["+req.getSuccessorStepCode()
							+"] don't exist in this set of Workflow Steps. Please check.", errorList);
					}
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

	public void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}
	
	public static boolean isOrderNoInContinuousOrder(List<WorkflowSteps> steps) {
		try {
			if (steps != null && !steps.isEmpty()) {
				List<Integer> orderNos = steps.stream()
						.map(WorkflowSteps::getOrderNo).sorted()
						.toList();

				for (int i = 0; i < orderNos.size(); i++) {
					if (orderNos.get(i) != i + 1)
						return false;
				}
			}
		} catch (Exception e) {
			log.error("Exception error occur: " + e.getMessage());
		}
		return true;
	}

	//Compare the Workflow Steps before updating
	public boolean compareToUpdate(WorkflowSteps oldDTO, WorkflowSteps newDTO) {
		boolean isUpdated = false;

		// Check if specific fields have changed
		if (!Objects.equals(oldDTO.getOrderNo(), newDTO.getOrderNo())
				|| !Objects.equals(oldDTO.getPredStepRid(), newDTO.getPredStepRid())
				|| !Objects.equals(oldDTO.getSuccessorStepRid(), newDTO.getSuccessorStepRid())) {

			System.out.println("In order number ["+oldDTO.getOrderNo()
					+"] the Predecessor [" + oldDTO.getPredStepRid()
					+ "] is changed to " + newDTO.getPredStepRid()
					+ " or the Successor ["+ oldDTO.getSuccessorStepRid()+"]"
					+ " is changed to " + newDTO.getSuccessorStepRid());

			isUpdated = true;
		}

		// If any update has been made
		if (isUpdated) {
			System.out.println("Fields updated, proceeding with update logic.");
			log.info("Fields updated, proceeding with update logic.");
		} else {
			System.out.println("No updates needed, fields are the same.");
			log.info("No updates needed, fields are the same.");
		}

		return isUpdated;
	}

	@Override
	public Response getApprovalSteps(Object req) {
		log.info("getApprovalSteps started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<WorkflowSteps> content = new ArrayList<>();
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
			WorkflowSteps reqData = mapper.readValue(strReqJson, WorkflowSteps.class);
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
					.activityName("Get Workflow Step Data")
					.activityDescription("Get data for Workflow steps")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			List<WorkflowSteps> wfSteps = repo.findAll(Example.of(reqData));
			if (CollectionUtils.isEmpty(wfSteps))
				msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_48, "Record");
			else {
				for (WorkflowSteps wfStep : wfSteps) {
					EventSteps approveStep = eventStepRepo.getApproverStep(wfStep.getRidEventStep());
					if (!ObjectUtils.isEmpty(approveStep))
						content.add(wfStep);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("getApprovalSteps ended..");
		return CommonUtils.successResponseList(msg, content);
	}

}