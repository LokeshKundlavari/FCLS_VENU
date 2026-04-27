//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TitleServiceImpl							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023          						  //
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
import com.finexcore.fcls.usc.data.entity.Title;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.TitleRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TitleService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TitleServiceImpl implements TitleService {

	private final TitleRepository titleRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response createTitles(Object titles) {
		Map<String, Object> map = CommonUtils.getMap(titles);
		Object title = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		if (title instanceof List<?>) {
			List<Title> titleResp = new ArrayList<Title>();
			for (Object titleItem : (List<?>) title) {
				Title titleObj = CommonUtils.extractObject(titleItem, Title.class);
				titleObj.setCreateUserId(userRid);
				Title title1 = createTitleBusinessLogic(titleObj);
				titleResp.add(title1);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("").eventRid(null).userRid(userRid).activityCode("CRETTITL")
									.activityName("Create Title").activityDescription("To create a new title").build(),titleObj,"CRE");
					counter++;
				}
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Title");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), titleResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig1.getDesc());
		}
		
	}

	private Title createTitleBusinessLogic(Title title1) {
		Title fetchedData = this.titleRepository.findByTitleCode(title1.getTitleCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Title Code");
			log.error("Error occurred : {}", msgConfig);
			throw new CustomException(msgConfig.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_42,
					msgConfig.getDesc());
		}

		title1.setCreateCountry(ipInfo.getCountry(title1.getCreateIP()));
		title1.setCreateIP(ipInfo.getIpAddress(title1.getCreateIP()));
		title1.setCreateLocation(ipInfo.getLocation(title1.getCreateIP()));
		title1.setUpdateCountry(ipInfo.getCountry(title1.getCreateIP()));
		title1.setUpdateIP(ipInfo.getIpAddress(title1.getCreateIP()));
		title1.setUpdateLocation(ipInfo.getLocation(title1.getCreateIP()));
		Title savedData = this.titleRepository.save(title1.createNewInstance());
		return (savedData);
	}
	
	@Override
	public Response activateOrInactivateTitle(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String actType = (String) map.get("actType");
		Title titleObj = CommonUtils.extractObject(object, Title.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		titleObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("").eventRid(null).userRid(userRid).activityCode("ACTINACTTITL")
			.activityName("Activate or Inactivate Title").activityDescription("To activate or inactivate title based on its RID").build(),titleObj,"UPD");
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Title");
		Title title = this.titleRepository.findById(titleObj.getTitleRid()).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		if ("ACT".equals(actType)) {
			if ("N".equals(title.getIsActive())) {
				title.setIsActive("Y");
				title.setUpdateCountry(ipInfo.getCountry(titleObj.getCreateIP()));
				title.setUpdateIP(ipInfo.getIpAddress(titleObj.getCreateIP()));
				title.setUpdateLocation(ipInfo.getLocation(titleObj.getCreateIP()));
				this.titleRepository.save(title);
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		} else if ("INACT".equals(actType)) {
			if ("Y".equals(title.getIsActive())) {
				title.setIsActive("N");
				title.setUpdateCountry(ipInfo.getCountry(titleObj.getCreateIP()));
				title.setUpdateIP(ipInfo.getIpAddress(titleObj.getCreateIP()));
				title.setUpdateLocation(ipInfo.getLocation(titleObj.getCreateIP()));
				this.titleRepository.save(title);
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		}

		else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getDesc())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);

		}
	}

	@Override
	public Response getAllTitles(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		Title titleObj = CommonUtils.extractObject(object, Title.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		titleObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
			Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("").eventRid(null).userRid(userRid).activityCode("GETTITL")
			.activityName("Get all Titles").activityDescription("To get all titles based on its RID").build(),titleObj,"CRE");
	
		List<Title> titles = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			titles = this.titleRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			titles = this.titleRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			titles = this.titleRepository.findByIsActive("N");
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (titles.isEmpty()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Title");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponse(msgConfig1.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Titles");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponseList(msgConfig1.getDesc(), titles);
		}
	}

}
