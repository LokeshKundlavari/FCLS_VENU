//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApplicationEndpointServiceImpl              //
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

import com.finexcore.fcls.usc.data.entity.ApplicationEndpoint;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.ApplicationEndpointRepository;
import com.finexcore.fcls.usc.service.ApplicationEndpointService;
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
public class ApplicationEndpointServiceImpl implements ApplicationEndpointService {

	private final ApplicationEndpointRepository applicationEndpointRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@SneakyThrows
	@Override
	public Response createEndPoint(Object applicationEndpoints) {
		Map<String, Object> map = CommonUtils.getMap(applicationEndpoints);
		Object applicationEndpoint = map.get(Constants.DATA_ENTITY);
		CommonFields field = commonUtils.getCommonFields(applicationEndpoints);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		int counter = 0;
		if (applicationEndpoint instanceof List<?>) {
			List<ApplicationEndpoint> applicationEndPointResp = new ArrayList<ApplicationEndpoint>();
			for (Object applicationEndpointItem : (List<?>) applicationEndpoint) {

				ApplicationEndpoint extractApplicationEndpointObj = CommonUtils.extractObject(applicationEndpointItem,
						ApplicationEndpoint.class);
				extractApplicationEndpointObj.setCreateUserId(userRid);
				ApplicationEndpoint createdEndPoint = createApplicationEndpointBusinessLogic(
						extractApplicationEndpointObj);
				applicationEndPointResp.add(createdEndPoint);
				if (counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMBNGX29JY00000012510").eventRid(null).userRid(userRid)
									.activityCode("CRETAPPDPT").activityName("Create Application Endpoints")
									.activityDescription("To create a new Application Endpoints").build(),
							extractApplicationEndpointObj, "CRE");
					counter++;
				}
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Application Endpoints");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), applicationEndPointResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	public ApplicationEndpoint createApplicationEndpointBusinessLogic(ApplicationEndpoint applicationEndpoints) {

		ApplicationEndpoint fetchedData = this.applicationEndpointRepository
				.findByEndpointCode(applicationEndpoints.getEndpointCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "APICode");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_42,
					msgConfig.getDesc());
		}

		applicationEndpoints.setCreateCountry(ipInfo.getCountry(applicationEndpoints.getCreateIP()));
		applicationEndpoints.setCreateIP(ipInfo.getIpAddress(applicationEndpoints.getCreateIP()));
		applicationEndpoints.setCreateLocation(ipInfo.getLocation(applicationEndpoints.getCreateIP()));
		applicationEndpoints.setUpdateCountry(ipInfo.getCountry(applicationEndpoints.getCreateIP()));
		applicationEndpoints.setUpdateIP(ipInfo.getIpAddress(applicationEndpoints.getCreateIP()));
		applicationEndpoints.setUpdateLocation(ipInfo.getLocation(applicationEndpoints.getCreateIP()));
		ApplicationEndpoint savedData = this.applicationEndpointRepository
				.save(applicationEndpoints.createNewInstance());

		return savedData;
	}

	@Override
	public Response getAllEndPoints() {

		List<ApplicationEndpoint> fetchedData = this.applicationEndpointRepository.findAll();
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Application Endpoints");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);

	}

}
