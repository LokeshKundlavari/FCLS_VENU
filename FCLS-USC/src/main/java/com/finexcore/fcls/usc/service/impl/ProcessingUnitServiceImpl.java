//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ProcessingUnitServiceImpl					  //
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.EventChangeDetail;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.ProcessingUnitBranchAssoc;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.AssociationActiveDTO;
import com.finexcore.fcls.usc.data.model.BusinessObjectStatus;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.ProcessingUnitInquireDTO;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitBranchAssocRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.ProcessingUnitService;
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
public class ProcessingUnitServiceImpl implements ProcessingUnitService {

	private final BankRepository bankRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final ProcessingUnitBranchAssocRepository processingUnitBranchAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventDetailsRepository eventDetailsRepository;
	private final EventHeaderRepository eventHeaderRepository;
	private final BranchRepository branchRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@Override
	@SneakyThrows
	public Response createProcessingUnit(Object processingUnits) {
		Map<String, Object> map = CommonUtils.getMap(processingUnits);
		Object processingUnit = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(processingUnits);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		Response validateResult = this.validateProcessingUnit(processingUnits);
		if (validateResult.getStatusResponse().isSuccess()) {
			if (processingUnit instanceof List<?>) {
				List<ProcessingUnit> result = new ArrayList<>();
				for (Object processingUnitItem : (List<?>) processingUnit) {

					ProcessingUnit extractProcessingUnitObj = CommonUtils.extractObject(processingUnitItem,
							ProcessingUnit.class);
					extractProcessingUnitObj.setCreateUserId(userRid);
					ProcessingUnit createProcessingUnit = createProcessingUnitBusinessLogic(extractProcessingUnitObj);
					result.add(createProcessingUnit);
					if (counter == 0) {

						commonUtils.createAuditRecord(
								Audit.builder().moduleRid("001MODZDCLBT3100000012080")
										.subModuleRid("001SUM3W7MRBZY00000012750").eventRid(null).userRid(userRid)
										.activityCode("CRETPRSGUNIT").activityName("Create Processing Unit")
										.activityDescription("To create a new Processing Unit").build(),
								extractProcessingUnitObj, "CRE");
						counter++;
					}
				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Bank");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponseList(msgConfig.getDesc(), result);
			} else {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
						"process input request");
				throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
			}
		}
		return validateResult;
	}

