//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BlockedSettingServiceImpl				      //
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

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.BlockedSetting;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BlockedSettingRepository;
import com.finexcore.fcls.usc.service.BlockedSettingService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlockedSettingServiceImpl implements BlockedSettingService {

	private final BlockedSettingRepository blockedSettingRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createBlockedSetting(Object blockedSettings) {
		Map<String, Object> map = CommonUtils.getMap(blockedSettings);
		Object blockedSetting = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(blockedSettings);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Blocked Settings");
		List<BlockedSetting> blockedSettingsResp = new ArrayList<BlockedSetting>();
		if (blockedSetting instanceof List<?>) {

			for (Object blockedSettingItem : (List<?>) blockedSetting) {
				BlockedSetting extractBlockedSettingObj = CommonUtils.extractObject(blockedSettingItem,
						BlockedSetting.class);
				extractBlockedSettingObj.setCreateUserId(userRid);
				BlockedSetting createblockedSetting1 = createBlockedSettingBusinessLogic(extractBlockedSettingObj);
				blockedSettingsResp.add(createblockedSetting1);
				if (counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("FILTER SUB MODULE RID")
									.eventRid(null).userRid(userRid).activityCode("CRETSBRN")
									.activityName("Create Blocked Settings")
									.activityDescription("To Create a new Blocked Settings").build(),
							extractBlockedSettingObj, "CRE");
					counter++;
				}
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), blockedSettingsResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	private BlockedSetting createBlockedSettingBusinessLogic(BlockedSetting blockedSetting) {
		BlockedSetting fetchedData = this.blockedSettingRepository
				.findByParameterTypeAndParameter(blockedSetting.getParameterType(), blockedSetting.getParameter());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_41, "parameter");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_41,
					msgConfig.getDesc());
		}
		blockedSetting.setCreateCountry(ipInfo.getCountry(blockedSetting.getCreateIP()));
		blockedSetting.setCreateIP(ipInfo.getIpAddress(blockedSetting.getCreateIP()));
		blockedSetting.setCreateLocation(ipInfo.getLocation(blockedSetting.getCreateIP()));
		blockedSetting.setUpdateCountry(ipInfo.getCountry(blockedSetting.getCreateIP()));
		blockedSetting.setUpdateIP(ipInfo.getIpAddress(blockedSetting.getCreateIP()));
		blockedSetting.setUpdateLocation(ipInfo.getLocation(blockedSetting.getCreateIP()));	
		return this.blockedSettingRepository.save(blockedSetting.createNewInstance());
	}

	@SneakyThrows
	@Override
	public Response getBlockedSettings(Object blockedSetting) {

		Map<String, Object> map = CommonUtils.getMap(blockedSetting);
		CommonFields field = commonUtils.getCommonFields(blockedSetting);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String filterType = (String) map.get("filterType");

		BlockedSetting blockedSettingObj = CommonUtils.extractObject(blockedSetting, BlockedSetting.class);
		blockedSettingObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("GETALLBLCKSTG")
						.activityName("Get all BlockedSettings")
						.activityDescription("To get all BlockedSettings based on its FilterType").build(),
				blockedSettingObj, "CRE");

		if ("ALL".equals(filterType)) {
			List<BlockedSetting> findAll = this.blockedSettingRepository.findAll();
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Blocked Settings");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), findAll);
		} else if ("ACT".equals(filterType)) {
			List<BlockedSetting> findAll = this.blockedSettingRepository.findByIsActive("Y");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"Activated blocked settings");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), findAll);
		} else if ("INACT".equals(filterType)) {
			List<BlockedSetting> findAll = this.blockedSettingRepository.findByIsActive("N");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"Inactivated blocked settings");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), findAll);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}

	}

	@SneakyThrows
	@Override
	public Response activateOrInactivateBlockedSettings(Object blockedsettingReq) {

		Map<String, Object> map = CommonUtils.getMap(blockedsettingReq);

		CommonFields field = commonUtils.getCommonFields(blockedsettingReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String actType = (String) map.get("actType");

		BlockedSetting blockedsettingObj = CommonUtils.extractObject(blockedsettingReq, BlockedSetting.class);
		blockedsettingObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTBLCKSTG")
						.activityName("Activate or Inactivate Blocked Settings")
						.activityDescription("Activate or Inactivate Blocked Settings").build(),
				blockedsettingObj, "CRE");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "blocked setting");
		BlockedSetting fetchedData = this.blockedSettingRepository.findById(blockedsettingObj.getBlockedSettingRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		String isActive = fetchedData.getIsActive();

		if ("ACT".equals(actType)) {

			if ("N".equals(isActive)) {
				fetchedData.setIsActive("Y");
				CommonUtils.updateAuditFields(fetchedData, blockedsettingObj);
				this.blockedSettingRepository.save(fetchedData);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);

			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else if ("INACT".equals(actType)) {
			if ("Y".equals(isActive)) {
				fetchedData.setIsActive("N");
				CommonUtils.updateAuditFields(fetchedData, blockedsettingObj);
				this.blockedSettingRepository.save(fetchedData);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);

			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "inactive");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}

	}

}
