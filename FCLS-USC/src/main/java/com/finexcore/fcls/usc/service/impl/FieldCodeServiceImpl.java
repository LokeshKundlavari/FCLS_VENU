//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: FieldCodeServiceImpl		 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 03-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.service.impl;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.FieldCodeEntity;
import com.finexcore.fcls.usc.data.entity.Modules;
import com.finexcore.fcls.usc.data.entity.SubModules;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldCodeTableDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.FieldCodeRepository;
import com.finexcore.fcls.usc.repository.LoanRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserBranchAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.service.FieldCodeService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FieldCodeServiceImpl implements FieldCodeService {

	private final FieldCodeRepository fieldCodeRepository;
	private final ModuleRepository moduleRepository;
	private final SubModuleRepository subModuleRepository;
	private final UsersRepository usersRepository;
	private final BranchRepository branchRepository;
	private final UserBranchAssocRepository userBranchAssocRepository;
	// private final EventsRepository eventRepository;
	private final MsgConfigService msgService;
	// private final AppConfig appConfig;
	private final AppConfig appConfig;
	private final CommonUtils commonUtils;
	private final UserTableFilterRepository userTableFilterRepository;

	private final BankRepository bankRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final DepartmentRepository departmentRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final TeamRepository teamRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final UserRoleRepository userRoleRepository;
	private final LoanRepository loanRepository;
	private final LoanIqServiceImpl loanIqServiceImpl;

//	@Override
//	public Response getFieldCodesBasedOnModuleSubmoduleEvent(String moduleCode, String subModuleCode,
//			String eventCode) {
//	
//	    if(moduleCode == null) {
//	    	StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
//					.msgDisplay("No Input Data Found").build();
//			return CommonUtils.failResponse("Module code not found", errorBuild);
//	    }
//	    if(subModuleCode == null) {
//	    	StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
//					.msgDisplay("No Input Data Found").build();
//			return CommonUtils.failResponse("Sub Module code not found", errorBuild);
//	    }
//	    
//	    Modules moduleEntity = this.moduleRepository.findByModuleCode(moduleCode);
//    	if(moduleEntity == null) {
//    		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
//					.msgDisplay("No Input Data Found").build();
//			return CommonUtils.failResponse("Invalid Module Code", errorBuild);
//    	}
//    	SubModules subModuleEntity = this.subModuleRepository.findBySubModuleCodeAndRidModule(subModuleCode,moduleEntity.getRidModule());
//    	if(subModuleEntity == null) {
//    		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
//					.msgDisplay("No Input Data Found").build();
//			return CommonUtils.failResponse("Invalid Sub Module Code", errorBuild);
//    	}
//    	
//	    List<FieldCodeEntity> result;
//	    
//	    if(eventCode == null) {
//	        result = this.fieldCodeRepository.findByRidModuleAndRidSubModule(moduleEntity.getRidModule(),subModuleEntity.getRidSubModule());
//	    }else {
//	    	EventsEntity eventEntity = this.eventRepository.findOneByEventCode(eventCode);
//	    	if(eventEntity == null) {
//	    		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
//						.msgDisplay("No Input Data Found").build();
//				return CommonUtils.failResponse("Invalid Event Code", errorBuild);
//	    	}
//	    	result = this.fieldCodeRepository.findByRidModuleAndRidSubModuleAndRidEvent(moduleEntity.getRidModule(),subModuleEntity.getRidSubModule(), eventEntity.getRidEvent());
//	    }   
//	    Map<String,List<String>> fieldCodesList = new HashMap<>();
//	    
//	    fieldCodesList.put("Field Codes", result.stream()
//                                  .map(FieldCodeEntity::getFieldCode)
//                                  .collect(Collectors.toList()));
//	    fieldCodesList.put("Type", result.stream()
//                .map(FieldCodeEntity::getFieldCodeType)
//                .collect(Collectors.toList()));
//	    
//	    
//		return CommonUtils.successResponseMap("Success !!!!",fieldCodesList);
//
//	}

	@Override
	public Response getFieldCodesBasedOnModuleSubmoduleEventAndType(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
//		Object fieldCodeData = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		// String userRid=appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		String moduleCode = (String) map.get("moduleCode");
		String subModuleCode = (String) map.get("subModuleCode");
		String eventCode = (String) map.get("eventCode");
		String type = (String) map.get("type");
		map.forEach((key, val)-> log.info("{}:{}",key,val));
		
		MsgConfigResponse msgConfig;
		if (moduleCode == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Module Code");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
							.msgDisplay(msgConfig.getDesc()).build());
		}
		if (subModuleCode == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Sub Module Code");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
							.msgDisplay(msgConfig.getDesc()).build());
		}

		Modules moduleEntity = this.moduleRepository.findByModuleCode(moduleCode);
		if (moduleEntity == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Module Code");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
							.msgDisplay(msgConfig.getDesc()).build());
		}
		SubModules subModuleEntity = this.subModuleRepository.findBySubModuleCodeAndRidModule(subModuleCode,
				moduleEntity.getRidModule());
		if (subModuleEntity == null) {
			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Sub Module Code");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
							.msgDisplay(msgConfig.getDesc()).build());
		}

		List<FieldCodeEntity> result = new ArrayList<>();
		Map<String, Object> fieldCodesList = new HashMap<>();

		if (eventCode.isBlank()) {
			if (type.isBlank()) {
				result = this.fieldCodeRepository.findByRidModuleAndRidSubModuleOrIsCommon(moduleEntity.getRidModule(),
						subModuleEntity.getRidSubModule(), "Y");

				fieldCodesList.put("codeForUI", getFieldCodesList(result));

			} else {
				result = this.fieldCodeRepository.findByRidModuleAndRidSubModuleAndFieldCodeTypeOrIsCommon(
						moduleEntity.getRidModule(), subModuleEntity.getRidSubModule(), type, "Y");

				fieldCodesList.put("codeForUI", getFieldCodesList(result));

			}
		} 

