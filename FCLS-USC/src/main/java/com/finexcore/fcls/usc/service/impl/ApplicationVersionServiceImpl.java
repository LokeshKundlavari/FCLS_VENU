//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApplicationVersionServiceImpl               //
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
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.entity.ApplicationVersion;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.ApplicationVersionRepository;
import com.finexcore.fcls.usc.service.ApplicationVersionService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApplicationVersionServiceImpl implements ApplicationVersionService {

	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;

	private final ApplicationVersionRepository applicationVersionRepository;

	private MsgConfigResponse msgResp;

	@Override
	public Response getData(Object req) {

		CommonFields field = commonUtils.getCommonFields(req);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		ApplicationVersion version = CommonUtils.extractObject(req, ApplicationVersion.class);
		version.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("VERSION SUB MODULE RID").eventRid(null).userRid(userRid).activityCode("GETVER")
				.activityName("Get Versions").activityDescription("This api is used to get versions").build(), version,
				"CRE");

		List<ApplicationVersion> versionsFetched = this.applicationVersionRepository.findAll();
		Collections.sort(versionsFetched,
				(entity1, entity2) -> entity2.getVersionReleaseDate().compareTo(entity1.getVersionReleaseDate()));
		
		
		return CommonUtils.successResponseList("Versions fetched successfully", versionsFetched);
	}

	@SneakyThrows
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

			List<ApplicationVersion> result = new ArrayList<>();
			for (Object versionObj : (List<?>) versions) {
				Map<String, Object> map1 = CommonUtils.getMap(versionObj);
				ObjectMapper objectMapper = new ObjectMapper();
				String jsonString = objectMapper.writeValueAsString(map1.get("applicationVersionDetails"));
				map1.put("applicationVersionDetails", null);
				Object objectFromMap = CommonUtils.getObjectFromMap(map1);
				ApplicationVersion version = CommonUtils.extractObject(objectFromMap, ApplicationVersion.class);
				version.setApplicationVersionDetails(jsonString);
				version.setCreateUserId(userRid);
				if (auditIndicator) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750")
									.subModuleRid("VERSION SUB MODULE RID").eventRid(null).userRid(userRid)
									.activityCode("CREVER").activityName("Create Version")
									.activityDescription("This api is used to create version record").build(),
							version, "CRE");
					auditIndicator = false;
				}
				if (version.getIsCurrentVersion().equals("Y")) {
					ApplicationVersion currentVersion = this.applicationVersionRepository.findByIsCurrentVersion("Y");
					if (currentVersion != null) {
						currentVersion.setIsCurrentVersion("N");
						CommonUtils.moveCreateFieldsToUpdate(currentVersion, version);
						this.applicationVersionRepository.save(currentVersion);
					}
				}
				version.setIsCurrentVersion(CommonUtils.defaultIfEmpty(version.getIsCurrentVersion(), "N"));
				ApplicationVersion savedData = this.applicationVersionRepository.save(version.createNewInstance());
				result.add(savedData);

			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Version");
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
	public Response validateData(List<ApplicationVersion> req, String httpMethod) {
		// TODO Auto-generated method stub
		return null;
	}

}
