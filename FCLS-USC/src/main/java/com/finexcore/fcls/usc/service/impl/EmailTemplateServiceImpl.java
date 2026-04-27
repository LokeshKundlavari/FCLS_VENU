//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EmailServiceImpl							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Nandini Vaddevalli                          //
//		Written on                      : 18 June 2024             					  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.FaxConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EmailTemplate;
import com.finexcore.fcls.usc.data.entity.FaxRequest;
import com.finexcore.fcls.usc.data.entity.NoticeDeliveryHistory;
import com.finexcore.fcls.usc.data.entity.NoticeDetail;
import com.finexcore.fcls.usc.data.entity.NoticeHeader;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EmailTemplateRepository;
import com.finexcore.fcls.usc.repository.NoticeDeliveryHistoryRepository;
import com.finexcore.fcls.usc.repository.NoticeDetailRepository;
import com.finexcore.fcls.usc.repository.NoticeHeaderRepository;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.repository.StepOutputTypeRepository;
import com.finexcore.fcls.usc.service.EmailTemplateService;
import com.finexcore.fcls.usc.service.FaxService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailTemplateServiceImpl implements EmailTemplateService {

	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private MsgConfigResponse msgResp;
	private final JavaMailSender mailSender;

	private final EmailTemplateRepository emailTemplateRepository;
	private final NoticeDeliveryHistoryRepository noticeDeliveryHistoryRepository;
	private final NoticeHeaderRepository noticeHeaderRepository;
	private final NoticeDetailRepository noticeDetailRepository;
	private final NoticeTemplateRepository noticeTemplateRepository;
	private final StepOutputTypeRepository stepOutputTypeRepository;

	private final FaxService faxService;
	private final FaxConfig faxConfig;

	@Value("${support.appEmail}")
	private String appEmail;

	@Value("${attachment.isPassword.Required}")
	private String isPasswordRequired;

	@Value("${support.displayName}")
	private String displayName;

	@SneakyThrows
	@Override
	public Response createEmailTemplate(Object objTemplate) {

		Map<String, Object> map = CommonUtils.getMap(objTemplate);
		Object templates = map.get(Constants.DATA_ENTITY);

		CommonFields field = commonUtils.getCommonFields(objTemplate);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}

		String userRid = field.getUserRid();
		Audit auditObject = CommonUtils.extractObject(objTemplate, Audit.class);
		auditObject.setCreateUserId(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODZDCLBT3100000012080")
				.subModuleRid("001SUMRECUUJ3700000012460").eventRid(null).userRid(userRid).activityCode("CRETEMT")
				.activityName("Create Email Templates").activityDescription("To Create a new Email Templates").build(),
				auditObject, "CRE");

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_46, "Email Template");
		if (templates != null && templates instanceof List && !((List<?>) templates).isEmpty()) {
			List<EmailTemplate> templatesResp = new ArrayList<EmailTemplate>();
			for (Object templateItem : (List<?>) templates) {
				EmailTemplate extractTemplateObj = CommonUtils.extractObject(templateItem, EmailTemplate.class);
				extractTemplateObj.setConfigurationRid("CH00000008");
				CommonUtils.createAuditFields(extractTemplateObj, auditObject);
				EmailTemplate createdTemplate = emailTemplateRepository.save(extractTemplateObj.createNewInstance());
				templatesResp.add(createdTemplate);
			}
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), templatesResp);
		} else {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Input Data");
			throw new CustomException("ERROR", "Internal Server Error", MsgID.SM_MSG_ID_48, msgConfig1.getDesc());
		}
	}

	@SneakyThrows
	@Override
	public void sendMailAttachment(File pdfFile, String password, Map<String, Object> loanIqDataMap,
			String noticeDetailRid, Audit auditObject, String isResend, String forwardEmails, String isForward,
			String consolidatedMailIndicator) {

		NoticeDetail noticeDetail = this.noticeDetailRepository.findById(noticeDetailRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Detail RID"));

		NoticeHeader noticeHeader = this.noticeHeaderRepository.findById(noticeDetail.getNoticeHeaderRid())
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Header RID"));

//		NoticeTemplate noticeTempalte = this.noticeTemplateRepository.findById(noticeHeader.getNoticeTemplateRid())
//				.orElse(null);
//		StepOutputType stepOutputType = this.stepOutputTypeRepository.findById(noticeTempalte.getStepOutputTypeRid())
//				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
//						"Invalid Step Output Type RID"));

//		String isBorrower = stepOutputType.getBorrowerIndicator() != null ? "Y" : "N";
//		loanIqDataMap.put("fclsBorrowerOrLenderIdentifier", isBorrower != null ? "Borrower" : "Lender");
//		if (isBorrower != null && isBorrower.equals("Y")) {
//			loanIqDataMap.put("fclsIdentifiedBorrowerName",
//					!CommonUtils.checkIfEmpty((String) loanIqDataMap.get("borrowerFullName"))
//							? (String) loanIqDataMap.get("borrowerFullName")
//							: "XXX");
//		}

		String repricingDate = (String) loanIqDataMap.get("repricingDateExtractedFromLoanGeneralDetails");
		if (!CommonUtils.checkIfEmpty(repricingDate)) {
			String formattedRepricingDate = CommonUtils.formatDate(repricingDate, "yyyy-MM-dd", "dd-MM-yy");
			loanIqDataMap.put("repricingDate", formattedRepricingDate);

		}

		List<String> toEmailList = new ArrayList<>();
		List<String> ccEmails = new ArrayList<>();
		List<String> bccEmails = new ArrayList<>();

		if (isForward.equals("N")) {
			String toEmailIds = noticeHeader.getToEmailIds();
			String ccEmailIds = noticeHeader.getCcEmailIds();
			String bccEmailIds = noticeHeader.getBccEmailIds();
			toEmailList = extractEmails(toEmailIds);
			ccEmails = extractEmails(ccEmailIds);
			bccEmails = extractEmails(bccEmailIds);

			toEmailList = toEmailList.stream().map(String::trim).collect(Collectors.toList());
			ccEmails = ccEmails.stream().map(String::trim).collect(Collectors.toList());
			bccEmails = bccEmails.stream().map(String::trim).collect(Collectors.toList());
		} else {
			toEmailList = Arrays.asList(forwardEmails.split(","));
			toEmailList = toEmailList.stream().map(String::trim).collect(Collectors.toList());
		}

		EmailTemplate activeEmailTemplate = emailTemplateRepository.findByIsActive("Y");
		String body = activeEmailTemplate.getBody();
		String subject = activeEmailTemplate.getSubject();
		String greetings = activeEmailTemplate.getGreetings();
		String signature = activeEmailTemplate.getSignature();
		String actualMessage = replacePlaceholders(greetings + body + signature, loanIqDataMap);
		String htmlMessage = "<article style='display: flex; flex-direction: column; gap: 15px; font-size: 15px; font-family: Calibri, sans-serif;'>"
				+ actualMessage + "</article>";

		log.info("To Recipients : " + toEmailList);
		log.info("CC Recipients : " + ccEmails);
		log.info("BCC Recipients : " + bccEmails);
		log.info("HTML : " + htmlMessage);

		String emailType = determineEmailType(isResend, isForward);

		if ("Y".equals(consolidatedMailIndicator)) {
			sendEmail(toEmailList.toArray(new String[0]), ccEmails.toArray(new String[0]),
					bccEmails.toArray(new String[0]), htmlMessage, subject, pdfFile, password, activeEmailTemplate,
					loanIqDataMap, noticeDetailRid, auditObject, consolidatedMailIndicator, emailType,
					noticeHeader.getEventHeaderRid());

		} else {
			for (String toEmail : toEmailList) {
				sendEmail(new String[] { toEmail }, ccEmails.toArray(new String[0]), bccEmails.toArray(new String[0]),
						htmlMessage, subject, pdfFile, password, activeEmailTemplate, loanIqDataMap, noticeDetailRid,
						auditObject, consolidatedMailIndicator, emailType, noticeHeader.getEventHeaderRid());

			}
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Mail sent");
		log.info(msgConfig.getDesc());

		if (isResend.equals("N") && isForward.equals("N")) {
			noticeHeader.setStatus("SENT");
			CommonUtils.moveCreateFieldsToUpdate(noticeHeader, auditObject);
			this.noticeHeaderRepository.save(noticeHeader);
		}

		if (isForward.equals("N")) {
			faxDispatcher(noticeHeader, pdfFile, noticeDetail, auditObject, isResend);
		}

	}

	@SneakyThrows
	private void sendEmail(String[] toRecipients, String[] ccRecipients, String[] bccRecipients, String htmlMessage,
			String subject, File pdfFile, String password, EmailTemplate activeEmailTemplate,
			Map<String, Object> loanIqDataMap, String noticeDetailRid, Audit auditObject,
			String consolidatedMailIndicator, String emailType, String eventHeaderRid) throws MessagingException {

		String errorMessage = null;
		boolean attachmentIncluded = false;
		File encryptedFile = null;

		try {

			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());

			helper.setTo(toRecipients);
			helper.setCc(ccRecipients);
			helper.setBcc(bccRecipients);
			helper.setText(htmlMessage + activeEmailTemplate.getDisclaimer(), true);
			helper.setSubject(replacePlaceholders(subject, loanIqDataMap));
			helper.setFrom(appEmail, displayName);

			if (pdfFile != null && pdfFile.exists()) {
				attachmentIncluded = true;
				log.info("Attachment included");
				String filename = replacePlaceholders(subject, loanIqDataMap) + ".pdf";
				if ("Y".equals(isPasswordRequired)) {
					log.info("Password Protected");
					encryptedFile = passwordProtectPdf1(pdfFile, password);
					FileSystemResource fileResource = new FileSystemResource(encryptedFile);
					helper.addAttachment(filename, fileResource);
				} else {
					log.info("No Password Protection");
					FileSystemResource fileResource = new FileSystemResource(pdfFile);
					helper.addAttachment(filename, fileResource);
				}
			}

			mailSender.send(message);

			trackNoticeDelivery(noticeDetailRid, auditObject, activeEmailTemplate, Arrays.asList(toRecipients),
					Arrays.asList(ccRecipients), Arrays.asList(bccRecipients), true, attachmentIncluded, errorMessage,
					password, pdfFile != null ? pdfFile.getName() : null, consolidatedMailIndicator, emailType,
					eventHeaderRid, "EMAIL");

		} catch (Exception e) {
			log.info("Error in mail dispatch");
			log.error("Error", e);
			errorMessage = e.getMessage();

			trackNoticeDelivery(noticeDetailRid, auditObject, activeEmailTemplate, Arrays.asList(toRecipients),
					Arrays.asList(ccRecipients), Arrays.asList(bccRecipients), false, attachmentIncluded, errorMessage,
					password, pdfFile != null ? pdfFile.getName() : null, consolidatedMailIndicator, emailType,
					eventHeaderRid, "EMAIL");
		} finally {

			if (encryptedFile != null && encryptedFile.exists()) {
				encryptedFile.delete();
			}
		}

	}

	private void trackNoticeDelivery(String noticeDetailRid, Audit auditObject, EmailTemplate activeEmailTemplate,
			List<String> toEmailList, List<String> ccEmails, List<String> bccEmails, boolean isSuccess,
			boolean attachmentIncluded, String errorMessage, String password, String fileName, String isConsolidate,
			String emailType, String eventHeaderRid, String deliveryType) {

		NoticeDeliveryHistory noticeDeliveryHistory = new NoticeDeliveryHistory();
		noticeDeliveryHistory
				.setEmailTemplateRid(activeEmailTemplate != null ? activeEmailTemplate.getEmailTemplateRid() : null);
		noticeDeliveryHistory.setNoticeDetailRid(noticeDetailRid);
		noticeDeliveryHistory.setDeliveryType(deliveryType);
		noticeDeliveryHistory.setFromEmailId(appEmail);
		noticeDeliveryHistory.setToEmailIds(convertListToString(toEmailList));
		noticeDeliveryHistory.setCcEmailIds(convertListToString(ccEmails));
		noticeDeliveryHistory.setBccEmailIds(convertListToString(bccEmails));
		noticeDeliveryHistory.setAttachment(attachmentIncluded ? "Y" : "N");
		noticeDeliveryHistory.setIsPasswordProtected(deliveryType == "EMAIL" ? isPasswordRequired : "N");
		noticeDeliveryHistory
				.setAttachmentPassword(isPasswordRequired != null && "Y".equals(isPasswordRequired) ? password : null);
		noticeDeliveryHistory.setStatus(isSuccess ? "SUCCESS" : "FAIL");
		noticeDeliveryHistory.setError(errorMessage);
		noticeDeliveryHistory.setSentTimeStamp(LocalDateTime.now());
		noticeDeliveryHistory.setSentUserRid(auditObject.getCreateUserId());

		noticeDeliveryHistory.setAttachmentName(fileName);
		noticeDeliveryHistory.setIsConsolidatedMail(isConsolidate);
		noticeDeliveryHistory.setEmailType(emailType);
		noticeDeliveryHistory.setEventHeaderRid(eventHeaderRid);

		CommonUtils.createAuditFields(noticeDeliveryHistory, auditObject);
		NoticeDeliveryHistory savedData = this.noticeDeliveryHistoryRepository
				.save(noticeDeliveryHistory.createNewInstance());

		log.info("Notice Delivery History : " + savedData.getNoticeDeliveryHistoryRid());
	}

	private static String replacePlaceholders(String template, Map<String, Object> dataMap) {
		for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
			String placeholder = "${" + entry.getKey() + "}";
			String value = entry.getValue() != null ? entry.getValue().toString() : "";
			template = template.replace(placeholder, value);
		}
		return template;
	}

