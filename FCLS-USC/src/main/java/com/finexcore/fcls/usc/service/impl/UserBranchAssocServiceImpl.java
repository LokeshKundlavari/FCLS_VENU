//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserBranchAssocServiceImpl				  //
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.UserBranchAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.RidDTO;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.UserBranchAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserBranchAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserBranchAssocServiceImpl implements UserBranchAssocService {

	private final UsersRepository usersRepository;
	private final UserBranchAssocRepository userBranchAssocRepository;
	private final BranchRepository branchRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@Override
	@SneakyThrows
	public Response createUserBranchAssociation(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userBranchAssoc = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		
		if (userBranchAssoc instanceof List<?>) {
			List<UserBranchAssoc> userBranchAssocResp = new ArrayList<UserBranchAssoc>();
			for (Object userBranchAssocItem : (List<?>) userBranchAssoc) {
				UserBranchAssoc extractuserBranchAssocObj = CommonUtils.extractObject(userBranchAssocItem, UserBranchAssoc.class);
				extractuserBranchAssocObj.setCreateUserId(userRid);
				if(counter == 0) {
					commonUtils.createAuditRecord(
							Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("CREUSRBRN")
									.activityName("Create User Branch Association").activityDescription("To create user branch association").build(), extractuserBranchAssocObj, "CRE");
					counter++;
				}
				UserBranchAssoc createUserBranchAssoc1 = createUserBranchAssocBusinessLogic(extractuserBranchAssocObj);
				userBranchAssocResp.add(createUserBranchAssoc1);
			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46,
					"User-Branch association");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), userBranchAssocResp);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		
	}

	private UserBranchAssoc createUserBranchAssocBusinessLogic(UserBranchAssoc userBranchAssoc1) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
		UsersEntity usersEntity = this.usersRepository.findById(userBranchAssoc1.getUserRid().getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
		Branch branch = this.branchRepository.findById(userBranchAssoc1.getBranchRid().getBranchRid())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

		UserBranchAssoc fetchedData = this.userBranchAssocRepository.findByUserRidAndBranchRid(usersEntity,
				branch);
		if (fetchedData != null) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_38, "user",
					"branch");
			throw new CustomException(msgConfig2.getMsgType(), "Resource Already Exists Exception",
					MsgID.SM_MSG_ID_38, msgConfig2.getDesc());
		}

		if ("Y".equals(userBranchAssoc1.getIsMainBranch())) {
			UserBranchAssoc mainBranch = userBranchAssocRepository.findByUserRidAndIsMainBranch(usersEntity,
					"Y");
			if (mainBranch != null) {
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdFourParam(MsgID.SM_MSG_ID_39, "user",
						"role");
				throw new CustomException(msgConfig2.getMsgType(), "Conflict Exception", MsgID.SM_MSG_ID_39,
						msgConfig2.getDesc());
			}

		}
		userBranchAssoc1.setIsMainBranch(CommonUtils.defaultIfEmpty(userBranchAssoc1.getIsMainBranch(), "N"));
		userBranchAssoc1.setCreateCountry(ipInfo.getCountry(userBranchAssoc1.getCreateIP()));
		userBranchAssoc1.setCreateIP(ipInfo.getIpAddress(userBranchAssoc1.getCreateIP()));
		userBranchAssoc1.setCreateLocation(ipInfo.getLocation(userBranchAssoc1.getCreateIP()));
		userBranchAssoc1.setUpdateCountry(ipInfo.getCountry(userBranchAssoc1.getCreateIP()));
		userBranchAssoc1.setUpdateIP(ipInfo.getIpAddress(userBranchAssoc1.getCreateIP()));
		userBranchAssoc1.setUpdateLocation(ipInfo.getLocation(userBranchAssoc1.getCreateIP()));
		return this.userBranchAssocRepository.save(userBranchAssoc1.createNewInstance());
	}
	
	@Override
	@SneakyThrows
	public Response getBranchesByUserRid(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserBranchAssoc userBranchAssoObj = CommonUtils.extractObject(object, UserBranchAssoc.class);
		userBranchAssoObj.setCreateUserId(covertedUserRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid)
				.activityCode("GETBRNONUSR").activityName("Get Branches by User RID")
				.activityDescription("To get branches by user's RID").build(), userBranchAssoObj, "CRE");

		if (userRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

		}
		Set<Branch> branches = new HashSet<>();
		for (String userRid : userRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
			UsersEntity user = this.usersRepository.findById(userRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<UserBranchAssoc> fetchedAssociations = this.userBranchAssocRepository.findByUserRid(user);
			if (fetchedAssociations.size() > 0) {
				for (UserBranchAssoc userBranchAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
					Branch branch = this.branchRepository.findById(userBranchAssoc.getBranchRid().getBranchRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					if ("ALL".equals(userRids.getFilterType())) {
						branches.add(branch);
					} else if ("ACT".equals(userRids.getFilterType())) {
						if ("Y".equals(branch.getIsActive())) {
							branches.add(branch);
						}
					} else if ("INACT".equals(userRids.getFilterType())) {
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
		List<Branch> branchesList = new ArrayList<>(branches);
		if (branchesList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "branch");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Branches");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), branchesList);
		}

	}

	@Override
	@SneakyThrows
	public Response getUsersByBranchRid(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO branchRids = CommonUtils.extractObject(object, RidDTO.class);
		String covertedUserRid=appConfig.convertUserIdToUserRid(userId);
		UserBranchAssoc userBranchAssoObj = CommonUtils.extractObject(object, UserBranchAssoc.class);
		userBranchAssoObj.setCreateUserId(covertedUserRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(covertedUserRid)
				.activityCode("GETUSRONBRN").activityName("Get Users by Branch RID")
				.activityDescription("To get users by branch's RID").build(), userBranchAssoObj, "CRE");

		if (branchRids.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		Set<UsersEntity> users = new HashSet<>();
		for (String branchRid : branchRids.getRids()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Branch");
			Branch branch = this.branchRepository.findById(branchRid)
					.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
							MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
			List<UserBranchAssoc> fetchedAssociations = this.userBranchAssocRepository.findByBranchRid(branch);
			if (fetchedAssociations.size() > 0) {
				for (UserBranchAssoc userTimeRegionAssoc : fetchedAssociations) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "User");
					UsersEntity user = this.usersRepository.findById(userTimeRegionAssoc.getUserRid().getUserRid())
							.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(),
									"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					if ("ALL".equals(branchRids.getFilterType())) {
						users.add(user);
					} else if ("ACT".equals(branchRids.getFilterType())) {
						if ("Y".equals(user.getIsActive())) {
							users.add(user);
						}
					} else if ("INACT".equals(branchRids.getFilterType())) {
						if ("N".equals(user.getIsActive())) {
							users.add(user);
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

		List<UsersEntity> usersList = new ArrayList<>(users);
		if (usersList.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "user");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), usersList);
		}

	}

	@Override
	@SneakyThrows
	public Response markAsUserMainBranch(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid=appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		String userBranchAssocRid = (String) map.get("userBranchRid");
		UserBranchAssoc userBranchAssoObj = CommonUtils.extractObject(object, UserBranchAssoc.class);
		userBranchAssoObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("MRKMAINUSRBRN")
						.activityName("Mark as User main Branch").activityDescription("To mark as user main branch").build(),userBranchAssoObj,"UPD");
		
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
				"User-Branch association");
		UserBranchAssoc userBranchAssoc = this.userBranchAssocRepository.findById(userBranchAssocRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
		UserBranchAssoc mainAssociation = this.userBranchAssocRepository
				.findByUserRidAndIsMainBranch(userBranchAssoc.getUserRid(), "Y");
		if (mainAssociation != null) {
			mainAssociation.setIsMainBranch("N");
			this.userBranchAssocRepository.save(mainAssociation);
		}
		userBranchAssoc.setIsMainBranch("Y");
		CommonUtils.updateAuditFields(userBranchAssoc, userBranchAssoObj);
		this.userBranchAssocRepository.save(userBranchAssoc);
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Marked");
		log.info(msgConfig1.getDesc());
		return CommonUtils.successResponse(msgConfig1.getDesc(), null);

	}

	@Override
	@SneakyThrows
	public Response deleteUserBranchAssociations(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		RidDTO userBranchAssocs = CommonUtils.extractObject(object, RidDTO.class);
		String userRid=appConfig.convertUserIdToUserRid(userId);
		UserBranchAssoc extractUserBranchAssocObj = CommonUtils.extractObject(object, UserBranchAssoc.class);
		extractUserBranchAssocObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODSG336DW500000011750").subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("DLTUSRBRN")
				.activityName("Delete User Branch Association").activityDescription("To delete user branch association based on its RID").build(),extractUserBranchAssocObj,"UPD");
		
		if (userBranchAssocs.getRids().isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "input data");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
					.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		this.userBranchAssocRepository.deleteAllById(userBranchAssocs.getRids());
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Deleted records");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

}
