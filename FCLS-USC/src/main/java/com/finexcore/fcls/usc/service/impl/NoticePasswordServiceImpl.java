//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : NoticePasswordServiceImpl					  //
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.NoticePassword;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.NoticePasswordRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.NoticePasswordService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoticePasswordServiceImpl implements NoticePasswordService {

	private final NoticePasswordRepository noticePasswordRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private MsgConfigResponse msgResp;

	@Override
	public String generateNoticePassword(Map<String, Object> data) {
		NoticePassword noticePassword = this.noticePasswordRepository.findByIsActive("Y");
		if (noticePassword != null) {
			String passwordFormat = noticePassword.getPasswordFormat();
			return generateDynamicPassword(passwordFormat, data);
		}
		log.info("No active notice password record found");
		return null;
	}

	public String generateDynamicPassword(String format, Map<String, Object> variables) {

		List<Map<String, Object>> components = parseFormatString(format);

		log.info("Componenets : " + components);

		StringBuilder passwordBuilder = new StringBuilder();

		for (int i = 0; i < components.size(); i++) {
			Map<String, Object> component = components.get(i);
			String fieldName = (String) component.get("fieldName");
			String separator = (String) component.get("separator");
			int length = (Integer) component.get("length");
			String extractionType = (String) component.get("extractionType");

			Object valueObj = variables.get(fieldName);
			String value = "";

			if (valueObj != null) {
				if (valueObj instanceof String) {
					value = (String) valueObj;
				} else if (valueObj instanceof Integer || valueObj instanceof Double) {
					value = valueObj.toString();
				} else {
					value = (String) valueObj;
				}
			}

			String part = "";

			if (value != null && value.length() >= length) {
				if ("L".equals(extractionType)) {
					part = value.substring(value.length() - length);
				} else if ("F".equals(extractionType)) {
					part = value.substring(0, length);
				}
			} else if (value != null) {
				part = value;
			}
			log.info("Part : " + part);
			passwordBuilder.append(part);
			log.info("Password Builder : " + passwordBuilder);
			if (i != (components.size() - 1)) {
				passwordBuilder.append(separator);
			}
		}
		log.info("Password generated : " + passwordBuilder.toString());
		return passwordBuilder.toString();
	}

	private List<Map<String, Object>> parseFormatString(String format) {
		log.info("Password Format : " + format);
		List<Map<String, Object>> components = new ArrayList<>();
		String regex = "([^\\d]+)(\\d+)([LF])(.*)";
		Pattern pattern = Pattern.compile(regex);

		while (!format.isEmpty()) {
			Matcher matcher = pattern.matcher(format);
			if (matcher.find()) {
				String fieldName = matcher.group(1);
				int length = Integer.parseInt(matcher.group(2));
				String extractionType = matcher.group(3);
				String remaining = matcher.group(4);

				String separator = "";
				if (!remaining.isEmpty()) {
					separator = remaining.substring(0, 1);
					remaining = remaining.substring(1);
				}

				components.add(createComponent(fieldName, separator, length, extractionType));

				format = remaining;
			} else {
				throw new IllegalArgumentException("Invalid format string");
			}
		}

		return components;
	}

	private static Map<String, Object> createComponent(String fieldName, String separator, int length,
			String extractionType) {
		Map<String, Object> component = new HashMap<>();
		component.put("fieldName", fieldName);
		component.put("separator", separator);
		component.put("length", length);
		component.put("extractionType", extractionType);

		return component;
	}

	@SneakyThrows
	@Override
	public Response createNoticePassword(Object req) {
		CommonFields commonFields = commonUtils.getCommonFields(req);
		if (!Constants.SUCCESS.equals(commonFields.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, commonFields.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		Response validationResponse = validateNoticePassword(req);
		if (!validationResponse.getStatusResponse().isSuccess()) {
			return validationResponse;
		}

		String userId = commonFields.getUserRid();

		Audit auditObject = CommonUtils.extractObject(req, Audit.class);
		auditObject.setUpdateUserId(userId);
		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("PASSWORD SUB MODULE RID")
								.eventRid(null).userRid(userId).activityCode("PSWDCRE").activityName("Create Password")
								.activityDescription("This API is used to create a new Password").build(),
						auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(req);
		Object npObjects = map.get(Constants.DATA_ENTITY);

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "NoticePassword");
		if (npObjects instanceof List<?>) {
			List<NoticePassword> result = new ArrayList<>();
			for (Object NPObject : (List<?>) npObjects) {
				NoticePassword noticePassword = CommonUtils.extractObject(NPObject, NoticePassword.class);
				noticePassword.setCreateUserId(userId);
				NoticePassword existingPassword = noticePasswordRepository.findByIsActive("Y");
				if (existingPassword != null) {
					existingPassword.setIsActive("N");
					CommonUtils.createAuditFields(existingPassword, auditObject);
					noticePasswordRepository.save(existingPassword);
				}

				if (noticePassword != null) {
					CommonUtils.createAuditFields(noticePassword, auditObject);
					result.add(this.noticePasswordRepository.save(noticePassword.createNewInstance()));

				}
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), result);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
	}

	@SneakyThrows
	@Override
	public Response validateNoticePassword(Object noticePassword) {
		Map<String, Object> map = CommonUtils.getMap(noticePassword);
		Object noticePassword1 = map.get(Constants.DATA_ENTITY);
		CommonFields field = commonUtils.getCommonFields(noticePassword);

		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userId = field.getUserRid();
		boolean auditIndicator = true;
		List<StatusRespError> errorBuild = new ArrayList<>();

		if (noticePassword1 instanceof List<?>) {
			for (Object noticePasswordItem : (List<?>) noticePassword1) {
				NoticePassword noticePasswordObject = CommonUtils.extractObject(noticePasswordItem,
						NoticePassword.class);

				if (noticePasswordObject.getNoticePasswordCode() == null
						|| noticePasswordObject.getNoticePasswordCode().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"Notice Password Code");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}
				if (noticePasswordObject.getNoticePasswordName() == null
						|| noticePasswordObject.getNoticePasswordName().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"Notice Password Name");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}
				if (noticePasswordObject.getNoticePasswordDescription() == null
						|| noticePasswordObject.getNoticePasswordDescription().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"Notice Password Description");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}
				if (noticePasswordObject.getIsActive() == null || noticePasswordObject.getIsActive().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"IsActive field");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}
				if (noticePasswordObject.getPasswordFormat() == null
						|| noticePasswordObject.getPasswordFormat().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"Password Format");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}
				if (noticePasswordObject.getCreateUserId() == null
						|| noticePasswordObject.getCreateUserId().isEmpty()) {
					MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_61,
							"Create User ID");
					errorBuild.add(StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
							.msgDisplay(msgResp.getDesc()).build());
				}

				if (!errorBuild.isEmpty()) {
					log.error("Validation errors found for item {}: {}", noticePasswordItem, errorBuild);

				}

				if (auditIndicator) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userId)
									.activityCode("VALBRN").activityName("Validate Notice Password")
									.activityDescription("To validate notice password using the RID").build(),
							noticePasswordObject, "CRE");
					auditIndicator = false;
				}
			}
		}

		if (errorBuild.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			log.error(InternalMsgRespEnum.FAILVAL.getDesc());
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
		}
	}

}