//	private File passwordProtectPdf(File pdfFile, String password) throws IOException {
//		File encryptedFile = File.createTempFile("encrypted", ".pdf");
//		PdfReader reader = new PdfReader(pdfFile.getAbsolutePath());
//		PdfWriter writer = new PdfWriter(encryptedFile.getAbsolutePath(),
//				new WriterProperties().setStandardEncryption(password.getBytes(), password.getBytes(),
//						EncryptionConstants.ALLOW_PRINTING, EncryptionConstants.ENCRYPTION_AES_256));
//		PdfDocument pdfDoc = new PdfDocument(reader, writer);
//
//		pdfDoc.close();
//		return encryptedFile;
//	}

	private String convertListToString(List<String> stringList) {
		return String.join(", ", stringList);
	}

	public static List<String> extractEmails(String emailData) {
		if (emailData == null) {
			return new ArrayList<>();
		}
		List<String> emailList = new ArrayList<>();
		Pattern pattern = Pattern.compile("\\(([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})\\)");
		Matcher matcher = pattern.matcher(emailData);

		while (matcher.find()) {
			emailList.add(matcher.group(1));
		}
		return emailList;
	}

	public File passwordProtectPdf1(File pdfFile, String password) throws IOException {
		PDDocument document = PDDocument.load(pdfFile);
		File encryptedFile = File.createTempFile("encrypted", ".pdf");
		AccessPermission accessPermission = new AccessPermission();
		StandardProtectionPolicy protectionPolicy = new StandardProtectionPolicy(password, password, accessPermission);
		protectionPolicy.setEncryptionKeyLength(256);
		document.protect(protectionPolicy);
		document.save(encryptedFile);
		document.close();
		return encryptedFile;
	}

	public String determineEmailType(String isResend, String isForward) {
		if (isForward != null && "Y".equals(isForward)) {
			return "FORWARD";
		} else if (isResend != null && "Y".equals(isResend)) {
			return "RESEND";
		} else {
			return "NEW";
		}
	}

	public void faxDispatcher(NoticeHeader noticeHeader, File file, NoticeDetail noticeDetail, Audit auditObject,
			String isResend) {

		String faxIds = noticeHeader.getFaxIds();
		if (faxIds != null) {
			String[] faxArray = faxIds.split("\\^");
			for (String faxRecipient : faxArray) {
                log.info("FAX from DB : {}", faxRecipient);

				faxRecipient = faxRecipient.trim();

				int lastParIndex = faxRecipient.lastIndexOf("(");
				if (lastParIndex == -1) {
                    log.info("No parenthesis '(' in fax recipient [{}]", faxRecipient);
					continue;
				}
				String faxNumber = faxRecipient.substring(lastParIndex + 1, faxRecipient.length() - 1);
				String faxName = faxRecipient.substring(0, lastParIndex).trim();
                log.info("FAX number : {}", faxNumber);
                log.info("FAX name: {}", faxName);


//				String trim = fax.trim();
//				String[] parts = trim.split("\\(");
//				if (parts.length == 2) {
//					String key = parts[0].trim();
//					String value = parts[1].replace(")", "").trim();
//					log.info("FAX : " + value);
					try {

						if (file != null) {
							FaxRequest faxReq = new FaxRequest();
							faxReq.setRecipientName(faxName);
							faxReq.setRecipientFaxNumber(faxNumber);
							faxReq.setAttachments(Collections.singletonList(file.getName()));
							String faxResp = faxService.sendFax(faxReq);
							log.info("Fax attachments sent: {}", file.getName());
							log.info("Fax response: {}", faxResp);

							if (faxResp.toLowerCase().contains(faxConfig.getRespErrorKeyWord().toLowerCase())) {
								trackNoticeDelivery(noticeDetail.getNoticeDetailRid(), auditObject, new EmailTemplate(),
										List.of(faxNumber), new ArrayList<>(), new ArrayList<>(), false, true, faxResp,
										null, file.getName(), null, "Y".equals(isResend) ? "RESEND" : "NEW",
										noticeHeader.getEventHeaderRid(), "FAX");
							} else {
								trackNoticeDelivery(noticeDetail.getNoticeDetailRid(), auditObject, new EmailTemplate(),
										List.of(faxNumber), new ArrayList<>(), new ArrayList<>(), true, true, null, null,
										file.getName(), null, "Y".equals(isResend) ? "RESEND" : "NEW",
										noticeHeader.getEventHeaderRid(), "FAX");
							}
						} else {
							log.error("Fax not proceeding to next process as the File is null for Event Header RID: {}",
									noticeHeader.getEventHeaderRid());
							trackNoticeDelivery(noticeDetail.getNoticeDetailRid(), auditObject, new EmailTemplate(),
									List.of(faxNumber), new ArrayList<>(), new ArrayList<>(), false, false,
									"Attachment not found", null, null, null, "Y".equals(isResend) ? "RESEND" : "NEW",
									noticeHeader.getEventHeaderRid(), "FAX");
						}

					} catch (Exception e) {
						log.error("Error occur during Fax connection: {}", e.getMessage());
						trackNoticeDelivery(noticeDetail.getNoticeDetailRid(), auditObject, new EmailTemplate(),
								List.of(faxNumber), new ArrayList<>(), new ArrayList<>(), false, file != null,
								e.getMessage(), null, file != null ? file.getName() : null, null,
								"Y".equals(isResend) ? "RESEND" : "NEW", noticeHeader.getEventHeaderRid(), "FAX");
					}

//				} else {
//					log.error("Issue in extracting the fax id");
//					continue;
//				}

			}
		}

	}

}
