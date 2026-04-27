//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchServiceImpl						      //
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
import com.finexcore.fcls.usc.data.entity.Branch;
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
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.BranchUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentBranchAssocRepository;
import com.finexcore.fcls.usc.repository.EventChangeDetailRepository;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.TeamBranchAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserBranchAssocRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.BranchService;
import com.finexcore.fcls.usc.service.EventHeaderService;
import com.finexcore.fcls.usc.service.MsgConfigService;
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
public class BranchServiceImpl implements BranchService {

	private final TimeRegionRepository timeRegionRepository;
	private final BranchRepository branchRepository;
	private final BankRepository bankRepository;
	private final UserBranchAssocRepository userBranchAssocRepository;
	private final TeamBranchAssocRepository teamBranchAssocRepository;
	private final BranchUserRoleAssocRepository branchUserRoleAssocRepository;
	private final DepartmentBranchAssocRepository departmentBranchAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;
	private final IpInformationImpl ipInfo;
	private final UserTablePreferenceRepository userTablePreferenceRepository;
	private final EventHeaderService eventHeaderService;
	private final FilterConditionRepository filterConditionRepository;
	private MsgConfigResponse msgResp;
	private final EventsRepository eventsRepository;
	private final EventChangeDetailRepository eventChangeDetailRepository;

