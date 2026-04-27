//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LoggingServiceImpl				 		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Logging;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.data.types.LogLevels;
import com.finexcore.fcls.usc.repository.LoggingRepository;
import com.finexcore.fcls.usc.service.LoggingService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoggingServiceImpl implements LoggingService {

	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final LoggingRepository loggingRepository;

	@Override
	public Response updateLogLevel(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		MsgConfigResponse msgConfig;

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String moduleRid = (String) map.get("moduleRid");
		String logLevel = (String) map.get("logLevel");
		log.info("Module Rid : " + moduleRid);

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("module rid").subModuleRid("sub module rid").eventRid(null).userRid(userRid)
						.activityCode("UPLEVEL").activityName("Log Level Update")
						.activityDescription("This api is used to update Log Level for perticular module").build(),
				audit, "UPD");
		Logging loggingEntity = loggingRepository.findByModuleRid(moduleRid);

		if (loggingEntity == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Module Rid");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		if (!LogLevels.getCodeList().contains(logLevel)) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Log Level Code");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		if (loggingEntity.getLogLevelCode().equals(logLevel)) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "updated with current log Level");
			return CommonUtils.successResponse(msgConfig.getDesc(), loggingEntity);
		}
		loggingEntity.setLogLevelCode(logLevel);
		loggingRepository.save(loggingEntity);
		msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Log Level Updated");
		return CommonUtils.successResponse(msgConfig.getDesc(), loggingEntity);

	}

	@Override
	public Response markAsActiveInactive(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		MsgConfigResponse msgConfig;

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String moduleRid = (String) map.get("moduleRid");
		String isActive = (String) map.get("isActive");
		log.info("Module Rid : " + moduleRid);

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("module rid").subModuleRid("sub module rid").eventRid(null).userRid(userRid)
						.activityCode("UPLEVEL").activityName("Log Level Update")
						.activityDescription("This api is used to update Log Level for perticular module").build(),
				audit, "UPD");
		Logging loggingEntity = loggingRepository.findByModuleRid(moduleRid);

		if (loggingEntity == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Module Rid");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.debug("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		if (!Arrays.asList("Y", "N").contains(isActive)) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Activation code Suggesstion : [Y,N]");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}

		if (loggingEntity.getActive().equals(isActive)) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50,
					isActive.equals("Y") ? "Active" : "Inactive");
			return CommonUtils.successResponse(msgConfig.getDesc(), loggingEntity);
		}
		loggingEntity.setActive(isActive);
		loggingRepository.save(loggingEntity);
		msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				isActive.equals("Y") ? "Activated" : "Inactivated");
		return CommonUtils.successResponse(msgConfig.getDesc(), loggingEntity);

	}

	public void updateLogLevel() {
		Logging loggingEntity = this.loggingRepository.findByModuleRid("001MODSG336DW500000011750");
		LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
		Logger logger = context.getLogger("com.finexcore");
		logger.setLevel(Level.toLevel(loggingEntity.getLogLevelCode()));
	}

	
	//this method will be used to get all log level for all module
	//can use this for specific module by passing module Rid
	@Override
	public Response getAllLogLevel(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		MsgConfigResponse msgConfig;

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String moduleRid = (String) map.get("moduleRid");
		log.info("Module Rid : " + moduleRid);

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("module rid").subModuleRid("sub module rid").eventRid(null).userRid(userRid)
						.activityCode("FETLOGLEL").activityName("Fetch Log Level")
						.activityDescription("This api is used to Fetch Log Level").build(),
				audit, "UPD");
		List<Logging> loggingEntity = new ArrayList<Logging>();
		if(moduleRid != null)
			loggingEntity.add(loggingRepository.findByModuleRidAndActive(moduleRid,"Y"));
		else
			loggingEntity = loggingRepository.findByActive("Y");
		
		msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Log Level Fetched");
		return CommonUtils.successResponseList(msgConfig.getDesc(), loggingEntity);
		
	}
}
