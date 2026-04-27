//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StepsServiceImpl.java                       //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 07June2024           						  //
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
import com.finexcore.fcls.usc.data.entity.Steps;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.ObjectEventStatusRepository;
import com.finexcore.fcls.usc.repository.StepsRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.StepsService;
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

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class StepsServiceImpl implements StepsService {

	private final StepsRepository repo;
	private final ObjectEventStatusRepository objEventStatusRepo;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;

	private MsgConfigResponse msgResp;
	private final IpInformationImpl ipInfo;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<Steps> content = new ArrayList<>();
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
			Steps reqData = mapper.readValue(strReqJson, Steps.class);
			if (org.springframework.util.ObjectUtils.isEmpty(reqData)) {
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
					.activityDescription("Get data for Event Header")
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
		List<Steps> content = new ArrayList<>();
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
			List<Steps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Steps>>(){});
			if (org.springframework.util.ObjectUtils.isEmpty(reqData)) {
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
					.activityDescription("Create data for Event Header")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (Steps reqDatum : reqData) {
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
		List<Steps> content = new ArrayList<>();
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
			List<Steps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Steps>>(){});
			if (org.springframework.util.ObjectUtils.isEmpty(reqData)) {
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
					.activityDescription("Update data for Event Header")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (Steps reqDatum : reqData) {
					Steps data = repo.findById(reqDatum.getId()).orElse(null);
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
		List<Steps> content = new ArrayList<>();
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
			List<Steps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Steps>>(){});
			if (org.springframework.util.ObjectUtils.isEmpty(reqData)) {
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
					.activityDescription("Delete data for Event Header")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			for (Steps reqDatum : reqData)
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
			List<Steps> reqData = mapper.readValue(reqDataJson, new TypeReference<List<Steps>>(){});
			if (org.springframework.util.ObjectUtils.isEmpty(reqData)) {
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
					.activityDescription("Validate data for Event Header")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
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
	public Response validateData(List<Steps> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (Steps req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (StringUtils.isEmpty(req.getStepCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Step Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repo.existsByStepCode(req.getStepCode())) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Step Code", req.getStepCode());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getStepName())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Step Name");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (repo.existsByStepName(req.getStepName())) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Step Name", req.getStepName());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getIsInputStep())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Is Input Step [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getIsReviewStep())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Is Review Step [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getIsApprovalStep())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Is Approval Step [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getIsCustomStep())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Is Custom Step [Y/N]");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getStepStatusCode())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Step Status Code");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (objEventStatusRepo.existsByEventSubStatus(req.getStepCode())) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Step Status Code",
									req.getStepCode());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}//

						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create UserID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						break;
					}
					case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidStep())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Step RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if(repo.findById(req.getRidStep()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Step",
									req.getRidStep());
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

	public void createErrorList(String messageCode, String message, List<StatusRespError> errorList) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId(messageCode)
				.msgDisplay(message).build();
		errorList.add(errorBuild);
	}

}