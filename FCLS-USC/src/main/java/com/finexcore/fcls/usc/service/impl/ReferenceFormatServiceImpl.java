//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ReferenceFormatServiceImpl				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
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
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.ReferenceFormatEntity;
import com.finexcore.fcls.usc.data.entity.ReferenceHistoryEntity;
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
import com.finexcore.fcls.usc.repository.ReferenceFormatRepository;
import com.finexcore.fcls.usc.repository.ReferenceHistoryRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.ReferenceFormatService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ReferenceFormatServiceImpl implements ReferenceFormatService {

	private MsgConfigResponse msgResp;
	private final AppConfig appConfig;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final ReferenceFormatRepository referenceFormatRepository;
	private final ReferenceHistoryRepository referenceHistoryRepository;
	private final EventsRepository eventsRepository;
	private final EventHeaderRepository eventHeaderRepository;
	private final BankRepository bankRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final FilterConditionRepository filterConditionRepository;
	private final EventHeaderService eventHeaderService;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	private final IpInformationImpl ipInfo;

	@Override
	public Response createReferenceFormat(Object req) {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object referenceFormatEntity = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		int counter = 0;
		if (referenceFormatEntity instanceof List<?>) {
			for (Object referenceFormatItem : (List<?>) referenceFormatEntity) {
				ReferenceFormatEntity registerReqDTO = CommonUtils.extractObject(referenceFormatItem,
						ReferenceFormatEntity.class);
				registerReqDTO.setCreateUserId(userRid);
				if (counter == 0) {
					commonUtils.createAuditRecord(Audit.builder().moduleRid("CONFIG").subModuleRid("CONFIG")
							.eventRid(null).userRid(userRid).activityCode("CREREFFOR")
							.activityName("Create Reference Format").activityDescription("To create user").build(),
							registerReqDTO, "CRE");
					counter++;
				}
				Map<String, Object> validateReq = new HashMap<>();
				validateReq.put("suppressWarnings", (String) map.get("suppressWarnings"));
				validateReq.put("userId", (String) map.get("userId"));
				validateReq.put(Constants.DATA_ENTITY, registerReqDTO);
				Response validateResult = this.validateReferenceFormat(validateReq);
				if (validateResult.getStatusResponse().isSuccess()) {

					ReferenceFormatEntity referenceFormatNew = registerReqDTO.createNewInstance();
					// if there is already existing active reference number make it inactive
					if ("Y".equals(registerReqDTO.getActive())) {
						ReferenceFormatEntity fetchedData = this.referenceFormatRepository
								.findByRidModuleAndRidSubModuleAndActive(registerReqDTO.getRidModule(),
										registerReqDTO.getRidSubModule(), "Y");
						if (fetchedData != null) {
							fetchedData.setActive("N");
							this.referenceFormatRepository.save(fetchedData);
						}
					}
					referenceFormatNew.setCreateCountry(ipInfo.getCountry(registerReqDTO.getCreateIP()));
					referenceFormatNew.setCreateIP(ipInfo.getIpAddress(registerReqDTO.getCreateIP()));
					referenceFormatNew.setCreateLocation(ipInfo.getLocation(registerReqDTO.getCreateIP()));
					referenceFormatNew.setUpdateCountry(ipInfo.getCountry(registerReqDTO.getCreateIP()));
					referenceFormatNew.setUpdateIP(ipInfo.getIpAddress(registerReqDTO.getCreateIP()));
					referenceFormatNew.setUpdateLocation(ipInfo.getLocation(registerReqDTO.getCreateIP()));
					referenceFormatNew.setRidConfiguration("CH00000010");
					ReferenceFormatEntity savedReferenceFormat = this.referenceFormatRepository
							.save(referenceFormatNew);

					log.info("Reference Format Created Successfully");
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Reference Format");
					log.info(msgConfig.getDesc());
					return CommonUtils.successResponse(msgConfig.getDesc(), savedReferenceFormat);
				} else {
					return validateResult;
				}
			}

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig.getDesc());
		}
		return null;
	}

	@Override
	public Response validateReferenceFormat(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object referenceFormatItem = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		ReferenceFormatEntity referenceFormatEntity = CommonUtils.extractObject(referenceFormatItem,
				ReferenceFormatEntity.class);
		referenceFormatEntity.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("CONFIF").subModuleRid("CONFIF").eventRid(null)
				.userRid(userRid).activityCode("VLDREFFOR").activityName("Validate Reference format")
				.activityDescription("Validate Reference format").build(), referenceFormatEntity, "CRE");

		List<StatusRespError> errorBuild = new ArrayList<>();
		ReferenceFormatEntity refereneFetched = this.referenceFormatRepository
				.findByReferenceFormat(referenceFormatEntity.getReferenceFormat());
		if (refereneFetched != null) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42, "Reference Format");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

		if (referenceFormatEntity.getReferenceFormat() == null
				|| referenceFormatEntity.getReferenceFormat().isBlank()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Reference Format");
			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build());
		}

