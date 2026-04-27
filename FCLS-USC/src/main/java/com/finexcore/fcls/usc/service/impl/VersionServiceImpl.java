//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : VersionServiceImpl						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Raudha Ahmed	                              //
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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Version;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.VersionRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.VersionService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class VersionServiceImpl implements VersionService {
	
	@Value("${api.version}")
	private String apiVersion;
	
	
	private final VersionRepository versionRepository;
	private final MsgConfigService msgService;

	@Autowired
	@Qualifier("jdbcTemplate")
	private JdbcTemplate jdbcTemplate;
	
	@Override
	@SneakyThrows
	public Response validateVersion(String version) {
		List<StatusRespError> errorBuild = new ArrayList<>();
		Version fetchedData = this.versionRepository.findByVersion(version);
		if(fetchedData == null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "version");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build());
			log.error("Error occurred : {}", errorBuild);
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
	public Response apiVersion() {
		return CommonUtils.successResponse("API Version", apiVersion);
	}

	@Override
	public Response apiDateTime() {
		String sqlQuery = "SELECT TO_CHAR(SYSDATE, 'DD-MON-YYYY HH24:MI:SS') FROM DUAL";
		String str = jdbcTemplate.queryForList(sqlQuery).toString().replace("TO_CHAR(SYSDATE,'DD-MON-YYYYHH24:MI:SS')=", "");
//		return CommonUtils.successResponse(str, null);
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Server Date Fatched");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), str);
	}
}