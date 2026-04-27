//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StepOutputCategoryServiceImpl				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Aravindu		                              //
//		Written on                      : 18 June 2024            				      //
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

import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.StepOutputCategory;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.StepOutputCategoryRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.StepOutputCategoryService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StepOutputCategoryServiceImpl implements StepOutputCategoryService {

	private final StepOutputCategoryRepository stepOutputCategoryRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private MsgConfigResponse msgResp;

	@Override
	@SneakyThrows
	public Response validateStepOutputCategory(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object stepOutputCategories = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(req);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(req, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("VALSOC")
						.activityName("Validate Step Output Category")
						.activityDescription("To validate Step OutputCategory using the RID").build(),
				auditObject, "CRE");

		List<StatusRespError> errorBuild = new ArrayList<>();

		if (stepOutputCategories instanceof List<?>) {
			for (Object outputCategoryItem : (List<?>) stepOutputCategories) {
				StepOutputCategory stepOutputCategoryObj = CommonUtils.extractObject(outputCategoryItem,
						StepOutputCategory.class);
				StepOutputCategory fetchedData = this.stepOutputCategoryRepository
						.findByOutputCategoryCode(stepOutputCategoryObj.getOutputCategoryCode());

				if (fetchedData != null) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
							"StepOutputCategory");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
					log.error("Error occurred : {}", errorBuild);
				}

			}
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

		if (errorBuild.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
		}
	}

	@Override
	@SneakyThrows
	public Response createStepOutputCategory(Object req) {

		Response validationResponse = validateStepOutputCategory(req);
		if (!validationResponse.getStatusResponse().isSuccess()) {
			return validationResponse;
		}

		Map<String, Object> map = CommonUtils.getMap(req);
		Object stepOutputCategories = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(req);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		Audit auditObject = CommonUtils.extractObject(req, Audit.class);
		auditObject.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMRECUUJ3700000012460").eventRid(null).userRid(userRid).activityCode("CRESOC")
				.activityName("Create Step Output Categories")
				.activityDescription("To Create a new Step Output Category").build(), auditObject, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Step Output Categories");
		if (stepOutputCategories != null && stepOutputCategories instanceof List
				&& !((List<?>) stepOutputCategories).isEmpty()) {
			List<StepOutputCategory> stepOutputCategoryResp = new ArrayList<>();
			for (Object categoryItem : (List<?>) stepOutputCategories) {
				StepOutputCategory extractCategoryObj = CommonUtils.extractObject(categoryItem,
						StepOutputCategory.class);
				extractCategoryObj.setCreateUserId(userRid);
				CommonUtils.createAuditFields(extractCategoryObj, auditObject);
				StepOutputCategory createdStepOutputCategory = stepOutputCategoryRepository
						.save(extractCategoryObj.createNewInstance());
				stepOutputCategoryResp.add(createdStepOutputCategory);
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), stepOutputCategoryResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_48, msgConfig1.getDesc());
		}
	}

	@Override
	public Response getAllStepOutputCategories(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		StepOutputCategory stepOutputCategoryObj = CommonUtils.extractObject(object, StepOutputCategory.class);
		stepOutputCategoryObj.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("GETALLSOC")
				.activityName("Get all StepOutputCategories").activityDescription("To get all stepOutputCategories")
				.build(), stepOutputCategoryObj, "CRE");
		
		StepOutputCategory reqObj=CommonUtils.extractObject(object, StepOutputCategory.class);
		List<StepOutputCategory> fetchedData = this.stepOutputCategoryRepository.findAll(Example.of(reqObj));
		
		if (fetchedData.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
					"StepOutputCategory");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"StepOutputCategories");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		}
	}

}