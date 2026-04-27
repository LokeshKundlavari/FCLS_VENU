//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SharedFilterServiceImpl					  //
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
import com.finexcore.fcls.usc.data.entity.SharedFilter;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.SharedFilterRepository;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.SharedFilterService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class SharedFilterServiceImpl implements SharedFilterService {

	private final SharedFilterRepository sharedFilterRepository;
	private final UserTableFilterRepository UserTableFilterRepository;
	private final UsersRepository usersRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@Override
	public Response create(Object req) {
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object sharedFilters = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			String suppressWarnings = (String) map.get("suppressWarnings");
			boolean auditIndicator = true;
			if (sharedFilters instanceof List<?>) {

				
				Response validate = validateData(CommonUtils.extractListOfObjects(sharedFilters, SharedFilter.class),
						"CREATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<SharedFilter> result = new ArrayList<>();
				for (Object sharedFilterObj : (List<?>) sharedFilters) {
					SharedFilter sharedFilter = CommonUtils.extractObject(sharedFilterObj, SharedFilter.class);
					sharedFilter.setCreateUserId(userRid);
					if (auditIndicator) {
						commonUtils
								.createAuditRecord(
										Audit.builder().moduleRid("001MODSG336DW500000011750")
												.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid)
												.activityCode("SHRDFLTCRE").activityName("Create Shared Condition")
												.activityDescription(
														"This api is used to share a filter with other users")
												.build(),
										sharedFilter, "CRE");
						auditIndicator = false;
					}
					sharedFilter = sharedFilter.createNewInstance();
					sharedFilter.setCreateCountry(ipInfo.getCountry(sharedFilter.getCreateIP()));
					sharedFilter.setCreateIP(ipInfo.getIpAddress(sharedFilter.getCreateIP()));
					sharedFilter.setCreateLocation(ipInfo.getLocation(sharedFilter.getCreateIP()));
					sharedFilter.setUpdateCountry(ipInfo.getCountry(sharedFilter.getCreateIP()));
					sharedFilter.setUpdateIP(ipInfo.getIpAddress(sharedFilter.getCreateIP()));
					sharedFilter.setUpdateLocation(ipInfo.getLocation(sharedFilter.getCreateIP()));
					result.add(this.sharedFilterRepository.save(sharedFilter));
				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
						"Shared filters");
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
	public Response delete(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		RidDTO sahredFilterRids = CommonUtils.extractObject(req, RidDTO.class);
		SharedFilter sharedFilter = CommonUtils.extractObject(req, SharedFilter.class);
		sharedFilter.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("SHRDFLTDEL").activityName("Delete Shared Filter")
						.activityDescription("This api is used to delete the shared filter").build(),
				sharedFilter, "UPD");

		this.sharedFilterRepository.deleteAllById(sahredFilterRids.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted the records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response validate(Object req, String httpMethod) {

		Map<String, Object> map = CommonUtils.getMap(req);
		Object sharedFilters = map.get(Constants.DATA_ENTITY);
		List<StatusRespError> errorMessages = new ArrayList<>();
		if (sharedFilters instanceof List<?>) {

			Response validatedData = this
					.validateData(CommonUtils.extractListOfObjects(sharedFilters, SharedFilter.class), httpMethod);
			if (!validatedData.getStatusResponse().isSuccess()) {
				errorMessages.addAll(validatedData.getStatusResponse().getErrors());
			}

			return (errorMessages.isEmpty())
					? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
							new ArrayList<>())
					: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorMessages);

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	@Override
	public Response validateData(List<SharedFilter> req, String methodName) {
		List<StatusRespError> errorBuild = new ArrayList<>();
		for (SharedFilter sharedFilter : req) {
			switch (methodName) {

			case "CREATE":

				if (CommonUtils.checkIfEmpty(sharedFilter.getUserTableFilterRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Filter RID cannot be empty").build());
				}
				if (CommonUtils.checkIfEmpty(sharedFilter.getSharedUserRid())) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002043")
							.msgDisplay("Sharing user RID cannot be empty").build());
				}
				if (!CommonUtils.checkIfEmpty(sharedFilter.getUserTableFilterRid())) {
					boolean filterExistCheck = this.UserTableFilterRepository
							.existsById(sharedFilter.getUserTableFilterRid());
					if (!filterExistCheck) {
						errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002034")
								.msgDisplay("Invalid filter RID").build());
					}
				}
				if (!CommonUtils.checkIfEmpty(sharedFilter.getSharedUserRid())) {
					boolean userExistsCheck = this.usersRepository.existsById(sharedFilter.getSharedUserRid());
					if (!userExistsCheck) {
						errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002034")
								.msgDisplay("Invalid user RID").build());
					}
				}

				if (!CommonUtils.checkIfEmpty(sharedFilter.getSharedUserRid())
						&& !CommonUtils.checkIfEmpty(sharedFilter.getUserTableFilterRid())) {
					boolean combinationCheck = this.sharedFilterRepository.existsByUserTableFilterRidAndSharedUserRid(
							sharedFilter.getUserTableFilterRid(), sharedFilter.getSharedUserRid());
					if (combinationCheck) {
						String userId = AppConfig.convertUserRidToUserId(sharedFilter.getSharedUserRid());
						errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002078")
								.msgDisplay("The user : " + userId + " already has this filter").build());
					}

				}

				break;

			default:

				// will be given by lakshit
				System.out.println("Validations from UI");
				break;
			}
		}

		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	@Override
	public Response update(Object req) {
		return null;
	}

	@Override
	public Response getData(Object req) {
		return null;
	}

}
