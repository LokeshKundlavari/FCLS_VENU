//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchUserRoleAssocServiceImpl		      //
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
import com.finexcore.fcls.usc.data.entity.BranchUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.BranchUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.service.BranchUserRoleAssocService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BranchUserRoleAssocServiceImpl implements BranchUserRoleAssocService {

	private final UserRoleRepository userRoleRepository;
	private final BranchRepository branchRepository;
	private final BranchUserRoleAssocRepository branchUserRoleAssocRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final IpInformationImpl ipInfo;

	@Override
	@SneakyThrows
	public Response createBranchUserRoleAssociation(Object branchUserRoleAssocs) {
		Map<String, Object> map = CommonUtils.getMap(branchUserRoleAssocs);
		Object branchUserRoleAssocs1 = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(branchUserRoleAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		int counter = 0;
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
				"Branch Userrole association");
		List<BranchUserRoleAssoc> result = new ArrayList<>();
		if (branchUserRoleAssocs1 instanceof List<?>) {

			for (Object branchUserRoleAssocsItem : (List<?>) branchUserRoleAssocs1) {
				BranchUserRoleAssoc branchUserRoleAss = CommonUtils.extractObject(branchUserRoleAssocsItem,
						BranchUserRoleAssoc.class);
				branchUserRoleAss.setCreateUserId(userRid);
				BranchUserRoleAssoc createBranchUserRoleAssoc1 = createBranchUserRoleAssociationsBusinessLogic(
						branchUserRoleAss);
				result.add(createBranchUserRoleAssoc1);

				if (counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750")
									.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
									.activityCode("CREDEPTUSROL").activityName("Create Branch User Role Association")
									.activityDescription("To create Branch user role association").build(),
							branchUserRoleAss, "CRE");
					counter++;
				}

			}

		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig1.getDesc());
		}
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), result);

	}

	private BranchUserRoleAssoc createBranchUserRoleAssociationsBusinessLogic(
			BranchUserRoleAssoc branchUserRoleAssoc1) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user");
		UserRole userRoleRid = this.userRoleRepository.findById(branchUserRoleAssoc1.getUserRoleRid().getUserRoleRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
		Branch branchRid = this.branchRepository.findById(branchUserRoleAssoc1.getBranchRid().getBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
		BranchUserRoleAssoc fetchedData = this.branchUserRoleAssocRepository.findByUserRoleRidAndBranchRid(userRoleRid,
				branchRid);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_37, "userrole",
					"branch");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception", MsgID.SM_MSG_ID_39,
					msgConfig2.getDesc());
		}

		if ("Y".equals(branchUserRoleAssoc1.getIsMainUserRole())) {
			BranchUserRoleAssoc mainUserRoleData = this.branchUserRoleAssocRepository
					.findByBranchRidAndIsMainUserRole(branchRid, "Y");
			if (mainUserRoleData != null) {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_39, "user",
						"role for the branch");
				throw new CustomException(msgConfig2.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39,
						msgConfig2.getDesc());
			}
		}
		branchUserRoleAssoc1.setCreateCountry(ipInfo.getCountry(branchUserRoleAssoc1.getCreateIP()));
		branchUserRoleAssoc1.setCreateIP(ipInfo.getIpAddress(branchUserRoleAssoc1.getCreateIP()));
		branchUserRoleAssoc1.setCreateLocation(ipInfo.getLocation(branchUserRoleAssoc1.getCreateIP()));
		branchUserRoleAssoc1.setUpdateCountry(ipInfo.getCountry(branchUserRoleAssoc1.getCreateIP()));
		branchUserRoleAssoc1.setUpdateIP(ipInfo.getIpAddress(branchUserRoleAssoc1.getCreateIP()));
		branchUserRoleAssoc1.setUpdateLocation(ipInfo.getLocation(branchUserRoleAssoc1.getCreateIP()));
		
		return this.branchUserRoleAssocRepository.save(branchUserRoleAssoc1.createNewInstance());
	}

	@Override
	@SneakyThrows
	public Response markAsMainUserRole(Object branchUserRoleAssociationRid) {
		Map<String, Object> map = CommonUtils.getMap(branchUserRoleAssociationRid);

		CommonFields field = commonUtils.getCommonFields(branchUserRoleAssociationRid);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();
		String branchUserRoleAssociationRid1 = (String) map.get("branchUserRoleAssociationRid");
		BranchUserRoleAssoc branchUserRoleAssociationObj = CommonUtils.extractObject(branchUserRoleAssociationRid,
				BranchUserRoleAssoc.class);
		branchUserRoleAssociationObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid).activityCode("MRKMAINUSROL")
				.activityName("Mark as main User Role").activityDescription("To mark as main user role").build(),
				branchUserRoleAssociationObj, "UPD");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"branch-userrole association");
		BranchUserRoleAssoc branchUserRoleAssoc = this.branchUserRoleAssocRepository
				.findById(branchUserRoleAssociationRid1).orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
						"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		BranchUserRoleAssoc mainAssociation = this.branchUserRoleAssocRepository
				.findByBranchRidAndIsMainUserRole(branchUserRoleAssoc.getBranchRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainUserRole("N");
			CommonUtils.updateAuditFields(mainAssociation, branchUserRoleAssociationObj);
			this.branchUserRoleAssocRepository.save(mainAssociation);
		}
		branchUserRoleAssoc.setIsMainUserRole("Y");
		CommonUtils.updateAuditFields(branchUserRoleAssoc, branchUserRoleAssociationObj);
		this.branchUserRoleAssocRepository.save(branchUserRoleAssoc);

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);

	}

	@Override
	@SneakyThrows
	public Response getAllUserRolesByBranch(Object branchRids) {

		CommonFields field = commonUtils.getCommonFields(branchRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();

		RidDTO branchRids1 = CommonUtils.extractObject(branchRids, RidDTO.class);

		Audit auditObject = CommonUtils.extractObject(branchRids, Audit.class);
		auditObject.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
				.activityCode("GETSUSRROLONBRNID").activityName("Get All User Roles based on Branch RID")
				.activityDescription("To get All User Roles based on Branch RID").build(), auditObject, "CRE");

		if (branchRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();

		}
		Set<UserRole> userRoles = new HashSet<>();
		for (String branchRid : branchRids1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
			Branch branch = this.branchRepository.findById(branchRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<BranchUserRoleAssoc> fetchedAssociations = this.branchUserRoleAssocRepository.findByBranchRid(branch);
			if (fetchedAssociations.size() > 0) {
				for (BranchUserRoleAssoc branchUserRoleAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"user role");
					UserRole userRole = this.userRoleRepository
							.findById(branchUserRoleAssoc.getUserRoleRid().getUserRoleRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					if ("ALL".equals(branchRids1.getFilterType())) {
						userRoles.add(userRole);
					} else if ("ACT".equals(branchRids1.getFilterType())) {
						if ("Y".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else if ("INACT".equals(branchRids1.getFilterType())) {
						if ("N".equals(userRole.getIsActive())) {
							userRoles.add(userRole);
						}
					} else {

						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}

				}
			}

		}

		List<UserRole> userRoleList = new ArrayList<>(userRoles);
		if (userRoleList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "user role");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User Roles");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userRoleList);
		}

	}

	@Override
	@SneakyThrows
	public Response getAllBranchesOfUserRole(Object userRoleRids) {

		CommonFields field = commonUtils.getCommonFields(userRoleRids);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO userRoleRids1 = CommonUtils.extractObject(userRoleRids, RidDTO.class);

		Audit auditObject = CommonUtils.extractObject(userRoleRids, Audit.class);
		auditObject.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMI7ZNPYD900000012680").eventRid(null).userRid(userRid)
				.activityCode("GETSDEPTONUSEROL").activityName("Get All Branches based on User Role RID")
				.activityDescription("To get Banches based on user role RID").build(), auditObject, "CRE");

		if (userRoleRids1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		Set<Branch> branches = new HashSet<>();
		for (String userRoleRid : userRoleRids1.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user role");
			UserRole userRole = this.userRoleRepository.findById(userRoleRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<BranchUserRoleAssoc> fetchedAssociations = this.branchUserRoleAssocRepository
					.findByUserRoleRid(userRole);
			if (fetchedAssociations.size() > 0) {
				for (BranchUserRoleAssoc branchUserRoleAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
					Branch branch = this.branchRepository.findById(branchUserRoleAssoc.getBranchRid().getBranchRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(userRoleRids1.getFilterType())) {
						branches.add(branch);
					} else if ("ACT".equals(userRoleRids1.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else if ("INACT".equals(userRoleRids1.getFilterType())) {
						if ("N".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else {
						MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35,
								"filter type");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig2.getMsgType())
								.msgCodeId(msgConfig2.getId()).msgDisplay(msgConfig2.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERRORILLEG, errorBuild);
					}
				}
			}
		}
		List<Branch> branchList = new ArrayList<>(branches);
		if (branchList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branch");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		}

		else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Branches");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), branchList);
		}

	}

	@Override
	@SneakyThrows
	public Response deleteBranchUserRoleAssociations(Object branchUserRoleAssocs) {

		CommonFields field = commonUtils.getCommonFields(branchUserRoleAssocs);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		RidDTO branchUserRoleAssocs1 = CommonUtils.extractObject(branchUserRoleAssocs, RidDTO.class);

		Audit auditObject = CommonUtils.extractObject(branchUserRoleAssocs, Audit.class);
		auditObject.setUpdateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMI7ZNPYD900000012680")
						.eventRid(null).userRid(userRid).activityCode("DLTBRNUSROL")
						.activityName("Delete Branch User Role RID")
						.activityDescription("To delete Branch user role based on its RID").build(),
				auditObject, "UPD");

		if (branchUserRoleAssocs1.getRids().isEmpty()) {
			return getNoInputDataMsg();
		}
		this.branchUserRoleAssocRepository.deleteAllById(branchUserRoleAssocs1.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@SneakyThrows
	private Response getNoInputDataMsg() {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		log.error("Error occurred : {}", errorBuild);
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

}