//	    List<Object> fieldCodesList = new ArrayList<>();
//	    fieldCodesList.add(result.stream()
//	    								.map(FieldCodeEntity::getFieldCode)
//	    									.collect(Collectors.toList()));

		fieldCodesList.put("Field Codes",
				result.stream().map(FieldCodeEntity::getFieldCode).collect(Collectors.toList()));
		fieldCodesList.put("Type", result.stream().map(FieldCodeEntity::getFieldCodeType).collect(Collectors.toList()));

		msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Field Codes");
		return CommonUtils.successResponseMap(msgConfig.getDesc(), fieldCodesList);

	}

	public List<FieldCodeTableDTO> getFieldCodesList(List<FieldCodeEntity> result) {

		List<FieldCodeTableDTO> fieldCodeTableDTOList = new ArrayList<>();
		for (FieldCodeEntity entity : result) {
			FieldCodeTableDTO fieldCodeTableDTO = new FieldCodeTableDTO();
			fieldCodeTableDTO.setKey(entity.getAttributeName());
			fieldCodeTableDTO.setName(entity.getFieldCode());
			fieldCodeTableDTO.setType(entity.getFieldCodeType());
			fieldCodeTableDTO.setIsCardView(entity.getIsCardView());
			fieldCodeTableDTO.setIsSplitView(entity.getIsSplitView());
			fieldCodeTableDTO.setIsOverView(entity.getIsOverView());
			fieldCodeTableDTOList.add(fieldCodeTableDTO);
		}
		return fieldCodeTableDTOList;
	}

	@Override
	public Response getFieldCodesAndValues(String moduleCode, String subModuleCode, String eventCode,
			String ridBusinessObject, String ridType) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Response getFieldCodesAndValue(Object object)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
		Map<String, Object> map = CommonUtils.getMap(object);

		Object reqObject = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		String busObjectRid = (String) map.get("busObjectRid");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		if (busObjectRid == null || busObjectRid.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"Business Object Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		Audit audit = CommonUtils.extractObject(object, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("module rid").subModuleRid("sub module rid")
				.eventRid(null).userRid(userRid).activityCode("FETFCWV").activityName("Get Field Codes with values")
				.activityDescription("Get Field Codes with values").build(), audit, "GET");

		Map<String, JpaRepository<?, String>> repositoryMap = new HashMap<>();
		repositoryMap.put("BAN_Bank", bankRepository);
		repositoryMap.put("TIR_TimeRegion", timeRegionRepository);
		repositoryMap.put("BRA_Branch", branchRepository);
		repositoryMap.put("DEP_Department", departmentRepository);
		repositoryMap.put("SBD_Subdepartment", subDepartmentRepository);
		repositoryMap.put("TEA_Team", teamRepository);
		repositoryMap.put("USE_User", usersRepository);
		repositoryMap.put("URO_UserRole", userRoleRepository);
		repositoryMap.put("PRU_ProcessingUnit", processingUnitRepository);
		repositoryMap.put("LOA_Loans", loanRepository);

		String subString = busObjectRid.substring(3, 6);

		for (String key : repositoryMap.keySet()) {
			if (key.startsWith(subString)) {
				JpaRepository<?, String> jpaRepository = repositoryMap.get(key);

				String[] parts = key.split("_");
				String subModuleCode = parts[0];
				String entityClassName = parts[1];

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, entityClassName);
				Object fetchedData = jpaRepository.findById(busObjectRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
				objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
				objectMapper.registerModule(new JavaTimeModule());

				TypeReference<Map<String, Object>> typeReference = new TypeReference<Map<String, Object>>() {
				};
				String json = objectMapper.writeValueAsString(fetchedData);
				Map<String, Object> result = objectMapper.readValue(json, typeReference);
				MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Field Codes");
				if (subModuleCode.equals("LOA")) {
					map.put("loanRid", result.get("legacyRid").toString());
//					Object data = commonUtils.mergeObjects(
//							this.loanIqServiceImpl.getLoanDetails(result.get("legacyRid").toString()),result);

//					return CommonUtils.successResponse(msgConfig2.getDesc(), data);
					return this.loanIqServiceImpl.getLoanGeneralDetails(map);
				}

				return CommonUtils.successResponse(msgConfig2.getDesc(), result);

			}
		}

		return CommonUtils.successResponse(null, null);

	}

