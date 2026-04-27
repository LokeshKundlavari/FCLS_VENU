//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApprovalMatrixService.java                  //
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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.*;
import com.finexcore.fcls.usc.data.model.*;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.*;
import com.finexcore.fcls.usc.service.ApprovalMatrixService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalMatrixServiceImpl implements ApprovalMatrixService {

	private final ApprovalMatrixRepository repo;
	private final ApproverRanksRepository repoRanks;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;

	private MsgConfigResponse msgResp;
	private final IpInformationImpl ipInfo;

	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final FilterConditionRepository filterConditionRepository;

	private final ModuleRepository modRepo;
	private final SubModuleRepository subModRepo;
	private final EventsRepository eventRepo;
	private final WorkflowsRepository wfRepo;
	private final WorkflowStepsRepository wfStepRepo;

	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<ApprovalMatrix> contents = new ArrayList<>();
		List<ApproverRanks> ranks = new ArrayList<>();
		List<ApprovalMatrixDTO> approvalMatrixDTOList = new ArrayList<>();
		ApprovalMatrixRankInquireDTO inquiryDTO = new ApprovalMatrixRankInquireDTO();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFields(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ApprovalMatrix reqData = mapper.readValue(strReqJson, ApprovalMatrix.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMB8IJNZT300000012500")
					.eventRid(null)
					.userRid(field.getUserRid())
					.activityCode("GETDATA")
					.activityName("Get Data")
					.activityDescription("Get data of Approval Matrix")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			// Actual logic for this method
			contents = repo.findAll(Example.of(reqData));
			if (CollectionUtils.isEmpty(contents)) {
				msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_48, "Record");
			} else {
				for (ApprovalMatrix matrix : contents) {
					ranks = repoRanks.findByRidApprovalMatrix(matrix.getRidApprovalMatrix());

					// Assuming 'getApproverRankNo()' and 'getApproverSeqNo()' return String values
					Integer[] rankNo = ranks.stream().map(approverRanks -> approverRanks.getApproverRankNo())
							.toArray(Integer[]::new);

					log.info("rankNo: " + rankNo);

					// Modified By: Lakshit
					// Assuming 'setRanks()' method expects an Integer array
					matrix.setRanks(rankNo);
					ApprovalMatrixDTO approvalMatrixDTO = new ApprovalMatrixDTO();
					approvalMatrixDTO.setApprovalMatrix(matrix);
					approvalMatrixDTO.setApprovalRankListData(ranks);
					approvalMatrixDTOList.add(approvalMatrixDTO);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		inquiryDTO.setApprovalMatrixDTO(approvalMatrixDTOList);
		log.info("getData ended..");
		return CommonUtils.successResponse(msg, inquiryDTO);
	}

	@Override
	public Response create(Object req) {
		log.info("create started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Created");
		List<ApprovalMatrix> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFields(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			
			//Uncomment this once the UI integration is ready for LIST request
//			ArrayNode contentNode = (ArrayNode) rootNode.get(Constants.DATA_ENTITY);
//			String reqDataJson = mapper.writeValueAsString(contentNode);
//			List<ApprovalMatrix> reqData = mapper.readValue(reqDataJson, new TypeReference<List<ApprovalMatrix>>(){});
			
			//Reading the JSON request and pass it on entity
			ApprovalMatrix reqData = mapper.readValue(strReqJson, ApprovalMatrix.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMB8IJNZT300000012500")
					.eventRid("001EVEK756FVNF00000011980")
					.userRid(field.getUserRid())
					.activityCode("CREDATA")
					.activityName("Create Approval Matrix")
					.activityDescription("Create data for Approval Matrix")
					.createUserId(field.getUserRid())
					.createCountry(ipInfo.getCountry())
					.createLocation(ipInfo.getLocation())
					.createIP(ipInfo.getIpAddress())
					.build(), reqData);

			// Actual logic for this method
			Response val = validateData(Collections.singletonList(reqData), Constants.HTTP_POST);
			if (CommonUtils.validationResult(val)) {
				reqData = reqData.createNewInstance();
				reqData.setCreateCountry(ipInfo.getCountry(reqData.getCreateIP()));
				reqData.setCreateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
				reqData.setCreateLocation(ipInfo.getLocation(reqData.getCreateIP()));
				reqData.setUpdateCountry(ipInfo.getCountry(reqData.getCreateIP()));
				reqData.setUpdateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
				reqData.setUpdateLocation(ipInfo.getLocation(reqData.getCreateIP()));
				repo.save(reqData);
				content.add(reqData);
				
				//Uncomment this once the UI integration is ready for LIST request
//				for (ApprovalMatrix data : reqData) {
//					data = data.createNewInstance();
//					data.setCreateCountry(ipInfo.getCountry(data.getCreateIP()));
//					data.setCreateIP(ipInfo.getIpAddress(data.getCreateIP()));
//					data.setCreateLocation(ipInfo.getLocation(data.getCreateIP()));
//					data.setUpdateCountry(ipInfo.getCountry(data.getCreateIP()));
//					data.setUpdateIP(ipInfo.getIpAddress(data.getCreateIP()));
//					data.setUpdateLocation(ipInfo.getLocation(data.getCreateIP()));
//					repo.save(data);
//					content.add(data);
//				}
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
		List<ApprovalMatrixRankInquireDTO> inquiryDTO = new ArrayList<>();
		try {
			ObjectMapper mapper = ObjectMapperConfig.getObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFields(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on DTO
			ApprovalMatrixRankInquireDTO reqDataDTO = mapper.readValue(strReqJson, ApprovalMatrixRankInquireDTO.class);
			if (ObjectUtils.isEmpty(reqDataDTO)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMB8IJNZT300000012500")
							.eventRid(null).userRid(field.getUserRid()).activityCode("UPDDATA")
							.activityName("Update Data").activityDescription("Update data for Approval Matrix").build(),
					reqDataDTO);

			// Modified By: Lakshit
			// Actual logic for this method
			List<ApprovalMatrixDTO> approvalMatrixDTO = reqDataDTO.getApprovalMatrixDTO();
			for (ApprovalMatrixDTO dataDTO : approvalMatrixDTO) {
				ApprovalMatrixRankInquireDTO approvalMatrixRankInquireDTOUpdate = new ApprovalMatrixRankInquireDTO();
				ApprovalMatrixDTO approvalMatrixDTOUpdate = new ApprovalMatrixDTO();
				if (dataDTO.getApprovalMatrix() != null) {
					Optional<ApprovalMatrix> optioanlData = repo
							.findById(dataDTO.getApprovalMatrix().getRidApprovalMatrix());
					if (optioanlData.isPresent()) {
						ApprovalMatrix entity = optioanlData.get();
						CommonUtils.mergeObjects(entity, dataDTO.getApprovalMatrix());
						CommonUtils.updateAuditFields(entity, dataDTO);
						entity.setUpdateCountry(ipInfo.getCountry(entity.getCreateIP()));
						entity.setUpdateIP(ipInfo.getIpAddress(entity.getCreateIP()));
						entity.setUpdateLocation(ipInfo.getLocation(entity.getCreateIP()));
						repo.save(entity);
						approvalMatrixDTOUpdate.setApprovalMatrix(entity);
					}
					List<ApproverRanks> rankList = dataDTO.getApprovalRankListData();
					if (rankList.size() > 0) {
						repoRanks.deleteByRidApprovalMatrix(dataDTO.getApprovalMatrix().getRidApprovalMatrix());
						List<ApproverRanks> rankListUpdate = new ArrayList<>();
						for (ApproverRanks rank : rankList) {
							rank = rank.createNewInstance();
							rank.setUpdateCountry(ipInfo.getCountry(rank.getCreateIP()));
							rank.setUpdateIP(ipInfo.getIpAddress(rank.getCreateIP()));
							rank.setUpdateLocation(ipInfo.getLocation(rank.getCreateIP()));
							repoRanks.save(rank);
							rankListUpdate.add(rank);
						}
						approvalMatrixDTOUpdate.setApprovalRankListData(rankListUpdate);
					} else {
						msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
								StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
										.msgDisplay(msgResp.getDesc()).build());
					}
				} else {
					msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
							StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
									.msgDisplay(msgResp.getDesc()).build());
				}
				approvalMatrixRankInquireDTOUpdate.setApprovalMatrixDTO(approvalMatrixDTO);
				inquiryDTO.add(approvalMatrixRankInquireDTOUpdate);
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("update ended..");
		return CommonUtils.successResponseList(msg, inquiryDTO);
	}

	@Override
	public Response delete(Object req) {
		log.info("delete started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Deleted");
		List<ApprovalMatrix> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFields(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ApprovalMatrix reqData = mapper.readValue(strReqJson, ApprovalMatrix.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(
					Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMB8IJNZT300000012500")
							.eventRid(null).userRid(field.getUserRid()).activityCode("DLTDATA")
							.activityName("Delete Data").activityDescription("Delete data for Approval Matrix").build(),
					reqData);

			// Actual logic for this method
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

			// Validating the additional required fields
			JsonNode rootNode = mapper.readTree(strReqJson);
			CommonFields field = commonUtils.getCommonFields(rootNode);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Reading the JSON request and pass it on entity
			ApprovalMatrix reqData = mapper.readValue(strReqJson, ApprovalMatrix.class);
			if (ObjectUtils.isEmpty(reqData)) {
				msgResp = msgService.getMsgDisplayWithOutParam(MsgID.SM_MSG_ID_60);
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			// Performing audit
			commonUtils.auditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMB8IJNZT300000012500").eventRid(null).userRid(field.getUserRid())
					.activityCode("VLDDATA").activityName("Validate Data")
					.activityDescription("Validate data for Approval Matrix").build(), reqData);
			
			commonUtils.auditRecord(Audit.builder()
					.moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMB8IJNZT300000012500")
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

			// Actual logic for this method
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
	public Response validateData(List<ApprovalMatrix> reqData, String httpMethod) {
		log.info("validateData started..");
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			for (ApprovalMatrix req : reqData) {
				switch (httpMethod) {
				case Constants.HTTP_POST: {
					if (StringUtils.isEmpty(req.getRidModule())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Module");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (modRepo.findById(req.getRidModule()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Module", req.getRidModule());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getRidSubModule())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of SubModule");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (subModRepo.findById(req.getRidSubModule()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Sub Module", req.getRidSubModule());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getRidWorkflow())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Workflow");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (wfRepo.findById(req.getRidWorkflow()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Workflow", req.getRidWorkflow());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getRidEventStep())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "RID of Workflow Step");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if (!wfStepRepo.existsByRidWorkflowStepsAndRidWorkflow(req.getRidEventStep(), req.getRidWorkflow())) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Workflow Step", req.getRidEventStep());
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approval Matrix Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getName())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approval Matrix Name");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getDesc())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Description");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsCreatorApprove())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Creator Approve [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsProcessorApprove())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Processor Approve [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getIsSequentialApproval())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Sequential Approve [Y/N]");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getBranchCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Branch Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getDeptCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Department Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getCurrencyCode())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Currency Code");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (req.getNoOfApprovers() == null || req.getNoOfApprovers() <= 0) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Number of Approvers");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (CommonUtils.isNullOrZero(req.getEventAmount())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Event Amount");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (CommonUtils.isNullOrZero(req.getShareAmount())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Share Amount");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (req.getApproverGrade() == null || req.getApproverGrade() <= 0) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approver Grade");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					if (StringUtils.isEmpty(req.getCreateUserId())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Create User ID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					}
					break;
				}
				case Constants.HTTP_PATCH: {
					if (StringUtils.isEmpty(req.getRidApprovalMatrix())) {
						msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61, "Approval Matrix RID");
						createErrorList(msgResp.getId(), msgResp.getDesc(), errorList);
					} else if(repo.findById(req.getRidApprovalMatrix()).isEmpty()) {
						msgResp = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_90, "Approval Matrix", req.getRidApprovalMatrix());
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

	@Override
	public Response getFilteredApprovalMatrix(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMB8IJNZT300000012500")
						.eventRid(null).userRid(userRid).activityCode("APMFLTDTA")
						.activityName("Fetch approval matrix filtered data")
						.activityDescription("This api is used to fetch the filtered data of approval matrix").build(),
				userFilter, "CRE");

		List<ApprovalMatrix> entireData = this.repo.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<ApprovalMatrix> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<ApprovalMatrix> filterEvaluator = new FilterEvaluator<>(filterConditions);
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
				return CommonUtils.successResponseList("Fetched the approval matrix filtered data successfully",
						filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the approval matrix filtered data successfully",
					filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the approval matrix data successfully", entireData);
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
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMB8IJNZT300000012500")
								.eventRid(null).userRid(field.getUserRid()).activityCode("UPDAPMSTAT")
								.activityName("Update approval matrix business object status")
								.activityDescription(
										"This api is used to update approval matrix business object status")
								.build(),
						auditObject, "CRE");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		ApprovalMatrix approvalMatrix = this.repo.findById(obj.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Approval Matrix RID"));

		// XXX: Commented it out as this is not existing in oracle. @Charm 13March2024
//		approvalMatrix.setMainStatus(obj.getMainStatus());
//		approvalMatrix.setSubStatus(obj.getSubStatus());
		this.repo.save(approvalMatrix);

		EventsEntity event = this.eventRepo.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			// call the complete update
		}

		return CommonUtils.successResponse("Approval Matrix status updated successfully", null);
	}

	@Override
	public Response generateOrderNumber(Object object) {
	    String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_48, "Record");
	    ApprovalMatrix obj = CommonUtils.extractObject(object, ApprovalMatrix.class);
	    List<ApprovalMatrix> approvalMatrixList = this.repo.findByRidSubModuleAndRidWorkflow(obj.getRidSubModule(),
	            obj.getRidWorkflow());
	    if (approvalMatrixList.isEmpty()) {
	        return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
	                StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
	    }

	    List<Integer> orderNoList = new ArrayList<>();
	    for (ApprovalMatrix approvalMatrix : approvalMatrixList) {
	        orderNoList.add(approvalMatrix.getOrderNo());
	    }
	    Integer maxOrderNumber = Collections.max(orderNoList, null);
	    return CommonUtils.successResponse("Max order number generated successfully", maxOrderNumber + 1);
	}
	
}