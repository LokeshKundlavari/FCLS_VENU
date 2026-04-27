//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApproverRanksService.java                   //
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.finexcore.fcls.usc.data.entity.ApproverRanks;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.ApprovalMatrixRepository;
import com.finexcore.fcls.usc.repository.ApproverRanksRepository;
import com.finexcore.fcls.usc.service.ApproverRanksService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ApproverRanksServiceImpl implements ApproverRanksService {

	private final ApproverRanksRepository repo;
	private final MsgConfigService msgService;
	private final ApprovalMatrixRepository amRepo;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;
	private MsgConfigResponse msgResp;	

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<ApproverRanks> content = new ArrayList<>();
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
			ApproverRanks reqData = mapper.readValue(strReqJson, ApproverRanks.class);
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
					.activityName("Get data of Approver Ranks Data")
					.activityDescription("Get Approver Ranks")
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
		List<ApproverRanks> content = new ArrayList<>();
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
			List<ApproverRanks> reqData = mapper.readValue(reqDataJson, new TypeReference<List<ApproverRanks>>(){});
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
					.activityName("Create data of Approver Ranks Data")
					.activityDescription("Create Approver Ranks")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				for (ApproverRanks data : reqData) {
					data = data.createNewInstance();
					data.setCreateCountry(ipInfo.getCountry(data.getCreateIP()));
					data.setCreateIP(ipInfo.getIpAddress(data.getCreateIP()));
					data.setCreateLocation(ipInfo.getLocation(data.getCreateIP()));
					data.setUpdateCountry(ipInfo.getCountry(data.getCreateIP()));
					data.setUpdateIP(ipInfo.getIpAddress(data.getCreateIP()));
					data.setUpdateLocation(ipInfo.getLocation(data.getCreateIP()));
					repo.save(data);
					content.add(data);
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
		List<ApproverRanks> content = new ArrayList<>();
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
			List<ApproverRanks> reqData = mapper.readValue(reqDataJson, new TypeReference<List<ApproverRanks>>(){});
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
					.activityName("Update data of Approver Ranks Data")
					.activityDescription("Update Approver Ranks")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			//Actual logic for this method
			Response val = validateData(reqData, Constants.HTTP_PATCH);
			if (CommonUtils.validationResult(val)) {
				for (ApproverRanks reqDatum : reqData) {
					ApproverRanks data = repo.findById(reqDatum.getId()).orElse(null);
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
		List<ApproverRanks> content = new ArrayList<>();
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
			ApproverRanks reqData = mapper.readValue(strReqJson, ApproverRanks.class);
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
					.activityName("Delete data of Approver Ranks Data")
					.activityDescription("Delete Approver Ranks")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
						
			//Actual logic for this method
			repo.deleteById(reqData.getId());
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
			
			//XXX: Uncomment this once the UI integration is ready for LIST request
//			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
//			String reqDataJson = mapper.writeValueAsString(contentNode);
//			List<ApproverRanks> reqData = mapper.readValue(reqDataJson, new TypeReference<List<ApproverRanks>>(){});
			
			//Reading the JSON request and pass it on entity
			ApproverRanks reqData = mapper.readValue(strReqJson, ApproverRanks.class);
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
					.activityName("Validate Approver Ranks")
					.activityDescription("Validate data for Approver Ranks")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);
			
			//Actual logic for this method
			return validateData(Collections.singletonList(reqData), httpMethod);
		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
	}

	@Override
	public Response validateData(List<ApproverRanks> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (ApproverRanks req : reqData) {
				switch (httpMethod) {
					case Constants.HTTP_POST: {
						if (StringUtils.isEmpty(req.getRidApprovalMatrix())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Approval Matrix");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if (amRepo.findById(req.getRidApprovalMatrix()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Approval Matrix", req.getRidApprovalMatrix());
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}						
						if (ObjectUtils.isEmpty(req.getApproverSeqNo())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approver Sequence Number");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (ObjectUtils.isEmpty(req.getApproverRankNo())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approver Rank Number");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						if (StringUtils.isEmpty(req.getCreateUserId())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create User ID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						}
						break;
					}
					case Constants.HTTP_PATCH: {
						if (StringUtils.isEmpty(req.getRidApproverRanks())) {
							msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Workflow Step RID");
							createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
						} else if(repo.findById(req.getRidApproverRanks()).isEmpty()) {
							msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Approver Rank", req.getRidApproverRanks());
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