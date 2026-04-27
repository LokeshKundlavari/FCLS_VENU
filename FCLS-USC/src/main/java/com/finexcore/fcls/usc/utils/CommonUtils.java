//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : CommonUtils	                              //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Common methods that can be used across the  //
//										  application 								  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.utils;

import java.beans.PropertyDescriptor;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Clob;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.model.AssociationActiveDTO;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.FieldChangeDTO;
import com.finexcore.fcls.usc.data.model.MessageException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusResp;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.AuditRepository;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.ReferenceFormatRepository;
import com.finexcore.fcls.usc.repository.RuleDefinitionRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserTableFilterRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.WorkflowsRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommonUtils {

	private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
	private static final int UID_LENGTH = 25;

	private final AppConfig appConfig;
	private final AuditRepository auditRepository;
	private final MsgConfigService msgService;
	private final UserTableFilterRepository userTableFilterRepository;

	private final BankRepository bankRepository;
	private final TimeRegionRepository timeRegionRepository;
	private final BranchRepository branchRepository;
	private final DepartmentRepository departmentRepository;
	private final SubDepartmentRepository subDepartmentRepository;
	private final TeamRepository teamRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final UsersRepository usersRepository;
	private final UserRoleRepository userRoleRepository;
	private final NoticeTemplateRepository noticeTemplateRepository;
	private final ReferenceFormatRepository referenceFormatRepository;
	private final WorkflowsRepository workflowsRepository;
	private final RuleDefinitionRepository ruleDefinitionRepository;

	// private final FilterConditionRepository filterConditionRepository;

	public static Response successResponseList(String message, List<?> objects) {
		Response response = new Response();
		StatusResp statusResp = StatusResp.builder().success(true).status(Constants.SUCCESS).message(message)
				.errors(new ArrayList<StatusRespError>()).build();
		/*
		 * for (Object object : objects) { content.add(object); }
		 */
		// content.addAll(objects);
		List<Object> content = new ArrayList<>(objects);
		response.setContent(content);
		response.setStatusResponse(statusResp);
		return response;
	}

	public static Response failResponseList(InternalMsgRespEnum msgResp, List<?> objects) {
		Response response = new Response();
		StatusResp statusResp = new StatusResp();
		statusResp.setSuccess(false);
		statusResp.setStatus(msgResp.getCode());
		statusResp.setMessage(msgResp.getDesc());
		List<StatusRespError> errors = convertToStatusRespErrorList(objects);
		for (StatusRespError statusRespError : errors) {
			statusRespError.setMsgDisplay(statusRespError.getMsgType() + " : " + statusRespError.getMsgCodeId() + " - "
					+ statusRespError.getMsgDisplay());
		}
		statusResp.setErrors(errors);
		response.setStatusResponse(statusResp);
		response.setContent(new ArrayList<>());
		return response;

	}

	public static <T> List<T> convertList(List<?> inputList, Class<T> targetType) {
		List<T> outputList = new ArrayList<>();
		for (Object item : inputList) {
			outputList.add(targetType.cast(item));
		}
		return outputList;
	}

	public static List<StatusRespError> convertToStatusRespErrorList(List<?> objects) {
		return convertList(objects, StatusRespError.class);
	}

	// single objects
	public static Response successResponse(String message, Object object) {
		Response response = new Response();
		List<Object> content = new ArrayList<>();
		StatusResp statusResp = StatusResp.builder().success(true).status(Constants.SUCCESS).message(message)
				.errors(new ArrayList<StatusRespError>()).build();
		if (object != null) {
			content.add(object);
		}
		response.setContent(content);
		response.setStatusResponse(statusResp);
		return response;
	}

	public static Response failResponse(InternalMsgRespEnum msgResp, Object object) {
		Response response = new Response();
		StatusResp statusResp = new StatusResp();
		statusResp.setSuccess(false);
		statusResp.setStatus(msgResp.getCode());
		statusResp.setMessage(msgResp.getDesc());
		List<StatusRespError> convertToStatusRespError = convertToStatusRespError(object);
		for (StatusRespError statusRespError : convertToStatusRespError) {
			statusRespError.setMsgDisplay(statusRespError.getMsgType() + " : " + statusRespError.getMsgCodeId() + " - "
					+ statusRespError.getMsgDisplay());
		}
		statusResp.setErrors(convertToStatusRespError);
		response.setStatusResponse(statusResp);
		response.setContent(new ArrayList<>());
		return response;

	}

	public static Response warningResponse(String message, Object object) {
		Response response = new Response();
		List<Object> content = new ArrayList<>();
		StatusResp statusResp = StatusResp.builder().success(false).status(Constants.WARNING).message(message)
				.errors(new ArrayList<StatusRespError>()).build();
		if (object != null) {
			content.add(object);
		}
		response.setContent(content);
		response.setStatusResponse(statusResp);
		return response;
	}

	public static <T> List<T> convert(Object inputList, Class<T> targetType) {
		List<T> outputList = new ArrayList<>();

		outputList.add(targetType.cast(inputList));

		return outputList;
	}

	public static List<StatusRespError> convertToStatusRespError(Object object) {
		return convert(object, StatusRespError.class);
	}

	// Start: To merged the two objects for the update methods @Charm 18Dec2023
	public static <T> T mergeObjects(T existingEntity, T newEntity) {
		BeanUtils.copyProperties(newEntity, existingEntity, getNullPropertyNames(newEntity));
		log.info("exit mergeObjects..");
		return existingEntity;
	}

	private static String[] getNullPropertyNames(Object source) {
		final BeanWrapper src = new BeanWrapperImpl(source);
		PropertyDescriptor[] pds = src.getPropertyDescriptors();
		Set<String> emptyNames = new HashSet<>();
		for (PropertyDescriptor pd : pds) {
			Object srcValue = src.getPropertyValue(pd.getName());
			if (srcValue == null || (srcValue instanceof Integer && (Integer) srcValue == 0)) {
				emptyNames.add(pd.getName());
			}
		}
		String[] result = new String[emptyNames.size()];
		return emptyNames.toArray(result);
	}
	// End: Merged methods

	// for Map
	public static Response successResponseMap(String message, Map<String, ?> map) {
		Response response = new Response();
		StatusResp statusResp = StatusResp.builder().success(true).status(Constants.SUCCESS).message(message)
				.errors(new ArrayList<StatusRespError>()).build();

		/*
		 * for (Map.Entry<String, ?> entry : map.entrySet()) {
		 * content.put(entry.getKey(), entry.getValue()); }
		 */
		Map<String, Object> content = new HashMap<>(map);

		// Create a list containing the map to set in the content
		List<Object> contentList = new ArrayList<>();
		contentList.add(content);

		response.setContent(contentList);
		response.setStatusResponse(statusResp);
		return response;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static abstract class IgnorePropertiesMixin {
	}

	public static boolean checkIfEmpty(String input) {
		return !(input != null && !input.isBlank());
	}

	@SneakyThrows
	public Response noInputDataMsg() {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
		StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
				.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
		return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);

	}

	public <T> T createAuditRecord(Audit audit, T targetClass, String indicator) {
		String rid = UniqueIDGenerator.generateID("001", "AUD");
		audit.setAuditRid(rid);
		audit.setConfigurationRid("CH00000012");
		if (indicator.equals("CRE")) {
			createAuditFields(audit, targetClass);
		} else {
			readAuditFields(audit, targetClass);
		}

		this.auditRepository.save(audit);
		return null;
	}

	public static boolean validationResult(Response val) {
		return val != null && val.getStatusResponse() != null
				&& CollectionUtils.isEmpty(val.getStatusResponse().getErrors());
	}

	@SneakyThrows
	public static Map<String, Object> getMap(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		TypeReference<Map<String, Object>> typeReference = new TypeReference<Map<String, Object>>() {
		};
		String json = objectMapper.writeValueAsString(object);
		return objectMapper.readValue(json, typeReference);

	}

	@SneakyThrows
	public static Object getObjectFromMap(Map<String, Object> map) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String json = objectMapper.writeValueAsString(map);
		return objectMapper.readValue(json, Object.class);
	}

	public static <T> T extractObject(Object source, Class<T> targetClass) {
		try {
			ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
			String jsonString = objectMapper.writeValueAsString(source);
			return objectMapper.readValue(jsonString, targetClass);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new CustomException("ERROR", "Internal Server Error", "MSG00", e.getLocalizedMessage());
		}
	}

	public static <T> List<T> extractListOfObjects(Object source, Class<T> targetClass) {
		try {
			ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
			String jsonString = objectMapper.writeValueAsString(source);
			return objectMapper.readValue(jsonString,
					objectMapper.getTypeFactory().constructCollectionType(List.class, targetClass));
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new CustomException("ERROR", "Internal Server Error", "MSG00", e.getLocalizedMessage());
		}
	}
	
	public static List<Object> convertMapListToObjectList(List<Map<String, Object>> mapList) {
	    List<Object> objectList = new ArrayList<>();
	    for (Map<String, Object> map : mapList) {
	        Object obj = getObjectFromMap(map);
	        objectList.add(obj);
	    }
	    return objectList;
	}

	public static <T, U> T readAuditFields(T original, U update) {
		try {
			Class<?> originalClass = original.getClass();
			Class<?> updateClass = update.getClass();

			String[] fieldNames = { "updateUserId", "updateCountry", "updateLocation", "updateIP" };
			for (String fieldName : fieldNames) {
				Field updateField = updateClass.getDeclaredField(fieldName);
				updateField.setAccessible(true);
				Field createField = originalClass.getDeclaredField(fieldName.replace("update", "create"));
				createField.setAccessible(true);
				createField.set(original, updateField.get(update));
			}

			Field updateTimestampField = originalClass.getDeclaredField("createTimestamp");
			updateTimestampField.setAccessible(true);
			updateTimestampField.set(original, LocalDateTime.now());

		} catch (NoSuchFieldException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return original;
	}

	public static <T> T createAuditFields(T original, T update) {
		try {
			Class<?> clazz = original.getClass();
			Class<?> clazz1 = update.getClass();

			String[] fieldNames = { "createUserId", "createCountry", "createLocation", "createIP" };
			for (String fieldName : fieldNames) {
				Field field = clazz.getDeclaredField(fieldName);
				field.setAccessible(true);
				Field field1 = clazz1.getDeclaredField(fieldName);
				field1.setAccessible(true);
				field.set(original, field1.get(update));
			}

			Field createTimestampField = getFieldIfExists(clazz, "createTimestamp");
			if (createTimestampField == null) {
				createTimestampField = getFieldIfExists(clazz, "createTimeStamp");
			}

			if (createTimestampField != null) {
				createTimestampField.setAccessible(true);
				createTimestampField.set(original, LocalDateTime.now());
			}

		} catch (NoSuchFieldException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return original;
	}

	private static Field getFieldIfExists(Class<?> clazz, String fieldName) {
		try {
			return clazz.getDeclaredField(fieldName);
		} catch (NoSuchFieldException e) {
			// Field does not exist
			return null;
		}
	}

	// this method is used for updating the business audit feilds in the entities

	public static <T> T updateAuditFields(T original, T update) {
		try {
			Class<?> clazz = original.getClass();
			Class<?> clazz1 = update.getClass();

			String[] fieldNames = { "updateUserId", "updateCountry", "updateLocation", "updateIP" };
			for (String fieldName : fieldNames) {
				Field field = clazz.getDeclaredField(fieldName);
				field.setAccessible(true);
				Field field1 = clazz1.getDeclaredField(fieldName);
				field1.setAccessible(true);
				field.set(original, field1.get(update));
			}
			Field updateTimestampField = getFieldIfExists(clazz, "updateTimestamp");
			if (updateTimestampField == null) {
				updateTimestampField = getFieldIfExists(clazz, "updateTimeStamp");
			}

			if (updateTimestampField != null) {
				updateTimestampField.setAccessible(true);
				updateTimestampField.set(original, LocalDateTime.now());
			}

		} catch (NoSuchFieldException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return original;
	}

	public Response checkForErrors(String suppressWarnings, Response validate) {
		if (!validate.getStatusResponse().isSuccess()) {
			if ("Y".equals(suppressWarnings)) {
				List<StatusRespError> warnings = validate.getStatusResponse().getErrors().stream()
						.filter(each -> each.getMsgType().equals("WARN")).collect(Collectors.toList());
				List<StatusRespError> errors = validate.getStatusResponse().getErrors().stream()
						.filter(each -> each.getMsgType().equals("ERROR")).collect(Collectors.toList());
				if (!warnings.isEmpty()) {
					List<StatusRespError> subtractLists = subtractLists(errors, warnings);
					if (subtractLists.size() > 0) {
						return failResponseList(InternalMsgRespEnum.FAILVAL, subtractLists);
					}
					return null;

				}
				return validate;
			} else {
				return validate;
			}
		}
		return null;
	}

	public static <T> List<T> subtractLists(List<T> list1, List<T> list2) {
		return list1.stream().filter(element -> !list2.contains(element)).collect(Collectors.toList());
	}

	public static String defaultIfEmpty(String value, String defaultValue) {
		return Objects.isNull(value) || value.isBlank() ? defaultValue : value;
	}

	public UserTableFilter filterAnalyzer(String userRid, String subModuleRid, String filterRid) {
		if (!checkIfEmpty(filterRid)) {
			UserTableFilter userTable = this.userTableFilterRepository.findById(filterRid).orElseThrow(
					() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000", "Invalid Filter RID"));
			return userTable;
		}
		if (!checkIfEmpty(subModuleRid) && !checkIfEmpty(userRid)) {
			UserTableFilter deafultFilter = this.userTableFilterRepository
					.findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(subModuleRid, userRid, "Y", "Y");
			if (deafultFilter != null) {
				return deafultFilter;
			}
			List<UserTableFilter> platFormDefaultFilter = this.userTableFilterRepository
					.findBySubModuleRidAndFilterCategoryAndIsActive(subModuleRid, "PLFRMDFULT", "Y");
			if (!platFormDefaultFilter.isEmpty()) {
				return platFormDefaultFilter.get(0);
			}
		}
		return null;

	}

	/*
	 * Start: Added for audit to make it flexible for create or update
	 * action. @Charm 31Jan2024
	 */
	public static <T> T populateAuditFields(T original, T update) {
		try {
			Class<?> originalClass = original.getClass();
			Class<?> updateClass = update.getClass();

			String[] fieldNames = { "updateUserId", "updateCountry", "updateLocation", "updateIP" };
			String[] fieldNamesNew = Arrays.stream(fieldNames).map(fn -> fn.replace("update", "create"))
					.toArray(String[]::new);

			for (int i = 0; i < fieldNames.length; i++) {
				String fieldName = fieldNames[i];
				String newName = fieldNamesNew[i];

				Field updateField;
				try {
					updateField = updateClass.getDeclaredField(fieldName);
				} catch (NoSuchFieldException e) {
					continue;
				}

				updateField.setAccessible(true);
				if (ObjectUtils.isEmpty(updateField.get(update))) {
					updateField = updateClass.getDeclaredField(newName);
					updateField.setAccessible(true);
				}

				Field createField = originalClass.getDeclaredField(newName);
				createField.setAccessible(true);

				createField.set(original, updateField.get(update));
			}

			Field createTimestampField = getFieldIfExists(originalClass, "createTimestamp");
			if (createTimestampField == null) {
				createTimestampField = getFieldIfExists(originalClass, "createTimeStamp");
			}

			if (createTimestampField != null) {
				createTimestampField.setAccessible(true);
				createTimestampField.set(original, LocalDateTime.now());
			}

		} catch (Exception e) {
			e.printStackTrace();
			log.error("populateAuditFields: {}", e.getMessage());
		}
		return original;
	}

	public <T> void auditRecord(Audit audit, T targetClass) {
		String rid = UniqueIDGenerator.generateID(Constants.RID_CONFIG, audit.getBusObjectCode());
		audit.setAuditRid(rid);
		audit.setConfigurationRid("CH00000012");
		if (!ObjectUtils.isEmpty(targetClass))
			populateAuditFields(audit, targetClass);
		auditRepository.save(audit);
	}
	// End: Added for audit

	public <T> List<FieldChangeDTO> identifyModifiedFields(T original, T modified) {
		List<FieldChangeDTO> fieldChanges = new ArrayList<>();

		Field[] fields = original.getClass().getDeclaredFields();

		// List of field names to be ignored
		List<String> ignoredFields = Arrays.asList("createUserId", "createTimestamp", "createCountry", "createLocation",
				"createIP", "updateUserId", "updateTimestamp", "updateCountry", "updateLocation", "updateIP");

		for (Field field : fields) {
			field.setAccessible(true);

			try {
				// Check if the field name is in the ignoredFields list
				if (ignoredFields.contains(field.getName())) {
					continue; // Skip this field
				}

				Object originalValue = field.get(original);
				Object modifiedValue = field.get(modified);

				if (!Objects.equals(originalValue, modifiedValue)) {
					String fieldName = field.getName();
					String fieldType = field.getType().getSimpleName();
					fieldChanges.add(new FieldChangeDTO(fieldName, originalValue, modifiedValue, fieldType));
				}
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			}
		}

		return fieldChanges;
	}

	public static Map<String, List<String>> identifyModifiedFields(Map<String, List<String>> original,
			Map<String, List<String>> modified) {
		Map<String, List<String>> changes = new HashMap<>();

		for (String key : modified.keySet()) {
			if (!original.containsKey(key) && !key.equals("ApiCodes")) {
				changes.put(key, modified.get(key));
			}
		}

		for (String key : original.keySet()) {
			if (modified.containsKey(key) && !key.equals("ApiCodes")) {
				List<String> originalValue = original.get(key);
				List<String> modifiedValue = modified.get(key);
				if (!Objects.equals(originalValue, modifiedValue)) {
					changes.put(key, modifiedValue);
				}
			}
		}

		return changes;
	}

	public static EventDetails prepareDirectFieldEventDetailObject(FieldChangeDTO field, String eventHeaderRid,
			String eventRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(field.getFieldName());
		eventDetail.setFieldValueOld(field.getOldValue() != null ? field.getOldValue().toString() : null);
		eventDetail.setFieldValueNew(field.getNewValue() != null ? field.getNewValue().toString() : null);
		eventDetail.setFieldType(field.getFieldType());
		eventDetail.setOperationType("UPDATE");
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(eventRid);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;
	}

	public static EventDetails prepareNoStatusEventDetailObject(String fieldName, String oldValue, String newValue,
			String fieldType, String operationType, String eventHeaderRid, String eventRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(fieldName);
		eventDetail.setFieldValueOld(oldValue);
		eventDetail.setFieldValueNew(newValue);
		eventDetail.setFieldType(fieldType);
		eventDetail.setOperationType(operationType);
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(eventRid);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;
	}

	public static EventDetails prepareEventDetailObject(String fieldName, String ridType, String oldKey,
			String oldValue, String newKey, String newValue, String eventHeaderRid, String event, String operationType,
			String associationRid) {
		EventDetails eventDetail = new EventDetails().createNewInstance();
		eventDetail.setFieldName(fieldName);
		if (operationType.equals("CREATE")) {
			eventDetail.setFieldValueOld(null);
			String keyValueString = ridType + ":" + newKey + ",status:" + newValue;
			eventDetail.setFieldValueNew(keyValueString);
			eventDetail.setOperationType(operationType);

		} else if (operationType.equals("DELETE")) {

			String keyValueString = ridType + ":" + oldKey + ",status:" + oldValue + ",associationRid:"
					+ associationRid;
			eventDetail.setFieldValueOld(keyValueString);
			eventDetail.setFieldValueNew(null);
			eventDetail.setOperationType(operationType);
		} else {
			String keyValueStringOld = ridType + ":" + oldKey + ",status:" + oldValue;
			eventDetail.setFieldValueOld(keyValueStringOld);
			String keyValueString = ridType + ":" + newKey + ",status:" + newValue + ",associationRid:"
					+ associationRid;
			eventDetail.setFieldValueNew(keyValueString);
			eventDetail.setOperationType(operationType);
		}
		eventDetail.setFieldType("Object");
		eventDetail.setEventHeaderRid(eventHeaderRid);
		eventDetail.setRidEvent(event);
		eventDetail.setIsChangeEvent("Y");
		eventDetail.setIsInitialEvent("N");
		return eventDetail;

	}

	public static <T> T prepareCreate(Map<String, Object> preparedMap, Class<T> expectedAssociationClass) {
		Object objectFromMap = CommonUtils.getObjectFromMap(preparedMap);
		return CommonUtils.extractObject(objectFromMap, expectedAssociationClass);
	}

	public static String prepareDelete(String fieldValue) {
		return Arrays.stream(fieldValue.split(",")).map(pair -> pair.split(":"))
				.filter(keyValue -> keyValue.length == 2 && keyValue[0].equals("associationRid")).findFirst()
				.map(keyValue -> keyValue[1]).orElseThrow(null);
	}

	public static Map<String, Object> splitForCreate(String input, String entityName, Object userEntity,
			String associationName) {
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put(entityName, userEntity);
		if (input != null && !input.isEmpty()) {
			String[] pairs = input.split(",");
			for (String pair : pairs) {
				String[] keyValue = pair.split(":");
				if (keyValue.length == 2) {
					if (keyValue[0].equals("status")) {
						resultMap.put(associationName, keyValue[1].trim());
					} else {
						resultMap.put(keyValue[0].trim(), keyValue[1].trim());
					}
				}
			}
		}
		return resultMap;
	}

	public static Map<String, String> splitForUpdate(String input) {
		Map<String, String> resultMap = new HashMap<>();
		if (input != null && !input.isEmpty()) {
			String[] pairs = input.split(",");
			for (String pair : pairs) {
				String[] keyValue = pair.split(":");
				if (keyValue.length == 2) {
					resultMap.put(keyValue[0].trim(), keyValue[1].trim());
				}
			}
		}
		return resultMap;
	}

	public static <T> AssociationActiveDTO<T> handleEntityEvent(EventDetails eventDetail, Class<T> entityType,
			String entityIdFieldName, String statusFieldNameCreate, String statusFieldNameUpdate,
			JpaRepository<T, String> repository) {
		if (eventDetail.getOperationType().equals("CREATE")) {
			Map<String, Object> preparedMap = CommonUtils.splitForCreate(eventDetail.getFieldValueNew(), null, null,
					statusFieldNameCreate);
			return handleEntity(preparedMap, entityType, entityIdFieldName, statusFieldNameCreate, repository);
		} else if (eventDetail.getOperationType().equals("UPDATE")) {
			Map<String, String> preparedMap = CommonUtils.splitForUpdate(eventDetail.getFieldValueNew());
			return handleEntity(preparedMap, entityType, entityIdFieldName, statusFieldNameUpdate, repository);
		}
		return null;
	}

	public static <T> AssociationActiveDTO<T> handleEntity(Map<String, ?> preparedMap, Class<T> entityType,
			String entityIdFieldName, String statusFieldName, JpaRepository<T, String> repository) {
		T entity = repository.findById(String.valueOf(preparedMap.get(entityIdFieldName))).orElseThrow(
				() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000", "Invalid entity RID"));

		return createResponseDTO(entity, preparedMap, statusFieldName);
	}

	public static <T> AssociationActiveDTO<T> createResponseDTO(T entity, Map<String, ?> preparedMap,
			String statusFieldName) {
		return AssociationActiveDTO.<T>builder().object(entity)
				.isActive(String.valueOf(preparedMap.get(statusFieldName))).build();
	}

	// Added to handle the common fields by validating each fields. @Charm 08Feb2024
	public CommonFields getCommonFields(Object object) {
		CommonFields field = new CommonFields();
		field.setMsg(Constants.SUCCESS);
		Map<String, Object> map = getMap(object);
		Object userIdValue = map.get("userId");
		if (ObjectUtils.isEmpty(userIdValue)) {
			field.setMsg("User Id");
			return field;
		}
		Object suppressWarningsValue = map.get("suppressWarnings");
		field.setSuppressWarnings(ObjectUtils.isEmpty(suppressWarningsValue) ? "N" : suppressWarningsValue.toString());
		field.setUserId(userIdValue.toString());
		field.setUserRid(appConfig.convertUserIdToUserRid(field.getUserId()));

		return field;
	}

	// Added By Charm 11March2024: This is getCommonFields but need to be tested
	// For the mean time use this method for testing. Purpose is to avoid throwing
	// and use try-catch
	public CommonFields getCommonFieldsWithResp(Object object) {
		CommonFields field = new CommonFields();
		field.setMsg(Constants.SUCCESS);
		try {
			Map<String, Object> map = getMap(object);
			Object userIdValue = map.get("userId");
			if (ObjectUtils.isEmpty(userIdValue)) {
				field.setMsgId(MsgID.SM_MSG_ID_43);
				field.setMsg("User Id");
				return field;
			}
			Object suppressWarningsValue = map.get("suppressWarnings");
			field.setSuppressWarnings(
					ObjectUtils.isEmpty(suppressWarningsValue) ? "N" : suppressWarningsValue.toString());
			field.setUserId(userIdValue.toString());
			String ridResp = appConfig.convertUserIdToUserRidCommon(field.getUserId());
			if (ridResp != null && !Constants.INVALID.equals(ridResp)) {
				field.setUserRid(ridResp);
			} else {
				field.setMsgId(MsgID.SM_MSG_ID_35);
				field.setMsg("User Id");
			}
		} catch (Exception e) {
			log.error("Exception error in getCommonFields: {}", e.getMessage());
		}
		return field;
	}

	public static <T, U> T moveCreateFieldsToUpdate(T original, U update) {
		try {
			Class<?> originalClass = original.getClass();
			Class<?> updateClass = update.getClass();

			String[] fieldNames = { "createUserId", "createCountry", "createLocation", "createIP" };
			for (String fieldName : fieldNames) {
				Field createField = updateClass.getDeclaredField(fieldName);
				createField.setAccessible(true);
				Field updateField = originalClass.getDeclaredField(fieldName.replace("create", "update"));
				updateField.setAccessible(true);
				updateField.set(original, createField.get(update));
			}

			Field updateTimestampField = getFieldIfExists(originalClass, "updateTimestamp");
			if (updateTimestampField == null) {
				updateTimestampField = getFieldIfExists(originalClass, "updateTimeStamp");
			}

			if (updateTimestampField != null) {
				updateTimestampField.setAccessible(true);
				updateTimestampField.set(original, LocalDateTime.now());
			}

		} catch (NoSuchFieldException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return original;
	}

	public static <T> List<Map<String, Object>> filterEntities(List<T> entities, List<String> selectedColumns) {

		List<Map<String, Object>> filteredEntities = new ArrayList<>();

		for (T entity : entities) {
			Map<String, Object> filteredEntityMap = new HashMap<>();
			try {
				for (String columnName : selectedColumns) {
					Field field = entity.getClass().getDeclaredField(columnName);
					field.setAccessible(true);
					Object value = field.get(entity);
					filteredEntityMap.put(columnName, value);
				}
				filteredEntities.add(filteredEntityMap);
			} catch (IllegalAccessException | NoSuchFieldException e) {
				e.printStackTrace();
			}
		}
		return filteredEntities;
	}

	public static boolean isNull(Object val) {
		return (ObjectUtils.isEmpty(val) || "null".equals(val));
	}

	public static String formattedDateTime(LocalDateTime dateTime, String dateFormat) {
		String formattedDateTime = "";
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
			formattedDateTime = dateTime.format(formatter);
		} catch (Exception e) {
			log.error("Exception error occur in formatDateTime: {}", e.getMessage());
		}
		return formattedDateTime;
	}

	public static boolean isNullOrZero(BigDecimal value) {
		return value == null || BigDecimal.ZERO.compareTo(value) == 0;
	}

	public String generateRandomUID() {
		SecureRandom random = new SecureRandom();
		StringBuilder uidBuilder = new StringBuilder(UID_LENGTH);

		for (int i = 0; i < UID_LENGTH; i++) {
			uidBuilder.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
		}

		return uidBuilder.toString();
	}

	@SneakyThrows
	public static Map<String, Object> getStringMapFromObject(Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		JsonNode rootNode = objectMapper.readTree(jsonString);

		Map<String, Object> keyValueMap = new HashMap<>();
		extractFields(rootNode, "", keyValueMap);

		return keyValueMap;
	}

	private static void extractFields(JsonNode node, String prefix, Map<String, Object> keyValueMap) {
		if (node.isObject()) {
			Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
			while (fields.hasNext()) {
				Map.Entry<String, JsonNode> field = fields.next();
				extractFields(field.getValue(), prefix + (prefix.isEmpty() ? "" : ".") + field.getKey(), keyValueMap);
			}
		} else if (node.isArray()) {
			int index = 0;
			for (JsonNode element : node) {
				extractFields(element, prefix + "[" + index + "]", keyValueMap);
				index++;
			}
		} else {
			String key = prefix.substring(prefix.lastIndexOf('.') + 1);
			if (node.isNull()) {
				keyValueMap.put(key, null);
			} else if (node.isInt()) {
				keyValueMap.put(key, node.intValue());
			} else if (node.isDouble()) {
				keyValueMap.put(key, node.doubleValue());
			} else {
				keyValueMap.put(prefix.substring(prefix.lastIndexOf('.') + 1),
						node.isTextual() ? node.textValue() : node);
			}
		}
	}

	@SneakyThrows
	public Map<String, Object> fetchBusinessObjectMap(String businessObjectRid) {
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
		repositoryMap.put("NOT_NoticeTemplate", noticeTemplateRepository);
		repositoryMap.put("REF_ReferenceFormatEntity", referenceFormatRepository);
		repositoryMap.put("WOR_Workflows", workflowsRepository);
		repositoryMap.put("RUD_RuleDefinition", ruleDefinitionRepository);

		String subString = businessObjectRid.substring(3, 6);

		for (String key : repositoryMap.keySet()) {
			if (key.startsWith(subString)) {
				JpaRepository<?, String> jpaRepository = repositoryMap.get(key);

				String[] parts = key.split("_");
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
				return objectMapper.readValue(json, typeReference);

			}
		}
		return null;
	}

	@SneakyThrows
	public Object updateBusinessObjectStatusAutomatically(String businessObjectRid, String mainStatus,
			String subStatus) {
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
		repositoryMap.put("NOT_NoticeTemplate", noticeTemplateRepository);
		repositoryMap.put("REF_ReferenceFormatEntity", referenceFormatRepository);
		repositoryMap.put("WOR_Workflows", workflowsRepository);
		repositoryMap.put("RUD_RuleDefinition", ruleDefinitionRepository);

		String subString = businessObjectRid.substring(3, 6);
		Object fetchedData;
		for (String key : repositoryMap.keySet()) {
			if (key.startsWith(subString)) {
				JpaRepository<?, String> jpaRepository = repositoryMap.get(key);

				String[] parts = key.split("_");
				String entityClassName = parts[1];

				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, entityClassName);
				fetchedData = jpaRepository.findById(businessObjectRid)
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

				Class<?> targetClass = Class.forName("com.finexcore.fcls.usc.data.entity." + entityClassName);

				Method setMainStatus = targetClass.getMethod("setMainStatus", String.class);
				Method setSubStatus = targetClass.getMethod("setSubStatus", String.class);
				setMainStatus.invoke(fetchedData, mainStatus);
				setSubStatus.invoke(fetchedData, subStatus);

				JpaRepository<Object, String> repository = (JpaRepository<Object, String>) jpaRepository;
				repository.save(fetchedData);
				return fetchedData;
			}
		}
		return fetchedData = null;
		// throw new CustomException("ERROR", "No matching repository found", "MSG00",
		// 		"No repository matches the provided RID.");
	}
	
	public static String formatDate(String date, String inputFormat, String outputFormat) {
		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern(inputFormat);
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern(outputFormat);

		LocalDate localDate = LocalDate.parse(date, inputFormatter);

		return localDate.format(outputFormatter);
	}
	
	 
	public static <T> T mergeObjectsExcludingField(T target, T source, String... fieldsToExclude) {
        if (target == null || source == null) {
            throw new IllegalArgumentException("Target and source objects cannot be null");
        }
 
        List<String> excludeList = Arrays.asList(fieldsToExclude);
 
        try {
            Class<?> clazz = target.getClass();
            Field[] fields = clazz.getDeclaredFields();
 
            for (Field field : fields) {
                field.setAccessible(true);
                try {
                    if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && !java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                        if (!excludeList.contains(field.getName()) && field.get(source) != null) {
                            field.set(target, field.get(source));
                        }
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
 
        return target;
    }
	
	
	public static <T> T copyMatchingFields(T source, T target) {
		if (source == null || target == null) {
			throw new IllegalArgumentException("Source and target objects must not be null");
		}

		Class<?> sourceClass = source.getClass();
		Class<?> targetClass = target.getClass();

		for (Field sourceField : sourceClass.getDeclaredFields()) {
			try {
				Field targetField = targetClass.getDeclaredField(sourceField.getName());
				if (targetField.getType().equals(sourceField.getType())) {
					sourceField.setAccessible(true);
					targetField.setAccessible(true);

					targetField.set(target, sourceField.get(source));
				}
			} catch (NoSuchFieldException | IllegalAccessException e) {
			}
		}

		return target;
	}

	public static String clobToString(Clob clob) throws SQLException {
		StringBuilder sb = new StringBuilder();
		try (Reader reader = clob.getCharacterStream()) {
			char[] buffer = new char[1024];
			int bytesRead;
			while ((bytesRead = reader.read(buffer)) != -1) {
				sb.append(buffer, 0, bytesRead);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return sb.toString();
	}

	public String getUserId(JsonNode payload) {
		CommonFields field = new CommonFields();
		field.setMsg(Constants.SUCCESS);
		String userIdValue = payload.path("userId").asText();
		if (StringUtils.isEmpty(userIdValue)) {
			throw new MessageException(InternalMsgRespEnum.FAILVAL, MsgID.SM_MSG_ID_43, "User Id");
		}
		String suppressWarningsValue = payload.path("suppressWarnings").asText("");
		field.setSuppressWarnings(StringUtils.isEmpty(suppressWarningsValue) ? "N" : suppressWarningsValue.toString());
		field.setUserId(userIdValue.toString());
		field.setUserRid(appConfig.convertUserIdToUserRid(field.getUserId()));

		return field.getUserRid();
	}
	
	@SneakyThrows
	public <T> T treeToModel(JsonNode jsonNode, Class<T> modelClass) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		return objectMapper.treeToValue(jsonNode, modelClass);
	}
	
	@SneakyThrows
	public String treeToString(JsonNode jsonNode) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		return objectMapper.writeValueAsString(jsonNode);
	}
	
	
}
