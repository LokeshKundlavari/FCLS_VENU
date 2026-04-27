//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : NoticeTemplateServiceImpl					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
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

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.NoticeTemplate;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.NoticeTemplateService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class NoticeTemplateServiceImpl implements NoticeTemplateService {

	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private MsgConfigResponse msgResp;
	private final NoticeTemplateRepository noticeTemplateRepository;

	@Override
	public Response createNoticeTemplate(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);
		Object templates = map.get(Constants.DATA_ENTITY);

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("CRENOTCTEM")
				.activityName("Create Notice Template")
				.activityDescription("This api is used to create notice template").build(), auditObject, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Email Template");
		if (templates instanceof List && !((List<?>) templates).isEmpty()) {
			List<NoticeTemplate> templatesResp = new ArrayList<NoticeTemplate>();
			for (Object templateItem : (List<?>) templates) {
				NoticeTemplate noticeTemplate = CommonUtils.extractObject(templateItem, NoticeTemplate.class);

				NoticeTemplate existingCode = this.noticeTemplateRepository
						.findByEventRidAndTemplateCode(noticeTemplate.getEventRid(), noticeTemplate.getTemplateCode());
				if (existingCode != null) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
							"Template code for this event");
					log.error("Error occurred : {}", msgConfig1);
					throw new CustomException(msgConfig1.getMsgType(), "Resource Already Exists Exception",
							MsgID.SM_MSG_ID_37, msgConfig1.getDesc());
				}

				noticeTemplate.setConfigurationRid("CH00000008");
				noticeTemplate.setIsDefault("Y");
				CommonUtils.createAuditFields(noticeTemplate, auditObject);
				NoticeTemplate savedData = this.noticeTemplateRepository.save(noticeTemplate.createNewInstance());
				templatesResp.add(savedData);
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), templatesResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_48, msgConfig1.getDesc());
		}
	}

}
