//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FilterConditionServiceImpl				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.service.FilterConditionService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FilterConditionServiceImpl implements FilterConditionService {

	private final FilterConditionRepository filterConditionRepository;
	private final UserTableFilterRepository userTableFilterRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final AppConfig appConfig;

	@Override
	public Response create(Object req) {
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object filterConditions = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			String suppressWarnings = (String) map.get("suppressWarnings");
			boolean auditIndicator = true;
			if (filterConditions instanceof List<?>) {

				Response validate = validateData(
						CommonUtils.extractListOfObjects(filterConditions, FilterCondition.class), "CREATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<FilterCondition> result = new ArrayList<>();
				for (Object filterConditionObj : (List<?>) filterConditions) {
					FilterCondition filterCondition = CommonUtils.extractObject(filterConditionObj,
							FilterCondition.class);
					filterCondition.setCreateUserId(userRid);
					if (auditIndicator) {
						commonUtils
								.createAuditRecord(
										Audit.builder().moduleRid("001MODSG336DW500000011750")
												.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid)
												.activityCode("FLTRCONCRE").activityName("Create Filter Condition")
												.activityDescription(
														"This api is used to create a condition for a filter")
												.build(),
										filterCondition, "CRE");
						auditIndicator = false;
					}

					result.add(this.filterConditionRepository.save(filterCondition.createNewInstance()));

				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
						"Filter conditions");
				return CommonUtils.successResponseList(msgConfig.getDesc(), result);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
			}

		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG00").msgDisplay(msg).build());
		}

	}

	@Override
	public Response update(Object req) {
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object filterConditions = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String suppressWarnings = (String) map.get("suppressWarnings");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			boolean auditIndicator = true;
			if (filterConditions instanceof List<?>) {

				Response validate = validateData(
						CommonUtils.extractListOfObjects(filterConditions, FilterCondition.class), "UPDATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<FilterCondition> result = new ArrayList<>();
				for (Object filterConditionObj : (List<?>) filterConditions) {
					FilterCondition filterCondition = CommonUtils.extractObject(filterConditionObj,
							FilterCondition.class);
					filterCondition.setUpdateUserId(userRid);
					if (auditIndicator) {
						commonUtils
								.createAuditRecord(
										Audit.builder().moduleRid("001MODSG336DW500000011750")
												.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid)
												.activityCode("FLTRCONUPD").activityName("Update Filter Condition")
												.activityDescription(
														"This api is used to update condition for a filter")
												.build(),
										filterCondition, "UPD");
						auditIndicator = false;
					}

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"filter condition");
					FilterCondition fetchedData = this.filterConditionRepository
							.findById(filterCondition.getFilterConditionRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					fetchedData = CommonUtils.mergeObjects(fetchedData, filterCondition);
					this.filterConditionRepository.save(fetchedData);

				}
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
						"Filter conditions updated");
				return CommonUtils.successResponseList(msgConfig1.getDesc(), result);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
			}

		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG00").msgDisplay(msg).build());
		}

	}

	@Override
	public Response delete(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		RidDTO filterConditionRids = CommonUtils.extractObject(req, RidDTO.class);
		FilterCondition filterCondition = CommonUtils.extractObject(req, FilterCondition.class);
		filterCondition.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("FLTRCONDEL")
						.activityName("Delete Filter Condition")
						.activityDescription("This api is used to delete conditions of a filter").build(),
				filterCondition, "UPD");

		this.filterConditionRepository.deleteAllById(filterConditionRids.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted the records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response validate(Object req, String httpMethod) {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object filterConditions = map.get(Constants.DATA_ENTITY);
		List<StatusRespError> errorMessages = new ArrayList<>();
		if (filterConditions instanceof List<?>) {

			Response validatedData = this.validateData(
					CommonUtils.extractListOfObjects(filterConditions, FilterCondition.class), httpMethod);
			if (!validatedData.getStatusResponse().isSuccess()) {
				errorMessages.addAll(validatedData.getStatusResponse().getErrors());
			}

			if (errorMessages.isEmpty()) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
			return CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorMessages);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	@Override
	public Response validateData(List<FilterCondition> req, String methodName) {

		List<StatusRespError> errorBuild = new ArrayList<>();

		for (FilterCondition filterCondition : req) {
			switch (methodName) {
			case "CREATE":
				if (CommonUtils.checkIfEmpty(filterCondition.getFieldCode())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
							.msgDisplay("Feild code cannot be empty for condition "+filterCondition.getSequence()).build());
				}
				if (CommonUtils.checkIfEmpty(filterCondition.getOperator())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
							.msgDisplay("Operator cannot be empty for condition "+filterCondition.getSequence()).build());
				}
				if (CommonUtils.checkIfEmpty(filterCondition.getSequence())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Sequence number cannot be empty").build());
				}

				if (CommonUtils.checkIfEmpty(filterCondition.getUserTableFilterRid().getUserTableFilterRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Filter RID cannot be empty").build());
				}
				if (!CommonUtils.checkIfEmpty(filterCondition.getUserTableFilterRid().getUserTableFilterRid())) {
					boolean checkFilter = this.userTableFilterRepository
							.existsById(filterCondition.getUserTableFilterRid().getUserTableFilterRid());
					if (!checkFilter) {
						errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002034")
								.msgDisplay("Invalid Filter RID").build());
					}
				}

				break;

			case "UPDATE":
				if (CommonUtils.checkIfEmpty(filterCondition.getFieldCode())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
							.msgDisplay("Feild code cannot be empty for condition "+filterCondition.getSequence()).build());
				}
				if (CommonUtils.checkIfEmpty(filterCondition.getFieldCode())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Filter condition RID cannot be empty").build());
				}
				if (CommonUtils.checkIfEmpty(filterCondition.getOperator())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
							.msgDisplay("Operator cannot be empty for condition "+filterCondition.getSequence()).build());
				}
				if (CommonUtils.checkIfEmpty(filterCondition.getSequence())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Sequence number cannot be empty").build());
				}
				break;
			default:
				// will be given by lakshit
				System.out.println("Validations from UI");
				break;
			}
			log.info("validateData ended..");
		}

		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);

	}

	@Override
	public Response getData(Object req) {
		return null;
	}

}
