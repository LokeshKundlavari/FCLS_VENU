//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: LabelDictionaryServiceImpl										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 17-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Example;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.entity.LabelDictionaryEntity;
import com.finexcore.fcls.usc.data.model.FetchLabelDictionaryDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.LabelDictionaryRepository;
import com.finexcore.fcls.usc.service.LabelDictionaryService;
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
public class LabelDictionaryServiceImpl implements LabelDictionaryService {
	
	private final LabelDictionaryRepository repo;
	private final MsgConfigService msgService;
	private final IpInformationImpl ipInfo;
	private MsgConfigResponse msgConfig;


	
	@Override
	public Response getData(Object req) {
		log.info("getData started..");
		String msg = "Successfully fetch the data";
		List<LabelDictionaryEntity> contents = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			LabelDictionaryEntity reqData = mapper.readValue(strReqJson, LabelDictionaryEntity.class);
			contents = repo.findAll(Example.of(reqData));
			log.info(contents + "");
			if (contents.size() > 0) {
				msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Labels");
				log.info("getData ended..");
				Map<String, String> resultMap = contents.stream().collect(
						Collectors.toMap(LabelDictionaryEntity::getFieldCode, LabelDictionaryEntity::getFieldLabel));
				return CommonUtils.successResponseMap(msgConfig.getDesc(), resultMap);
			} else {
				msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Data");
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
						StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
								.msgDisplay(msgConfig.getDesc()).build());
			}

		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}

	}

	@Override
	public Response create(Object req) {
		log.info("create started..");
		String msg = "Successfully performed the creation.";
		
		List<LabelDictionaryEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			LabelDictionaryEntity reqData = mapper.readValue(strReqJson, LabelDictionaryEntity.class);
			log.info(reqData+"");
			if (reqData != null) {
				Response val = validateData(Collections.singletonList(reqData), Constants.HTTP_POST);
				if (val != null && val.getStatusResponse() != null
						&& CollectionUtils.isEmpty(val.getStatusResponse().getErrors())) {
					reqData = reqData.createNewInstance();
					reqData.setCreateCountry(ipInfo.getCountry(reqData.getCreateIP()));
					reqData.setCreateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
					reqData.setCreateLocation(ipInfo.getLocation(reqData.getCreateIP()));
					reqData.setUpdateCountry(ipInfo.getCountry(reqData.getCreateIP()));
					reqData.setUpdateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
					reqData.setUpdateLocation(ipInfo.getLocation(reqData.getCreateIP()));
					repo.save(reqData);
					content.add(reqData);
				} else
					return val;
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Request Data");
				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
								StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
										.msgDisplay(msgConfig.getDesc()).build());
			}
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("create ended..");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "New Label");
		return CommonUtils.successResponseList(msgConfig.getDesc(), content);

	}

	@Override
	public Response update(Object req) {
		log.info("update started..");
		String msg = "Successfully performed update.";
		MsgConfigResponse msgConfig;
		List<LabelDictionaryEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			LabelDictionaryEntity reqData = mapper.readValue(strReqJson, LabelDictionaryEntity.class);
			LabelDictionaryEntity data = repo.findById(reqData.getId()).orElse(null);
			if (data != null) {
				Response val = validateData(Collections.singletonList(reqData), Constants.HTTP_PATCH);
				if (val != null && val.getStatusResponse() != null
						&& CollectionUtils.isEmpty(val.getStatusResponse().getErrors()) && val.getStatusResponse().isSuccess()) {
					CommonUtils.mergeObjects(data, reqData);
					data.update(data);
					data.setUpdateCountry(ipInfo.getCountry(reqData.getCreateIP()));
					data.setUpdateIP(ipInfo.getIpAddress(reqData.getCreateIP()));
					data.setUpdateLocation(ipInfo.getLocation(reqData.getCreateIP()));
					repo.save(data);
					content.add(data);
					msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Update");
				} else
					return val;
			} else
				msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Record");

		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("update ended..");
		return CommonUtils.successResponseList(msgConfig.getDesc(), content);
	}


	@Override
	public Response delete(Object req) {
		log.info("delete started..");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Update");
		String msg = "Successfully performed deletion.";
		List<LabelDictionaryEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			LabelDictionaryEntity reqData = mapper.readValue(strReqJson, LabelDictionaryEntity.class);
			repo.deleteById(reqData.getId());
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("delete ended..");
		return CommonUtils.successResponseList(msgConfig.getDesc(), content);
	}
	
	

	@Override
	public Response validate(Object req, String httpMethod) {
		log.info("validate started..");
		// String msg = "Successfully performed validation.";
		String msg = null;
		List<LabelDictionaryEntity> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(req);
			LabelDictionaryEntity reqData = mapper.readValue(strReqJson, LabelDictionaryEntity.class);
			ResponseEntity.ok(validateData(Collections.singletonList(reqData), httpMethod));
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		log.info("validate ended..");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
		return CommonUtils.successResponseList(msgConfig.getDesc(), content);
	}
	
	@Override
	public Response validateData(List<LabelDictionaryEntity> reqData, String httpMethod) {
		log.info("validateData started..");
		MsgConfigResponse msgConfig;

		String msg = "Successfully performed validation.";
		List<StatusRespError> errorList = new ArrayList<>();
		try {
			log.info(reqData+"");
			//Temporary:
			LabelDictionaryEntity req = reqData.get(0);
			switch (httpMethod) {
			case Constants.HTTP_POST: {
				return CommonUtils.successResponseList(msg, new ArrayList<LabelDictionaryEntity>());
			}
			case Constants.HTTP_PATCH: {				
				if(req.getRidLabelDictionary().isBlank()) {
					 msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "RID Label Dictionary");
					 return CommonUtils.failResponse(InternalMsgRespEnum.FAIL,
								StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
								.msgDisplay(msgConfig.getDesc()).build());
				}
				return CommonUtils.successResponseList(msg, new ArrayList<LabelDictionaryEntity>());
			}
			default:
				createErrorList("MSG002191",
						"Please provide valid the HTTP Method for validation. eg. [POST, PATCH] etc..", errorList);
			}

		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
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
	public Response fetchLabelDictionary(FetchLabelDictionaryDTO request) {
		MsgConfigResponse msgConfig;
		if(request == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Request");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}
		 List<LabelDictionaryEntity> result = repo.findByRidModuleAndRidSubModuleAndRidProductAndRidSubProductAndRidBranchAndRidTimeRegionAndRidDepartmentAndRidEvent(
                StringUtils.hasText(request.getRidModule()) ? request.getRidModule() : null,
                StringUtils.hasText(request.getRidSubModule()) ? request.getRidSubModule() : null,
                StringUtils.hasText(request.getRidProduct()) ? request.getRidProduct() : null,
                StringUtils.hasText(request.getRidSubProduct()) ? request.getRidSubProduct() : null,
                StringUtils.hasText(request.getRidBranch()) ? request.getRidBranch() : null,
                StringUtils.hasText(request.getRidTimeRegion()) ? request.getRidTimeRegion() : null,
                StringUtils.hasText(request.getRidDepartment()) ? request.getRidDepartment() : null,
                StringUtils.hasText(request.getRidEvent()) ? request.getRidEvent() : null
        );
		log.info(result+"");
		if(result.size() > 0) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Labels");
			log.info("getData ended..");
			Map<String,String> resultMap = result.stream()
            .collect(Collectors.toMap(LabelDictionaryEntity::getFieldCode, LabelDictionaryEntity::getFieldLabel));
			return CommonUtils.successResponseMap(msgConfig.getDesc(), resultMap);
		}else {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Data");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}		 
	}


	
}
