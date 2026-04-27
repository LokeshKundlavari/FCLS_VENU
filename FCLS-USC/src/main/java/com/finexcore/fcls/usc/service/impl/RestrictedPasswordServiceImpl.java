//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RestrictedPasswordServiceImpl				  //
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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventDetails;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.RestrictedPassword;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventDetailsRepository;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.RestrictedPasswordRepository;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.RestrictedPasswordService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestrictedPasswordServiceImpl implements RestrictedPasswordService {

	private final RestrictedPasswordRepository restrictedPasswordRepository;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final AppConfig appConfig;
	private final IpInformationImpl ipInfo;
	
	private final EventHeaderRepository eventHeaderRepository;
	private final EventDetailsRepository eventDetailsRepository;

	@Override
	public Response uploadFile(MultipartFile file, Object object) {
		try {

			Map<String, Object> map = CommonUtils.getMap(object);
			Object updateIndicator=  map.get("updateIndicator");
			Object eventHeaderRid=  map.get("eventHeaderRid");
			
		

			CommonFields field = commonUtils.getCommonFields(object);
			if (!Constants.SUCCESS.equals(field.getMsg())) {
				MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
						StatusRespError.builder().msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId())
								.msgDisplay(msgResp.getDesc()).build());
			}
			String userRid = field.getUserRid();

			RestrictedPassword object2 = CommonUtils.extractObject(map, RestrictedPassword.class);
			object2.setCreateUserId(userRid);
			commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
					.subModuleRid("001MODSG336DW500000011750").eventRid(null).userRid(userRid).activityCode("UPLDFILE")
					.activityName("Upload file").activityDescription("Upload file").build(), object2, "CRE");

			StringBuilder content = new StringBuilder();
			if (file.getOriginalFilename().toLowerCase().endsWith(".xls")
					|| file.getOriginalFilename().toLowerCase().endsWith(".xlsx")) {
				try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
					boolean isEmpty = true;
					for (Sheet sheet : workbook) {
						for (Row row : sheet) {
							Cell firstCell = row.getCell(0);
							if (firstCell != null) {
								String cellValue;
								if (firstCell.getCellType() == CellType.NUMERIC) {
									cellValue = String.valueOf((int) firstCell.getNumericCellValue());
								} else {
									cellValue = firstCell.getStringCellValue();
								}
								cellValue = cellValue.trim();
								content.append(cellValue).append(",");
								isEmpty = false;
							}
						}
					}
					if (isEmpty) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_65, "Excel");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					if (content.length() > 0 && content.charAt(content.length() - 1) == ',') {
						content.deleteCharAt(content.length() - 1);
					}
				} catch (Exception e) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_66,
							"excel file.");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
			} else if (file.getOriginalFilename().toLowerCase().endsWith(".docx")) {
				try (InputStream fis = file.getInputStream(); XWPFDocument document = new XWPFDocument(fis)) {
					for (XWPFParagraph paragraph : document.getParagraphs()) {
						String[] words = paragraph.getText().split(",");
						for (String word : words) {
							String cleanedWord = word.trim();
							if (!cleanedWord.isEmpty()) {
								content.append(cleanedWord).append(",");
							}
						}
					}
					if (content.length() == 0) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_65, "Word");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}

					content.deleteCharAt(content.length() - 1);
				} catch (IOException e) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_66,
							"Word document.");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
			} else {
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
					String line;

					while ((line = reader.readLine()) != null) {
						content.append(line).append("\n");
					}

					if (content.length() == 0) {
						MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_65, "Text");
						StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
								.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
						log.error("Error occurred : {}", errorBuild);
						return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
					}
					String[] words = content.toString().split(",");
					System.out.println("Count Size : " + words.length);
					for (int i = 0; i < words.length; i++) {
						words[i] = words[i].trim();
					}
					content = new StringBuilder(String.join(",", words));
				} catch (IOException e) {
					MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_66,
							"text document");
					StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig.getMsgType())
							.msgCodeId(msgConfig.getId()).msgDisplay(msgConfig.getDesc()).build();
					log.error("Error occurred : {}", errorBuild);
					return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
				}
			}

			String contentString = content.toString();
			int maxRecordSize = 7500;
			List<String> contentChunks = new ArrayList<>();

			for (int i = 0; i < contentString.length(); i += maxRecordSize) {
				int end = Math.min(contentString.length(), i + maxRecordSize);
				contentChunks.add(contentString.substring(i, end));
			}

			
			if (updateIndicator != null && updateIndicator.toString().equals("Y") && eventHeaderRid != null) {

				List<EventDetails> eventDetails = new ArrayList<>();
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Event Header");
				EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid.toString())
						.orElseThrow(() -> new CustomException(msgConfig.getMsgType(), "No Resource Found Exception",
								msgConfig.getId(), msgConfig.getDesc()));

				for (int i = 0; i < contentChunks.size(); i++) {
					String chunk = contentChunks.get(i);
					String number = String.valueOf(i);
					eventDetails.add(CommonUtils.prepareNoStatusEventDetailObject("Restricted Passwords", number+","+file.getOriginalFilename(), chunk,
							"Object", "UPDATE", eventHeaderRid.toString(), eventHeader.getRidEvent()));
				}

				for (EventDetails eventDetail : eventDetails) {
					CommonUtils.createAuditFields(eventDetail, eventHeader);
				}
				this.eventDetailsRepository.saveAll(eventDetails);
				return CommonUtils.successResponseList("Initiate update created successfully", eventDetails);

			}
			List<RestrictedPassword> activeRestrictedPasswords = this.restrictedPasswordRepository.findByIsActive("Y");
			if (activeRestrictedPasswords != null) {
				activeRestrictedPasswords.forEach(each -> {
					each.setIsActive("N");
					CommonUtils.moveCreateFieldsToUpdate(each, object2);
					this.restrictedPasswordRepository.save(each);
				});
			}
			String parentRid=null;
			for (int i = 0; i < contentChunks.size(); i++) {
				String chunk = contentChunks.get(i);
				RestrictedPassword obj = new RestrictedPassword();
				obj.setRestrictedKeywordList(chunk);
				obj.setIsActive("Y");
				CommonUtils.createAuditFields(obj, object2);
				RestrictedPassword restrictedPassword = obj.createNewInstance();
				restrictedPassword.setFileName(file.getOriginalFilename());
				restrictedPassword.setParentRid(parentRid);
				restrictedPassword.setSequenceNumber(i);
				if(i==0) {
					parentRid=restrictedPassword.getRestrictedPasswordRid();
				}

				this.restrictedPasswordRepository.save(restrictedPassword);
			}

		} catch (Exception e) {
			StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG002124")
					.msgDisplay("Error processing the file: " + e.getMessage()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR, errorBuild);
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Uploaded");
		return CommonUtils.successResponse(msgConfig.getDesc(), null);
	}

	@Override
	@SneakyThrows
	public Response activateOrInactivate(Object restrictedPasswordReq) {
		Map<String, Object> map = CommonUtils.getMap(restrictedPasswordReq);
		String userId = (String) map.get("userId");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig2 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig2.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig2.getDesc());
		}
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		String actType = (String) map.get("actType");
		RestrictedPassword restrictedPasswordObj = CommonUtils.extractObject(restrictedPasswordReq,
				RestrictedPassword.class);
		String userRid = appConfig.convertUserIdToUserRid(userId);
		restrictedPasswordObj.setUpdateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODZDCLBT3100000012080").subModuleRid("001SUMBNGX29JY00000012510")
						.eventRid(null).userRid(userRid).activityCode("ACTINACTRESTPSWD")
						.activityName("Activate or Inactivate password")
						.activityDescription("To activate or inactivate password based on its RID").build(),
				restrictedPasswordObj, "UPD");

		MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_34, "Restricted Password");
		RestrictedPassword restrictedPassword = this.restrictedPasswordRepository
				.findById(restrictedPasswordObj.getRestrictedPasswordRid())
				.orElseThrow(() -> new Exception(msgConfig1.getDesc()));
		String isActive = restrictedPassword.getIsActive();
		if ("ACT".equals(actType)) {
			if ("N".equals(isActive)) {
				restrictedPassword.setIsActive("Y");
				CommonUtils.updateAuditFields(restrictedPassword, restrictedPasswordObj);
				restrictedPassword.setUpdateCountry(ipInfo.getCountry(restrictedPasswordObj.getCreateIP()));
				restrictedPassword.setUpdateIP(ipInfo.getIpAddress(restrictedPasswordObj.getCreateIP()));
				restrictedPassword.setUpdateLocation(ipInfo.getLocation(restrictedPasswordObj.getCreateIP()));
				this.restrictedPasswordRepository.save(restrictedPassword);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Activated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "active");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			}
		} else if ("INACT".equals(actType)) {
			if ("Y".equals(isActive)) {
				restrictedPassword.setIsActive("N");
				CommonUtils.updateAuditFields(restrictedPassword, restrictedPasswordObj);
				restrictedPassword.setUpdateCountry(ipInfo.getCountry(restrictedPasswordObj.getCreateIP()));
				restrictedPassword.setUpdateIP(ipInfo.getIpAddress(restrictedPasswordObj.getCreateIP()));
				restrictedPassword.setUpdateLocation(ipInfo.getLocation(restrictedPasswordObj.getCreateIP()));
				this.restrictedPasswordRepository.save(restrictedPassword);
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Inactivated");
				log.info(msgConfig.getDesc());
				return CommonUtils.successResponse(msgConfig.getDesc(), null);
			} else {
				MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_50, "inactive");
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

}