	private ProcessingUnit createProcessingUnitBusinessLogic(ProcessingUnit processingUnit) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
		Bank bank = this.bankRepository.findById(processingUnit.getBankRid().getBankRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

		ProcessingUnit fetchedData = this.processingUnitRepository.findByBankRidAndProcessingUnitCode(bank,
				processingUnit.getProcessingUnitCode());

		if (fetchedData != null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
					"Processing Unit");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_37,
					msgConfig1.getDesc());
		}
		if ("Y".equals(processingUnit.getIsMainProcessingUnit()))

		{
			ProcessingUnit mainProcessingUnit = this.processingUnitRepository.findByBankRidAndIsMainProcessingUnit(bank,
					"Y");
			if (mainProcessingUnit != null) {
				throw new CustomException("ERROR", "Conflict Exception", "MSG002076",
						"This bank already has a main processing  unit . You cannot have more than 1 main processing unit");
			}
		}
		// @This is the temporary fox for configuration ,Charm will fix
		processingUnit.setConfigurationRid("CH00000018");
		processingUnit.setCreateCountry(ipInfo.getCountry(processingUnit.getCreateIP()));
		processingUnit.setCreateIP(ipInfo.getIpAddress(processingUnit.getCreateIP()));
		processingUnit.setCreateLocation(ipInfo.getLocation(processingUnit.getCreateIP()));
		processingUnit.setUpdateCountry(ipInfo.getCountry(processingUnit.getCreateIP()));
		processingUnit.setUpdateIP(ipInfo.getIpAddress(processingUnit.getCreateIP()));
		processingUnit.setUpdateLocation(ipInfo.getLocation(processingUnit.getCreateIP()));
		return this.processingUnitRepository.save(processingUnit.createNewInstance());

	}

	@Override
	public Response activateInactivateProcessingUnit(Object processingUnitReq) {
		Map<String, Object> map = CommonUtils.getMap(processingUnitReq);

		CommonFields field = commonUtils.getCommonFields(processingUnitReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnitReq, ProcessingUnit.class);
		processingUnitObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTTIMREG")
						.activityName("Activate or Inactivate Processing Unit")
						.activityDescription("To activate or inactivate Processing Unit based on its RID").build(),
				processingUnitObj, "UPD");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
		ProcessingUnit processingUnit = this.processingUnitRepository.findById(processingUnitObj.getProcessingUnitRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		String isActive = processingUnit.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				processingUnit.setIsActive("Y");
				CommonUtils.updateAuditFields(processingUnit, processingUnitObj);
				processingUnit.setUpdateCountry(ipInfo.getCountry(processingUnitObj.getCreateIP()));
				processingUnit.setUpdateIP(ipInfo.getIpAddress(processingUnitObj.getCreateIP()));
				processingUnit.setUpdateLocation(ipInfo.getLocation(processingUnitObj.getCreateIP()));
				this.processingUnitRepository.save(processingUnit);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		}

		else if (actType.equals("INACT")) {
			if (isActive.equals("Y")) {
				processingUnit.setIsActive("N");
				CommonUtils.updateAuditFields(processingUnit, processingUnitObj);
				processingUnit.setUpdateCountry(ipInfo.getCountry(processingUnitObj.getCreateIP()));
				processingUnit.setUpdateIP(ipInfo.getIpAddress(processingUnitObj.getCreateIP()));
				processingUnit.setUpdateLocation(ipInfo.getLocation(processingUnitObj.getCreateIP()));
				this.processingUnitRepository.save(processingUnit);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "Inactive");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}

	}

	@Override
	public Response getAllProcessingUnitByBankRid(Object bankRids) {

		CommonFields field = commonUtils.getCommonFields(bankRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO bankRid1 = CommonUtils.extractObject(bankRids, RidDTO.class);
		ProcessingUnit extractProcessingUnitObj = CommonUtils.extractObject(bankRids, ProcessingUnit.class);
		extractProcessingUnitObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("GETPRCUNTONBNKRID")
						.activityName("Get Processing Unit Based On Bank Rids")
						.activityDescription("To Get Processing Unit Based On Bank Rid").build(),
				extractProcessingUnitObj, "CRE");

		if (bankRid1.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<ProcessingUnit> processingUnits = new HashSet<>();
		for (String bankRid : bankRid1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
			Bank bank = this.bankRepository.findById(bankRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_35, msgConfig.getDesc()));
			List<ProcessingUnit> fetchedProcessingUnits = this.processingUnitRepository.findByBankRid(bank);
			if (fetchedProcessingUnits.size() > 0) {
				for (ProcessingUnit processingUnit : fetchedProcessingUnits) {
					if ("ALL".equals(bankRid1.getFilterType())) {
						processingUnits.add(processingUnit);
					} else if ("ACT".equals(bankRid1.getFilterType())) {
						if ("Y".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else if ("INACT".equals(bankRid1.getFilterType())) {
						if ("N".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else {
						MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
								.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<ProcessingUnit> processingUnitList = new ArrayList<>(processingUnits);
		if (processingUnitList.isEmpty()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Processing Unit");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponse(msgConfig1.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Processing Unit");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponseList(msgConfig1.getDesc(), processingUnitList);
		}

	}

	@SneakyThrows
	@Override
	public Response markAsMainProcessingUnit(Object processingUnitRid) {
		Map<String, Object> map = CommonUtils.getMap(processingUnitRid);

		CommonFields field = commonUtils.getCommonFields(processingUnitRid);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String processingUnitRid1 = (String) map.get("processingUnitRid");
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnitRid, ProcessingUnit.class);
		processingUnitObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUM3W7MRBZY00000012750").eventRid(null).userRid(userRid)
				.activityCode("MRKMAINPRSGUNIT").activityName("Mark as main Processing Unit")
				.activityDescription("To mark as main Processing Unit").build(), processingUnitObj, "UPD");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
		ProcessingUnit processingUnit = this.processingUnitRepository.findById(processingUnitRid1)
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		ProcessingUnit mainProcessingUnit = this.processingUnitRepository
				.findByBankRidAndIsMainProcessingUnit(processingUnit.getBankRid(), "Y");
		if (mainProcessingUnit != null) {
			mainProcessingUnit.setIsMainProcessingUnit("N");
			CommonUtils.updateAuditFields(mainProcessingUnit, processingUnitObj);
			this.processingUnitRepository.save(mainProcessingUnit);
		}
		processingUnit.setIsMainProcessingUnit("Y");
		CommonUtils.updateAuditFields(processingUnit, processingUnitObj);
		this.processingUnitRepository.save(processingUnit);
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	@SneakyThrows
	public Response validateProcessingUnit(Object processingUnits) {
		Map<String, Object> map = CommonUtils.getMap(processingUnits);
		Object processingUnits1 = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(processingUnits);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		List<StatusRespError> errorBuild = new ArrayList<>();
		if (processingUnits1 instanceof List<?>) {

			for (Object processingUnitItem : (List<?>) processingUnits1) {
				ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnitItem, ProcessingUnit.class);
				processingUnitObj.setCreateUserId(userRid);
				commonUtils.createAuditRecord(
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
								.eventRid(null).userRid(userRid).activityCode("VALPRCUNIT")
								.activityName("Validate Processing Uint")
								.activityDescription("To validate Processing Uint using the RID").build(),
						processingUnitObj, "CRE");
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
				Bank bank = this.bankRepository.findById(processingUnitObj.getBankRid().getBankRid())
						.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

				ProcessingUnit fetchedData = this.processingUnitRepository.findByBankRidAndProcessingUnitCode(bank,
						processingUnitObj.getProcessingUnitCode());
				if (fetchedData != null && CommonUtils.checkIfEmpty(processingUnitObj.getProcessingUnitRid())) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "bank",
							"Processing Unit");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build());
				}
				if ("Y".equals(processingUnitObj.getIsMainProcessingUnit()))

				{
					ProcessingUnit mainProcessingUnit = this.processingUnitRepository
							.findByBankRidAndIsMainProcessingUnit(bank, "Y");
					if (mainProcessingUnit != null) {
						errorBuild.add(StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002076").msgDisplay(
								"This bank already has a main processing  unit . You cannot have more than 1 main processing unit")
								.build());
					}
				}

			}

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
		return (errorBuild.size() == 0)
				? CommonUtils.successResponse(msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_51, "Validated"), null)
				: CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
	}

	@Override
	public Response getAllProcessingUnits(Object processingUnit) {
		Map<String, Object> map = CommonUtils.getMap(processingUnit);

		CommonFields field = commonUtils.getCommonFields(processingUnit);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String filterType = (String) map.get("filterType");
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnit, ProcessingUnit.class);
		processingUnitObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("GETALLPRSGUNITS")
						.activityName("Get all Processing Units")
						.activityDescription("To get all Processing Units based on its FilterType").build(),
				processingUnitObj, "CRE");

		List<ProcessingUnit> processingUnit1 = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			processingUnit1 = this.processingUnitRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			processingUnit1 = this.processingUnitRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			processingUnit1 = this.processingUnitRepository.findByIsActive("N");
		} else {
			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002126")
					.msgDisplay("Invalid Filter Type").build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (processingUnit1.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Porcessing Unit");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Porcessing Unit");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), processingUnit1);
		}
	}

	@Override
	public Response getProcessingUnitInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String processingUnitRid = (String) map.get("processingUnitRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(object, ProcessingUnit.class);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("PRUNINQDTA")
						.activityName("Fetch processing unit inquire data")
						.activityDescription("This api is used to fetch the inquire data of processing unit").build(),
				processingUnitObj, "CRE");

		ProcessingUnitInquireDTO obj = new ProcessingUnitInquireDTO();
		ProcessingUnit processingUnit = this.processingUnitRepository.findById(processingUnitRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002149",
						"Invalid Processing Unit Rid"));
		List<ProcessingUnitBranchAssoc> fetchedData = this.processingUnitBranchAssocRepository
				.findByProcessingUnitRid(processingUnit);

		for (ProcessingUnitBranchAssoc processingUnitBranchAssoc : fetchedData) {
			obj.getBranches()
					.add(AssociationActiveDTO.<Branch>builder().object(processingUnitBranchAssoc.getBranchRid())
							.isActive(processingUnitBranchAssoc.getIsActive()).build());
		}
		obj.setProcessingUnit(processingUnit);
		log.info("Proccessing Unit inquire data fetched successfully");
		return CommonUtils.successResponse("Proccessing Unit inquire data fetched successfully", obj);
	}

	@SneakyThrows
	private Response getNoInputDataMsg() {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

	@Override
	public Response getFilteredProcessingUnits(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("PRCUNFTDTA")
						.activityName("Fetch processing unit filtered data")
						.activityDescription("This api is used to fetch the filtered data of processing unit").build(),
				userFilter, "CRE");

		List<ProcessingUnit> entireData = this.processingUnitRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<ProcessingUnit> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<ProcessingUnit> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = processingUnitRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				return CommonUtils.successResponseList("Fetched the processing units filtered data successfully",
						filterEntities);
			}
			return CommonUtils.successResponseList("Fetched the processing units filtered data successfully",
					filteredData);

		} else {
			return CommonUtils.successResponse("Fetched the processing units data successfully", entireData);
		}
	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

		List<EventDetails> eventDetails = new ArrayList<>();

		Response eventHeaderRecord = this.eventHeaderService.createEventHeaderRecord(object);
		if (!eventHeaderRecord.getStatusResponse().isSuccess()) {
			return eventHeaderRecord;
		}
		Object object2 = eventHeaderRecord.getContent().get(0);
		Map<String, Object> map2 = CommonUtils.getMap(object2);
		String eventHeaderRid = (String) map2.get("ridEventHeader");

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Event Header RID"));

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("INITPRUUPD")
						.activityName("Initiate processing unit update")
						.activityDescription("This api is used to initiate update processing unit").build(),
				eventHeader, "CRE");
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());

		String processingUnitRid = eventHeader.getBusinessObjectRid();
		ProcessingUnitInquireDTO processingUnitNewDto = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY),
				ProcessingUnitInquireDTO.class);

		ProcessingUnit fetchedData = this.processingUnitRepository.findById(processingUnitRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Processing RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData,
				processingUnitNewDto.getProcessingUnit());
		for (FieldChangeDTO field : changedUserData) {
			EventDetails eventDetail = null;
			if (field.getFieldType().equals("Bank")) {

				eventDetail = CommonUtils.prepareNoStatusEventDetailObject(field.getFieldName(),
						fetchedData.getBankRid().getBankRid(),
						processingUnitNewDto.getProcessingUnit().getBankRid().getBankRid(), field.getFieldType(),
						"UPDATE", eventHeaderRid, eventHeader.getRidEvent());
			} else {
				eventDetail = CommonUtils.prepareDirectFieldEventDetailObject(field, eventHeaderRid,
						eventHeader.getRidEvent());

			}
			eventDetails.add(eventDetail);
		}

		// BRANCHES

		List<ProcessingUnitBranchAssoc> branchesData = this.processingUnitBranchAssocRepository
				.findByProcessingUnitRid(fetchedData);
		Map<String, String> newBranchMap = new HashMap<>();
		processingUnitNewDto.getBranches().stream()
				.forEach(each -> newBranchMap.put(each.getObject().getBranchRid(), each.getIsActive()));

		for (Map.Entry<String, String> each : newBranchMap.entrySet()) {
			boolean matched = false;
			for (ProcessingUnitBranchAssoc processingUnitBranchAssoc : branchesData) {
				if (processingUnitBranchAssoc.getBranchRid().getBranchRid().equals(each.getKey())
						&& processingUnitBranchAssoc.getIsActive().equals(each.getValue())) {
					matched = true;
					break;
				} else if (processingUnitBranchAssoc.getBranchRid().getBranchRid().equals(each.getKey())) {
					if (!processingUnitBranchAssoc.getIsActive().equals(each.getValue())) {
						matched = true;

						// updated
						EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
								processingUnitBranchAssoc.getBranchRid().getBranchRid(),
								processingUnitBranchAssoc.getIsActive(), each.getKey(), each.getValue(), eventHeaderRid,
								eventHeader.getRidEvent(), "UPDATE",
								processingUnitBranchAssoc.getProcessingBranchRid());
						eventDetails.add(eventDetail);
						break;
					}
				}

			}
			if (!matched) {
				// created
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid", null, null,
						each.getKey(), each.getValue(), eventHeaderRid, eventHeader.getRidEvent(), "CREATE", null);
				eventDetails.add(eventDetail);
			}
		}

		branchesData.stream().forEach(each -> {
			if (!newBranchMap.containsKey(each.getBranchRid().getBranchRid())) {
				// deleted
				EventDetails eventDetail = CommonUtils.prepareEventDetailObject("branch", "branchRid",
						each.getBranchRid().getBranchRid(), each.getIsActive(), null, null, eventHeaderRid,
						eventHeader.getRidEvent(), "DELETE", each.getProcessingBranchRid());
				eventDetails.add(eventDetail);
			}
		});

		for (EventDetails eventDetail : eventDetails) {
			CommonUtils.createAuditFields(eventDetail, eventHeader);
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

		if (!eventHeader.getBusinessObjectRid().contains("PRU")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		ProcessingUnit fetchedData = this.processingUnitRepository.findById(eventHeader.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid ProcessingUnit RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> processingUnitData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			if (!eventDetail.getFieldType().equals("Object")) {
				if (eventDetail.getFieldName().equals("bankRid")) {
					Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
									"Invalid Bank RID"));
					processingUnitData.put(eventDetail.getFieldName(), bank);
				} else {
					processingUnitData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
				}
			} else {
				if (eventDetail.getOperationType().equals("DELETE")) {
					String associationRid = CommonUtils.prepareDelete(eventDetail.getFieldValueOld());
					this.processingUnitBranchAssocRepository.deleteById(associationRid);
				} else if (eventDetail.getOperationType().equals("CREATE")) {
					Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(),
							"processingUnitRid", fetchedData, "isActive");

					Branch branch = this.branchRepository.findById(preparedMap.get("branchRid").toString())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
									"Invalid branch RID"));
					preparedMap.put("branchRid", branch);
					ProcessingUnitBranchAssoc preparedObject = CommonUtils.prepareCreate(preparedMap,
							ProcessingUnitBranchAssoc.class);
					CommonUtils.createAuditFields(preparedObject, eventHeader);
					this.processingUnitBranchAssocRepository.save(preparedObject.createNewInstance());
				} else if (eventDetail.getOperationType().equals("UPDATE")) {
					Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
					ProcessingUnitBranchAssoc processingUnitBranch = this.processingUnitBranchAssocRepository
							.findById(preparedMap.get("associationRid"))
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
									"Invalid processing unit branch Association RID"));
					processingUnitBranch.setIsActive(preparedMap.get("status"));
					CommonUtils.moveCreateFieldsToUpdate(processingUnitBranch, eventHeader);
					this.processingUnitBranchAssocRepository.save(processingUnitBranch);
				}
			}

		}
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnitData, ProcessingUnit.class);
		ProcessingUnit mergedData = CommonUtils.mergeObjects(fetchedData, processingUnitObj);
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.processingUnitRepository.save(mergedData);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Updated successfully");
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
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("INITBNKUPD").activityName("Initiate bank update")
						.activityDescription("This api is used to initiate update bank").build(),
				audit, "CRE");

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("processingUnitRid", eventHeader.getBusinessObjectRid());

		Object processingUnitInquireDataOld = this.getProcessingUnitInquireData(CommonUtils.getObjectFromMap(map1))
				.getContent().get(0);
		result.put("old", processingUnitInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		ProcessingUnitInquireDTO processingUnitInquireDataNew = new ProcessingUnitInquireDTO();
		Map<String, Object> processingUnitData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			if (!eventDetail.getFieldType().equals("Object")) {
				if (eventDetail.getFieldType().equals("Bank")) {
					Bank bank = this.bankRepository.findById(eventDetail.getFieldValueNew())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
									"Invalid Bank RID"));
					processingUnitData.put(eventDetail.getFieldName(), bank);
				} else {
					processingUnitData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
				}
			} else {
				AssociationActiveDTO<Branch> data = CommonUtils.handleEntityEvent(eventDetail, Branch.class,
						"branchRid", "isActive", "status", branchRepository);
				if (data != null) {
					processingUnitInquireDataNew.getBranches().add(data);
				}

			}

		}
		ProcessingUnit processingUnitObj = CommonUtils.extractObject(processingUnitData, ProcessingUnit.class);
		processingUnitInquireDataNew.setProcessingUnit(processingUnitObj);
		result.put("new", processingUnitInquireDataNew);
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
						Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
								.eventRid(null).userRid(field.getUserRid()).activityCode("UPDPRUSTAT")
								.activityName("Update processing unit business object status")
								.activityDescription(
										"This api is used to update processing unit business object status")
								.build(),
						auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		ProcessingUnit processingUnit = this.processingUnitRepository.findById(obj.getBusinessObjectRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034",
						"Invalid Processing Unit RID"));

		processingUnit.setMainStatus(obj.getMainStatus());
		processingUnit.setSubStatus(obj.getSubStatus());
		this.processingUnitRepository.save(processingUnit);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}

		return CommonUtils.successResponse("Processing unit status updated successfully", null);

	}

}
