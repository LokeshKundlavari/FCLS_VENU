//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTablePreferenceServiceImpl			  //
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
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserTablePreferenceService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserTablePreferenceServiceImpl implements UserTablePreferenceService {

	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final UserTableFilterRepository userTableFilterRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final AppConfig appConfig;
	@Override
	public Response getData(Object req) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response create(Object req) {
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object userTablePreferenceObjects = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			String suppressWarnings = (String) map.get("suppressWarnings");
			boolean auditIndicator = true;
			if (userTablePreferenceObjects instanceof List<?>) {

				List<UserTablePreference> extractListOfObjects = CommonUtils.extractListOfObjects(userTablePreferenceObjects, UserTablePreference.class);
				Response validate = validateData(extractListOfObjects, "CREATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<UserTablePreference> result = new ArrayList<>();
				for (Object filterObject : (List<?>) userTablePreferenceObjects) {
					UserTablePreference userTablePreference = CommonUtils.extractObject(filterObject,
							UserTablePreference.class);
					userTablePreference.setCreateUserId(userRid);
					if (auditIndicator) {
						commonUtils
								.createAuditRecord(
										Audit.builder().moduleRid("001MODSG336DW500000011750")
												.subModuleRid("SUB MODULE RID").eventRid(null)
												.userRid(userRid).activityCode("CREUTP")
												.activityName("Create User table preference")
												.activityDescription(
														"This api is used to create new user table preference")
												.build(),
										userTablePreference, "CRE");
						auditIndicator = false;
					}

					result.add(this.userTablePreferenceRepository.save(userTablePreference.createNewInstance()));

				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Filter");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), result);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
			}
		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG00").msgDisplay(msg).build());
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
	public Response validateData(List<UserTablePreference> req, String methodName) {
		List<StatusRespError> errorMessages = new ArrayList<>();

		for (UserTablePreference userTablePreference : req) {

			switch (methodName) {
			case "CREATE":
				if (CommonUtils.checkIfEmpty(userTablePreference.getUserTableFilterRid())) {
					errorMessages.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("User table filter rid cannot be empty").build());
				}
				if (CommonUtils.checkIfEmpty(userTablePreference.getFieldCode())) {
					errorMessages.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Field code cannot be empty").build());
				}
				if (!CommonUtils.checkIfEmpty(userTablePreference.getUserTableFilterRid())) {
					boolean exists = this.userTableFilterRepository
							.existsById(userTablePreference.getUserTableFilterRid());
					if (!exists) {
						errorMessages.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002034")
								.msgDisplay("Invalid user table filter rid").build());
					}
					boolean exists1 = this.userTablePreferenceRepository.existsByUserTableFilterRidAndFieldCode(
							userTablePreference.getUserTableFilterRid(), userTablePreference.getFieldCode());
					if (exists1) {
						errorMessages.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002081")
								.msgDisplay("This filter alrady has this preference column").build());
					}

				}

				break;
			default:
				break;
			}

		}
		return (errorMessages.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorMessages);

	}

}
