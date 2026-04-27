//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BulkUploadServiceImpl				     	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Raudha Ahmed	                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.service.impl;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.BranchUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentBranchAssoc;
import com.finexcore.fcls.usc.data.entity.DepartmentSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.DepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.EventMessages;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.ProcessingUnitBranchAssoc;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.SubdepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamBranchAssoc;
import com.finexcore.fcls.usc.data.entity.TeamDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.TeamSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.TeamTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.TimeRegionUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.Title;
import com.finexcore.fcls.usc.data.entity.UserBranchAssoc;
import com.finexcore.fcls.usc.data.entity.UserDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UserProcessingUnitAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UserSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UserTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.WorkflowSteps;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.ExcelUserDTO;
import com.finexcore.fcls.usc.data.model.ExcelUserErrorDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.BankRepository;
import com.finexcore.fcls.usc.repository.BranchRepository;
import com.finexcore.fcls.usc.repository.BranchUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentBranchAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentRepository;
import com.finexcore.fcls.usc.repository.DepartmentSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.DepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.EventMessagesRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitBranchAssocRepository;
import com.finexcore.fcls.usc.repository.ProcessingUnitRepository;
import com.finexcore.fcls.usc.repository.SubDepartmentRepository;
import com.finexcore.fcls.usc.repository.SubdepartmentUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TeamBranchAssocRepository;
import com.finexcore.fcls.usc.repository.TeamDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.TeamRepository;
import com.finexcore.fcls.usc.repository.TeamSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.TeamTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.TeamUserAssocRepository;
import com.finexcore.fcls.usc.repository.TimeRegionRepository;
import com.finexcore.fcls.usc.repository.TimeRegionUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.TitleRepository;
import com.finexcore.fcls.usc.repository.UserBranchAssocRepository;
import com.finexcore.fcls.usc.repository.UserDepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserProcessingUnitAssocRepository;
import com.finexcore.fcls.usc.repository.UserRoleRepository;
import com.finexcore.fcls.usc.repository.UserSubdepartmentAssocRepository;
import com.finexcore.fcls.usc.repository.UserTimeRegionAssocRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.UsersUserRoleAssocRepository;
import com.finexcore.fcls.usc.repository.WorkflowStepsRepository;
import com.finexcore.fcls.usc.service.BulkUploadService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.TeamUserAssocService;
import com.finexcore.fcls.usc.service.UserBranchAssocService;
import com.finexcore.fcls.usc.service.UserDepartmentAssocService;
import com.finexcore.fcls.usc.service.UserProcessingUnitAssocService;
import com.finexcore.fcls.usc.service.UserService;
import com.finexcore.fcls.usc.service.UserSubdepartmentAssocService;
import com.finexcore.fcls.usc.service.UserTimeRegionAssocService;
import com.finexcore.fcls.usc.service.UsersUserRoleAssocService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.MsgID;
import com.finexcore.fcls.usc.utils.CommonUtils.IgnorePropertiesMixin;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;


@RequiredArgsConstructor
@Service
@Slf4j
public class BulkUploadServiceImpl implements BulkUploadService{
	
	private final BankRepository bankRepository;
	private final MsgConfigService msgService;
	private final TimeRegionRepository timeRegionRepository;
	private final UserTimeRegionAssocRepository userTimeRegionAssocRepository;

	private final BranchRepository branchRepository;
	private final UserBranchAssocRepository userBranchAssocRepository;

	private final DepartmentRepository departmentRepository;
	private final UserDepartmentAssocRepository userDepartmentAssocRepository;

	private final SubDepartmentRepository subdepartmentRepository;
	private final UserSubdepartmentAssocRepository userSubdepartmentAssocRepository;

	private final UserRoleRepository userRoleRepository;
	private final UsersUserRoleAssocRepository usersUserRoleAssocRepository;

	private final TeamRepository teamRepository;
	private final TeamUserAssocRepository teamUserAssocRepository;
	private final DepartmentSubdepartmentAssocRepository departmentSubdepartmentAssocRepository;
	private final DepartmentBranchAssocRepository departmentBranchAssocRepository;
	private final SubdepartmentUserRoleAssocRepository subdepartmentUserRoleAssocRepository;;
	private final DepartmentUserRoleAssocRepository departmentUserRoleAssocRepository;
	private final BranchUserRoleAssocRepository branchUserRoleAssocRepository;
	private final TimeRegionUserRoleAssocRepository timeRegionUserRoleAssocRepository;

	private final TeamSubdepartmentAssocRepository teamSubdepartmentAssocRepository;
	private final TeamDepartmentAssocRepository teamDepartmentAssocRepository;
	private final TeamBranchAssocRepository teamBranchAssocRepository;
	private final TeamTimeRegionAssocRepository teamTimeRegionAssocRepository;
	private final ProcessingUnitRepository processingUnitRepository;
	private final ProcessingUnitBranchAssocRepository processingUnitBranchAssocRepository;
	private final TitleRepository titleRepository;
	private final UserTimeRegionAssocService userTimeRegionAssocService;
	private final UserBranchAssocService userBranchAssocService;
	private final UserProcessingUnitAssocService userProcessingUnitAssocService;
	private final UserDepartmentAssocService userDepartmentAssocService;
	private final UserSubdepartmentAssocService userSubdepartmentAssocService;
	private final UsersUserRoleAssocService usersUserRoleAssocService;
	private final TeamUserAssocService teamUserAssocService;
	private final UserProcessingUnitAssocRepository userProcessingUnitAssocRepository;
	private final WorkflowStepsRepository workflowStepsRepository;
	private final EventMessagesRepository eventMessagesRepository;
	private final UsersRepository usersRepository;
	private final UserService userService;
	private final AppConfig appConfig;
	private final CommonUtils commonUtils;
	
	@Override
	public Response uploadFile(MultipartFile filePath, Object object) {
		Map<String, Object> map = CommonUtils.getMap(object);
		String userIdFromObj = (String) map.get("userId");
		String userRid = appConfig.convertUserIdToUserRid(userIdFromObj);
		//String suppressWarnings = (String) map.get("suppressWarnings");//uncomment when needed
		UsersEntity usersEntityObj = CommonUtils.extractObject(object, UsersEntity.class);
		usersEntityObj.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODSG336DW500000011750")
				.subModuleRid("001SUMY6FAMH9A00000012270").eventRid(null).userRid(userRid).activityCode("UPLDUSR")
				.activityName("Upload users from file").activityDescription("Upload users from file").build(),
				usersEntityObj, "CRE");
		
		List<ExcelUserErrorDTO> excelUserErrorDtoList = new ArrayList<ExcelUserErrorDTO>();
		List<ExcelUserDTO> excelUserSuccessDtoList = new ArrayList<ExcelUserDTO>();
		UsersEntity user = new UsersEntity();
		
		
		int counter = 0;
		// Create an input stream from the Excel file
//			FileInputStream inputStream = new FileInputStream(new File(filePath));
//			log.info("File name read as "+filePath);
		
		boolean isFileEmpty = false;