	@SneakyThrows
	@Override
	public Response createBranch(Object branch) {

		Map<String, Object> map = CommonUtils.getMap(branch);
		Object branches = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(branch);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		int counter = 0;

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Branch");
		if (branches instanceof List<?>) {
			List<Branch> branchResp = new ArrayList<Branch>();
			for (Object branchItem : (List<?>) branches) {
				Branch extractBranchObj = CommonUtils.extractObject(branchItem, Branch.class);
				extractBranchObj.setCreateUserId(userRid);
				Branch createBranch1 = createBranchBusinessLogic(extractBranchObj);
				branchResp.add(createBranch1);
				if (counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODZDCLBT3100000012080")
									.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid)
									.activityCode("CREBRAOBJ").activityName("Create Branch")
									.activityDescription("This api is used to create a branch").build(),
							extractBranchObj, "CRE");
					counter++;
				}
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), branchResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	private Branch createBranchBusinessLogic(Branch branch1) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
		TimeRegion timeRegion = this.timeRegionRepository.findById(branch1.getTimeRegionRid().getTimeRegionRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		branch1.setCreateCountry(ipInfo.getCountry(branch1.getCreateIP()));
		branch1.setCreateIP(ipInfo.getIpAddress(branch1.getCreateIP()));
		branch1.setCreateLocation(ipInfo.getLocation(branch1.getCreateIP()));
		branch1.setUpdateCountry(ipInfo.getCountry(branch1.getCreateIP()));
		branch1.setUpdateIP(ipInfo.getIpAddress(branch1.getCreateIP()));
		branch1.setUpdateLocation(ipInfo.getLocation(branch1.getCreateIP()));

		branch1.setBankRid(timeRegion.getBankRid().getBankRid());
		Branch fetchedData = this.branchRepository.findByBranchCodeAndTimeRegionRid(branch1.getBranchCode(),
				timeRegion);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "time region",
					"branch");
			throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_37,
					msgConfig1.getDesc());
		}

		if ("Y".equals(branch1.getIsMainBranch())) {
			Branch mainBranch = branchRepository.findByTimeRegionRidAndIsActiveAndIsMainBranch(timeRegion, "Y", "Y");
			if (mainBranch != null) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39, "time region",
						"branch");
				throw new CustomException("ERROR", "Resource Already Exists Exception", MsgID.SM_MSG_ID_39,
						msgConfig1.getDesc());
			}
		}
		branch1.setIsMainBranch(CommonUtils.defaultIfEmpty(branch1.getIsMainBranch(), "N"));
		branch1.setIsTransactionalBranch(CommonUtils.defaultIfEmpty(branch1.getIsTransactionalBranch(), "Y"));
		// @This is the temporary fox for configuration ,Charm will fix
		branch1.setConfigurationRid("CH00000007");
		return branchRepository.save(branch1.createNewInstance());
	}

	@SneakyThrows
	@Override
	public Response activateOrInactivateBranch(Object branchReq) {

		Map<String, Object> map = CommonUtils.getMap(branchReq);

		CommonFields field = commonUtils.getCommonFields(branchReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String actType = (String) map.get("actType");

		Branch branchObj = CommonUtils.extractObject(branchReq, Branch.class);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("BRAACTIACT")
				.activityName("Activate or InActivate Branch").activityDescription("To Activate or InActivate Branch")
				.build(), branchObj, "CRE");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
		Branch branch = this.branchRepository.findById(branchObj.getBranchRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig1.getDesc()));
		String isActive = branch.getIsActive();
		if ("ACT".equals(actType)) {
			if ("N".equals(isActive)) {
				branch.setIsActive("Y");
				CommonUtils.updateAuditFields(branch, branchObj);
				branch.setUpdateCountry(ipInfo.getCountry(branch.getCreateIP()));
				branch.setUpdateIP(ipInfo.getIpAddress(branch.getCreateIP()));
				branch.setUpdateLocation(ipInfo.getLocation(branch.getCreateIP()));
				this.branchRepository.save(branch);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);

			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}

		} else if ("INACT".equals(actType)) {

			Response response = checkAssociations(branch);
			if (!response.getStatusResponse().getStatus().equals("SUCCESS"))
				return response;

			else {

				if ("Y".equals(isActive)) {
					branch.setIsActive("N");
					CommonUtils.updateAuditFields(branch, branchObj);
					branch.setUpdateCountry(ipInfo.getCountry(branch.getCreateIP()));
					branch.setUpdateIP(ipInfo.getIpAddress(branch.getCreateIP()));
					branch.setUpdateLocation(ipInfo.getLocation(branch.getCreateIP()));
					this.branchRepository.save(branch);
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
							"Inactivated");
					log.info(msgConfig.getDesc());
					return CommonUtils.successResponse(msgConfig.getDesc(), null);

				} else {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "inactive");
					log.info(msgConfig.getDesc());
					return CommonUtils.successResponse(msgConfig.getDesc(), null);

				}
			}

		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "activation type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();

			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}

	}

	@SneakyThrows
	@Override
	public Response getBranchesBasedOnTimeRegions(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);

		RidDTO timeRegionRids = CommonUtils.extractObject(object, RidDTO.class);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("GETBRATIR")
				.activityName("Get Branch Based on time Region")
				.activityDescription("Get Branch Based on time Region RID.").build(), auditObject, "CRE");
		if (timeRegionRids.getRids().isEmpty()) {
			Response response = getNoInputDataMsg();
			return response;
		}
		Set<Branch> branches = new HashSet<>();
		for (String timeRegionRid : timeRegionRids.getRids()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
			TimeRegion timeRegion = this.timeRegionRepository.findById(timeRegionRid)
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
							msgConfig1.getDesc()));
			List<Branch> fetchedBranches = this.branchRepository.findByTimeRegionRid(timeRegion);
			if (fetchedBranches.size() > 0) {
				for (Branch branch : fetchedBranches) {
					if ("ALL".equals(timeRegionRids.getFilterType())) {
						branches.add(branch);
					} else if ("ACT".equals(timeRegionRids.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else if ("INACT".equals(timeRegionRids.getFilterType())) {
						if ("N".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<Branch> branchList = new ArrayList<>(branches);
		if (branchList.isEmpty()) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branch");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponse(msgConfig3.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Branches");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponseList(msgConfig3.getDesc(), branchList);
		}

	}

	private Response checkAssociations(Branch branch) {
		if (!this.userBranchAssocRepository.findByBranchRid(branch).isEmpty()) {
			return messageConstruct("User-Branch", "Branch", MsgID.SM_MSG_ID_68);
		} else if (!teamBranchAssocRepository.findByBranchRid(branch).isEmpty()) {
			return messageConstruct("Team-Branch", "Branch", MsgID.SM_MSG_ID_68);
		} else if (!branchUserRoleAssocRepository.findByBranchRid(branch).isEmpty()) {
			return messageConstruct("Branch-UserRole", "Branch", MsgID.SM_MSG_ID_68);
		} else if (!departmentBranchAssocRepository.findByBranchRid(branch).isEmpty()) {
			return messageConstruct("Department-Branch", "Branch", MsgID.SM_MSG_ID_68);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}
	}

	private Response messageConstruct(String message, String message2, String messageCode) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(messageCode, message, message2);
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		InternalMsgRespEnum.ERRCUSTOM.setDesc(message + " Associations Exists");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRCUSTOM, errorBuild);

	}

	@Override
	public Response getAllBranches(Object branch) {
		Map<String, Object> map = CommonUtils.getMap(branch);

		CommonFields field = commonUtils.getCommonFields(branch);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String filterType = (String) map.get("filterType");

		Branch branchObj = CommonUtils.extractObject(branch, Branch.class);
		branchObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMUKHYDNHB00000012830")
						.eventRid(null).userRid(userRid).activityCode("GETALLBRN").activityName("Get all Branches")
						.activityDescription("To get all Branches based on its FilterType").build(),
				branchObj, "CRE");

		List<Branch> branches = new ArrayList<>();
		if ("ALL".equals(filterType)) {
			branches = this.branchRepository.findAll();
		} else if ("ACT".equals(filterType)) {
			branches = this.branchRepository.findByIsActive("Y");
		} else if ("INACT".equals(filterType)) {
			branches = this.branchRepository.findByIsActive("N");
		} else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "filter type");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
					.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
		}
		if (branches.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branches");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "branches");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponseList(msgConfig3.getDesc(), branches);
		}

	}

	@SneakyThrows
	@Override
	public Response getBranchesBasedOnBank(Object bankRid) {

		CommonFields field = commonUtils.getCommonFields(bankRid);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(bankRid, Audit.class);
		auditObject.setCreateUserId(userRid);

		RidDTO bankRids = CommonUtils.extractObject(bankRid, RidDTO.class);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("GETBRNONBNK")
				.activityName("Get Branch Based on Bank").activityDescription("Get Branch Based on Bank RID.").build(),
				auditObject, "CRE");

		if (bankRids.getRids().isEmpty()) {
			Response response = getNoInputDataMsg();
			return response;
		}
		Set<Branch> branches = new HashSet<>();
		for (String rid : bankRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Bank");
			this.bankRepository.findById(rid).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
					"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<Branch> fetchedData = this.branchRepository.findByBankRid(rid);

			if ("ALL".equals(bankRids.getFilterType())) {
				branches.addAll(fetchedData);
			} else {
				for (Branch branch : fetchedData) {
					if ("ACT".equals(bankRids.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else if ("INACT".equals(bankRids.getFilterType())) {
						if ("N".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}
			}

		}
		List<Branch> branchList = new ArrayList<>(branches);
		if (branchList.isEmpty()) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branches");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponse(msgConfig3.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Branches");
			log.info(msgConfig3.getDesc());
			return CommonUtils.successResponseList(msgConfig3.getDesc(), new ArrayList<>(branchList));
		}

	}

	@Override
	@SneakyThrows
	public Response validateBranch(Object branch) {
		Map<String, Object> map = CommonUtils.getMap(branch);
		Object branches = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(branch);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			log.error(msgResp.getDesc());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		boolean auditIndicator = true;

		List<StatusRespError> errorBuild = new ArrayList<>();

		if (branches instanceof List<?>) {

			for (Object branchItem : (List<?>) branches) {
				Branch branchObj = CommonUtils.extractObject(branchItem, Branch.class);

				if (auditIndicator) {
					branchObj.setCreateUserId(userRid);
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
							.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid)
							.activityCode("VALBRN").activityName("Validate Branch")
							.activityDescription("To validate branch using the RID").build(), branchObj, "CRE");
					auditIndicator = false;
				}
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Time Region");
				TimeRegion timeRegion = this.timeRegionRepository
						.findById(branchObj.getTimeRegionRid().getTimeRegionRid())
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				Branch fetchedData = this.branchRepository.findByBranchCodeAndTimeRegionRid(branchObj.getBranchCode(),
						timeRegion);
				if (fetchedData != null && CommonUtils.checkIfEmpty(branchObj.getBranchRid())) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37,
							"time region", "branch");
					errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
							.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
					log.error("Error occurred : {}", errorBuild);
				}

				if ("Y".equals(branchObj.getIsMainBranch())) {
					Branch mainBranch = branchRepository.findByTimeRegionRidAndIsActiveAndIsMainBranch(timeRegion, "Y",
							"Y");
					if (mainBranch != null){
						if((branchObj.getBranchRid()!=null && !mainBranch.getBranchRid().equals(branchObj.getBranchRid())) || branchObj.getBranchRid()==null ) {
							MsgConfigResponse msgConfig1 = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39,
									"time region", "branch");
							errorBuild.add(StatusRespError.builder().msgType(msgConfig1.getMsgType())
									.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build());
							log.error("Error occurred : {}", errorBuild);
						}

					}
				}
			}

		}

		else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
		if (errorBuild.size() == 0) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Validated");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			
			log.error(InternalMsgRespEnum.FAILVAL.getDesc());
			return CommonUtils.failResponseList(InternalMsgRespEnum.FAILVAL, errorBuild);
		}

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
	public Response getBranchInquireData(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid =field.getUserRid();

		String branchRid = (String) map.get("branchRid");
		Branch branchObj = CommonUtils.extractObject(object, Branch.class);
		branchObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMUKHYDNHB00000012830")
						.eventRid(null).userRid(userRid).activityCode("BRNHINQDTA")
						.activityName("Fetch branch inquire data")
						.activityDescription("This api is used to fetch the inquire data of branch").build(),
				branchObj, "CRE");
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
		Branch branch = this.branchRepository.findById(branchRid).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		log.info("Branch inquire data fetched successfully for business object : "+branchRid);
		return CommonUtils.successResponse("Branch inquire data fetched successfully", branch);

	}

	@Override
	public Response getFilteredBranches(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg="Fetched the branches filtered data successfully";
		String userId = (String) map.get("userId");
		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		String userRid = appConfig.convertUserIdToUserRid(userId);
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMUKHYDNHB00000012830")
						.eventRid(null).userRid(userRid).activityCode("BRNFLTDTA")
						.activityName("Fetch branch filtered data")
						.activityDescription("This api is used to fetch the filtered data of branch").build(),
				userFilter, "CRE");

		List<Branch> entireData = this.branchRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Branch> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Branch> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = branchRepository.findAll(filterEvaluator.buildSpecification());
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
				return CommonUtils.successResponseList(msg,
						filterEntities);
			}
			log.info(msg);
			return CommonUtils.successResponseList(msg, filteredData);

		} else {
			log.info("Fetched the branches data successfully");
			return CommonUtils.successResponse("Fetched the branches data successfully", entireData);
		}

	}

	@SneakyThrows
	@Override
	public Response initiateUpdate(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userId);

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

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("INITBRNUPD")
				.activityName("Initiate branch update")
				.activityDescription("This api is used to initiate update branch").build(), eventHeader, "CRE");

		String branchRid = eventHeader.getBusinessObjectRid();
		
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		EventChangeDetail eventChangeDetail=new EventChangeDetail();
		eventChangeDetail.setObjectPayload(jsonString);
		eventChangeDetail.setEventHeaderRid(eventHeaderRid);
		CommonUtils.createAuditFields(eventChangeDetail, eventHeader);
		this.eventChangeDetailRepository.save(eventChangeDetail.createNewInstance());
		
		log.info("Branch RID : "+branchRid);

		Branch branch = CommonUtils.extractObject(map.get(Constants.DATA_ENTITY), Branch.class);
		Branch fetchedData = this.branchRepository.findById(branchRid).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Branch RID"));

		List<FieldChangeDTO> changedUserData = commonUtils.identifyModifiedFields(fetchedData, branch);
		for (FieldChangeDTO field : changedUserData) {
			if (field.getFieldType().equals("TimeRegion")) {

				EventDetails eventDetail = CommonUtils.prepareNoStatusEventDetailObject(field.getFieldName(),
						fetchedData.getTimeRegionRid().getTimeRegionRid(), branch.getTimeRegionRid().getTimeRegionRid(),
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
		log.info("Branch update initiated successfully for business object : "+branchRid);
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

		if (!eventHeader.getBusinessObjectRid().contains("BRA")) {
			throw new CustomException("ERROR", "Something went wrong", "MSG002034", "Invalid event header rid");
		}

		Branch fetchedData = this.branchRepository.findById(eventHeader.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Branch RID"));

		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);
		Map<String, Object> branchData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {

			// TIMEREGION
			if (eventDetail.getFieldName().equals("timeRegionRid")) {
				TimeRegion timeRegion = this.timeRegionRepository.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid TimeRegion RID"));
				branchData.put(eventDetail.getFieldName(), timeRegion);
			} else {
				branchData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

		}
		Branch branchObj = CommonUtils.extractObject(branchData, Branch.class);
		Branch mergedData = CommonUtils.mergeObjects(fetchedData, branchObj);
		mergedData.setBankRid(mergedData.getTimeRegionRid().getBankRid().getBankRid());
		CommonUtils.moveCreateFieldsToUpdate(mergedData, eventHeader);
		this.branchRepository.save(mergedData);

		eventHeader.setStatus("COMP");
		EventHeader eventHeaderObj = CommonUtils.extractObject(object, EventHeader.class);
		eventHeaderObj.setUpdateUserId(userRid);
		CommonUtils.updateAuditFields(eventHeader, eventHeaderObj);
		this.eventHeaderRepository.save(eventHeader);
		log.info("Complete update for branch business object : "+businessObjectRid+" completed successfully");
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
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMUKHYDNHB00000012830").eventRid(null).userRid(userRid).activityCode("COMPBRAOBJ")
				.activityName("Compare branch objects")
				.activityDescription("This api is used to compare branch objects").build(), audit, "CRE");

		Map<String, Object> map1 = CommonUtils.getMap(object);
		map1.put("branchRid", eventHeader.getBusinessObjectRid());

		Object branchInquireDataOld = this.getBranchInquireData(CommonUtils.getObjectFromMap(map1)).getContent().get(0);
		result.put("old", branchInquireDataOld);
		List<EventDetails> eventDetails = this.eventDetailsRepository.findByEventHeaderRid(eventHeaderRid);

		Map<String, Object> branchnData = new HashMap<>();
		for (EventDetails eventDetail : eventDetails) {
			if (eventDetail.getFieldType().equals("TimeRegion")) {
				TimeRegion timeRegion = this.timeRegionRepository.findById(eventDetail.getFieldValueNew())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found  Exception", "MSG002034",
								"Invalid TimeRegion RID"));
				branchnData.put(eventDetail.getFieldName(), timeRegion);
			} else {
				branchnData.put(eventDetail.getFieldName(), eventDetail.getFieldValueNew());
			}

		}
		Branch branchObj = CommonUtils.extractObject(branchnData, Branch.class);
		result.put("new", branchObj);
		log.info("Edit summary for branch business object : "+businessObjectRid+" fetched successfully");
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
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMUKHYDNHB00000012830")
						.eventRid(null).userRid(field.getUserRid()).activityCode("UPDBRASTAT")
						.activityName("Update branch business object status")
						.activityDescription("This api is used to update branch business object status").build(),
				auditObject, "UPD");

		BusinessObjectStatus obj = CommonUtils.extractObject(object, BusinessObjectStatus.class);
		Branch branch = this.branchRepository.findById(obj.getBusinessObjectRid()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Branch RID"));

		branch.setMainStatus(obj.getMainStatus());
		branch.setSubStatus(obj.getSubStatus());
		this.branchRepository.save(branch);

		EventsEntity event = this.eventsRepository.findById(obj.getRidEvent()).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG002034", "Invalid Event RID"));

		if (obj.getMainStatus().equals(Constants.STATUS_ACTIVE) && event.getEventInitial().equals("N")) {
			this.completeUpdate(object);
		}
		log.info("Branch business object : "+obj.getBusinessObjectRid()+" status updated successfully");
		return CommonUtils.successResponse("Branch status updated successfully", null);

	}

}
