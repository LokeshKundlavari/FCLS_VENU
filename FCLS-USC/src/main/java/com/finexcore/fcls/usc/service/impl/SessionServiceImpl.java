//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SessionServiceImpl						  //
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

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Session;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SessionRepository;
import com.finexcore.fcls.usc.service.SessionService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.CommonUtils.IgnorePropertiesMixin;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionServiceImpl implements SessionService {

	private final SessionRepository sessionRepository;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	@SneakyThrows
	@Override
	public Response updateSession(Object object) {
		
		ObjectMapper objectMapper = new ObjectMapper().addMixIn(Session.class, IgnorePropertiesMixin.class);
		
		objectMapper.registerModule(new JavaTimeModule());
		String jsonString = objectMapper.writeValueAsString(object);
		JsonNode rootNode = objectMapper.readTree(jsonString);
		Session session = objectMapper.readValue(jsonString, Session.class);
//		 String suppressWarningsValue = rootNode.get("suppressWarnings").asText();//uncomment when needed
         String userIdValue = rootNode.get("userId").asText();
         String userRid=appConfig.convertUserIdToUserRid(userIdValue);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("UPDSESSION")
				.activityName("Update Session").activityDescription("Update session").build(),
				session, "CRE");
		Session activeSession = this.sessionRepository.findByUserRidAndIsActive(session.getUserRid(), "Y");
		if (activeSession != null) {
			activeSession.setIsActive("N");
			CommonUtils.updateAuditFields(activeSession, session);
			activeSession.setSessionEndTime(LocalDateTime.now());
			activeSession.setSessionEndType(session.getSessionEndType());
			activeSession.setUpdateCountry(ipInfo.getCountry(session.getCreateIP()));
			activeSession.setUpdateIP(ipInfo.getIpAddress(session.getCreateIP()));
			activeSession.setUpdateLocation(ipInfo.getLocation(session.getCreateIP()));
			this.sessionRepository.save(activeSession);
			return CommonUtils.successResponse("Session inactived successfully", null);
		}
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002048")
				.msgDisplay("No active session found").build();
		log.error("No active session found");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
	}

	@Override
	public String releaseSession(String userId) {
		String userRid = appConfig.convertUserIdToUserRid(userId);
		Session activeSession = this.sessionRepository.findByUserRidAndIsActive(userRid, "Y");
		if (activeSession != null) {
			activeSession.setIsActive("N");
			activeSession.setSessionEndTime(LocalDateTime.now());
			activeSession.setSessionEndType("USRAPICALL");
			this.sessionRepository.save(activeSession);
			return "Session released successfully";
		}
		return "No active session found.Reach out to developer";

	}



}
