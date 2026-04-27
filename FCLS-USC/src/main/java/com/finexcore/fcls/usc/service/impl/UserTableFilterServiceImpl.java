//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTableFilterServiceImpl				  //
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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.SharedFilter;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FilterDTO;
import com.finexcore.fcls.usc.data.model.FilterInquireDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.SharedFilterRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.FilterConditionService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.SharedFilterService;
import com.finexcore.fcls.usc.service.UserTableFilterService;
import com.finexcore.fcls.usc.service.UserTablePreferenceService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserTableFilterServiceImpl implements UserTableFilterService {

	private final UserTableFilterRepository userTableFilterRepository;
	private final SharedFilterRepository sharedFilterRepository;
	private final FilterConditionRepository filterConditionRepository;

	private final CommonUtils commonUtils;
	private final SubModuleRepository subModuleRepository;
	private final MsgConfigService msgService;
	private final UsersRepository usersRepository;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final FilterConditionService filterConditionService;
	private final SharedFilterService sharedFilterService;
	private final UserTablePreferenceService userTablePreferenceService;

	@Override
	public Response create(Object req) {
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object filterObjects = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			String suppressWarnings = (String) map.get("suppressWarnings");
			boolean auditIndicator = true;
			if (filterObjects instanceof List<?>) {

				Response validate = validateData(CommonUtils.extractListOfObjects(filterObjects, UserTableFilter.class),
						"CREATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<UserTableFilter> result = new ArrayList<>();
				for (Object filterObject : (List<?>) filterObjects) {
					UserTableFilter userFilter = CommonUtils.extractObject(filterObject, UserTableFilter.class);
					userFilter.setCreateUserId(userRid);
					if (auditIndicator) {
						commonUtils.createAuditRecord(
								Audit.builder().moduleRid("001MODSG336DW500000011750")
										.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid)
										.activityCode("FLTRCRE").activityName("Create Filter")
										.activityDescription("This api is used to create new filter").build(),
								userFilter, "CRE");
						auditIndicator = false;
					}

					userFilter.setIsActive(CommonUtils.defaultIfEmpty(userFilter.getIsActive(), "Y"));
					userFilter.setIsDefault(CommonUtils.defaultIfEmpty(userFilter.getIsDefault(), "N"));
					userFilter.setIsFavourite(CommonUtils.defaultIfEmpty(userFilter.getIsFavourite(), "N"));

					userFilter.setCreateCountry(ipInfo.getCountry(userFilter.getCreateIP()));
					userFilter.setCreateIP(ipInfo.getIpAddress(userFilter.getCreateIP()));
					userFilter.setCreateLocation(ipInfo.getLocation(userFilter.getCreateIP()));
					userFilter.setUpdateCountry(ipInfo.getCountry(userFilter.getCreateIP()));
					userFilter.setUpdateIP(ipInfo.getIpAddress(userFilter.getCreateIP()));
					userFilter.setUpdateLocation(ipInfo.getLocation(userFilter.getCreateIP()));
					result.add(this.userTableFilterRepository.save(userFilter.createNewInstance()));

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
	public Response actOrFavFilter(Object object) {
		try {
			Map<String, Object> map = CommonUtils.getMap(object);
			String userId = (String) map.get("userId");
			String actType = (String) map.get("actType");
			String favType = (String) map.get("favType");
			String userRid = appConfig.convertUserIdToUserRid(userId);

			UserTableFilter userFilterObj = CommonUtils.extractObject(object, UserTableFilter.class);
			userFilterObj.setUpdateUserId(userRid);

			Response validatedData = this.validateData(Collections.singletonList(userFilterObj), "ACT_OR_FAV");
			if (!validatedData.getStatusResponse().isSuccess()) {
				return validatedData;
			}

			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
					"user table filter");
			UserTableFilter userTableFilter = this.userTableFilterRepository
					.findById(userFilterObj.getUserTableFilterRid()).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

			if (actType != null) {

				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
								.eventRid(null).userRid(userRid).activityCode("FLTRACTRIN")
								.activityName("Activate or Inactivate Filter")
								.activityDescription("This api is used to activate or inactivate user filter").build(),
						userFilterObj, "UPD");

				String isActive = userTableFilter.getIsActive();

				if ("ACT".equals(actType)) {
					if ("N".equals(isActive)) {
						userTableFilter.setIsActive("Y");
						CommonUtils.updateAuditFields(userTableFilter, userFilterObj);
						userTableFilter.setUpdateCountry(ipInfo.getCountry(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateIP(ipInfo.getIpAddress(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateLocation(ipInfo.getLocation(userFilterObj.getCreateIP()));
						this.userTableFilterRepository.save(userTableFilter);
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
								"Activated");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);

					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50,
								"active");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);
					}

				} else if ("INACT".equals(actType)) {
					if ("Y".equals(isActive)) {
						userTableFilter.setIsActive("N");
						CommonUtils.updateAuditFields(userTableFilter, userFilterObj);
						userTableFilter.setUpdateCountry(ipInfo.getCountry(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateIP(ipInfo.getIpAddress(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateLocation(ipInfo.getLocation(userFilterObj.getCreateIP()));
						this.userTableFilterRepository.save(userTableFilter);
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
								"Inactivated");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);

					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50,
								"inactive");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);
					}
				}

				else {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
							"activation type");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getDesc())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);

				}
			}
			if (favType != null) {

				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
								.eventRid(null).userRid(userRid).activityCode("FLTRFAVRUN")
								.activityName("Favourite or Unfavourite Filter")
								.activityDescription("This api is used to favourite or unfavourite Filter").build(),
						userFilterObj, "UPD");

				String isFavourite = userTableFilter.getIsFavourite();

				if ("ACT".equals(favType)) {
					if ("N".equals(isFavourite)) {
						userTableFilter.setIsFavourite("Y");
						CommonUtils.updateAuditFields(userTableFilter, userFilterObj);
						userTableFilter.setUpdateCountry(ipInfo.getCountry(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateIP(ipInfo.getIpAddress(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateLocation(ipInfo.getLocation(userFilterObj.getCreateIP()));
						this.userTableFilterRepository.save(userTableFilter);
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
								"Marked as favourite");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);

					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50,
								"favourite");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);
					}

				} else if ("INACT".equals(favType)) {
					if ("Y".equals(isFavourite)) {
						userTableFilter.setIsFavourite("N");
						CommonUtils.updateAuditFields(userTableFilter, userFilterObj);
						userTableFilter.setUpdateCountry(ipInfo.getCountry(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateIP(ipInfo.getIpAddress(userFilterObj.getCreateIP()));
						userTableFilter.setUpdateLocation(ipInfo.getLocation(userFilterObj.getCreateIP()));
						this.userTableFilterRepository.save(userTableFilter);
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
								"Unmarked as favourite");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);

					} else {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50,
								"unmarked as favourite");
						log.info(msgConfig.getDesc());
						return CommonUtils.successResponse(msgConfig.getDesc(), null);
					}
				}

				else {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
							"favourite type");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getDesc())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);

				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			String msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG00").msgDisplay(msg).build());
		}
		return null;
	}

	@Override
	public Response markAsDefaultFilter(Object object) {
		try {
			Map<String, Object> map = CommonUtils.getMap(object);
			String userId = (String) map.get("userId");
			String userRid = appConfig.convertUserIdToUserRid(userId);

			UserTableFilter userFilterObj = CommonUtils.extractObject(object, UserTableFilter.class);
			userFilterObj.setUpdateUserId(userRid);

			Response validatedData = this.validateData(Collections.singletonList(userFilterObj), "MARK_DEFAULT");
			if (!validatedData.getStatusResponse().isSuccess()) {
				return validatedData;
			}

			commonUtils.createAuditRecord(
					Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
							.eventRid(null).userRid(userRid).activityCode("FLTRDEF")
							.activityName("Mark as default filter")
							.activityDescription("This api is used to mark as a default filter").build(),
					userFilterObj, "UPD");

			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
					"user table filter");
			UserTableFilter userTableFilter = this.userTableFilterRepository
					.findById(userFilterObj.getUserTableFilterRid()).orElseThrow(() -> new CustomException("ERROR",
							"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
			UserTableFilter defaultFilter = this.userTableFilterRepository
					.findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(userTableFilter.getSubModuleRid(), userRid,
							"Y", "Y");
			if (defaultFilter != null) {
				defaultFilter.setIsDefault("N");
				this.userTableFilterRepository.save(defaultFilter);
			}
			userTableFilter.setIsDefault("Y");
			this.userTableFilterRepository.save(userTableFilter);
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked as default");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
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
		try {
			Map<String, Object> map = CommonUtils.getMap(req);
			Object userTableFilters = map.get(Constants.DATA_ENTITY);
			String userId = (String) map.get("userId");
			String suppressWarnings = (String) map.get("suppressWarnings");
			String userRid = appConfig.convertUserIdToUserRid(userId);
			boolean auditIndicator = true;
			if (userTableFilters instanceof List<?>) {

				Response validate = validateData(
						CommonUtils.extractListOfObjects(userTableFilters, UserTableFilter.class), "UPDATE");
				Response checkForErrors = commonUtils.checkForErrors(suppressWarnings, validate);
				if (checkForErrors != null) {
					return checkForErrors;
				}

				List<UserTableFilter> result = new ArrayList<>();
				for (Object filterConditionObj : (List<?>) userTableFilters) {
					UserTableFilter userTableFilter = CommonUtils.extractObject(filterConditionObj,
							UserTableFilter.class);
					userTableFilter.setUpdateUserId(userRid);
					if (auditIndicator) {
						commonUtils.createAuditRecord(
								Audit.builder().moduleRid("001MODSG336DW500000011750")
										.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid)
										.activityCode("FLTRUPD").activityName("Update Filter")
										.activityDescription("This api is used to update the filter").build(),
								userTableFilter, "UPD");
						auditIndicator = false;
					}

					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"user table filter");
					UserTableFilter fetchedData = this.userTableFilterRepository
							.findById(userTableFilter.getUserTableFilterRid())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					fetchedData = CommonUtils.mergeObjects(fetchedData, userTableFilter);
					fetchedData.setUpdateCountry(ipInfo.getCountry(userTableFilter.getCreateIP()));
					fetchedData.setUpdateIP(ipInfo.getIpAddress(userTableFilter.getCreateIP()));
					fetchedData.setUpdateLocation(ipInfo.getLocation(userTableFilter.getCreateIP()));
					this.userTableFilterRepository.save(fetchedData);

				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
						"Filters updated");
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
	public Response validate(Object req, String httpMethod) {

		Map<String, Object> map = CommonUtils.getMap(req);
		List<StatusRespError> errorBuild = new ArrayList<>();
		FilterInquireDTO filterInquireDTO = CommonUtils.extractObject(map.get("content"), FilterInquireDTO.class);

		UserTableFilter filter = filterInquireDTO.getFilter();
		if (CommonUtils.checkIfEmpty(filter.getFilterCode())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Filter code");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (CommonUtils.checkIfEmpty(filter.getFilterCategory())) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Filter category");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
					.msgDisplay(msgConfig1.getDesc()).build());
		}
		if (!CommonUtils.checkIfEmpty(filter.getModuleRid()) && !CommonUtils.checkIfEmpty(filter.getSubModuleRid())) {

			
			if (!CommonUtils.checkIfEmpty(filter.getFilterCode()) && CommonUtils.checkIfEmpty(filter.getUserTableFilterRid())){

				boolean check = this.userTableFilterRepository.existsBySubModuleRidAndUserRidAndFilterCodeAndIsActive(
						filter.getSubModuleRid(), filter.getUserRid(), filter.getFilterCode(), "Y");
				if (check) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG0073")
							.msgDisplay("The user already has this filter code to this submodule").build());
				}
			}

			if (!CommonUtils.checkIfEmpty(filter.getFilterCode()) && filter.getFilterCategory().equals("PLFRMDFULT")) {
				List<UserTableFilter> defaultFilter = this.userTableFilterRepository
						.findBySubModuleRidAndFilterCategoryAndIsActive(filter.getSubModuleRid(), "PLFRMDFULT", "Y");
				if (defaultFilter.size() > 0) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002074").msgDisplay(
							"The submodule already has a platform default filter.One submodule will have only 1 platform deafult filter")
							.build());
				}
			}

		}

		for (FilterCondition filterCondition : filterInquireDTO.getFilterConditions()) {

			if (CommonUtils.checkIfEmpty(filterCondition.getFieldCode())) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
						.msgDisplay("Field code cannot be empty for condition " + filterCondition.getSequence())
						.build());
			}
			if (CommonUtils.checkIfEmpty(filterCondition.getOperator())) {
				if (!filterCondition.getSequence().equals("1")) {
					errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
							.msgDisplay("Operator cannot be empty for condition " + filterCondition.getSequence())
							.build());
				}

			}
			if (CommonUtils.checkIfEmpty(filterCondition.getValue()) && !filterCondition.getOperator().equals("ISNULL")
					&& !filterCondition.getOperator().equals("ISNOTNULL")) {
				errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002075")
						.msgDisplay("Value cannot be empty for condition " + filterCondition.getSequence()).build());
			}
		}

		return (errorBuild.isEmpty())
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	@Override
	public Response validateData(List<UserTableFilter> req, String methodName) {
		List<StatusRespError> errorBuild = new ArrayList<>();
		for (UserTableFilter userFilter : req) {
			switch (methodName) {
			case "CREATE":

				if (CommonUtils.checkIfEmpty(userFilter.getFilterCode())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Filter code");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
							.msgDisplay(msgConfig1.getDesc()).build());
				}
				if (CommonUtils.checkIfEmpty(userFilter.getFilterCategory())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Filter category");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
							.msgDisplay(msgConfig1.getDesc()).build());
				}
				if (CommonUtils.checkIfEmpty(userFilter.getModuleRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Module RID");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
							.msgDisplay(msgConfig1.getDesc()).build());
				}
				if (CommonUtils.checkIfEmpty(userFilter.getSubModuleRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Submodule RID");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
							.msgDisplay(msgConfig1.getDesc()).build());
				}
				if (!CommonUtils.checkIfEmpty(userFilter.getModuleRid())
						&& !CommonUtils.checkIfEmpty(userFilter.getSubModuleRid())) {
					boolean validateSubModule = this.subModuleRepository
							.existsByRidModuleAndRidSubModule(userFilter.getModuleRid(), userFilter.getSubModuleRid());
					if (!validateSubModule) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_69,
								"submodule", "module");
						errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
								.msgDisplay(msgConfig.getDesc()).build());
					}

					if (!CommonUtils.checkIfEmpty(userFilter.getFilterCode())) {
						boolean check = this.userTableFilterRepository
								.existsBySubModuleRidAndUserRidAndFilterCodeAndIsActive(userFilter.getSubModuleRid(),
										userFilter.getUserRid(), userFilter.getFilterCode(), "Y");
						if (check) {
							errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002073")
									.msgDisplay("The user already has this filter code to this submodule").build());
						}
					}

					if (userFilter.getFilterCategory().equals("PLFRMDFULT")) {
						List<UserTableFilter> defaultFilter = this.userTableFilterRepository
								.findBySubModuleRidAndFilterCategoryAndIsActive(userFilter.getSubModuleRid(),
										"PLFRMDFULT", "Y");
						if (defaultFilter.size() > 0) {
							errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002074").msgDisplay(
									"The submodule already has a platform default filter.One submodule will have only 1 platform deafult filter")
									.build());
						}
					}

				}
				break;
			case "UPDATE":
			case "ACT_OR_FAV":
			case "MARK_DEFAULT":
				if (CommonUtils.checkIfEmpty(userFilter.getUserTableFilterRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Filter RID");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType()).msgCodeId(msgConfig1.getId())
							.msgDisplay(msgConfig1.getDesc()).build());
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
	public Response delete(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		RidDTO filterConditionRids = CommonUtils.extractObject(req, RidDTO.class);
		UserTableFilter userFilter = CommonUtils.extractObject(req, UserTableFilter.class);
		userFilter.setUpdateUserId(userRid);
		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
								.eventRid(null).userRid(userRid).activityCode("FLTRDEL").activityName("Delete Filter")
								.activityDescription("This api is used to delete the filter").build(),
						userFilter, "UPD");

		this.userTableFilterRepository.deleteAllById(filterConditionRids.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted the records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	public Response getData(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);
		String userTableFilterRid = (String) map.get("userTableFilterRid");

		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);

		userFilter.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("FETCHFLTR").activityName("Fetch filter data")
						.activityDescription("This api is used to fetch the data of a filter").build(),
				userFilter, "CRE");
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Filter");
		FilterInquireDTO obj = new FilterInquireDTO();
		UserTableFilter filter = this.userTableFilterRepository.findById(userTableFilterRid)
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						msgConfig1.getId(), msgConfig1.getDesc()));
		obj.setFilter(filter);

		List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
		obj.setFilterConditions(filterConditions);

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		List<SharedFilter> sharedFilters = this.sharedFilterRepository.findByUserTableFilterRid(userTableFilterRid);
		List<UsersEntity> sharedUsers = sharedFilters
				.stream().map(
						sharedFilter -> this.usersRepository.findById(sharedFilter.getSharedUserRid())
								.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
										"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc())))
				.collect(Collectors.toList());
		obj.setSharedUsers(sharedUsers);
		obj.setUserTablePreferences(this.userTablePreferenceRepository.findByUserTableFilterRid(userTableFilterRid));
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Filter");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponse(msgConfig2.getDesc(), obj);
	}

	@Override
	public Response getFiltersOfUser(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);

		userFilter.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
						.eventRid(null).userRid(userRid).activityCode("FETCHFLTRS")
						.activityName("Fetch the filters of user")
						.activityDescription("This api is used to fetch the filters of an user").build(),
				userFilter, "CRE");

		FilterDTO obj = new FilterDTO();
		obj.setCreatedFilters(
				this.userTableFilterRepository.findBySubModuleRidAndUserRidAndIsActive(subModuleRid, userRid, "Y"));
		obj.setFavouriteFilters(this.userTableFilterRepository
				.findBySubModuleRidAndUserRidAndIsFavouriteAndIsActive(subModuleRid, userRid, "Y", "Y"));

		Set<UserTableFilter> sharedFilters = new HashSet<>();

		List<SharedFilter> sharedData = this.sharedFilterRepository.findBySharedUserRid(userRid);
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Filter");

		sharedData.forEach(each -> {
			UserTableFilter filter = this.userTableFilterRepository.findById(each.getUserTableFilterRid())
					.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
							msgConfig1.getId(), msgConfig1.getDesc()));
			if ("Y".equals(filter.getIsActive()) && filter.getSubModuleRid().equals(subModuleRid)) {
				sharedFilters.add(filter);
			}
		});

		List<UserTableFilter> everyOneFilters = this.userTableFilterRepository
				.findBySubModuleRidAndFilterCategoryAndIsActive(subModuleRid, "EVERYONE", "Y");
		sharedFilters.addAll(everyOneFilters);
		obj.setSharedFilters(new ArrayList<>(sharedFilters));

		obj.setSharedFilters(CommonUtils.subtractLists(obj.getSharedFilters(), obj.getCreatedFilters()));
		obj.setDefaultFilters(this.userTableFilterRepository
				.findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(subModuleRid, userRid, "Y", "Y"));
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User Filters");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponse(msgConfig2.getDesc(), obj);

	}

	@Override
	public Response createFilterBasedOnDTO(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		UserTableFilter auditObject = CommonUtils.extractObject(object, UserTableFilter.class);

		FilterInquireDTO filterInquireDTO = CommonUtils.extractObject(map.get("content"), FilterInquireDTO.class);

		// USER TABLE FILTER

		Response validateFilter = this.validateData(Collections.singletonList(filterInquireDTO.getFilter()), "CREATE");
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validateFilter);
		if (checkForErrors != null) {
			return checkForErrors;
		}
		filterInquireDTO.getFilter()
				.setIsActive(CommonUtils.defaultIfEmpty(filterInquireDTO.getFilter().getIsActive(), "Y"));
		filterInquireDTO.getFilter()
				.setIsDefault(CommonUtils.defaultIfEmpty(filterInquireDTO.getFilter().getIsDefault(), "N"));
		filterInquireDTO.getFilter()
				.setIsFavourite(CommonUtils.defaultIfEmpty(filterInquireDTO.getFilter().getIsFavourite(), "N"));
		filterInquireDTO.getFilter().setCreateUserId(userRid);

		CommonUtils.createAuditFields(filterInquireDTO.getFilter(), auditObject);

		if (filterInquireDTO.getFilter().getIsDefault().equals("Y")) {
			UserTableFilter defaultFilter = this.userTableFilterRepository
					.findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(filterInquireDTO.getFilter().getSubModuleRid(),
							filterInquireDTO.getFilter().getUserRid(), "Y", "Y");
			if(defaultFilter!=null) {
				defaultFilter.setIsDefault("N");
				this.userTableFilterRepository.save(defaultFilter);
			}
		
		}

		UserTableFilter savedData = this.userTableFilterRepository
				.save(filterInquireDTO.getFilter().createNewInstance());

		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("FILTER SUB MODULE RID")
								.eventRid(null).userRid(userRid).activityCode("CREFLTR").activityName("Create Filter")
								.activityDescription("This api is used to create a filter").build(),
						auditObject, "CRE");

		// FILTER CONDITIONS

		List<FilterCondition> filterConditions = filterInquireDTO.getFilterConditions();
		if (!filterConditions.isEmpty()) {

			for (FilterCondition filterCondition : filterConditions) {
				FilterCondition filterCondition1 = new FilterCondition().createNewInstance();
				filterCondition.setFilterConditionRid(filterCondition1.getFilterConditionRid());
				filterCondition.setUserTableFilterRid(savedData);
				filterCondition.setCreateUserId(userRid);
				CommonUtils.createAuditFields(filterCondition, auditObject);

			}
			Response validateFilterConditions = this.filterConditionService.validateData(filterConditions, "CREATE");
			Response checkForErrors1 = commonUtils.checkForErrors(field.getSuppressWarnings(),
					validateFilterConditions);
			if (checkForErrors1 != null) {
				return checkForErrors1;
			}
		}

		// SHARED FILTER
		List<SharedFilter> sharedFilterData = new ArrayList<>();
		for (UsersEntity user : filterInquireDTO.getSharedUsers()) {
			SharedFilter obj = new SharedFilter().createNewInstance();
			obj.setUserTableFilterRid(savedData.getUserTableFilterRid());
			obj.setSharedUserRid(user.getUserRid());
			obj.setCreateUserId(userRid);
			obj.setCreateCountry(filterInquireDTO.getFilter().getCreateCountry());
			obj.setCreateIP(filterInquireDTO.getFilter().getCreateIP());
			obj.setCreateLocation(filterInquireDTO.getFilter().getCreateLocation());
			CommonUtils.createAuditFields(obj, auditObject);
			sharedFilterData.add(obj);
		}
		if (!sharedFilterData.isEmpty()) {
			Response validateSharedFilter = this.sharedFilterService.validateData(sharedFilterData, "CREATE");
			Response checkForErrors2 = commonUtils.checkForErrors(field.getSuppressWarnings(), validateSharedFilter);
			if (checkForErrors2 != null) {
				return checkForErrors2;
			}
		}

		// USER TABLE FILTER

		List<UserTablePreference> userTablePreferences = filterInquireDTO.getUserTablePreferences();
		if (!userTablePreferences.isEmpty()) {
			for (UserTablePreference userTablePreference : userTablePreferences) {
				UserTablePreference userTablePreference1 = new UserTablePreference().createNewInstance();
				userTablePreference.setUserTablePreferenceRid(userTablePreference1.getUserTablePreferenceRid());
				userTablePreference.setUserTableFilterRid(savedData.getUserTableFilterRid());
				userTablePreference.setCreateUserId(userRid);
				CommonUtils.createAuditFields(userTablePreference, auditObject);
			}

			Response validateUserTablePreferences = this.userTablePreferenceService
					.validateData(filterInquireDTO.getUserTablePreferences(), "CREATE");
			Response checkForErrors3 = commonUtils.checkForErrors(field.getSuppressWarnings(),
					validateUserTablePreferences);
			if (checkForErrors3 != null) {
				return checkForErrors3;
			}

		}

		this.sharedFilterRepository.saveAll(sharedFilterData);
		this.filterConditionRepository.saveAll(filterConditions);
		this.userTablePreferenceRepository.saveAll(userTablePreferences);
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Filter");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);
	}

	@Override
	public Response updateFilterBasedOnDTO(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Map<String, Object> map = CommonUtils.getMap(object);

		UserTableFilter auditObject = CommonUtils.extractObject(object, UserTableFilter.class);
		auditObject.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("FILTER SUB MODULE RID").eventRid(null).userRid(userRid).activityCode("UPDFLTRDTO")
				.activityName("Update Filter").activityDescription("This api is used to update the filter").build(),
				auditObject, "UPD");

		FilterInquireDTO filterInquireDTO = CommonUtils.extractObject(map.get("content"), FilterInquireDTO.class);

		Response validateFilter = this.validateData(Collections.singletonList(filterInquireDTO.getFilter()), "UPDATE");
		Response checkForErrors = commonUtils.checkForErrors(field.getSuppressWarnings(), validateFilter);
		if (checkForErrors != null) {
			return checkForErrors;
		}

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Filter");
		UserTableFilter filter = this.userTableFilterRepository
				.findById(filterInquireDTO.getFilter().getUserTableFilterRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception", msgConfig1.getId(),
						msgConfig1.getDesc()));

		if(!filterInquireDTO.getFilter().getIsDefault().equals(filter.getIsDefault()) ) {
			UserTableFilter currentDefaultFilter = this.userTableFilterRepository.findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(filterInquireDTO.getFilter().getSubModuleRid(), userRid, "Y", "Y");
			if(currentDefaultFilter!=null) {
				currentDefaultFilter.setIsDefault("N");
				this.userTableFilterRepository.save(currentDefaultFilter);
			}
		}
		CommonUtils.mergeObjects(filter, filterInquireDTO.getFilter());

		CommonUtils.updateAuditFields(filter, auditObject);
		this.userTableFilterRepository.save(filter);

		// FILTER CONDITIONS

		List<FilterCondition> filterConditions = filterInquireDTO.getFilterConditions();
		List<String> existingFilterConditionRids = this.filterConditionRepository.findByUserTableFilterRid(filter)
				.stream().map(FilterCondition::getFilterConditionRid).collect(Collectors.toList());

		Set<String> newFilterConditionRids = filterConditions.stream()
				.filter(each -> !CommonUtils.checkIfEmpty(each.getFilterConditionRid()))
				.map(FilterCondition::getFilterConditionRid).collect(Collectors.toSet());

		for (FilterCondition filterCondition : filterConditions) {
			if (existingFilterConditionRids.contains(filterCondition.getFilterConditionRid())) {
				
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
						"Filter Condition");
				
				FilterCondition fetchedFilterCondition = this.filterConditionRepository
						.findById(filterCondition.getFilterConditionRid())
						.orElseThrow(() -> new CustomException(msgConfig2.getMsgType(), "No Resource Found Exception", msgConfig2.getId(),
								msgConfig2.getDesc()));
				CommonUtils.mergeObjects(fetchedFilterCondition, filterCondition);
				CommonUtils.updateAuditFields(fetchedFilterCondition, auditObject);
				this.filterConditionRepository.save(fetchedFilterCondition);
			} else if (CommonUtils.checkIfEmpty(filterCondition.getFilterConditionRid())) {
				CommonUtils.readAuditFields(filterCondition, auditObject);
				filterCondition.setUserTableFilterRid(filter);
				this.filterConditionRepository.save(filterCondition.createNewInstance());
			}
		}

		existingFilterConditionRids.removeAll(newFilterConditionRids);
		if (!existingFilterConditionRids.isEmpty()) {
			this.filterConditionRepository.deleteAllById(existingFilterConditionRids);
		}

		// USER TABLE PREFERENCES

		List<UserTablePreference> userTablePreferences = filterInquireDTO.getUserTablePreferences();
		List<String> existingUserTablePreferenceRids = this.userTablePreferenceRepository
				.findByUserTableFilterRid(filter.getUserTableFilterRid()).stream()
				.map(each -> each.getUserTablePreferenceRid()).collect(Collectors.toList());

		Set<String> newUserTablePreferenceRids = userTablePreferences.stream()
				.filter(each -> !CommonUtils.checkIfEmpty(each.getUserTablePreferenceRid()))
				.map(UserTablePreference::getUserTablePreferenceRid).collect(Collectors.toSet());

		for (UserTablePreference userTablePreference : userTablePreferences) {
			if (CommonUtils.checkIfEmpty(userTablePreference.getUserTablePreferenceRid())) {
				userTablePreference.setUserTableFilterRid(filter.getUserTableFilterRid());
				CommonUtils.readAuditFields(userTablePreference, auditObject);
				this.userTablePreferenceRepository.save(userTablePreference.createNewInstance());
			}
		}

		existingUserTablePreferenceRids.removeAll(newUserTablePreferenceRids);
		if (!existingUserTablePreferenceRids.isEmpty()) {
			this.userTablePreferenceRepository.deleteAllById(existingUserTablePreferenceRids);
		}

		// SHARED FILTER

		List<UsersEntity> sharedUsers = filterInquireDTO.getSharedUsers();
		List<String> existingUserRids = this.sharedFilterRepository
				.findByUserTableFilterRid(filter.getUserTableFilterRid()).stream().map(each -> each.getSharedUserRid())
				.collect(Collectors.toList());
		List<String> newUserRids = sharedUsers.stream().map(each -> each.getUserRid()).collect(Collectors.toList());
		for (UsersEntity user : sharedUsers) {
			if (!existingUserRids.contains(user.getUserRid())) {
				SharedFilter obj = new SharedFilter();
				obj.setUserTableFilterRid(filter.getUserTableFilterRid());
				obj.setSharedUserRid(user.getUserRid());
				CommonUtils.readAuditFields(obj, auditObject);
				this.sharedFilterRepository.save(obj.createNewInstance());
			}
		}

		for (String user : existingUserRids) {
			if (!newUserRids.contains(user)) {
				SharedFilter fetchedData = this.sharedFilterRepository
						.findByUserTableFilterRidAndSharedUserRid(filter.getUserTableFilterRid(), user);
				this.sharedFilterRepository.delete(fetchedData);
			}
		}
		MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Filter updated");
		log.info(msgConfig2.getDesc());
		return CommonUtils.successResponse(msgConfig2.getDesc(), null);	}

}
