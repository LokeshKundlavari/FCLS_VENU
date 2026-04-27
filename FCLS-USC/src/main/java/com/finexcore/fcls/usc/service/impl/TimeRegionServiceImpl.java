//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TimeRegionServiceImpl						  //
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.TeamTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.TimeRegionUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.repository.UserTimeRegionAssocRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TimeRegionService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class TimeRegionServiceImpl implements TimeRegionService {

	private final TimeRegionRepository timeRegionRepository;
	private final BankRepository bankRepository;

	private final UserTimeRegionAssocRepository userTimeRegionAssocRepository;
	private final TeamTimeRegionAssocRepository teamTimeRegionAssocRepository;
	private final TimeRegionUserRoleAssocRepository timeRegionUserRoleAssocRepository;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Override
	@SneakyThrows
	public Response createTimeRegion(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object timeRegion = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		if (timeRegion instanceof List<?>) {
			List<TimeRegion> timeRegionResp = new ArrayList<TimeRegion>();
			for (Object timeRegionItem : (List<?>) timeRegion) {
				TimeRegion extractTimeRegionObj = CommonUtils.extractObject(timeRegionItem, TimeRegion.class);
				extractTimeRegionObj.setCreateUserId(userRid);
				if (counter == 0) {
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
							.subModuleRid("001SUMOVGX6PKO00000012900").eventRid(null).userRid(userRid)
							.activityCode("CRETIM").activityName("Create Time Region").activityDescription("To create team")
							.build(), extractTimeRegionObj, "CRE");
					counter++;
				}
				TimeRegion createTimeRegion1 = createTimeRegionBusinessLogic(extractTimeRegionObj);
				timeRegionResp.add(createTimeRegion1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Time Region");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), timeRegionResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig.getDesc());
		}
	}

	private TimeRegion createTimeRegionBusinessLogic(TimeRegion timeRegion1) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		Bank bank = this.bankRepository.findById(timeRegion1.getBankRid().getBankRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		timeRegion1 = timeRegion1.createNewInstance();
		TimeRegion fetchedData = this.timeRegionRepository
				.findByTimeRegionCodeAndBankRid(timeRegion1.getTimeRegionCode(), bank);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank", "time region");
			throw new CustomException(msgConfig1.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_37,
					msgConfig1.getDesc());
		}
		// @This is the temporary fox for configuration ,Charm will fix
		timeRegion1.setConfigurationRid("CH00000009");
		timeRegion1.setCreateCountry(ipInfo.getCountry(timeRegion1.getCreateIP()));
		timeRegion1.setCreateIP(ipInfo.getIpAddress(timeRegion1.getCreateIP()));
		timeRegion1.setCreateLocation(ipInfo.getLocation(timeRegion1.getCreateIP()));
		timeRegion1.setUpdateCountry(ipInfo.getCountry(timeRegion1.getCreateIP()));
		timeRegion1.setUpdateIP(ipInfo.getIpAddress(timeRegion1.getCreateIP()));
		timeRegion1.setUpdateLocation(ipInfo.getLocation(timeRegion1.getCreateIP()));
		TimeRegion savedData = this.timeRegionRepository.save(timeRegion1);
		return (savedData);
	}

	@Override
	@SneakyThrows
	public Response activateInactivateTimeRegion(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String actType = (String) map.get("actType");
		TimeRegion timeRegionObj = CommonUtils.extractObject(object, TimeRegion.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		timeRegionObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTTIMREG")
						.activityName("Activate or Inactivate Team Region")
						.activityDescription("To activate or inactivate time region based on its RID").build(),
				timeRegionObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		TimeRegion updatedTimeRegion = this.timeRegionRepository.findById(timeRegionObj.getTimeRegionRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		String isActive = updatedTimeRegion.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				updatedTimeRegion.setIsActive("Y");
				updatedTimeRegion.setUpdateCountry(ipInfo.getCountry(timeRegionObj.getCreateIP()));
				updatedTimeRegion.setUpdateIP(ipInfo.getIpAddress(timeRegionObj.getCreateIP()));
				updatedTimeRegion.setUpdateLocation(ipInfo.getLocation(timeRegionObj.getCreateIP()));
				this.timeRegionRepository.save(updatedTimeRegion);
				CommonUtils.updateAuditFields(timeRegionObj, updatedTimeRegion);
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig1.getDesc());
				return CommonUtils.successResponse(msgConfig1.getDesc(), null);
			}
		}

		else if (actType.equals("INACT")) {

			Response response = checkAssociations(updatedTimeRegion);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;

			else {
				if (isActive.equals("Y")) {
					updatedTimeRegion.setIsActive("N");
					updatedTimeRegion.setUpdateCountry(ipInfo.getCountry(timeRegionObj.getCreateIP()));
					updatedTimeRegion.setUpdateIP(ipInfo.getIpAddress(timeRegionObj.getCreateIP()));
					updatedTimeRegion.setUpdateLocation(ipInfo.getLocation(timeRegionObj.getCreateIP()));
					CommonUtils.updateAuditFields(timeRegionObj, updatedTimeRegion);
					this.timeRegionRepository.save(updatedTimeRegion);
					MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig2.getDesc());
					return CommonUtils.successResponse(msgConfig2.getDesc(), null);
				} else {
					MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
					log.info(msgConfig2.getDesc());
					return CommonUtils.successResponse(msgConfig2.getDesc(), null);
				}
			}
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();

			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}

	}

	@Override
	@SneakyThrows
	public Response getTimeRegionsBasedOnBank(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		Audit auditObj = CommonUtils.extractObject(object, Audit.class);

		String bankRid = (String) map.get("bankRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		auditObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("GETTIMRGNONBNK")
						.activityName("Get Time Regions Based On Bank")
						.activityDescription("To get all time regions based on bank RID").build(),
						auditObj, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		Bank bank = this.bankRepository.findById(bankRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		List<TimeRegion> timeRegion = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findByBankRid(bank);
		} else if ("ACT".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findByBankRidAndIsActive(bank, "Y");
		} else if ("INACT".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findByBankRidAndIsActive(bank, "N");
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (timeRegion.isEmpty()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Time Regions");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponse(msgConfig1.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Time Regions");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponseList(msgConfig1.getDesc(), timeRegion);
		}

	}

	public Response checkAssociations(TimeRegion timeRegion) {
		if (!this.teamTimeRegionAssocRepository.findByTimeRegionRid(timeRegion).isEmpty()) {
			return messageConstruct("Team-TimeRegion", "Time-Region", MsgID.SM_MSG_ID_68);
		} else if (!this.userTimeRegionAssocRepository.findByTimeRegionRid(timeRegion).isEmpty()) {
			return messageConstruct("User-TimeRegion", "Time-Region", MsgID.SM_MSG_ID_68);
		} else if (!this.timeRegionUserRoleAssocRepository.findByTimeRegionRid(timeRegion).isEmpty()) {
			return messageConstruct("TimeRegion - UserRole", "Time-Region", MsgID.SM_MSG_ID_68);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
	}

	public Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " Associations Exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);
	}

	@Override
	public Response getAllTimeRegions(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String filterType = (String) map.get("filterType");
		TimeRegion timeRegionObj = CommonUtils.extractObject(object, TimeRegion.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		timeRegionObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("GETTIMRGN").activityName("Get all Time Regions")
						.activityDescription("To get all time regions based on its RID").build(),
				timeRegionObj, "CRE");

		List<TimeRegion> timeRegion = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			timeRegion = this.timeRegionRepository.findByIsActive("N");
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (timeRegion.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Time Region");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Time Regions");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), timeRegion);
		}
	}

	@Override
	@SneakyThrows
	public Response validateTimeregion(Object timeRegion) {
		Map<String, Object> map = CommonUtils.getMap(timeRegion);
		Object timeRegions = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed

		List<StatusRespError> errorBuild = new ArrayList<>();
		List<TimeRegion> timeRegionResp = new ArrayList<TimeRegion>();
		if (timeRegions instanceof List<?>) {

			for (Object timeRegion1 : (List<?>) timeRegions) {
				TimeRegion timeRegionObj = CommonUtils.extractObject(timeRegion1, TimeRegion.class);
				String userRid = appConfig.convertUserIdToUserRid(userId);
				timeRegionObj.setCreateUserId(userRid);
				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
								.eventRid(null).userRid(userRid).activityCode("VALTIMREG")
								.activityName("Validate Time Region")
								.activityDescription("to validate time region using the RID").build(),
						timeRegionObj, "CRE");

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
				Bank bank = this.bankRepository.findById(timeRegionObj.getBankRid().getBankRid())
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

				TimeRegion fetchedData = this.timeRegionRepository
						.findByTimeRegionCodeAndBankRid(timeRegionObj.getTimeRegionCode(), bank);
				if (fetchedData != null && CommonUtils.checkIfEmpty(timeRegionObj.getTimeRegionRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
							"time region");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
				}
				timeRegionResp.add(timeRegionObj);
			}
		}

		return (errorBuild.size() == 0)
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);

	}

	@Override
	public Response getTimeRegionInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String timeRegionRid = (String) map.get("timeRegionRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		TimeRegion timeRegionObj = CommonUtils.extractObject(object, TimeRegion.class);
		timeRegionObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("TMRNINQDTA")
						.activityName("Fetch timeregion inquire data")
						.activityDescription("This api is used to fetch the inquire data of timeregion").build(),
				timeRegionObj, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		TimeRegion timeRegion = this.timeRegionRepository.findById(timeRegionRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		log.info("TimeRegion inquire data fetched successfully");
		return CommonUtils.successResponse("TimeRegion inquire data fetched successfully", timeRegion);
	}

	@Override
	public Response getFilteredTimeRegions(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("TMRNFLTDTA")
						.activityName("Fetch timeregion filtered data")
						.activityDescription("This api is used to fetch the filtered data of timeregions").build(),
				userFilter, "CRE");

		List<TimeRegion> entireData = this.timeRegionRepository.findAll();
		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<TimeRegion> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<TimeRegion> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = timeRegionRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the timeregions filtered data successfully", filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the timeregions filtered data successfully", filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the timeregions data successfully", entireData);
		}
	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig2.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig2.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");

		List<EventDetails> eventDetails = new ArrayList<>();

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("INITTRGUPD")
						.activityName("Initiate timeregion update")
						.activityDescription("This api is used to initiate update timeregion").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String timeRegionRid = eventHeader.getBusinessObjectRid();

		TimeRegion timeRegion = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), TimeRegion.class);
		TimeRegion fetchedData = this.timeRegionRepository.findById(timeRegionRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid TimeRegion RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData, timeRegion);
		for (FieldChangeDTO field : changedUserData) {
			if (field.getFieldType().equals("Bank")) {
				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject(field.getFieldName(),
						fetchedData.getBankRid().getBankRid(), timeRegion.getBankRid().getBankRid(),
						field.getFieldType(), "UPDATE", eventHeaderRid, eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			} else {
				EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
						eventHeader.getRidEvent());
				CommonUtils.createAuditFields(eventDetail, eventHeader);
				eventDetails.add(eventDetail);
			}

		}
		this.eventDetailsRepository.saveAll(eventDetails);
		return CommonUtils.successResponseList("Successful", eventDetails);
	}

	@Override
	public Response completeUpdate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");

		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("TIR")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		TimeRegion fetchedData = this.timeRegionRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid TimeRegion RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> timeRegionData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// BANK
			if (eventDetail.getFieldName().equals("bankRid")) {
				Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid Bank RID"));
				timeRegionData.put(eventDetail.getFieldName(), bank);
			} else {
				timeRegionData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

		}
		TimeRegion timeRegionObj = CommonUtils.extractObject(timeRegionData, TimeRegion.class);
		TimeRegion mergedData = CommonUtils.mergeObjects(fetchedData, timeRegionObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.timeRegionRepository.save(mergedData);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);

		return CommonUtils.successResponse("Updated successfully", null);
	}

	@Override
	public Response compareObjects(Object object) {

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");

		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(userRid).activityCode("COMPBANOBJ").activityName("Compare Timeregion objects")
						.activityDescription("This api is used to compare timeregion objects").build(),
				audit, "CRE");

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("timeRegionRid", eventHeader.getBusinessObjectRid());
		Object timeRegionInquireDataOld = this.getTimeRegionInquireData(CommonUtils.getObjectFromMap(map1)).getContent()
				.get(0);
		result.put("old", timeRegionInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		Map<String, Object> timeRegionData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			if (eventDetail.getFieldType().equals("Bank")) {
				Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid Bank RID"));
				timeRegionData.put(eventDetail.getFieldName(), bank);
			} else {
				timeRegionData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

		}
		TimeRegion timeRegionObj = CommonUtils.extractObject(timeRegionData, TimeRegion.class);
		result.put("new", timeRegionObj);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

	}

	@Override
	public Response updateBusinessObjectStatus(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setUpdateUserId(field.getUserRid());
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMOVGX6PKO00000012900")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDTIRSTAT")
						.activityName("Update timeregion business object status")
						.activityDescription("This api is used to update timeregion business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		TimeRegion timeRegion = this.timeRegionRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Timeregion RID"));

		timeRegion.setMainStatus(obj.getMainStatus());
		timeRegion.setSubStatus(obj.getSubStatus());
		this.timeRegionRepository.save(timeRegion);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Timeregion status updated successfully", null);
	}

}