		// Create a workbook instance for the Excel file
		try (Workbook workbook = WorkbookFactory.create(filePath.getInputStream())) {

			// Get the first sheet of the Excel workbook
			log.info("Reading the first sheet of the excel file");
			Sheet sheet = workbook.getSheetAt(0);

			// Iterate through each row in the sheet
			for (Row row : sheet) {

				boolean isError = false;
				// Iterate through each cell in the row
				if (counter > 0) {
					ExcelUserErrorDTO excelUserErrorDto = new ExcelUserErrorDTO();
					ExcelUserDTO excelUserDto = new ExcelUserDTO();
					log.info("Reading the cell values");
					Cell userIdCell = row.getCell(2);
					Cell userEmailCell = row.getCell(8);
					Cell userPrefixCell = row.getCell(4);
					Cell userFirstNameCell = row.getCell(5);
					Cell userLastNameCell = row.getCell(6);
					Cell userMiddleNameCell = row.getCell(7);
					Cell userDescriptionCell = row.getCell(3);
					Cell userCountryCell = row.getCell(9);
					Cell userLocationCell = row.getCell(10);
					Cell userLanguageCell = row.getCell(11);
					Cell userTitleCodeCell = row.getCell(1);
					Cell isUiUserCell = row.getCell(14);
					Cell isExternalUserCell = row.getCell(15);
					Cell userExpiryDateCell = row.getCell(12);
					Cell contanctNumber1Cell = row.getCell(16);
					Cell contanctNumber2Cell = row.getCell(17);
					Cell ridManagerCell = row.getCell(18);
					Cell bankCodeCell = row.getCell(19);
					Cell timeRegionCodesCell = row.getCell(20);
					Cell branchCodesCell = row.getCell(21);
					Cell processingUnitCodesCell = row.getCell(22);
					Cell departmentCodesCell = row.getCell(23);
					Cell subDepartmentCodesCell = row.getCell(24);
					Cell userRoleCodesCell = row.getCell(25);
					Cell teamCodesCell = row.getCell(26);

					log.info("Converting the cell values to string/date values and storing them");
					String userId = (userIdCell != null) ? userIdCell.getStringCellValue() : null;
					excelUserErrorDto.setUserId(userId);

					if (userId == null)
						isFileEmpty = true;

					if (isFileEmpty) {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_65, 1, "Excel", "");
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					String userEmail = (userEmailCell != null) ? userEmailCell.getStringCellValue() : null;
					String userPrefix = (userPrefixCell != null) ? userPrefixCell.getStringCellValue() : null;
					String userFirstName = (userFirstNameCell != null) ? userFirstNameCell.getStringCellValue() : null;
					String userLastName = (userLastNameCell != null) ? userLastNameCell.getStringCellValue() : null;
					String userMiddleName = (userMiddleNameCell != null) ? userMiddleNameCell.getStringCellValue()
							: null;
					String userDescription = (userDescriptionCell != null) ? userDescriptionCell.getStringCellValue()
							: null;
					String userCountry = (userCountryCell != null) ? userCountryCell.getStringCellValue() : null;
					String userLocation = (userLocationCell != null) ? userLocationCell.getStringCellValue() : null;
					String userLanguage = (userLanguageCell != null) ? userLanguageCell.getStringCellValue() : null;
					String titleCode = (userTitleCodeCell != null) ? userTitleCodeCell.getStringCellValue() : null;
					String isUiUser = (isUiUserCell != null) ? isUiUserCell.getStringCellValue() : null;
					String isExternalUser = (isExternalUserCell != null) ? isExternalUserCell.getStringCellValue()
							: null;
					String userExpiryDate = null;
					if (userExpiryDateCell.getCellType() == CellType.NUMERIC) {
						Date dateValue = userExpiryDateCell.getDateCellValue();
						SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
						userExpiryDate = dateFormat.format(dateValue);
					}
					String contanctNumber1 = (contanctNumber1Cell != null) ? contanctNumber1Cell.getStringCellValue()
							: null;
					String contanctNumber2 = (contanctNumber2Cell != null) ? contanctNumber2Cell.getStringCellValue()
							: null;
					String ridManager = (ridManagerCell != null) ? ridManagerCell.getStringCellValue() : null;
					String bankCode = (bankCodeCell != null) ? bankCodeCell.getStringCellValue() : null;
					String timeRegionCodes = (timeRegionCodesCell != null) ? timeRegionCodesCell.getStringCellValue()
							: null;
					String branchCodes = (branchCodesCell != null) ? branchCodesCell.getStringCellValue() : null;
					String processingUnitCodes = (processingUnitCodesCell != null)
							? processingUnitCodesCell.getStringCellValue()
							: null;
					String departmentCodes = (departmentCodesCell != null) ? departmentCodesCell.getStringCellValue()
							: null;
					String subDepartmentCodes = (subDepartmentCodesCell != null)
							? subDepartmentCodesCell.getStringCellValue()
							: null;
					String userRoleCodes = (userRoleCodesCell != null) ? userRoleCodesCell.getStringCellValue() : null;
					String teamCodes = (teamCodesCell != null) ? teamCodesCell.getStringCellValue() : null;

					List<String> timeRegionRidsList = new ArrayList<>();
					List<String> branchRidsList = new ArrayList<>();
					List<String> processingRidsList = new ArrayList<>();
					List<String> departmentRidsList = new ArrayList<>();
					List<String> subDepartmentRidsList = new ArrayList<>();
					List<String> userRoleRidsList = new ArrayList<>();
					List<String> teamRidsList = new ArrayList<>();

					Bank bank = null;
					TimeRegion timeRegion = null;

					log.info("Checking if the user ID is empty or not.");
					if (!checkIfEmpty(userId)) {
						log.info("Validating the user ID");
						UsersEntity validateUser = validateUserId(userId, excelUserErrorDto);

						if (!excelUserErrorDto.getErrors().isEmpty() || validateUser != null) {
							excelUserErrorDtoList.add(excelUserErrorDto);
							log.info("Storing the error since the user ID validation failed");
							continue;
						}

						log.info("Setting the user object.");
						user.setRidConfiguration("123123");
						user.setUserId(userId);
						user.setUserEmail(userEmail);
						user.setUserPrefix(userPrefix);
						user.setUserFirstName(userFirstName);
						user.setUserLastName(userLastName);
						user.setUserMiddleName(userMiddleName);
						user.setUserDescription(userDescription);
						user.setUserCountry(userCountry);
						user.setUserLocation(userLocation);
						user.setUserLanguage(userLanguage);
						user.setIsActive("Y");
						user.setIsUiUser(isUiUser);
						user.setIsExternalUser(isExternalUser);
						log.info("Converting the expiry date to LocalDateTime");
						LocalDateTime convertToLocalDateTime = convertToLocalDateTime(userExpiryDate);
						user.setUserExpiryDate(convertToLocalDateTime);
						user.setContanctNumber1(contanctNumber1);
						user.setContanctNumber2(contanctNumber2);

						log.info("Reading the title RID from the Title table based on the title code");
						Title title = this.titleRepository.findByTitleCode(titleCode);
						if (title != null)
							user.setRidTitle(title.getTitleRid());

						log.info("Checking if the manager RID is an existing user in the Users Entity table");
						UsersEntity usersEntity = this.usersRepository.findByUserId(ridManager);
						if (usersEntity != null)
							user.setRidManager(ridManager);

						log.info("Validating the user details");
						Response validateUserResult = this.userService.validateUser(user);
						

						if (CollectionUtils.isNotEmpty(validateUserResult.getStatusResponse().getErrors())) {
							excelUserErrorDto.getErrors().addAll(validateUserResult.getStatusResponse().getErrors());
							excelUserErrorDtoList.add(excelUserErrorDto);
							log.error("User validation failed for user " + user.getUserId() + ". Error: "
									+ excelUserErrorDto);
							log.info("Proceeding with the next user in the file");
							continue;
						}

						log.info("Check if the bank code is empty or not");
						if (!checkIfEmpty(bankCode)) {
							log.info("validating bank code");
							bank = validateBankCode(bankCode.toString(), excelUserErrorDto);

							if (!excelUserErrorDto.getErrors().isEmpty() || bank == null) {
								excelUserErrorDtoList.add(excelUserErrorDto);
								log.error("Bank validation failed for user " + user.getUserId() + ". Error: "
										+ excelUserErrorDto);
								continue;
							}
							excelUserDto.setBankRid(bank.getBankRid());
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "Bank code", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error("Bank is empty for user " + user.getUserId() + ". Error: " + errorBuild);
							excelUserErrorDtoList.add(excelUserErrorDto);
							continue;
						}

						log.info("Checking if time region is empty or not");
						if (!checkIfEmpty(timeRegionCodes)) {
							String[] timeRegionCodesArray = timeRegionCodes.toString().split(",");
							for (String timeRegionCode : timeRegionCodesArray) {
								log.info("Validating time region");
								timeRegion = validateTimeRegion(timeRegionCode.trim(), bank, excelUserErrorDto);
								if (!excelUserErrorDto.getErrors().isEmpty() || timeRegion == null) {
									excelUserErrorDtoList.add(excelUserErrorDto);
									log.error("Time region validation failed for user " + user.getUserId() + ". Error: "
											+ excelUserErrorDto);
									isError = true;
									break;
								}

								timeRegionRidsList.add(timeRegion.getTimeRegionRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setTimeRegionRids(timeRegionRidsList);
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "Time region code", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error("Time region is empty for user " + user.getUserId() + ". Error: " + errorBuild);
							excelUserErrorDtoList.add(excelUserErrorDto);
							continue;
						}

						log.info("Checking if the branch is empty or not");
						if (!checkIfEmpty(branchCodes)) {
							String[] branchCodesArray = branchCodes.toString().split(",");
							for (String branchCode : branchCodesArray) {
								log.info("Validating branch code");
								Branch branch = validateBranchCode(branchCode.trim(), timeRegionRidsList,
										excelUserErrorDto, bank.getBankRid());
								if (!excelUserErrorDto.getErrors().isEmpty() || branch == null) {
									excelUserErrorDtoList.add(excelUserErrorDto);
									log.error("Branch validation failed for user " + user.getUserId() + ". Error: "
											+ excelUserErrorDto);
									isError = true;
									break;
								}
								branchRidsList.add(branch.getBranchRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setBranchRids(branchRidsList);
						} else {
							ExcelUserErrorDTO errorList = userRoleAndTeamValidation(userRoleCodes, teamCodes,
									excelUserDto, excelUserErrorDto, excelUserErrorDtoList, userRoleRidsList,
									teamRidsList);
							// doing this because if user role is empty then we wont proceed. if user role
							// is not emty but team is empty then create user role assoc
							if (!excelUserErrorDto.getErrors().isEmpty()) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "Branch code", "");
								log.error("Branch is empty for user " + user.getUserId() + ". Error: " + errorBuild);
								excelUserErrorDtoList.add(errorList);
								if (CollectionUtils.isEmpty(excelUserDto.getUserRoleRids())) {
									isError = true;
									continue;
								}
							}
							log.info("Proceeding with creating user and its associations");
							createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList,
									excelUserSuccessDtoList, excelUserErrorDto);

							continue;
						}

						log.info("Checking if the processing unit is empty or not");
						if (!checkIfEmpty(processingUnitCodes)) {
							String[] processingUnitCodesArray = processingUnitCodes.toString().split(",");
							for (String processingUnitCode : processingUnitCodesArray) {
								log.info("Validating processing unit code");
								ProcessingUnit processingUnit = validateProcessingUnitCode(processingUnitCode.trim(),
										branchRidsList, excelUserErrorDto, bank.getBankRid());
								if (!excelUserErrorDto.getErrors().isEmpty() || processingUnit == null) {
									excelUserErrorDtoList.add(excelUserErrorDto);
									isError = true;
									break;
								}
								processingRidsList.add(processingUnit.getProcessingUnitRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setProcessingUnitRids(processingRidsList);
						} else {
							log.error("processing unit is empty for user " + user.getUserId()
									+ " Proceeding with user and team validation.");
							ExcelUserErrorDTO errorList = userRoleAndTeamValidation(userRoleCodes, teamCodes,
									excelUserDto, excelUserErrorDto, excelUserErrorDtoList, userRoleRidsList,
									teamRidsList);
							if (!excelUserErrorDto.getErrors().isEmpty()) {
								excelUserErrorDtoList.add(errorList);
								log.error("Error occured: " + errorList);
								if (CollectionUtils.isEmpty(excelUserDto.getUserRoleRids())) {
									isError = true;
									continue;
								}
							}
							log.info("Proceeding with creating user and its associations");
							createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList,
									excelUserSuccessDtoList, excelUserErrorDto);
							continue;
						}

						log.info("Checking if the department code is empty or not");
						if (!checkIfEmpty(departmentCodes)) {
							String[] departmentCodesArray = departmentCodes.toString().split(",");
							for (String departmentCode : departmentCodesArray) {
								log.info("Validating department code");
								Department department = validateDepartmentCode(departmentCode.toString(),
										bank.getBankRid(), branchRidsList, excelUserErrorDto);
								if (!excelUserErrorDto.getErrors().isEmpty() || department == null) {
									excelUserErrorDtoList.add(excelUserErrorDto);
									log.error("Error occured while Validating department code :" + excelUserErrorDto);
									isError = true;
									break;
								}
								departmentRidsList.add(department.getDepartmentRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setDepartmentRids(departmentRidsList);
						} else {
							log.error("Department code is empty for user " + user.getUserId()
									+ " Proceeding with user and team validation.");
							ExcelUserErrorDTO errorList = userRoleAndTeamValidation(userRoleCodes, teamCodes,
									excelUserDto, excelUserErrorDto, excelUserErrorDtoList, userRoleRidsList,
									teamRidsList);

							if (!excelUserErrorDto.getErrors().isEmpty()) {
								excelUserErrorDtoList.add(errorList);
								log.error("Error occured: " + errorList);
								if (CollectionUtils.isEmpty(excelUserDto.getUserRoleRids())) {
									isError = true;
									continue;
								}
							}
							log.info("Proceeding with creating user and its associations");
							createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList,
									excelUserSuccessDtoList, excelUserErrorDto);
							continue;
						}

						log.info("Checking if the subdepartment code is empty or not");
						if (!checkIfEmpty(subDepartmentCodes)) {
							String[] subdepartmentCodesArray = subDepartmentCodes.toString().split(",");
							for (String subdepartmentCode : subdepartmentCodesArray) {
								log.info("Validating subdepartment code");
								SubDepartment subdepartment = validateSubDepartmentCode(subdepartmentCode.trim(),
										departmentRidsList, excelUserErrorDto);
								if (excelUserErrorDto.getErrors() != null && !excelUserErrorDto.getErrors().isEmpty()
										|| subdepartment == null) {
									log.error("Error occured while Validating subdepartment code" + excelUserErrorDto);
									excelUserErrorDtoList.add(excelUserErrorDto);
									isError = true;
									break;
								}
								subDepartmentRidsList.add(subdepartment.getSubDepartmentRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setSubDepartmentRids(subDepartmentRidsList);
						} else {
							log.error("SubDepartment code is empty for user " + user.getUserId()
									+ " Proceeding with user and team validation.");
							ExcelUserErrorDTO errorList = userRoleAndTeamValidation(userRoleCodes, teamCodes,
									excelUserDto, excelUserErrorDto, excelUserErrorDtoList, userRoleRidsList,
									teamRidsList);
							if (!excelUserErrorDto.getErrors().isEmpty()) {
								excelUserErrorDtoList.add(errorList);
								log.error("Error occured: " + errorList);
								if (CollectionUtils.isEmpty(excelUserDto.getUserRoleRids())) {
									isError = true;
									continue;
								}
							}
							log.info("Proceeding with creating user and its associations");
							createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList,
									excelUserSuccessDtoList, excelUserErrorDto);
							continue;
						}

						log.info("Checking if the user role code is empty or not");
						if (!checkIfEmpty(userRoleCodes) && CollectionUtils.isEmpty(userRoleRidsList)) {
							String[] userRoleCodesArray = userRoleCodes.toString().split(",");
							for (String userRoleCode : userRoleCodesArray) {
								log.info("Validating user role code");
								UserRole userRole = validateUserRoleCode(userRoleCode.trim(), excelUserDto,
										excelUserErrorDto);
								if (excelUserErrorDto.getErrors() != null && !excelUserErrorDto.getErrors().isEmpty()
										|| userRole == null) {
									log.error("Error occured while Validating user role code: " + excelUserErrorDto);
									excelUserErrorDtoList.add(excelUserErrorDto);
									isError = true;
									break;
								}
								userRoleRidsList.add(userRole.getUserRoleRid());
							}
							if (isError) {
								continue;
							}
							excelUserDto.setUserRoleRids(userRoleRidsList);
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "User role code", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(
									"User role code is empty for user " + user.getUserId() + ". Error: " + errorBuild);
							excelUserErrorDtoList.add(excelUserErrorDto);
							continue;
						}

						log.info("Checking if the team code is empty or not");
						if (!checkIfEmpty(teamCodes) && CollectionUtils.isEmpty(teamRidsList)) {
							String[] teamCodesArray = teamCodes.toString().split(",");
							for (String teamCode : teamCodesArray) {
								log.info("Validating team code");
								Team team = validateTeamCode(teamCode.trim(), excelUserDto, excelUserErrorDto);
								if (excelUserErrorDto.getErrors() != null && !excelUserErrorDto.getErrors().isEmpty()
										|| team == null) {
									log.error("Error occured while Validating team code" + excelUserErrorDto);
									excelUserErrorDtoList.add(excelUserErrorDto);
									isError = true;
									break;
								}
								teamRidsList.add(team.getTeamRid());
							}
							if (isError) {
								continue;
							}

						} else {
							log.info("Proceeding with creating user and its associations");
							createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList,
									excelUserSuccessDtoList, excelUserErrorDto);
							continue;
						}
						log.info("Proceeding with creating user and its associations");
						createUserAndItsAssociations(excelUserDto, user, excelUserErrorDtoList, excelUserSuccessDtoList,
								excelUserErrorDto);
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "User ID", "");
						log.error(errorBuild.getMsgDisplay());
						excelUserErrorDto.getErrors().add(errorBuild);
						excelUserErrorDtoList.add(excelUserErrorDto);
					}

				}
				// Move to the next line after printing each row
				counter = +1;

			}
			log.info("Inserting in the Event messages table");
			List<EventMessages> eventMessagesList = new ArrayList<EventMessages>();

			for (ExcelUserDTO excelUserSuccessDto : excelUserSuccessDtoList) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user");
				UsersEntity userFetched = this.usersRepository.findById(excelUserSuccessDto.getUserRid())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				String userId = userFetched.getUserId();
				WorkflowSteps workflowStep = this.workflowStepsRepository.findByStepCode("CRE");
				EventMessages eventMsgs1 = new EventMessages();
				EventMessages eventMsgs = eventMsgs1.createNewInstance();
				eventMsgs.setRidEventStep(workflowStep.getRidWorkflowSteps());
				eventMsgs.setMsgCode("EVEIMPMSG");
				eventMsgs.setMsgType("INFO");
				eventMsgs.setStatus("UREAD");
				StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_46, 1, "User (" + userId + ")", "");
				eventMsgs.setMessage(errorBuild.getMsgDisplay());
				eventMsgs.setCreateUserId("ADMIN");
				eventMsgs.setCreateCountry("AE");
				eventMsgs.setCreateLocation("DU");
				eventMsgs.setCreateIP("192.168.1.1");
				eventMessagesList.add(eventMsgs);
			}
			for (ExcelUserErrorDTO excelUserErrorDto : excelUserErrorDtoList) {
				String userErrorDtoUserId = excelUserErrorDto.getUserId();
				for (StatusRespError StatusRespError : excelUserErrorDto.getErrors()) {
					WorkflowSteps workflowStep = this.workflowStepsRepository.findByStepCode("CRE");
					EventMessages eventMsgs1 = new EventMessages();
					EventMessages eventMsgs = eventMsgs1.createNewInstance();
					eventMsgs.setRidEventStep(workflowStep.getRidWorkflowSteps());
					eventMsgs.setMsgCode("EVEIMPMSG");
					eventMsgs.setMsgType("ERROR");
					eventMsgs.setStatus("UREAD");
					eventMsgs.setMessage(userErrorDtoUserId + " : " + StatusRespError.getMsgDisplay());
					eventMsgs.setCreateUserId("ADMIN");
					eventMsgs.setCreateCountry("AE");
					eventMsgs.setCreateLocation("DU");
					eventMsgs.setCreateIP("192.168.1.1");
					eventMessagesList.add(eventMsgs);
				}
			}
			this.eventMessagesRepository.saveAll(eventMessagesList);
			log.info("Done with inserting in the Event messages table");
			// Close the workbook and input stream
			log.info("Closing workbook");
			workbook.close();
			filePath.getInputStream().close();
		} catch (Exception e) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_66, 1, "Excel file", "");
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		return CommonUtils.successResponse("Uploaded Successfully", null);
		
	}
	
	
	private Response createUserAndItsAssociations(ExcelUserDTO excelUserDto, UsersEntity user,
			List<ExcelUserErrorDTO> excelUserErrorDtoList, List<ExcelUserDTO> excelUserSuccessDtoList, ExcelUserErrorDTO excelUserErrorDto) {
		boolean isSuccess = true;
		log.info("Creating user...");
		UsersEntity createdUserEntity = userCreation(user, excelUserDto, excelUserErrorDto);
		if (createdUserEntity == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_56, 1, "", "");
			log.error(errorBuild.getMsgDisplay());
			excelUserErrorDto.getErrors().add(errorBuild);
			excelUserErrorDtoList.add(excelUserErrorDto);
			
		}else {
			if (CollectionUtils.isNotEmpty(excelUserDto.getTimeRegionRids())) {
				log.info("Creating user time region association");
				Response responseUserTimeRegionAssoc = createUserTimeRegionAssoc(excelUserDto.getTimeRegionRids(),
						createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserTimeRegionAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors()
							.add(responseUserTimeRegionAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
				
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getBranchRids())) {
				log.info("Creating user branch association");
				Response responseUserBranchAssoc = createUserBranchAssoc(excelUserDto.getBranchRids(),
						createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserBranchAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors().add(responseUserBranchAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getProcessingUnitRids())) {
				log.info("Creating user processing unit association");
				Response responseUserProcessingUnitAssoc = createUserProcessingUnitAssoc(
						excelUserDto.getProcessingUnitRids(), createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserProcessingUnitAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors()
							.add(responseUserProcessingUnitAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getDepartmentRids())) {
				log.info("Creating user department association");
				Response responseUserDepartmentAssoc = createUserDepartmentAssoc(excelUserDto.getDepartmentRids(),
						createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserDepartmentAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors()
							.add(responseUserDepartmentAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getSubDepartmentRids())) {
				log.info("Creating user subdepartment association");
				Response responseUserSubDepartmentAssoc = createUserSubDepartmentAssoc(
						excelUserDto.getSubDepartmentRids(), createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserSubDepartmentAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors()
							.add(responseUserSubDepartmentAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getUserRoleRids())) {
				log.info("Creating user userRole association");
				Response responseUsersUserRoleAssoc = createUsersUserRoleAssoc(excelUserDto.getUserRoleRids(),
						createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUsersUserRoleAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors()
							.add(responseUsersUserRoleAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getTeamRids())) {
				log.info("Creating user team association");
				Response responseUserTeamAssoc = createUserTeamAssoc(excelUserDto.getTeamRids(), createdUserEntity);

				if (CollectionUtils.isNotEmpty(responseUserTeamAssoc.getStatusResponse().getErrors())) {
					excelUserErrorDto.getErrors().add(responseUserTeamAssoc.getStatusResponse().getErrors().get(0));
					excelUserErrorDtoList.add(excelUserErrorDto);
					isSuccess = false;
					log.error("Error occured. rolling back");
					rollbackUserCreationAndAssocs(excelUserDto);
				}
			}
			if(isSuccess)
				excelUserSuccessDtoList.add(excelUserDto);
		}
		return null;
	}

	private void rollbackUserCreationAndAssocs(ExcelUserDTO excelUserDto) {
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "user");
		UsersEntity userFetched = this.usersRepository.findById(excelUserDto.getUserRid())
				.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception", MsgID.SM_MSG_ID_34,
						msgConfig.getDesc()));
		if (userFetched != null) {

			if (CollectionUtils.isNotEmpty(excelUserDto.getTimeRegionRids())) {
				List<UserTimeRegionAssoc> userTimeRegionAssocs = this.userTimeRegionAssocRepository
						.findByUserRid(userFetched);
				this.userTimeRegionAssocRepository.deleteAll(userTimeRegionAssocs);
				log.info("Deleted user time association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getBranchRids())) {
				List<UserBranchAssoc> userBranchAssocService = this.userBranchAssocRepository
						.findByUserRid(userFetched);
				this.userBranchAssocRepository.deleteAll(userBranchAssocService);
				log.info("Deleted user branch association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getProcessingUnitRids())) {
				List<UserProcessingUnitAssoc> userProcessingUnitAssoc = this.userProcessingUnitAssocRepository
						.findByUserRid(userFetched);
				this.userProcessingUnitAssocRepository.deleteAll(userProcessingUnitAssoc);
				log.info("Deleted user processing unit association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getDepartmentRids())) {
				List<UserDepartmentAssoc> userDepartmentAssoc = this.userDepartmentAssocRepository
						.findByUserRid(userFetched);
				this.userDepartmentAssocRepository.deleteAll(userDepartmentAssoc);
				log.info("Deleted user department association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getSubDepartmentRids())) {
				List<UserSubdepartmentAssoc> userSubdepartmentAssoc = this.userSubdepartmentAssocRepository
						.findByUserRid(userFetched);
				this.userSubdepartmentAssocRepository.deleteAll(userSubdepartmentAssoc);
				log.info("Deleted user subdepartment association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getUserRoleRids())) {
				List<UsersUserRoleAssoc> usersUserRoleAssoc = this.usersUserRoleAssocRepository
						.findByUserRid(userFetched);
				this.usersUserRoleAssocRepository.deleteAll(usersUserRoleAssoc);
				log.info("Deleted user userrole association");
			}
			if (CollectionUtils.isNotEmpty(excelUserDto.getTeamRids())) {
				List<TeamUserAssoc> teamUserAssoc = this.teamUserAssocRepository.findByUserRid(userFetched);
				this.teamUserAssocRepository.deleteAll(teamUserAssoc);
				log.info("Deleted user team association");
			}
			this.usersRepository.deleteById(excelUserDto.getUserRid());
			log.info("Deleted user Records Successfully");
		}
	}

	private Response createUserTimeRegionAssoc(List<String> timeRegionRidsList, UsersEntity createdUserEntity) {

		List<UserTimeRegionAssoc> userTimeRegionAssocList = new ArrayList<UserTimeRegionAssoc>();
		boolean isMain = false;
		
		for (String timeRegionRid : timeRegionRidsList) {
			
			UserTimeRegionAssoc userTimeRegionAssoc = new UserTimeRegionAssoc();
			userTimeRegionAssoc.setUserRid(createdUserEntity);
			TimeRegion timeRegion1 = this.timeRegionRepository.findById(timeRegionRid).orElse(null);
			userTimeRegionAssoc.setTimeRegionRid(timeRegion1);
			if(!isMain) {
				log.info("Set as main time region");
				userTimeRegionAssoc.setIsMainTimeRegion("Y");
				isMain = true;
			} else 
				userTimeRegionAssoc.setIsMainTimeRegion("N");
			
			userTimeRegionAssoc.setConfigurationRid("123123");
			userTimeRegionAssocList.add(userTimeRegionAssoc);
		}
		return userTimeRegionAssocService.createUserTimeRegionAssociations(userTimeRegionAssocList); 	
		
	}
	
	private Response createUserBranchAssoc(List<String> branchRidsList, UsersEntity createdUserEntity) {

		List<UserBranchAssoc> userBranchAssocList = new ArrayList<UserBranchAssoc>();
		boolean isMain = false;
		
		for (String branchRid : branchRidsList) {
			
			UserBranchAssoc userbranchAssoc = new UserBranchAssoc();
			userbranchAssoc.setUserRid(createdUserEntity);
			Branch branch1 = this.branchRepository.findById(branchRid).orElse(null);
			userbranchAssoc.setBranchRid(branch1);
			if(!isMain) {
				log.info("Set as main branch");
				userbranchAssoc.setIsMainBranch("Y");
				isMain = true;
			} else 
				userbranchAssoc.setIsMainBranch("N");
			
			userbranchAssoc.setConfigurationRid("123123");
			userBranchAssocList.add(userbranchAssoc);
		}
		Response response = userBranchAssocService.createUserBranchAssociation(userBranchAssocList);	
		return response;
	}
	
	private Response createUserProcessingUnitAssoc(List<String> processingUnitRidsList, UsersEntity createdUserEntity) {

		List<UserProcessingUnitAssoc> userProcessingUnitAssocList = new ArrayList<UserProcessingUnitAssoc>();
		boolean isMain = false;
		
		for (String processingUnitRid : processingUnitRidsList) {
			
			UserProcessingUnitAssoc userProcessingUnitAssoc = new UserProcessingUnitAssoc();
			userProcessingUnitAssoc.setUserRid(createdUserEntity);
			ProcessingUnit processingUnit = this.processingUnitRepository.findById(processingUnitRid).orElse(null);
			userProcessingUnitAssoc.setProcessingUnitRid(processingUnit);
			if(!isMain) {
				log.info("Set as main processing unit");
				userProcessingUnitAssoc.setIsMainProcessingUnit("Y");
				isMain = true;
			} else 
				userProcessingUnitAssoc.setIsMainProcessingUnit("N");
			
			userProcessingUnitAssoc.setConfigurationRid("123123");
			userProcessingUnitAssocList.add(userProcessingUnitAssoc);
		}
		Response response = userProcessingUnitAssocService.createUserPorcessingUnitAssociation(userProcessingUnitAssocList);	
		return response;
	}
	
	private Response createUserDepartmentAssoc(List<String> departmentRidsList, UsersEntity createdUserEntity) {

		List<UserDepartmentAssoc> userDepartmentAssocList = new ArrayList<UserDepartmentAssoc>();
		boolean isMain = false;
		
		for (String departmentRid : departmentRidsList) {
			
			UserDepartmentAssoc userDepartmentAssoc = new UserDepartmentAssoc();
			userDepartmentAssoc.setUserRid(createdUserEntity);
			Department department = this.departmentRepository.findById(departmentRid).orElse(null);
			userDepartmentAssoc.setDepartmentRid(department);
			if(!isMain) {
				log.info("Set as main department");
				userDepartmentAssoc.setIsMainDepartment("Y");
				isMain = true;
			} else 
				userDepartmentAssoc.setIsMainDepartment("N");
			
			userDepartmentAssoc.setConfigurationRid("123123");
			userDepartmentAssocList.add(userDepartmentAssoc);
		}
		Response response = userDepartmentAssocService.createUserDepartmentAssociations(userDepartmentAssocList);	
		return response;
	}
	
	private Response createUserSubDepartmentAssoc(List<String> subdepartmentRidsList, UsersEntity createdUserEntity) {

		List<UserSubdepartmentAssoc> userSubdepartmentAssocList = new ArrayList<UserSubdepartmentAssoc>();
		boolean isMain = false;
		
		for (String subdepartmentRid : subdepartmentRidsList) {
			
			UserSubdepartmentAssoc userSubdepartmentAssoc = new UserSubdepartmentAssoc();
			userSubdepartmentAssoc.setUserRid(createdUserEntity);
			SubDepartment subdepartment = this.subdepartmentRepository.findById(subdepartmentRid).orElse(null);
			userSubdepartmentAssoc.setSubDepartmentRid(subdepartment);
			if(!isMain) {
				log.info("Set as main sub department");
				userSubdepartmentAssoc.setIsMainSubDepartment("Y");
				isMain = true;
			} else 
				userSubdepartmentAssoc.setIsMainSubDepartment("N");
			
			userSubdepartmentAssoc.setConfigurationRid("123123");
			userSubdepartmentAssocList.add(userSubdepartmentAssoc);
		}
		Response response = userSubdepartmentAssocService.createUserSubdepartmentAssociations(userSubdepartmentAssocList);	
		return response;
	}
	
	private Response createUsersUserRoleAssoc(List<String> userRoleRidsList, UsersEntity createdUserEntity) {

		List<UsersUserRoleAssoc> usersUserRoleAssocList = new ArrayList<UsersUserRoleAssoc>();
		boolean isMain = false;
		
		for (String userUserRoleRid : userRoleRidsList) {
			
			UsersUserRoleAssoc usersUserRoleAssoc = new UsersUserRoleAssoc();
			usersUserRoleAssoc.setUserRid(createdUserEntity);
			UserRole userRole = this.userRoleRepository.findById(userUserRoleRid).orElse(null);
			usersUserRoleAssoc.setUserRoleRid(userRole);
			if(!isMain) {
				log.info("Set as main user role");
				usersUserRoleAssoc.setIsMainUserRole("Y");
				isMain = true;
			} else 
				usersUserRoleAssoc.setIsMainUserRole("N");
			
			usersUserRoleAssoc.setRidConfiguration("123123");
			usersUserRoleAssocList.add(usersUserRoleAssoc);
		}
		Response response = usersUserRoleAssocService.createUsersUserRole(usersUserRoleAssocList);	
		return response;
	}

	private Response createUserTeamAssoc(List<String> teamRidsList, UsersEntity createdUserEntity) {

		List<TeamUserAssoc> teamUserAssocList = new ArrayList<TeamUserAssoc>();
		
		for (String teamRid : teamRidsList) {
			
			TeamUserAssoc teamUserAssoc = new TeamUserAssoc();
			teamUserAssoc.setUserRid(createdUserEntity);
			Team team = this.teamRepository.findById(teamRid).orElse(null);
			teamUserAssoc.setTeamRid(team);
			
			teamUserAssoc.setConfigurationRid("123123");
			teamUserAssocList.add(teamUserAssoc);
		}
		Response response = teamUserAssocService.createTeamUserAssociations(teamUserAssocList);
		return response;	
	}
	
	@SneakyThrows
	private UsersEntity userCreation(UsersEntity user,
			ExcelUserDTO excelUserDto, ExcelUserErrorDTO excelUserErrorDto) {
		UsersEntity createdUserEntity = null;
		Response createdUser = this.userService.createUser(user);
		if(!createdUser.getStatusResponse().isSuccess()) {
			if (CollectionUtils.isNotEmpty(createdUser.getStatusResponse().getErrors())) {
				excelUserErrorDto.getErrors().addAll(createdUser.getStatusResponse().getErrors());
				log.error("User creation was not successful. Error: "+excelUserErrorDto);
			}
			return null;
		}else {
			Object object = createdUser.getContent().get(0);
			ObjectMapper objectMapper = new ObjectMapper().addMixIn(UsersEntity.class,
					IgnorePropertiesMixin.class);
			objectMapper.registerModule(new JavaTimeModule());
			String jsonString = objectMapper.writeValueAsString(object);
			createdUserEntity = objectMapper.readValue(jsonString, UsersEntity.class);
			log.info("User was created. Setting user RID.");
			excelUserDto.setUserRid(createdUserEntity.getUserRid());
				
		}
		return createdUserEntity;
	}

	public UsersEntity validateUserId(String userId, ExcelUserErrorDTO excelUserErrorDto) {

		UsersEntity user = this.usersRepository.findByUserId(userId);
		if (user != null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_42, 1, "user ID (" + userId + ")", "");
			log.error(errorBuild.getMsgDisplay());
			excelUserErrorDto.getErrors().add(errorBuild);
			return user;
		} else
			return null;

	}

	public Branch validateBranchCode(String branchCode, List<String> timeRegionRidsList,
			ExcelUserErrorDTO excelUserErrorDto, String bankRid) {
		Branch branch = null;
		TimeRegion timeRegion = null;
		for (String timeRegionRid : timeRegionRidsList) {
			MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "time region");
			timeRegion = this.timeRegionRepository.findById(timeRegionRid)
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", MsgID.SM_MSG_ID_34,
							msgConfig3.getDesc()));
			log.info("Checking if the branch exists with the given time region RID");
			branch = this.branchRepository.findByBranchCodeAndTimeRegionRid(branchCode, timeRegion);
			if (branch != null) {
				log.info("Branch found : " +branch);
				break;
			}
		}
		if (branch == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1, "branch (" + branchCode + ")", "");
			excelUserErrorDto.getErrors().add(errorBuild);
			return null;
		} else {
			if ("Y".equals(branch.getIsActive())) {
				log.info("Branch is active");
				return branch;
			}
			else {
				StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1, "branch (" + branchCode + ")", "");
				log.error(errorBuild.getMsgDisplay());
				excelUserErrorDto.getErrors().add(errorBuild);
				return null;
			}
		}
	}

	public ProcessingUnit validateProcessingUnitCode(String processingUnitCode, List<String> branchRidsList,
			ExcelUserErrorDTO excelUserErrorDto, String bankRid) {

		ProcessingUnit matchedProcessingUnit = null;
		String branchCode = null;
		MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "bank");
		Bank bank = this.bankRepository.findById(bankRid).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig3.getDesc()));

		log.info("Checking if processing unit is present with the given bank RID");
		ProcessingUnit fetchedProcessingUnit = this.processingUnitRepository.findByBankRidAndProcessingUnitCode(bank,
				processingUnitCode);
		if (fetchedProcessingUnit == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1,
					"processing unit (" + processingUnitCode + ")", "");
			log.error(errorBuild.getMsgDisplay());	
			excelUserErrorDto.getErrors().add(errorBuild);
			return null;
		} else {
			for (String branch : branchRidsList) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
				Branch fetchedBranch = this.branchRepository.findById(branch)
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
				log.info("Checking if processing unit is present with the given branch code");
				branchCode = fetchedBranch.getBranchCode();
				ProcessingUnitBranchAssoc processingUnitBranchAssoc = this.processingUnitBranchAssocRepository
						.findByBranchRidAndProcessingUnitRid(fetchedBranch, fetchedProcessingUnit);
				if (processingUnitBranchAssoc != null) {
					matchedProcessingUnit = fetchedProcessingUnit;
					log.info("processing unit found: "+matchedProcessingUnit);
					break;
				}
			}
			if (matchedProcessingUnit == null) {
				StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
						"processing unit code (" + processingUnitCode + ")", "branch code(s) (" + branchCode + ")");
				excelUserErrorDto.getErrors().add(errorBuild);
				log.error(errorBuild.getMsgDisplay());
				return null;
			} else {
				if ("Y".equals(matchedProcessingUnit.getIsActive())) {
					log.info("Processing unit is active");
					return matchedProcessingUnit;
				} else {
					StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
							"processing unit code (" + matchedProcessingUnit + ")", "");
					excelUserErrorDto.getErrors().add(errorBuild);
					log.error(errorBuild.getMsgDisplay());
					return null;
				}
			}
		}

	}

	public Bank validateBankCode(String bankCode, ExcelUserErrorDTO excelUserErrorDto) {
		log.info("finding the bank RID...");
		Bank bank = this.bankRepository.findByBankCode(bankCode);
		if (bank == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1, "bank (" + bankCode + ")", "");
			excelUserErrorDto.getErrors().add(errorBuild);
			log.error(errorBuild.getMsgDisplay());
			return null;
		} else
			return bank;

	}

	public TimeRegion validateTimeRegion(String timeRegionCode, Bank bank, ExcelUserErrorDTO excelUserErrorDto) {
		log.info("Checking if time region is present with the given bank RID");
		TimeRegion fetchedData = this.timeRegionRepository.findByTimeRegionCodeAndBankRid(timeRegionCode, bank);
		if (fetchedData != null) {
			if ("Y".equals(fetchedData.getIsActive())) {
				log.info("Time region is active");
				return fetchedData;
			} else {
				StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
						"time region (" + timeRegionCode + ")", "");
				excelUserErrorDto.getErrors().add(errorBuild);
				log.error(errorBuild.getMsgDisplay());
				return null;
			}
		} else {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2, "time region (" + timeRegionCode + ")",
					"bank code (" + bank.getBankCode() + ")");
			excelUserErrorDto.getErrors().add(errorBuild);
			log.error(errorBuild.getMsgDisplay());
			return null;
		}
	}

	public Department validateDepartmentCode(String departmentCode, String bankRidInExcel, List<String> branchRidsList,
			ExcelUserErrorDTO excelUserErrorDto) {
		MsgConfigResponse msgConfig3 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "bank");
		Bank bankFromExcel = this.bankRepository.findById(bankRidInExcel).orElseThrow(() -> new CustomException("ERROR",
				"No Resource Found Exception", MsgID.SM_MSG_ID_34, msgConfig3.getDesc()));
		Department matchedDepartment = null;
		log.info("Checking if department is present with the given bank RID");
		Department department = this.departmentRepository.findByBankRidAndDepartmentCode(bankFromExcel, departmentCode);
		if (department == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1, "department (" + departmentCode + ")",
					"");
			excelUserErrorDto.getErrors().add(errorBuild);
			return null;
		} else {
			for (String branch : branchRidsList) {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
				Branch fetchedBranch = this.branchRepository.findById(branch)
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

				log.info("Checking if department is present with the given branch RID");
				DepartmentBranchAssoc fetchedData = this.departmentBranchAssocRepository
						.findByBranchRidAndDepartmentRid(fetchedBranch, department);
				if (fetchedData != null) {
					matchedDepartment = department;
					break;
				} else {
					StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
							"department (" + departmentCode + ")",
							"branch code(s) (" + fetchedBranch.getBranchCode() + ")");
					log.error(errorBuild.getMsgDisplay());
					excelUserErrorDto.getErrors().add(errorBuild);
					return null;
				}
			}
			if (matchedDepartment == null) {
				StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
						"department (" + departmentCode + ")", "branch code(s) (" + branchRidsList + ")");
				log.error(errorBuild.getMsgDisplay());
				excelUserErrorDto.getErrors().add(errorBuild);
				return null;
			} else {
				if ("Y".equals(matchedDepartment.getIsActive())) {
					log.info("Department found and is active");
					return matchedDepartment;
				} else {
					StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
							"department (" + matchedDepartment + ")", "");
					log.error(errorBuild.getMsgDisplay());
					excelUserErrorDto.getErrors().add(errorBuild);
					return null;
				}
			}
		}
	}

	public SubDepartment validateSubDepartmentCode(String subdepartmentCode, List<String> departmentRidsList,
			ExcelUserErrorDTO excelUserErrorDto) {
		SubDepartment subdepartment = this.subdepartmentRepository.findBySubDepartmentCode(subdepartmentCode);
		if (subdepartment == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1,
					"subdepartment (" + subdepartmentCode + ")", "");
			log.error(errorBuild.getMsgDisplay());
			excelUserErrorDto.getErrors().add(errorBuild);
			return null;
		} else {
			for (String departmentRid : departmentRidsList) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "department");
				Department fetchedDepartment = this.departmentRepository.findById(departmentRid)
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
								MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

				log.info("Checking if subdepartment is present for the given department code");
				DepartmentSubdepartmentAssoc fetchedData = this.departmentSubdepartmentAssocRepository
						.findByDepartmentRidAndSubDepartmentRid(fetchedDepartment, subdepartment);
				if (fetchedData != null) {
					if ("Y".equals(subdepartment.getIsActive())) {
						if (!departmentRidsList.contains(fetchedData.getDepartmentRid().getDepartmentRid())) {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
									"subdepartment (" + subdepartmentCode + ")", "department code(s)");
							log.error(errorBuild.getMsgDisplay());
							excelUserErrorDto.getErrors().add(errorBuild);
							return null;
						} else {
							log.info("Subdepartment found and is active");
							return subdepartment;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
								"subdepartment (" + subdepartmentCode + ")", "");
						log.error(errorBuild.getMsgDisplay());
						excelUserErrorDto.getErrors().add(errorBuild);
						return null;
					}

				} else {
					StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
							"subdepartment (" + subdepartmentCode + ")",
							"department code (" + fetchedDepartment.getDepartmentCode() + ")");
					log.error(errorBuild.getMsgDisplay());
					excelUserErrorDto.getErrors().add(errorBuild);
					return null;
				}
			}
		}
		return null;
	}

	@SneakyThrows
	public UserRole validateUserRoleCode(String userRoleCode, ExcelUserDTO excelUserDto,
			ExcelUserErrorDTO excelUserErrorDto) {

		UserRole userRole = this.userRoleRepository.findByUserRoleId(userRoleCode);
		if (userRole == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1, "user role code (" + userRoleCode + ")",
					"");
			excelUserErrorDto.getErrors().add(errorBuild);
			log.error(errorBuild.getMsgDisplay());
		} else {
			if (CollectionUtils.isNotEmpty(excelUserDto.getSubDepartmentRids())) {
				for (String subdepartmentRid : excelUserDto.getSubDepartmentRids()) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"subdepartment");
					SubDepartment fetchedSubDepartment = this.subdepartmentRepository.findById(subdepartmentRid)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig.getDesc()));
					log.info("Checking if user role code is present for the given subdepartment");
					SubdepartmentUserRoleAssoc subdepartmentUserRoleAssoc = this.subdepartmentUserRoleAssocRepository
							.findBySubDepartmentRidAndUserRoleRid(fetchedSubDepartment, userRole);

					if (subdepartmentUserRoleAssoc != null) {
						if ("Y".equals(userRole.getIsActive())) {
							if (!excelUserDto.getSubDepartmentRids()
									.contains(fetchedSubDepartment.getSubDepartmentRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"user role code (" + userRoleCode + ")", "subdepartment code(s)");
								log.error(errorBuild.getMsgDisplay());
								excelUserErrorDto.getErrors().add(errorBuild);
								return null;
							} else {
								log.info("user role is present and is active");
								return userRole;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"user role (" + userRoleCode + ")", "");
							log.error(errorBuild.getMsgDisplay());
							excelUserErrorDto.getErrors().add(errorBuild);
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"subdepartment (" + fetchedSubDepartment.getSubDepartmentCode() + ")",
								"user role code (" + userRoleCode + ")");
						log.error(errorBuild.getMsgDisplay());
						excelUserErrorDto.getErrors().add(errorBuild);
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getDepartmentRids())) {
				for (String departmentRid : excelUserDto.getDepartmentRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"department");
					Department fetchedDepartment = this.departmentRepository.findById(departmentRid)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					
					log.info("Checking if user role code is present for the given department");
					DepartmentUserRoleAssoc fetchedData = this.departmentUserRoleAssocRepository
							.findByDepartmentRidAndUserRoleRid(fetchedDepartment, userRole);
					if (fetchedData != null) {
						if ("Y".equals(userRole.getIsActive())) {
							if (!excelUserDto.getDepartmentRids()
									.contains(fetchedData.getDepartmentRid().getDepartmentRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"user role code (" + userRoleCode + ")", "department code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("user role is present and is active");
								return userRole;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"user role code (" + userRoleCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"subdepartment (" + fetchedDepartment.getDepartmentCode() + ")",
								"user role code (" + userRoleCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getBranchRids())) {
				for (String branch : excelUserDto.getBranchRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
					Branch fetchedBranch = this.branchRepository.findById(branch)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					log.info("Checking if user role code is present for the given branch");
					BranchUserRoleAssoc fetchedData = this.branchUserRoleAssocRepository
							.findByUserRoleRidAndBranchRid(userRole, fetchedBranch);

					if (fetchedData != null) {
						if ("Y".equals(userRole.getIsActive())) {
							if (!excelUserDto.getBranchRids().contains(fetchedData.getBranchRid().getBranchRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"user role code (" + userRoleCode + ")", "branch code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("user role is present and is active");
								return userRole;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"user role code (" + userRoleCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"branch code (" + fetchedBranch.getBranchCode() + ")",
								"user role code (" + userRoleCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getTimeRegionRids())) {
				for (String timeRegion : excelUserDto.getTimeRegionRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"time region");
					TimeRegion fetchedTimeRegion = this.timeRegionRepository.findById(timeRegion)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					log.info("Checking if user role code is present for the given time region");
					TimeRegionUserRoleAssoc fetchedData = this.timeRegionUserRoleAssocRepository
							.findByTimeRegionRidAndUserRoleRid(fetchedTimeRegion, userRole);
					if (fetchedData != null) {
						if ("Y".equals(userRole.getIsActive())) {
							if (!excelUserDto.getTimeRegionRids()
									.contains(fetchedData.getTimeRegionRid().getTimeRegionRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"user role code (" + userRoleCode + ")", "time region code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("user role is present and is active");
								return userRole;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"user role code (" + userRoleCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"time region code (" + fetchedTimeRegion.getTimeRegionCode() + ")",
								"user role code (" + userRoleCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			}
		}

		return null;
	}

	public Team validateTeamCode(String teamCode, ExcelUserDTO excelUserDto, ExcelUserErrorDTO excelUserErrorDto) {
		Team team = this.teamRepository.findByTeamCode(teamCode);
		if (team == null) {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_48, 1, "team code (" + team + ")", "");
			excelUserErrorDto.getErrors().add(errorBuild);
		} else {
			if (CollectionUtils.isNotEmpty(excelUserDto.getSubDepartmentRids())) {
				for (String subdepartmentRid : excelUserDto.getSubDepartmentRids()) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"subdepartment");
					SubDepartment fetchedSubDepartment = this.subdepartmentRepository.findById(subdepartmentRid)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig.getDesc()));

					log.info("Checking if team code is present for the given subdepartment");
					TeamSubdepartmentAssoc fetchedData = this.teamSubdepartmentAssocRepository
							.findByTeamRidAndSubDepartmentRid(team, fetchedSubDepartment);

					if (fetchedData != null) {
						if ("Y".equals(team.getIsActive())) {
							if (!excelUserDto.getSubDepartmentRids()
									.contains(fetchedSubDepartment.getSubDepartmentRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"team code (" + team + ")", "subdepartment code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("Team code is present and is active");
								return team;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"team code (" + teamCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"subdepartment (" + fetchedSubDepartment.getSubDepartmentCode() + ")",
								"team code (" + teamCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getDepartmentRids())) {
				for (String departmentRid : excelUserDto.getDepartmentRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"department");
					Department fetchedDepartment = this.departmentRepository.findById(departmentRid)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));
					
					log.info("Checking if team code is present for the given department");
					TeamDepartmentAssoc fetchedData = this.teamDepartmentAssocRepository
							.findByTeamRidAndDepartmentRid(team, fetchedDepartment);
					if (fetchedData != null) {
						if ("Y".equals(team.getIsActive())) {
							if (!excelUserDto.getDepartmentRids()
									.contains(fetchedData.getDepartmentRid().getDepartmentRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"team code (" + teamCode + ")", "department code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("Team code is present and is active");
								return team;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"team code (" + teamCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"subdepartment (" + fetchedDepartment.getDepartmentCode() + ")",
								"team code (" + teamCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getBranchRids())) {
				for (String branch : excelUserDto.getBranchRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "branch");
					Branch fetchedBranch = this.branchRepository.findById(branch)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					log.info("Checking if team code is present for the given branch");
					TeamBranchAssoc fetchedData = this.teamBranchAssocRepository.findByTeamRidAndBranchRid(team,
							fetchedBranch);

					if (fetchedData != null) {
						if ("Y".equals(team.getIsActive())) {
							if (!excelUserDto.getBranchRids().contains(fetchedData.getBranchRid().getBranchRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"team code (" + teamCode + ")", "branch code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("Team code is present and is active");
								return team;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"team code (" + teamCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"branch code (" + fetchedBranch.getBranchCode() + ")", "team code (" + teamCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			} else if (CollectionUtils.isNotEmpty(excelUserDto.getTimeRegionRids())) {
				for (String timeRegion : excelUserDto.getTimeRegionRids()) {
					MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34,
							"time region");
					TimeRegion fetchedTimeRegion = this.timeRegionRepository.findById(timeRegion)
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception",
									MsgID.SM_MSG_ID_34, msgConfig1.getDesc()));

					log.info("Checking if team code is present for the given time region");
					TeamTimeRegionAssoc fetchedData = this.teamTimeRegionAssocRepository
							.findByTeamRidAndTimeRegionRid(team, fetchedTimeRegion);
					if (fetchedData != null) {
						if ("Y".equals(team.getIsActive())) {
							if (!excelUserDto.getTimeRegionRids()
									.contains(fetchedData.getTimeRegionRid().getTimeRegionRid())) {
								StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_55, 2,
										"team code (" + teamCode + ")", "time region code(s)");
								excelUserErrorDto.getErrors().add(errorBuild);
								log.error(errorBuild.getMsgDisplay());
								return null;
							} else {
								log.info("Team code is present and is active");
								return team;
							}
						} else {
							StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_53, 1,
									"team code (" + teamCode + ")", "");
							excelUserErrorDto.getErrors().add(errorBuild);
							log.error(errorBuild.getMsgDisplay());
							return null;
						}
					} else {
						StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_54, 2,
								"time region code (" + fetchedTimeRegion.getTimeRegionCode() + ")",
								"team code (" + teamCode + ")");
						excelUserErrorDto.getErrors().add(errorBuild);
						log.error(errorBuild.getMsgDisplay());
						return null;
					}
				}
			}
		}

		return null;
	}

	public ExcelUserErrorDTO userRoleAndTeamValidation(String userRoleCodes, String teamCodes,
			ExcelUserDTO excelUserDto, ExcelUserErrorDTO excelUserErrorDto,
			List<ExcelUserErrorDTO> excelUserErrorDtoList, List<String> userRoleRidsList,
			List<String> teamRidsList) {
		boolean isError=false;
		if (!checkIfEmpty(userRoleCodes)) {
			String[] userRoleCodesArray = userRoleCodes.toString().split(",");
			for (String userRoleCode : userRoleCodesArray) {
				log.info("Validating user role code");
				UserRole userRole = validateUserRoleCode(userRoleCode.trim(), excelUserDto, excelUserErrorDto);
				if (!excelUserErrorDto.getErrors().isEmpty() || userRole == null) {
					log.error("Error occured: "+excelUserErrorDto);
					isError = true;
					break;
				}
				userRoleRidsList.add(userRole.getUserRoleRid());
			}
			if (isError) {
				return excelUserErrorDto;
			}
			excelUserDto.setUserRoleRids(userRoleRidsList);

		} else {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "User role code", "");
			excelUserErrorDto.getErrors().add(errorBuild);
			log.error(errorBuild.getMsgDisplay());
			return excelUserErrorDto;
		}

		if (!checkIfEmpty(teamCodes)) {
			String[] teamCodesArray = teamCodes.toString().split(",");
			for (String teamCode : teamCodesArray) {
				log.info("Validating team code");
				Team team = validateTeamCode(teamCode.trim(), excelUserDto, excelUserErrorDto);
				if (excelUserErrorDto.getErrors() != null && !excelUserErrorDto.getErrors().isEmpty() || team == null) {
					log.error("Error occured: "+excelUserErrorDto);
					isError = true;
					break;
				}
				teamRidsList.add(team.getTeamRid());
			}
			if (isError) {
				return excelUserErrorDto;
			}
			excelUserDto.setTeamRids(teamRidsList);
		} else {
			StatusRespError errorBuild = generateMessage(MsgID.SM_MSG_ID_43, 1, "Team code", "");
			excelUserErrorDto.getErrors().add(errorBuild);
			log.error(errorBuild.getMsgDisplay());
			return excelUserErrorDto;
		}

		return null;
	}

	public boolean checkIfEmpty(String input) {
		if (input != null && !input.isBlank()) {
			return false;
		} else {
			return true;
		}
	}

	public StatusRespError generateMessage(String msgId, int indicator, String param1, String param2) {
		StatusRespError errorBuild = null;
		if (indicator == 1) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(msgId, param1);
			errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdDoubleParam(msgId, param1, param2);
			errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(msgConfig.getId())
					.msgDisplay(msgConfig.getDesc()).build();
		}

		return errorBuild;
	}
	
	@SneakyThrows
	private LocalDateTime convertToLocalDateTime(String value) {
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		Date date = sdf.parse(value);
        
        // Convert Date to LocalDateTime
        Instant instant = date.toInstant();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        return localDateTime;
	}
}
