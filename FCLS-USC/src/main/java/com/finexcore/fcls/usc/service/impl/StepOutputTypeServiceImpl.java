package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.StepOutputType;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.StepOutputTypeRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.StepOutputTypeService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StepOutputTypeServiceImpl implements StepOutputTypeService {

	private final StepOutputTypeRepository stepOutputTypeRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private MsgConfigResponse msgResp;

	@Override
	@SneakyThrows
	public Response validateStepOutputType(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object stepOutputTypes = map.get(Constants.DATA_ENTITY);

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
				.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid).activityCode("VALSTEPOUT")
				.activityName("Validate Step Output Type")
				.activityDescription("To validate StepOutputType using  stepOutputTypeCategoryRID and outputType code")
				.build(), auditObject, "CRE");
		List<StatusRespError> errorBuild = new ArrayList<>();
		if (stepOutputTypes instanceof List<?>) {

			for (Object outputTypeItem : (List<?>) stepOutputTypes) {
				StepOutputType StepOutputTypeObj = CommonUtils.extractObject(outputTypeItem, StepOutputType.class);

				StepOutputType fetchedData = this.stepOutputTypeRepository.findByStepOutputCategoryRidAndOutputTypeCode(
						StepOutputTypeObj.getStepOutputCategoryRid(), StepOutputTypeObj.getOutputTypeCode());
				if (fetchedData != null) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
							"StepOutputType");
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
		if (errorBuild.size() == 0) {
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
	public Response createStepOutputType(Object req) {
		Response validateResult = validateStepOutputType(req);
		if (validateResult.getStatusResponse().isSuccess()) {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object stepOutputTypes = map.get(Constants.DATA_ENTITY);

			CommonFields field = commonUtils.getCommonFields(req);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}

			String userRid = field.getUserRid();
			Audit auditObj = CommonUtils.extractObject(req, Audit.class);
			auditObj.setUserRid(userRid);

			commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid)
					.activityCode("CRESTEPOUT").activityName("Create StepOutputType")
					.activityDescription("To Create a new stepOutputType").build(), auditObj, "CRE");

			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Step Output Type");
			if (stepOutputTypes instanceof List<?>) {
				List<StepOutputType> stepOutputTypeResp = new ArrayList<StepOutputType>();
				for (Object typeItem : (List<?>) stepOutputTypes) {
					StepOutputType extractTypeObj = CommonUtils.extractObject(typeItem, StepOutputType.class);
					CommonUtils.createAuditFields(extractTypeObj, auditObj);
					stepOutputTypeResp.add(stepOutputTypeRepository.save(extractTypeObj.createNewInstance()));
				}
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), stepOutputTypeResp);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_48, msgConfig1.getDesc());
			}
		} else {
			return validateResult;
		}
	}

	@Override
	public Response getStepOutputTypes(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("FETSTEPOUT")
						.activityName("Fetch stepOutputType data")
						.activityDescription("This api is used to fetch the  data of stepOutputType").build(),
				audit, "CRE");

		StepOutputType reqObj = CommonUtils.extractObject(object, StepOutputType.class);
		List<StepOutputType> outputData = this.stepOutputTypeRepository.findAll(Example.of(reqObj));

		if (!outputData.isEmpty()) {
			return CommonUtils.successResponseList(MsgID.SM_MSG_ID_49, outputData);
		}

		return CommonUtils.successResponse(MsgID.SM_MSG_ID_48, null);

	}

}