//	@Override
//	public Response getFieldCodesAndValues(String moduleCode, String subModuleCode, String eventCode,
//			String ridBusinessObject, String ridType) {
//
//		MsgConfigResponse msgConfig;
//		if (moduleCode == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Module Code");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//		if (subModuleCode == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Sub Module Code");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		if (ridBusinessObject == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "RID");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		if (ridType == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "RID Type");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		Modules moduleEntity = this.moduleRepository.findByModuleCode(moduleCode);
//		if (moduleEntity == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Module Code");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//		SubModules subModuleEntity = this.subModuleRepository.findBySubModuleCodeAndRidModule(subModuleCode,
//				moduleEntity.getRidModule());
//		if (subModuleEntity == null) {
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Sub Module Code");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//		}
//
//		List<FieldCodeEntity> result;
//
//		if (eventCode == null) {
//			result = this.fieldCodeRepository.findByRidModuleAndRidSubModule(moduleEntity.getRidModule(),
//					subModuleEntity.getRidSubModule());
//		} else {
//			result = null;
//		}
//		Map<String, String> fieldCodeAndValues = new HashMap<>();
//		for (FieldCodeEntity fieldCodeEntity : result) {
//			fieldCodeAndValues.put(fieldCodeEntity.getFieldCode(), "");
//		}
//
//		switch (subModuleCode) {
//		case "USR":
//			Optional<UsersEntity> optionalData;
//			UsersEntity user;
//			if (ridType.equals("RID")) {
//				optionalData = this.usersRepository.findById(ridBusinessObject);
//				if (!(optionalData.isPresent())) {
//					msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "RID");
//					return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//							StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//									.msgDisplay(msgConfig.getDesc()).build());
//				}
//				user = optionalData.get();
//			} else if (ridType.equals("Reference")) {
//				user = this.usersRepository.findByUserId(ridBusinessObject);
//				if (user == null) {
//					msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "Reference ID");
//					return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//							StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//									.msgDisplay(msgConfig.getDesc()).build());
//				}
//			} else {
//				msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_35, "RID Type");
//				return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//						StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//								.msgDisplay(msgConfig.getDesc()).build());
//			}
//
//			UserBranchAssoc userBranch = this.userBranchAssocRepository.findByUserRidAndIsMainBranch(user, "Y");
//
//			Branch branch = userBranch != null
//					? (this.branchRepository.findById(userBranch.getBranchRid().getBranchRid())).get()
//					: null;
//
//			for (FieldCodeEntity fieldCodeEntity : result) {
//				try {
//					Field field = UsersEntity.class.getDeclaredField(fieldCodeEntity.getAttributeName());
//					field.setAccessible(true);
//					Object value = field.get(user);
//					fieldCodeAndValues.put(fieldCodeEntity.getFieldCode(), String.valueOf(value));
//				} catch (NoSuchFieldException | IllegalAccessException e) {
//					// Handle exceptions as needed
//				}
//				if (branch != null) {
//					try {
//						Field field = Branch.class.getDeclaredField(fieldCodeEntity.getAttributeName());
//						field.setAccessible(true);
//						Object value = field.get(branch);
//						fieldCodeAndValues.put(fieldCodeEntity.getFieldCode(), String.valueOf(value));
//					} catch (NoSuchFieldException | IllegalAccessException e) {
//						// Handle exceptions as needed
//					}
//				}
//			}
//
//	    	log.debug("TEST : " + fieldCodeAndValues);
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Users");
//			return CommonUtils.successResponseMap(msgConfig.getDesc(), fieldCodeAndValues);
//
//		default:
//			msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "No Submodule implementation");
//			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
//					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
//							.msgDisplay(msgConfig.getDesc()).build());
//
//		}
//
//	}

	@SneakyThrows
	@Override
	public Map<String, Object> getPayLoadMap(String businessObjectRid) {
		Map<String, JpaRepository<?, String>> repositoryMap = new HashMap<>();
		repositoryMap.put("BAN_Bank", bankRepository);
		repositoryMap.put("TIR_TimeRegion", timeRegionRepository);
		repositoryMap.put("BRA_Branch", branchRepository);
		repositoryMap.put("DEP_Department", departmentRepository);
		repositoryMap.put("SBD_Subdepartment", subDepartmentRepository);
		repositoryMap.put("TEA_Team", teamRepository);
		repositoryMap.put("USE_User", usersRepository);
		repositoryMap.put("URO_UserRole", userRoleRepository);
		repositoryMap.put("PRU_ProcessingUnit", processingUnitRepository);
		repositoryMap.put("LOA_Loans", loanRepository);

		String subString = businessObjectRid.substring(3, 6);

		for (String key : repositoryMap.keySet()) {
			if (key.startsWith(subString)) {
				JpaRepository<?, String> jpaRepository = repositoryMap.get(key);

				String[] parts = key.split("_");
				String subModuleCode = parts[0];
				String entityClassName = parts[1];

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, entityClassName);
				Object fetchedData = jpaRepository.findById(businessObjectRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
				objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
				objectMapper.registerModule(new JavaTimeModule());

				TypeReference<Map<String, Object>> typeReference = new TypeReference<Map<String, Object>>() {
				};
				String json = objectMapper.writeValueAsString(fetchedData);
				Map<String, Object> result = objectMapper.readValue(json, typeReference);
				if (subModuleCode.equals("LOA")) {
					Map<String, Object> map = new HashMap<>();
					map.put("loanRid", result.get("legacyRid").toString());
					Response loanData = this.loanIqServiceImpl.getLoanData(map);
					Object object = loanData.getContent().get(0);
					return CommonUtils.getStringMapFromObject(object);
				}
				return result;
			}
		}
		return null;
	}

}