//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ProcessingUnitBranchAssocServiceImpl		  //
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.ProcessingUnitBranchAssoc;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitBranchAssocRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.ProcessingUnitBranchAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class ProcessingUnitBranchAssocServiceImpl implements ProcessingUnitBranchAssocService {

	private final BranchRepository branchRepository;
	private final ProcessingUnitBranchAssocRepository processingUnitBranchAssocRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@Override
	public Response createProcessingUnitBranchAssociation(Object processingUnitBranchAssocs) {
		Map<String, Object> map = CommonUtils.getMap(processingUnitBranchAssocs);
		Object processingUnitBranchAssocObj = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(processingUnitBranchAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		List<ProcessingUnitBranchAssoc> processingUnitBranchAssocList = new ArrayList<ProcessingUnitBranchAssoc>();
		if (processingUnitBranchAssocObj instanceof List<?>) {
			for (Object processingUnitBranchAssocItem : (List<?>) processingUnitBranchAssocObj) {
				ProcessingUnitBranchAssoc processingUnitBranchAssoc1 = CommonUtils
						.extractObject(processingUnitBranchAssocItem, ProcessingUnitBranchAssoc.class);
				processingUnitBranchAssoc1.setCreateUserId(userRid);
				ProcessingUnitBranchAssoc createprocessingUnitBranchAssoc = createProcessingUnitBranchAssociationBusinessLogic(
						processingUnitBranchAssoc1);
				processingUnitBranchAssocList.add(createprocessingUnitBranchAssoc);
				if (counter == 0) {

					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
							.subModuleRid("001SUM3W7MRBZY00000012750").eventRid(null).userRid(userRid)
							.activityCode("CREPRCUNTUSROL").activityName("Create Processing Unit Branch Association")
							.activityDescription("To create processing unit branch association").build(),
							processingUnitBranchAssoc1, "CRE");
					counter++;
				}

			}
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"Processing Unit - Branch Association");
			log.info(msgConfig1.getDesc());
			return CommonUtils.successResponseList(msgConfig1.getDesc(), processingUnitBranchAssocList);

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}

	}

	private ProcessingUnitBranchAssoc createProcessingUnitBranchAssociationBusinessLogic(
			ProcessingUnitBranchAssoc processingUnitBranchAssoc) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
		Branch branch = this.branchRepository.findById(processingUnitBranchAssoc.getBranchRid().getBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
		ProcessingUnit processingUnit = this.processingUnitRepository
				.findById(processingUnitBranchAssoc.getProcessingUnitRid().getProcessingUnitRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		ProcessingUnitBranchAssoc fetchedData = this.processingUnitBranchAssocRepository
				.findByBranchRidAndProcessingUnitRid(branch, processingUnit);

		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "branch",
					"processing unit");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_38,
					msgConfig2.getDesc());
		}

		processingUnitBranchAssoc.setIsActive(CommonUtils.defaultIfEmpty(processingUnitBranchAssoc.getIsActive(),"Y"));
		processingUnitBranchAssoc = processingUnitBranchAssoc.createNewInstance();
		processingUnitBranchAssoc.setCreateCountry(ipInfo.getCountry(processingUnitBranchAssoc.getCreateIP()));
		processingUnitBranchAssoc.setCreateIP(ipInfo.getIpAddress(processingUnitBranchAssoc.getCreateIP()));
		processingUnitBranchAssoc.setCreateLocation(ipInfo.getLocation(processingUnitBranchAssoc.getCreateIP()));
		processingUnitBranchAssoc.setUpdateCountry(ipInfo.getCountry(processingUnitBranchAssoc.getCreateIP()));
		processingUnitBranchAssoc.setUpdateIP(ipInfo.getIpAddress(processingUnitBranchAssoc.getCreateIP()));
		processingUnitBranchAssoc.setUpdateLocation(ipInfo.getLocation(processingUnitBranchAssoc.getCreateIP()));	
		return this.processingUnitBranchAssocRepository.save(processingUnitBranchAssoc.createNewInstance());

	}

	@Override
	@SneakyThrows
	public Response activateInactivateProcessingUnitBranchAssociation(Object processingUnitBranchAssocReq) {

		Map<String, Object> map = CommonUtils.getMap(processingUnitBranchAssocReq);
		CommonFields field = commonUtils.getCommonFields(processingUnitBranchAssocReq);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String actType = (String) map.get("actType");
		ProcessingUnitBranchAssoc processingUnitBranchAssocObj = CommonUtils.extractObject(processingUnitBranchAssocReq,
				ProcessingUnitBranchAssoc.class);
		processingUnitBranchAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUM3W7MRBZY00000012750").eventRid(null).userRid(userRid)
				.activityCode("ACTINACTPRCUNIT")
				.activityName("Activate or Inactivate Processing Unit Branch Association")
				.activityDescription("To activate or inactivate Processing Unit Branch Association based on its RID")
				.build(), processingUnitBranchAssocObj, "UPD");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"Processing Unit-Branch Association");
		ProcessingUnitBranchAssoc processingUnitBranchAssoc = this.processingUnitBranchAssocRepository
				.findById(processingUnitBranchAssocObj.getProcessingBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		String isActive = processingUnitBranchAssoc.getIsActive();

		if (actType.equals("ACT")) {
			if (isActive.equals("N")) {
				processingUnitBranchAssoc.setIsActive("Y");
				CommonUtils.updateAuditFields(processingUnitBranchAssoc, processingUnitBranchAssocObj);
				processingUnitBranchAssoc.setUpdateCountry(ipInfo.getCountry(processingUnitBranchAssocObj.getCreateIP()));
				processingUnitBranchAssoc.setUpdateIP(ipInfo.getIpAddress(processingUnitBranchAssocObj.getCreateIP()));
				processingUnitBranchAssoc.setUpdateLocation(ipInfo.getLocation(processingUnitBranchAssocObj.getCreateIP()));
				this.processingUnitBranchAssocRepository.save(processingUnitBranchAssoc);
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
				processingUnitBranchAssoc.setIsActive("N");
				CommonUtils.updateAuditFields(processingUnitBranchAssoc, processingUnitBranchAssocObj);
				processingUnitBranchAssoc.setUpdateCountry(ipInfo.getCountry(processingUnitBranchAssocObj.getCreateIP()));
				processingUnitBranchAssoc.setUpdateIP(ipInfo.getIpAddress(processingUnitBranchAssocObj.getCreateIP()));
				processingUnitBranchAssoc.setUpdateLocation(ipInfo.getLocation(processingUnitBranchAssocObj.getCreateIP()));
				this.processingUnitBranchAssocRepository.save(processingUnitBranchAssoc);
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
	public Response getProcessingUnitsBasedOnBranchRids(Object branchRids) {

		CommonFields field = commonUtils.getCommonFields(branchRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO branchRid1 = CommonUtils.extractObject(branchRids, RidDTO.class);
		ProcessingUnitBranchAssoc extractDepartmentBranchAssocObj = CommonUtils.extractObject(branchRids,
				ProcessingUnitBranchAssoc.class);
		extractDepartmentBranchAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("GETPRCUNTONBRNRID")
						.activityName("Get Processing Unit Based On Branch Rids")
						.activityDescription("To Get Processing Unit Based On Branch Rid").build(),
				extractDepartmentBranchAssocObj, "CRE");

		if (branchRid1.getRids().isEmpty()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<ProcessingUnit> processingUnits = new HashSet<>();
		for (String branchRid : branchRid1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
			Branch branch = this.branchRepository.findById(branchRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

			List<ProcessingUnitBranchAssoc> fetchedAssociations = this.processingUnitBranchAssocRepository
					.findByBranchRid(branch);

			if (fetchedAssociations.size() > 0) {
				for (ProcessingUnitBranchAssoc processingUnitBranchAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"Processing Unit");
					ProcessingUnit processingUnit = this.processingUnitRepository
							.findById(processingUnitBranchAssoc.getProcessingUnitRid().getProcessingUnitRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(branchRid1.getFilterType())) {
						processingUnits.add(processingUnit);
					} else if ("ACT".equals(branchRid1.getFilterType())) {
						if ("Y".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else if ("INACT".equals(branchRid1.getFilterType())) {
						if ("N".equals(processingUnit.getIsActive())) {
							processingUnits.add(processingUnit);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"Filter Type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<ProcessingUnit> processingUnitList = new ArrayList<>(processingUnits);
		if (processingUnitList.isEmpty()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Processing Units");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponse(msgConfig2.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49,
					"List of Processing Units");
			log.info(msgConfig2.getDesc());
			return CommonUtils.successResponseList(msgConfig2.getDesc(), processingUnitList);
		}

	}

	@Override
	public Response getBranchesBasedOnProcessingUnitRid(Object processingUnitRids) {

		CommonFields field = commonUtils.getCommonFields(processingUnitRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO processingUnitRid1 = CommonUtils.extractObject(processingUnitRids, RidDTO.class);
		ProcessingUnitBranchAssoc extractProcessingUnitBranchAssocObj = CommonUtils.extractObject(processingUnitRids,
				ProcessingUnitBranchAssoc.class);
		extractProcessingUnitBranchAssocObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("GETBRNONPRCUNTRID")
						.activityName("Get Department Based On Branch Rids")
						.activityDescription("To Get Department Based On Branch Rid").build(),
				extractProcessingUnitBranchAssocObj, "CRE");

		if (processingUnitRid1.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<Branch> branches = new HashSet<>();
		for (String processingUnitRid : processingUnitRid1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Processing Unit");
			ProcessingUnit processingUnit = this.processingUnitRepository.findById(processingUnitRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

			List<ProcessingUnitBranchAssoc> fetchedAssociations = this.processingUnitBranchAssocRepository
					.findByProcessingUnitRid(processingUnit);

			if (fetchedAssociations.size() > 0) {
				for (ProcessingUnitBranchAssoc processingUnitBranchAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
					Branch branch = this.branchRepository
							.findById(processingUnitBranchAssoc.getBranchRid().getBranchRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(processingUnitRid1.getFilterType())) {
						branches.add(branch);
					} else if ("ACT".equals(processingUnitRid1.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else if ("INACT".equals(processingUnitRid1.getFilterType())) {
						if ("N".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"Filter Type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
				}

			}
		}
		List<Branch> branchesList = new ArrayList<>(branches);
		if (branchesList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Branches");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "List of Branches");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), branchesList);
		}

	}

	@Override
	public Response deleteProcessingUnitBranchAssociations(Object processingUnitBranchAssocRids) {

		CommonFields field = commonUtils.getCommonFields(processingUnitBranchAssocRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO processingUnitBranchAssocRid1 = CommonUtils.extractObject(processingUnitBranchAssocRids, RidDTO.class);
		ProcessingUnitBranchAssoc extractProcessingUnitBranchAssocObj = CommonUtils
				.extractObject(processingUnitBranchAssocRids, ProcessingUnitBranchAssoc.class);
		extractProcessingUnitBranchAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUM3W7MRBZY00000012750")
						.eventRid(null).userRid(userRid).activityCode("DLTPRCUNTBRN")
						.activityName("Delete Processing Unit Branch Association")
						.activityDescription("To delete Processing Unit Branch Association based on RID").build(),
				extractProcessingUnitBranchAssocObj, "UPD");

		if (processingUnitBranchAssocRid1.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.processingUnitBranchAssocRepository.deleteAllById(processingUnitBranchAssocRid1.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51,
				"Processing Unit-Branch associations have been deleted");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

}
