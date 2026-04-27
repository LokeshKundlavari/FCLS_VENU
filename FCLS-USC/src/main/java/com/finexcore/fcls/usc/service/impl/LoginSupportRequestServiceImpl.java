//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LoginSupportRequestServiceImpl			  //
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.LoginSupportRequest;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.LoginSupportRequestRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.EmailService;
import com.finexcore.fcls.usc.service.LoginSupportRequestService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoginSupportRequestServiceImpl implements LoginSupportRequestService {

	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final LoginSupportRequestRepository loginSupportRequestRepository;
	private final UsersRepository usersRepository;
	private final EmailService emailService;

	private MsgConfigResponse msgResp;

	@Value("${support.secAdmin}")
	private String securityAdmin;

	@Override
	public Response getData(Object req) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response create(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object versions = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(req);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		boolean auditIndicator = true;
		if (versions instanceof List<?>) {

			List<LoginSupportRequest> result = new ArrayList<>();
			for (Object versionObj : (List<?>) versions) {
				LoginSupportRequest loginSupportRequest = CommonUtils.extractObject(versionObj,
						LoginSupportRequest.class);
				loginSupportRequest.setCreateUserId(userRid);

				if (auditIndicator) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750")
									.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid)
									.activityCode("LOGSUPREQ").activityName("Login Support Request Creation")
									.activityDescription("This api is used to create login support request").build(),
							loginSupportRequest, "CRE");
					auditIndicator = false;
				}

				if (!CommonUtils.checkIfEmpty(loginSupportRequest.getUserId())) {
					UsersEntity fetchedUser = this.usersRepository.findByUserId(loginSupportRequest.getUserId());
					if (fetchedUser == null) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"User ID");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred: Conflict Exception {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
					}
					loginSupportRequest.setUserEmailId(fetchedUser.getUserEmail());
				}

				else if (!CommonUtils.checkIfEmpty(loginSupportRequest.getUserEmailId())) {
					UsersEntity fetchedUser = this.usersRepository.findByUserEmail(loginSupportRequest.getUserEmailId())
							.get(0);
					if (fetchedUser == null) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"Email ID");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred: Conflict Exception {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRCONFLICT, errorBuild);
					}
					loginSupportRequest.setUserId(fetchedUser.getUserId());
				}

				loginSupportRequest.setEmailSentDate(LocalDateTime.now());
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss", Locale.ENGLISH);
				String formattedDate = loginSupportRequest.getEmailSentDate().format(formatter);

				Map<String, Object> model = new HashMap<>();
				model.put("issueCategory", loginSupportRequest.getIssueCategory());
				model.put("issueDescription", loginSupportRequest.getIssueDescription());
				model.put("userId", loginSupportRequest.getUserId());
				model.put("userEmailId", loginSupportRequest.getUserEmailId());
				model.put("issueReportedDate", formattedDate);

				LoginSupportRequest savedData = this.loginSupportRequestRepository
						.save(loginSupportRequest.createNewInstance());
				result.add(savedData);

//				this.emailService.sendMail(model, "loginsupport.ftl", securityAdmin, "Issue Reported for FCLS Login");
				this.emailService.sendMultipleEmails(model, "loginsupport.ftl", Arrays.asList(securityAdmin),
						Arrays.asList(loginSupportRequest.getUserEmailId()), "Issue Reported for FCLS Login");

			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Request");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), result);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
	}

	@Override
	public Response update(Object req) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response delete(Object req) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response validate(Object req, String httpMethod) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response validateData(List<LoginSupportRequest> req, String httpMethod) {
		// TODO Auto-generated method stub
		return null;
	}

}
