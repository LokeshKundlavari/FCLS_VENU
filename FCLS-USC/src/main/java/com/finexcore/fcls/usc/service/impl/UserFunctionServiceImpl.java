//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserFunctionServiceImpl					  //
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

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.Modules;
import com.finexcore.fcls.usc.data.entity.SubModules;
import com.finexcore.fcls.usc.data.entity.UserFunction;
import com.finexcore.fcls.usc.data.entity.WorkflowSteps;
import com.finexcore.fcls.usc.data.entity.Workflows;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.UFButtonDTO;
import com.finexcore.fcls.usc.data.model.UFEventDTO;
import com.finexcore.fcls.usc.data.model.UFEventStepDTO;
import com.finexcore.fcls.usc.data.model.UFModuleDTO;
import com.finexcore.fcls.usc.data.model.UFSubModuleDTO;
import com.finexcore.fcls.usc.data.model.UserFunctionDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventsRepository;
import com.finexcore.fcls.usc.repository.ModuleRepository;
import com.finexcore.fcls.usc.repository.SubModuleRepository;
import com.finexcore.fcls.usc.repository.UserFunctionRepository;
import com.finexcore.fcls.usc.repository.WorkflowStepsRepository;
import com.finexcore.fcls.usc.repository.WorkflowsRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.UserFunctionService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserFunctionServiceImpl implements UserFunctionService {

	private final UserFunctionRepository userFunctionRepository;
	private final ModuleRepository moduleRepository;
	private final SubModuleRepository subModuleRepository;
	private final EventsRepository eventsRepository;
	private final WorkflowStepsRepository workflowStepsRepository;
	private final WorkflowsRepository workflowsRepository;
	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;

	@Override
	public Response createUserFunction(Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		Object userFunctions = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
					"User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		int counter = 0;
		List<UserFunction> result = new ArrayList<>();
//		if (userFunctions.isEmpty()) {
//			return commonUtils.noInputDataMsg();
//		}
		if (userFunctions instanceof List<?>) {
			for (Object userFunctionObj : (List<?>) userFunctions) {
				UserFunction userFunction = CommonUtils.extractObject(userFunctionObj, UserFunction.class);
				if (counter == 0) {
					commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
							.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid)
							.activityCode("CREUSRFUNC").activityName("Create Function")
							.activityDescription("To create user function").build(), userFunction, "CRE");
					counter++;
				}
				if (CommonUtils.checkIfEmpty(userFunction.getFunctionType())) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43,
							"Function type");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
				if (Constants.MODULE.equals(userFunction.getFunctionType())) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Module");
					Modules module = this.moduleRepository.findById(userFunction.getModuleRid())
							.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
									"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc()));
					userFunction.setFunctionCode(module.getModuleCode());
					userFunction.setFunctionName(module.getModuleName());
					userFunction.setFunctionDescription(module.getModuleDesc());
				} else if (Constants.SUBMODULE.equals(userFunction.getFunctionType())) {
					boolean validateSubModule = validateSubModule(userFunction.getModuleRid(),
							userFunction.getSubModuleRid());
					if (!validateSubModule) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_69,
								"submodule", "module");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Submodule");
					SubModules subModule = this.subModuleRepository.findById(userFunction.getSubModuleRid())
							.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
									"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc()));
					String moduleCode = this.findModuleCode(subModule.getRidModule());

					userFunction.setFunctionCode(
							(moduleCode != null ? moduleCode : "") + "." + subModule.getSubModuleCode());
					userFunction.setFunctionName(subModule.getSubModuleName());
					userFunction.setFunctionDescription(subModule.getSubModuleDesc());
					UserFunction parentFunction = this.userFunctionRepository
							.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(userFunction.getModuleRid(), null,
									null, Constants.MODULE);
					userFunction.setParentFunctionRid(parentFunction.getUserFunctionRid());

				}

				else if (Constants.EVENT.equals(userFunction.getFunctionType())) {
					boolean validateEvent = validateEvent(userFunction.getModuleRid(), userFunction.getSubModuleRid(),
							userFunction.getEventRid());
					if (!validateEvent) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_69, "event",
								"submodule");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getMsgType()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event");
					EventsEntity event = this.eventsRepository.findById(userFunction.getEventRid())
							.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
									"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc()));
					String moduleCode = this.findModuleCode(userFunction.getModuleRid());
					String subModuleCode = this.findSubModuleCode(userFunction.getSubModuleRid());

					userFunction.setFunctionCode((moduleCode != null ? moduleCode : "") + "."
							+ (subModuleCode != null ? subModuleCode : "") + "." + event.getEventCode());
					userFunction.setFunctionName(event.getEventName());
					userFunction.setFunctionDescription(event.getEventDescription());
					UserFunction parentFunction = this.userFunctionRepository
							.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(userFunction.getModuleRid(),
									userFunction.getSubModuleRid(), null, Constants.SUBMODULE);
					userFunction.setParentFunctionRid(parentFunction.getUserFunctionRid());

				}

				else if (Constants.EVENTSTEP.equals(userFunction.getFunctionType())) {
					boolean validateEventStep = validateEventStep(userFunction.getModuleRid(),
							userFunction.getSubModuleRid(), userFunction.getEventRid(), userFunction.getEventStepRid());
					if (!validateEventStep) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(MsgID.SM_MSG_ID_69,
								"eventstep", "event");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getMsgType()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"Workflow Step");
					WorkflowSteps workFlowStep = this.workflowStepsRepository.findById(userFunction.getEventStepRid())
							.orElseThrow(() -> new CustomException(msgConfig.getMsgType(),
									"No Resource Found Exception", msgConfig.getId(), msgConfig.getDesc()));
					String moduleCode = this.findModuleCode(userFunction.getModuleRid());
					String subModuleCode = this.findSubModuleCode(userFunction.getSubModuleRid());
					String eventCode = this.findEventCode(userFunction.getEventRid());

					userFunction.setFunctionCode(
							(moduleCode != null ? moduleCode : "") + "." + (subModuleCode != null ? subModuleCode : "")
									+ "." + (eventCode != null ? eventCode : "") + "." + workFlowStep.getStepCode());
					userFunction.setFunctionName(workFlowStep.getStepName());
					userFunction.setFunctionDescription(workFlowStep.getStepDesc());
					UserFunction parentFunction = this.userFunctionRepository
							.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(userFunction.getModuleRid(),
									userFunction.getSubModuleRid(), userFunction.getEventRid(), Constants.EVENT);
					userFunction.setParentFunctionRid(parentFunction.getUserFunctionRid());

				}

				else if (Constants.SCREEN.equals(userFunction.getFunctionType())
						|| Constants.TAB.equals(userFunction.getFunctionType())
						|| Constants.FRAME.equals(userFunction.getFunctionType())
						|| Constants.BUTTON.equals(userFunction.getFunctionType())) {
					UserFunction parentFunction = this.findParentFunction(userFunction);
					userFunction.setParentFunctionRid(parentFunction.getUserFunctionRid());
					userFunction
							.setFunctionCode(parentFunction.getFunctionCode() + "." + userFunction.getFunctionCode());
				}
				boolean exists = this.userFunctionRepository.existsByFunctionCode(userFunction.getFunctionCode());
				if (exists) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_42,
							"Function code");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERRORDUPRES, errorBuild);
				}
				userFunction.setCreateCountry(ipInfo.getCountry(userFunction.getCreateIP()));
				userFunction.setCreateIP(ipInfo.getIpAddress(userFunction.getCreateIP()));
				userFunction.setCreateLocation(ipInfo.getLocation(userFunction.getCreateIP()));
				userFunction.setUpdateCountry(ipInfo.getCountry(userFunction.getCreateIP()));
				userFunction.setUpdateIP(ipInfo.getIpAddress(userFunction.getCreateIP()));
				userFunction.setUpdateLocation(ipInfo.getLocation(userFunction.getCreateIP()));
				UserFunction createdData = this.userFunctionRepository.save(userFunction.createNewInstance());
				result.add(createdData);
			}
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67, msgConfig.getDesc());
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "User functions");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponseList(msgConfig.getDesc(), result);
	}

	public boolean validateSubModule(String moduleRid, String subModuleRid) {
		return this.subModuleRepository.existsByRidModuleAndRidSubModule(moduleRid, subModuleRid);
	}

	public boolean validateEvent(String moduleRid, String subModuleRid, String eventRid) {
		return this.eventsRepository.existsByRidModuleAndRidSubModuleAndRidEvent(moduleRid, subModuleRid, eventRid);
	}

	public String findModuleCode(String moduleRid) {
		Modules module = this.moduleRepository.findById(moduleRid).orElse(null);
		if (module != null) {
			return module.getModuleCode();
		}
		return null;
	}

	public String findSubModuleCode(String subModuleRid) {
		SubModules subModule = this.subModuleRepository.findById(subModuleRid).orElse(null);
		if (subModule != null) {
			return subModule.getSubModuleCode();
		}
		return null;
	}

	public String findEventCode(String eventRid) {
		EventsEntity event = this.eventsRepository.findById(eventRid).orElse(null);
		if (event != null) {
			return event.getEventCode();
		}
		return null;
	}

	public boolean validateEventStep(String moduleRid, String subModuleRid, String eventRid, String eventStepRid) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Workflow Step");
		WorkflowSteps workFlowStep = this.workflowStepsRepository.findById(eventStepRid)
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
						msgConfig.getId(), msgConfig.getDesc()));
		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Workflow");
		Workflows workFlow = this.workflowsRepository.findById(workFlowStep.getRidWorkflow())
				.orElseThrow(() -> new CustomException(msgConfig1.getMsgType(), "No Resource Found Exception",
						msgConfig1.getId(), msgConfig1.getDesc()));
		if (!workFlow.getEvent().getRidEvent().equals(eventRid)) {
			return false;
		}
		return true;
	}

	private UserFunction findParentFunction(UserFunction userFunction) {
		UserFunction result = null;
		if (userFunction.getModuleRid() != null && userFunction.getSubModuleRid() != null
				&& userFunction.getEventRid() != null && userFunction.getEventStepRid() == null) {
			result = this.userFunctionRepository.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(
					userFunction.getModuleRid(), userFunction.getSubModuleRid(), userFunction.getEventRid(),
					Constants.EVENT);

		} else if (userFunction.getModuleRid() != null && userFunction.getSubModuleRid() != null
				&& userFunction.getEventRid() == null && userFunction.getEventStepRid() == null) {
			result = this.userFunctionRepository.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(
					userFunction.getModuleRid(), userFunction.getSubModuleRid(), null, Constants.SUBMODULE);
		} else if (userFunction.getModuleRid() != null && userFunction.getSubModuleRid() == null
				&& userFunction.getEventRid() == null && userFunction.getEventStepRid() == null) {
			result = this.userFunctionRepository.findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(
					userFunction.getModuleRid(), null, null, Constants.MODULE);
		}
		return result;
	}

	@Override
	public Response getUserFunctionData() {
		List<UserFunction> data = this.userFunctionRepository.findByIsActive("Y");
		UserFunctionDTO result = new UserFunctionDTO();
		for (UserFunction userFunction : data) {
			if (Constants.MODULE.equals(userFunction.getFunctionType())) {
				UFModuleDTO mod = new UFModuleDTO();
				mod.setFunctionCode(userFunction.getFunctionCode());
				mod.setFunctionName(userFunction.getFunctionName());
				mod.setFunctionDescription(userFunction.getFunctionDescription());
				mod.setFunctionType(userFunction.getFunctionType());
				mod.setParentFunctionRid(userFunction.getParentFunctionRid());
				mod.setIsParent(userFunction.getIsParentFunction());
				mod.setUserFunctionRid(userFunction.getUserFunctionRid());
				result.getModuleData().add(mod);
			} else if (Constants.SUBMODULE.equals(userFunction.getFunctionType())) {
				UFSubModuleDTO subMod = new UFSubModuleDTO();
				subMod.setFunctionCode(userFunction.getFunctionCode());
				subMod.setFunctionName(userFunction.getFunctionName());
				subMod.setFunctionDescription(userFunction.getFunctionDescription());
				subMod.setFunctionType(userFunction.getFunctionType());
				subMod.setParentFunctionRid(userFunction.getParentFunctionRid());
				subMod.setIsParent(userFunction.getIsParentFunction());
				subMod.setModuleRid(userFunction.getModuleRid());
				subMod.setUserFunctionRid(userFunction.getUserFunctionRid());
				result.getSubModuleData().add(subMod);
			} else if (Constants.EVENT.equals(userFunction.getFunctionType())) {
				UFEventDTO event = new UFEventDTO();
				event.setFunctionCode(userFunction.getFunctionCode());
				event.setFunctionName(userFunction.getFunctionName());
				event.setFunctionDescription(userFunction.getFunctionDescription());
				event.setFunctionType(userFunction.getFunctionType());
				event.setParentFunctionRid(userFunction.getParentFunctionRid());
				event.setIsParent(userFunction.getIsParentFunction());
				event.setUserFunctionRid(userFunction.getUserFunctionRid());
				event.setModuleRid(userFunction.getModuleRid());
				event.setSubModuleRid(userFunction.getSubModuleRid());
				result.getEventData().add(event);
			} else if (Constants.EVENTSTEP.equals(userFunction.getFunctionType())) {
				UFEventStepDTO eventStep = new UFEventStepDTO();
				eventStep.setFunctionCode(userFunction.getFunctionCode());
				eventStep.setFunctionName(userFunction.getFunctionName());
				eventStep.setFunctionDescription(userFunction.getFunctionDescription());
				eventStep.setFunctionType(userFunction.getFunctionType());
				eventStep.setParentFunctionRid(userFunction.getParentFunctionRid());
				eventStep.setIsParent(userFunction.getIsParentFunction());
				eventStep.setModuleRid(userFunction.getModuleRid());
				eventStep.setUserFunctionRid(userFunction.getUserFunctionRid());
				eventStep.setSubModuleRid(userFunction.getSubModuleRid());
				eventStep.setEventRid(userFunction.getEventRid());
				result.getEventStepData().add(eventStep);
			}
		}
		for (UserFunction userFunction : data) {
			if ((userFunction.getSubModuleRid() == null && userFunction.getEventRid() == null
					&& userFunction.getEventStepRid() == null)
					&& (Constants.BUTTON.equals(userFunction.getFunctionType())
							|| Constants.FRAME.equals(userFunction.getFunctionType())
							|| Constants.SCREEN.equals(userFunction.getFunctionType())
							|| Constants.TAB.equals(userFunction.getFunctionType()))) {
				UFModuleDTO parentModuleDTO = result.getModuleData().stream()
						.filter(each -> each.getUserFunctionRid().equals(userFunction.getParentFunctionRid()))
						.findFirst().orElse(null);
				if (parentModuleDTO == null) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
							"identify the parent module");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getMsgType()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
				UFButtonDTO button = prepareObject(userFunction);
				if (userFunction.getFunctionType().equals(Constants.BUTTON)) {
					parentModuleDTO.getButtons().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.FRAME)) {
					parentModuleDTO.getFrames().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.SCREEN)) {
					parentModuleDTO.getScreens().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.TAB)) {
					parentModuleDTO.getTabs().add(button);
				}

			}

			else if ((userFunction.getSubModuleRid() != null && userFunction.getEventRid() == null
					&& userFunction.getEventStepRid() == null)
					&& (Constants.BUTTON.equals(userFunction.getFunctionType())
							|| Constants.FRAME.equals(userFunction.getFunctionType())
							|| Constants.SCREEN.equals(userFunction.getFunctionType())
							|| Constants.TAB.equals(userFunction.getFunctionType()))) {
				UFSubModuleDTO parentSubModuleDTO = result.getSubModuleData().stream()
						.filter(each -> each.getUserFunctionRid().equals(userFunction.getParentFunctionRid()))
						.findFirst().orElse(null);
				if (parentSubModuleDTO == null) {

					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
							"identify the parent submodule");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getMsgType()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

				}
				UFButtonDTO button = prepareObject(userFunction);
				if (userFunction.getFunctionType().equals(Constants.BUTTON)) {
					parentSubModuleDTO.getButtons().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.FRAME)) {
					parentSubModuleDTO.getFrames().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.SCREEN)) {
					parentSubModuleDTO.getScreens().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.TAB)) {
					parentSubModuleDTO.getTabs().add(button);
				}

			}

			else if ((userFunction.getSubModuleRid() != null && userFunction.getEventRid() != null
					&& userFunction.getEventStepRid() == null)
					&& (Constants.BUTTON.equals(userFunction.getFunctionType())
							|| Constants.FRAME.equals(userFunction.getFunctionType())
							|| Constants.SCREEN.equals(userFunction.getFunctionType())
							|| Constants.TAB.equals(userFunction.getFunctionType()))) {
				UFEventDTO parentEventDTO = result.getEventData().stream()
						.filter(each -> each.getUserFunctionRid().equals(userFunction.getParentFunctionRid()))
						.findFirst().orElse(null);
				if (parentEventDTO == null) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
							"identify the parent event");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getMsgType()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
				UFButtonDTO button = prepareObject(userFunction);
				if (userFunction.getFunctionType().equals(Constants.BUTTON)) {
					parentEventDTO.getButtons().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.FRAME)) {
					parentEventDTO.getFrames().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.SCREEN)) {
					parentEventDTO.getScreens().add(button);
				} else if (userFunction.getFunctionType().equals(Constants.TAB)) {
					parentEventDTO.getTabs().add(button);
				}

			}
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "User functions data");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), result);
	}

	public UFButtonDTO prepareObject(UserFunction userFunction) {
		UFButtonDTO button = new UFButtonDTO();
		button.setFunctionCode(userFunction.getFunctionCode());
		button.setFunctionName(userFunction.getFunctionName());
		button.setFunctionDescription(userFunction.getFunctionDescription());
		button.setFunctionType(userFunction.getFunctionType());
		button.setParentFunctionRid(userFunction.getParentFunctionRid());
		button.setIsParent(userFunction.getIsParentFunction());
		button.setUserFunctionRid(userFunction.getUserFunctionRid());
		return button;
	}

	@SneakyThrows
	@Override
	public Object generateUserFunctionMasterTemplate() {
		List<UserFunction> data = this.userFunctionRepository.findByIsActive("Y");
		Map<String, List<String>> result = new HashMap<>();
		for (UserFunction userFunction : data) {
			result.put(userFunction.getFunctionCode(), new ArrayList<>());
		}
		result.put("ApiCodes", new ArrayList<>());

		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		String jsonString = objectMapper.writeValueAsString(result);
		Object readValue = objectMapper.readValue(jsonString, Object.class);
		return readValue;
	}

}