//		if (referenceFormatEntity.getStartingSequence() == null
//				|| referenceFormatEntity.getStartingSequence().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Starting Sequence");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		if (referenceFormatEntity.getEndingSequence() == null || referenceFormatEntity.getEndingSequence().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Max Sequence");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		if (referenceFormatEntity.getIncreamentSequence() == 0) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Increament Number");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}

//		if(referenceFormatEntity.getActive() ==  && referenceFormatEntity.getReferenceFormat().isBlank()) {
//			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Reference Format");
//			errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//					.msgDisplay(msgConfig.getDesc()).build());
//		}

		return (errorBuild.size() == 0)
				? CommonUtils.successResponseList(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"),
						new ArrayList<>())
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);

	}

	@Override
	public Response generateReferenceNumber(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String ridModule = (String) map.get("ridModule");
		String ridSubModule = (String) map.get("ridSubModule");
		Map<String, Object> inputReqMap = CommonUtils.getMap(map.get(Constants.DATA_ENTITY));
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("module rid").subModuleRid("sub module rid")
				.eventRid(null).userRid(userRid).activityCode("UPREFNO").activityName("Reference Number Update")
				.activityDescription("This api is used to Generate Reference Number").build(), audit, "UPD");

		if (ridModule == null && ridModule.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Module RID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		if (ridSubModule == null && ridSubModule.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Sub Module Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		ReferenceFormatEntity referenceFormatEntity = this.referenceFormatRepository
				.findByRidModuleAndRidSubModuleAndActive(ridModule, ridSubModule, "Y");
		ReferenceHistoryEntity referenceHistoryEntity;
		if (referenceFormatEntity == null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"No Reference Format Found");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		} else {
			referenceHistoryEntity = this.referenceHistoryRepository
					.findByRidReferenceAndIsUsed(referenceFormatEntity.getRidReferenceFormat(), "Y");
		}

		String result = "";
		String message = "Reference Number Generated";
		if (referenceHistoryEntity == null) {
			result = reconstructString(referenceFormatEntity.getReferenceFormat(), inputReqMap, 1);
			ReferenceHistoryEntity referenceHistoryEntityNew = new ReferenceHistoryEntity();
			referenceHistoryEntityNew.setRidReference(referenceFormatEntity.getRidReferenceFormat());
			referenceHistoryEntityNew.setSequenceNumber(1);
			referenceHistoryEntityNew.setIsUsed("Y");
			referenceHistoryEntityNew.setReferenceNumber(result);
			this.referenceHistoryRepository.save(referenceHistoryEntityNew.createNewInstance());
		} else {
			int currentSeqNumber = referenceHistoryEntity.getSequenceNumber() + referenceFormatEntity.getIncreamentSequence();
			int maxSequene = Integer.parseInt(referenceFormatEntity.getEndingSequence());
			int warningBefore = Integer.parseInt(referenceFormatEntity.getWarningBefore());
			if(currentSeqNumber >= maxSequene - warningBefore) {
				message = "Reference Number about to reach its maximum reference number please update the range";
			}
			if(currentSeqNumber - 1 == maxSequene) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
						"Reference Number reached maximun sequence number please update the range");
				throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
						msgConfig1.getDesc());
			}
			result = reconstructString(referenceFormatEntity.getReferenceFormat(), inputReqMap,
					currentSeqNumber);
			referenceHistoryEntity.setReferenceNumber(result);
			referenceHistoryEntity.setSequenceNumber(
					currentSeqNumber);
			this.referenceHistoryRepository.save(referenceHistoryEntity);
		}

		return CommonUtils.successResponse(
				msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, message), result);

	}

	private String reconstructString(String format, Map<String, Object> valueMap, int seqNo) {
		// Replace the placeholders in the format with the actual values from the map
		StringBuilder result = new StringBuilder();
		String[] formatParts = format.split("(?=[/-])|(?<=[/-])");

		for (String part : formatParts) {
			if (part.equals("seqNo")) {
				result.append(seqNo);
				continue;
			}
			if (valueMap.containsKey(part)) {
				result.append(valueMap.get(part));
			} else {
				result.append(part);
			}
		}

		return result.toString();
	}

	@Override
	public Response getAllReferenceFormat() {
		List<ReferenceFormatEntity> fetchedData = this.referenceFormatRepository.findAll();
		if (fetchedData.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Reference Format");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Reference Format");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		}

	}

	@Override
	public Response getReferenceFormatInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String ridReferenceFormat = (String) map.get("ridReferenceFormat");
		log.info("Reference Format Rid : " + ridReferenceFormat);
		ReferenceFormatEntity ReferenceFormatObject = CommonUtils.extractObject(object, ReferenceFormatEntity.class);
		ReferenceFormatObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMTQBWC1QL00000012690")
						.eventRid(null).userRid(userRid).activityCode("REFINQDTA")
						.activityName("Fetch Reference Format inquire data")
						.activityDescription("This api is used to fetch the inquire data of Reference Format").build(),
				ReferenceFormatObject, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		ReferenceFormatEntity referenceFormatEntity = this.referenceFormatRepository.findById(ridReferenceFormat)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		log.info("Bank inquire data fetched successfully for business object : " + ridReferenceFormat);
		return CommonUtils.successResponse("Bank inquire data fetched successfully", referenceFormatEntity);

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

		log.info("Event Header RID : " + eventHeaderRid);

		List<EventDetails> eventDetails = new ArrayList<>();

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMTQBWC1QL00000012690")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD")
						.activityName("Initiate Reference Format update")
						.activityDescription("This api is used to initiate update Reference Format").build(),
				eventHeader, "CRE");

		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail = new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String ridReferenceFormat = eventHeader.getBusinessObjectRid();

		log.info("Reference Format RID : " + ridReferenceFormat);

		ReferenceFormatEntity referenceFormatEntity = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				ReferenceFormatEntity.class);

		ReferenceFormatEntity fetchedData = this.referenceFormatRepository.findById(ridReferenceFormat)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Reference Format RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData, referenceFormatEntity);
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
					eventHeader.getRidEvent());
			CommonUtils.createAuditFields(eventDetail, eventHeader);
			eventDetails.add(eventDetail);
		}
		this.eventDetailsRepository.saveAll(eventDetails);
		log.info("Initiate Reference Format update completed successfully for business object : " + ridReferenceFormat);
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

		ReferenceFormatEntity fetchedData = this.referenceFormatRepository.findById(eventHeader.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Reference Format RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> referenceFormatData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// BANK
			if (!eventDetail.getFieldType().equals("Object")) {
				referenceFormatData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}
		}
		ReferenceFormatEntity referenceFormatObj = CommonUtils.extractObject(referenceFormatData,
				ReferenceFormatEntity.class);
		ReferenceFormatEntity mergedData = CommonUtils.mergeObjects(fetchedData, referenceFormatObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.referenceFormatRepository.save(mergedData);
		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Reference Format update completed successfully for business object : " + businessObjectRid);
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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMTQBWC1QL00000012690")
						.eventRid(null).userRid(userRid).activityCode("COMPREF")
						.activityName("Compare Reference Format data while update")
						.activityDescription("This api is used to compare Reference Format data while update").build(),
				audit, "CRE");

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("bankRid", eventHeader.getBusinessObjectRid());
		Object referenceFormatInquireDataOld = this.getReferenceFormatInquireData(CommonUtils.getObjectFromMap(map1))
				.getContent().get(0);
		result.put("old", referenceFormatInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		Map<String, Object> referenceFormatData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			referenceFormatData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
		}
		ReferenceFormatEntity ReferenceFormatObj = CommonUtils.extractObject(referenceFormatData,
				ReferenceFormatEntity.class);
		result.put("new", ReferenceFormatObj);
		log.info("Edit summary of Reference Format fetched successfully for business object : " + businessObjectRid);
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
		commonUtils
				.createAuditRecord(
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMTQBWC1QL00000012690")
								.eventRid(null).userRid(field.getUserRid()).activityCode("UPDREFSTAT")
								.activityName("Update Reference Format business object status")
								.activityDescription(
										"This api is used to update Reference Format business object status")
								.build(),
						auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		ReferenceFormatEntity referenceFormatEntity = this.referenceFormatRepository
				.findById(obj.getBusinessObjectRid()).orElseThrow(() -> new CustomException("ERROR",
						"No Resource Found Exception", "MSG002034", "Invalid Reference Format RID"));

		referenceFormatEntity.setMainStatus(obj.getMainStatus());
		referenceFormatEntity.setSubStatus(obj.getSubStatus());
		this.referenceFormatRepository.save(referenceFormatEntity);

		log.info("Bank business object : " + obj.getBusinessObjectRid() + " status updated successfully");
		return CommonUtils.successResponse("Bank status updated successfully", null);

	}
	
	
	public String generateReferenceNumberBackend(String ridModule, String ridSubModule, Map<String, Object> inputReqMap) {
		if (ridModule == null && ridModule.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Module RID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		if (ridSubModule == null && ridSubModule.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Sub Module Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		ReferenceFormatEntity referenceFormatEntity = this.referenceFormatRepository
				.findByRidModuleAndRidSubModuleAndActive(ridModule, ridSubModule, "Y");
		ReferenceHistoryEntity referenceHistoryEntity;
		if (referenceFormatEntity == null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"No Reference Format Found");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		} else {
			referenceHistoryEntity = this.referenceHistoryRepository
					.findByRidReferenceAndIsUsed(referenceFormatEntity.getRidReferenceFormat(), "Y");
		}

		String result = "";
		if (referenceHistoryEntity == null) {
			result = reconstructString(referenceFormatEntity.getReferenceFormat(), inputReqMap, 1);
			ReferenceHistoryEntity referenceHistoryEntityNew = new ReferenceHistoryEntity();
			referenceHistoryEntityNew.setRidReference(referenceFormatEntity.getRidReferenceFormat());
			referenceHistoryEntityNew.setSequenceNumber(1);
			referenceHistoryEntityNew.setIsUsed("Y");
			referenceHistoryEntityNew.setReferenceNumber(result);
			this.referenceHistoryRepository.save(referenceHistoryEntityNew.createNewInstance());
		} else {
			result = reconstructString(referenceFormatEntity.getReferenceFormat(), inputReqMap,
					referenceHistoryEntity.getSequenceNumber() + referenceFormatEntity.getIncreamentSequence());
			referenceHistoryEntity.setReferenceNumber(result);
			referenceHistoryEntity.setSequenceNumber(
					referenceHistoryEntity.getSequenceNumber() + referenceFormatEntity.getIncreamentSequence());
			this.referenceHistoryRepository.save(referenceHistoryEntity);
		}

		return result;

	}
	
	
	@Override
	public Response getFilteredReferenceFormat(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg="Fetched the Reference Format filtered data successfully";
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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMTQBWC1QL00000012690")
						.eventRid(null).userRid(userRid).activityCode("REFFLTDTA")
						.activityName("Fetch Reference Format filtered data")
						.activityDescription("This api is used to fetch the filtered data of Reference Format").build(),
				userFilter, "CRE");

		List<ReferenceFormatEntity> entireData = this.referenceFormatRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<ReferenceFormatEntity> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<ReferenceFormatEntity> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = referenceFormatRepository.findAll(filterEvaluator.buildSpecification());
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
			log.info("Fetched the Reference Format data successfully");
			return CommonUtils.successResponse("Fetched the Reference Format data successfully", entireData);
		}

	}

//	 private Integer extractSequenceNumber(String format, String input) {
//	        // Split the format and input strings
//	        String[] formatParts = format.split("[/-]");
//	        String[] inputParts = input.split("[/-]");
//
//	        // Iterate through the format parts to find the index of seqNo
//	        for (int i = 0; i < formatParts.length; i++) {
//	            if (formatParts[i].equals("seqNo")) {
//	                // Return the corresponding input part
//	                return Integer.parseInt(inputParts[i]) + 1;
//	            }
//	        }
//
//	        // If seqNo is not found, return null
//	        return null;
//	    }
}
