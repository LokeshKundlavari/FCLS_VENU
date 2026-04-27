//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BankServiceImpl				              //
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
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
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.BankService;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankServiceImpl implements BankService {

	private final BankRepository bankRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final FilterConditionRepository filterConditionRepository;
	private final EventHeaderService eventHeaderService;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Override
	@SneakyThrows
	public Response validateBank(Object bank) {
		Map<String, Object> map = CommonUtils.getMap(bank);
		Object banks = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(bank);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		List<StatusRespError> errorBuild = new ArrayList<>();
		boolean auditIndicator = true;
		if (banks instanceof List<?>) {

			for (Object bankItem : (List<?>) banks) {
				Bank bankObj = CommonUtils.extractObject(bankItem, Bank.class);

				if (auditIndicator) {
					bankObj.setCreateUserId(userRid);
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
							.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid)
							.activityCode("VALBNK").activityName("Validate Bank")
							.activityDescription("To validate bank using the RID").build(), bankObj, "CRE");
					auditIndicator = false;
				}

				Bank fetchedData = this.bankRepository.findByBankCode(bankObj.getBankCode());
				if (fetchedData != null && CommonUtils.checkIfEmpty(bankObj.getBankRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Bank");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
					log.error("Error occurred : {}", errorBuild);
				}
			}

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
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
	@SneakyThrows
	public Response createBank(Object bank) {

		Response validateResult = validateBank(bank);
		if (validateResult.getStatusResponse().isSuccess()) {
			Map<String, Object> map = CommonUtils.getMap(bank);
			Object banks = map.get(Constants.DATA_ENTITY);

			CommonFields field = commonUtils.getCommonFields(bank);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}
			String userRid = field.getUserRid();
			int counter = 0;
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Bank");
			if (banks instanceof List<?>) {
				List<Bank> banksResp = new ArrayList<Bank>();
				for (Object bankItem : (List<?>) banks) {
					Bank extractBankObj = CommonUtils.extractObject(bankItem, Bank.class);
					extractBankObj.setCreateUserId(userRid);
					Bank createBank1 = createBankBusinessLogic(extractBankObj);
					banksResp.add(createBank1);
					if (counter == 0) {
						commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
								.subModuleRid("001SUMDAWVIMGQ00000012860").eventRid(null).userRid(userRid)
								.activityCode("CRETBNK").activityName("Create Banks")
								.activityDescription("To Create a new Banks").build(), extractBankObj, "CRE");
						counter++;
					}
				}
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), banksResp);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_48, msgConfig1.getDesc());
			}
		} else {
			return validateResult;
		}

	}

	private Bank createBankBusinessLogic(Bank bank1) {

		// @This is the temporary fox for configuration ,Charm will fix
		bank1.setConfigurationRid("CH00000008");
		
		
		bank1.setCreateCountry(ipInfo.getCountry(bank1.getCreateIP()));
		bank1.setCreateIP(ipInfo.getIpAddress(bank1.getCreateIP()));
		bank1.setCreateLocation(ipInfo.getLocation(bank1.getCreateIP()));
		bank1.setUpdateCountry(ipInfo.getCountry(bank1.getCreateIP()));
		bank1.setUpdateIP(ipInfo.getIpAddress(bank1.getCreateIP()));
		bank1.setUpdateLocation(ipInfo.getLocation(bank1.getCreateIP()));

		Bank fetchedData = this.bankRepository.findByBankCode(bank1.getBankCode());
		if (fetchedData != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Bank Code");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_42,
					msgConfig.getDesc());
		}
		return bankRepository.save(bank1.createNewInstance());

	}

	@Override
	public Response getAllBanks() {
		List<Bank> fetchedData = this.bankRepository.findAll();
		if (fetchedData.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Bank");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Banks");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		}

	}

	@Override
	public Response getBankInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String bankRid = (String) map.get("bankRid");
		log.info("Bank Rid : "+bankRid);
		Bank bankObj = CommonUtils.extractObject(object, Bank.class);
		bankObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("BANKINQDTA")
						.activityName("Fetch bank inquire data")
						.activityDescription("This api is used to fetch the inquire data of bank").build(),
				bankObj, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		Bank bank = this.bankRepository.findById(bankRid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		log.info("Bank inquire data fetched successfully for business object : "+bankRid);
		return CommonUtils.successResponse("Bank inquire data fetched successfully", bank);

	}

	@Override
	public Response getFilteredBanks(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg="Fetched the banks filtered data successfully";
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("BANKFLTDTA")
						.activityName("Fetch bank filtered data")
						.activityDescription("This api is used to fetch the filtered data of banks").build(),
				userFilter, "CRE");

		List<Bank> entireData = this.bankRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Bank> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Bank> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = bankRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				log.info(msg);
				return CommonUtils.successResponseList(msg, filterEntities);
			}
			log.info(msg);
			return CommonUtils.successResponseList(msg, filteredData);

		} else {
			log.info("Fetched the banks data successfully");
			return CommonUtils.successResponse("Fetched the banks data successfully", entireData);
		}

	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field1 = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field1.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field1.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field1.getUserRid();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");
		
		log.info("Event Header RID : "+eventHeaderRid);

		List<EventDetails> eventDetails = new ArrayList<>();

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
						.activityDescription("This api is used to initiate update bank").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String bankRid = eventHeader.getBusinessObjectRid();
		
		log.info("Bank RID : "+bankRid);

		Bank bank = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), Bank.class);
		bank.setUpdateCountry(ipInfo.getCountry(bank.getCreateIP()));
		bank.setUpdateIP(ipInfo.getIpAddress(bank.getCreateIP()));
		bank.setUpdateLocation(ipInfo.getLocation(bank.getCreateIP()));
		Bank fetchedData = this.bankRepository.findById(bankRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Bank RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData, bank);
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			CommonUtils.createAuditFields(eventDetail, eventHeader);
			eventDetails.add(eventDetail);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		log.info("Initiate bank update completed successfully for business object : "+bankRid);
		return CommonUtils.successResponseList("Successful", eventDetails);

	}

	@Override
	public Response completeUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String businessObjectRid = (String) map.get("businessObjectRid");
		String ridEvent = (String) map.get("ridEvent");
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(ridEvent,
				businessObjectRid, "PEND");
		if (eventHeader == null) {
			return CommonUtils.failResponse(InternalMsgRespEnum.FAIL, StatusRespError.builder().msgType(Constants.FAIL)
					.msgCodeId("MSG002048").msgDisplay("No Event header record found").build());
		}
		String eventHeaderRid = eventHeader.getRidEventHeader();

		if (!eventHeader.getBusinessObjectRid().contains("BAN")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		Bank fetchedData = this.bankRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Bank RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> bankData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// BANK
			if (!eventDetail.getFieldType().equals("Object")) {
				bankData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
		}
		Bank bankObj = CommonUtils.extractObject(bankData, Bank.class);
		Bank mergedData = CommonUtils.mergeObjects(fetchedData, bankObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.bankRepository.save(mergedData);
		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Bank update completed successfully for business object : "+businessObjectRid);
		return CommonUtils.successResponse("Updated successfully", null);

	}

	@Override
	public Response compareObjects(Object object) {

		Map<String, Object> result = new HashMap<>();
		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(userRid).activityCode("COMPBNK")
						.activityName("Compare bank data while update")
						.activityDescription("This api is used to compare bank data while update").build(),
				audit, "CRE");

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("bankRid", eventHeader.getBusinessObjectRid());
		Object bankInquireDataOld = this.getBankInquireData(CommonUtils.getObjectFromMap(map1)).getContent().get(0);
		result.put("old", bankInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		Map<String, Object> bankData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			bankData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
		}
		Bank bankObj = CommonUtils.extractObject(bankData, Bank.class);
		result.put("new", bankObj);
		log.info("Edit summary of bank fetched successfully for business object : "+businessObjectRid);
		return CommonUtils.successResponseMap("Fetched sucessfully", result);

	}

	@Override
	public Response getMessages(Object object) {
//		List<Object> content = this.paymentInterfaceService.getPaymentMessages(object).getContent();
		return CommonUtils.successResponse("Success", null);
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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMDAWVIMGQ00000012860")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDBANSTAT")
						.activityName("Update bank business object status")
						.activityDescription("This api is used to update bank business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		Bank bank = this.bankRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Bank RID"));

		bank.setMainStatus(obj.getMainStatus());
		bank.setSubStatus(obj.getSubStatus());
		this.bankRepository.save(bank);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}
		log.info("Bank business object : "+obj.getBusinessObjectRid()+" status updated successfully");
		return CommonUtils.successResponse("Bank status updated successfully", null);

	}
}