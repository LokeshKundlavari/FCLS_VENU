//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : NoticeHeaderServiceImpl					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18 June 2024            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.entity.EventOutput;
import com.finexcore.fcls.usc.data.entity.EventStepHistory;
import com.finexcore.fcls.usc.data.entity.Loans;
import com.finexcore.fcls.usc.data.entity.NoticeDeliveryHistory;
import com.finexcore.fcls.usc.data.entity.NoticeDetail;
import com.finexcore.fcls.usc.data.entity.NoticeHeader;
import com.finexcore.fcls.usc.data.entity.NoticeTemplate;
import com.finexcore.fcls.usc.data.entity.StepOutputCategory;
import com.finexcore.fcls.usc.data.entity.StepOutputType;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.EventStatusDTO;
import com.finexcore.fcls.usc.data.model.LiqBorrowerDTO;
import com.finexcore.fcls.usc.data.model.LiqLoanGeneralDTO;
import com.finexcore.fcls.usc.data.model.LiqPartyContactNoticeMethods;
import com.finexcore.fcls.usc.data.model.LiqPartyContacts;
import com.finexcore.fcls.usc.data.model.LoanSubModuleDashBoardDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.NoticeComparisionDTO;
import com.finexcore.fcls.usc.data.model.NoticeCreateDTO;
import com.finexcore.fcls.usc.data.model.NoticeInquireDTO;
import com.finexcore.fcls.usc.data.model.NoticeStatusDTO;
import com.finexcore.fcls.usc.data.model.PreAdviceQueueDataDTO;
import com.finexcore.fcls.usc.data.model.PreAdviceQueueStatisticsDTO;
import com.finexcore.fcls.usc.data.model.PreAdviceQueueViewDTO;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.TemplateChangesTrackDTO;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventOutputRepository;
import com.finexcore.fcls.usc.repository.EventStepHistoryRepository;
import com.finexcore.fcls.usc.repository.EventStepsRepository;
import com.finexcore.fcls.usc.repository.LoanRepository;
import com.finexcore.fcls.usc.repository.NoticeDeliveryHistoryRepository;
import com.finexcore.fcls.usc.repository.NoticeDetailRepository;
import com.finexcore.fcls.usc.repository.NoticeHeaderRepository;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.repository.PreAdviceQueueRepository;
import com.finexcore.fcls.usc.repository.StepOutputCategoryRepository;
import com.finexcore.fcls.usc.repository.StepOutputTypeRepository;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.repository.WorkflowStepsRepository;
import com.finexcore.fcls.usc.service.EmailTemplateService;
import com.finexcore.fcls.usc.service.FieldCodeService;
import com.finexcore.fcls.usc.service.LoanIqService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.service.NoticeHeaderService;
import com.finexcore.fcls.usc.service.NoticePasswordService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;
import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Chunk;
import com.github.difflib.patch.DeltaType;
import com.github.difflib.patch.Patch;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoticeHeaderServiceImpl implements NoticeHeaderService {

	private final CommonUtils commonUtils;
	private final MsgConfigService msgService;
	private final EventHeaderRepository eventHeaderRepository;
	private final EventStepHistoryRepository eventStepHistoryRepository;
	private final NoticeHeaderRepository noticeHeaderRepository;
	private final NoticeDetailRepository noticeDetailRepository;
	private final EventOutputRepository eventOutputRepository;
	private final StepOutputCategoryRepository stepOutputCategoryRepository;

	private final NoticeTemplateRepository noticeTemplateRepository;
	private final StepOutputTypeRepository stepOutputTypeRepository;
	private final NoticeDeliveryHistoryRepository noticeDeliveryHistoryRepository;
	private final UsersRepository usersRepository;
	private final LoanRepository loanRepository;
	private final WorkflowStepsRepository workflowStepsRepository;
	private final EventStepsRepository eventStepsRepository;

	private final NoticePasswordService noticePasswordService;
	private final EmailTemplateService emailTemplateService;
	private final LoanIqService loanIqService;
	private final FieldCodeService fieldCodeService;
	private final PreAdviceQueueRepository preAdviceQueueRepository;

	private final Path fileStorageLocation;
	

	@Value("${send.consolidated.mails}")
	private String consolidatedMailIndicator;


	@Override
	public Response checkPreAdiveEligibility(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("PREADVELGY")
				.activityName("Check Pre-Advice Eligibility")
				.activityDescription(
						"This api is used to check whether the business object is eligible for pre-advice event")
				.build(), auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventRid = (String) map.get("eventRid");
		String businessObjectRid = (String) map.get("businessObjectRid");

		log.info("Event RID: {}, Business Object RID: {}", eventRid, businessObjectRid);

		Map<String, String> result = new HashMap<>();
		result.put("eligibleForPreAdvice", "Y");
		result.put("unSubmittedEventExists", "N");
		result.put("submittedEventExists", "N");

		EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		if (eventHeader != null) {
			List<EventStepHistory> eventStepHistory = this.eventStepHistoryRepository
					.findByEventHeaderRid(eventHeader.getRidEventHeader());
			if (!eventStepHistory.isEmpty()) {
				result.put("eligibleForPreAdvice", "N");
				result.put("unSubmittedEventExists", "N");
				result.put("submittedEventExists", "Y");
				log.info("Already submitted event exists");
				return CommonUtils.successResponseMap("Already submitted event exists", result);
			} else {
				result.put("eligibleForPreAdvice", "N");
				result.put("unSubmittedEventExists", "Y");
				result.put("submittedEventExists", "N");
				log.info("Already Unsubmitted event exists");
				return CommonUtils.successResponseMap("Already Unsubmitted event exists", result);
			}
		}
		log.info("Eligible for pre-advice event");
		return CommonUtils.successResponseMap("Eligible for pre-advice event", result);
	}

	@Override
	public Response createPreAdvice(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("CREPREADV")
						.activityName("Create Pre-Advice Event")
						.activityDescription("This api is used to create pre-advice event").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String moduleRid = (String) map.get("moduleRid");
		String subModuleRid = (String) map.get("subModuleRid");
		String eventRid = (String) map.get("eventRid");
		String workflowStepRid = (String) map.get("workflowStepRid");
		String businessObjectRid = (String) map.get("businessObjectRid");
		String isSave = (String) map.get("isSave");

		Object noticeContent = map.get(Constants.DATA_ENTITY);

		log.info(
				"Module RID: {}, Submodule RID: {}, Event RID: {}, Workflow Step RID: {}, Business Object RID: {}, Is Save: {}",
				moduleRid, subModuleRid, eventRid, workflowStepRid, businessObjectRid, isSave);
		log.info("Content: {}", noticeContent);
		log.info("Clicked on {} for new pre-advice event", "Y".equals(isSave) ? "save" : "submit");

		EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		if (eventHeader == null) {
			EventHeader eventHeaderObj = new EventHeader();
			eventHeaderObj.setRidModule(moduleRid);
			eventHeaderObj.setRidSubModule(subModuleRid);
			eventHeaderObj.setRidEvent(eventRid);
			eventHeaderObj.setEventCode("CRE");
			eventHeaderObj.setBusinessObjectRid(businessObjectRid);
			eventHeaderObj.setIsSubmit("N".equals(isSave) ? "Y" : "N");

			List<EventHeader> eventHeaderList = this.eventHeaderRepository.findByRidEventAndBusinessObjectRid(eventRid,
					businessObjectRid);

			int defaultSeqNo = 0;
			int maxSeqNo = eventHeaderList.stream().map(EventHeader::getSeqNo).max(Integer::compareTo)
					.orElse(defaultSeqNo) + 1;

			eventHeaderObj.setSeqNo(maxSeqNo);
			eventHeaderObj.setStatus("PEND");
			CommonUtils.createAuditFields(eventHeaderObj, auditObject);
			eventHeader = eventHeaderRepository.save(eventHeaderObj.createNewInstance());
			log.info("Event header created : " + eventHeader.getRidEventHeader());

		}

		if ("N".equals(eventHeader.getIsSubmit())) {
			if ("N".equals(isSave)) {
				eventHeader.setIsSubmit("Y");
				this.eventHeaderRepository.save(eventHeader);

			}

		}

		List<EventStepHistory> eventStepHistory = this.eventStepHistoryRepository
				.findByEventHeaderRid(eventHeader.getRidEventHeader());

		log.info("Event step history count : " + eventStepHistory.size());

		boolean newSubmission = false;
//		if (eventStepHistory.isEmpty()) {
//			NoticeHeader noticeHeader = this.noticeHeaderRepository
//					.findByEventHeaderRid(eventHeader.getRidEventHeader());
//			if (noticeHeader != null) {
//				List<NoticeDetail> noticeDetails = this.noticeDetailRepository
//						.findByNoticeHeaderRid(noticeHeader.getNoticeHeaderRid());
//				this.noticeDetailRepository.deleteAll(noticeDetails);
//				this.noticeHeaderRepository.delete(noticeHeader);
//			}
//			List<EventOutput> eventOutputs = this.eventOutputRepository
//					.findByEventHeaderRid(eventHeader.getRidEventHeader());
//			this.eventOutputRepository.deleteAll(eventOutputs);
//			newSubmission = true;
//
//		}
		NoticeHeader noticeHeader = this.noticeHeaderRepository.findByEventHeaderRid(eventHeader.getRidEventHeader());
		if (noticeHeader == null) {
			newSubmission = true;
		}
 
		log.info(!newSubmission ? "User trying to re-submit the event after the rejection"
				: "No previous event history found; proceeding with new submission");

		if (noticeContent instanceof List<?>) {
			for (Object noticeObject : (List<?>) noticeContent) {

				NoticeCreateDTO notice = CommonUtils.extractObject(noticeObject, NoticeCreateDTO.class);

				if (newSubmission) {
					NoticeHeader noticeHeaderObj = new NoticeHeader();
					noticeHeaderObj.setNoticeTemplateRid(notice.getNoticeTemplateRid());
					noticeHeaderObj.setEventHeaderRid(eventHeader.getRidEventHeader());
					noticeHeaderObj.setWorkflowStepRid(workflowStepRid);
					noticeHeaderObj.setStatus("DRAFT");
					noticeHeaderObj.setToEmailIds(notice.getToEmails());
					noticeHeaderObj.setCcEmailIds(notice.getCcEmails());
					noticeHeaderObj.setBccEmailIds(notice.getBccEmails());
					noticeHeaderObj.setFaxIds(notice.getFaxDetails());
					String loanRids = "";
					String maturingFacilityLoanRids = notice.getMaturingFacilityLoanRids();
					if (!CommonUtils.checkIfEmpty(maturingFacilityLoanRids)) {
						String[] loanLegacyRids = maturingFacilityLoanRids.split(",");
						List<String> loanRidList = new ArrayList<>();

						for (String loanLegacyRid : loanLegacyRids) {
							Loans loan = this.loanRepository.findByLegacyRid(loanLegacyRid);
							if (loan != null) {
								loanRidList.add(loan.getLoanRid());
							}
						}
						loanRidList.remove(businessObjectRid);
						loanRids = String.join(",", loanRidList);
					}

					noticeHeaderObj.setMaturityFacilityLoanRids(loanRids);

					CommonUtils.createAuditFields(noticeHeaderObj, auditObject);
					NoticeHeader savedNoticeHeader = this.noticeHeaderRepository
							.save(noticeHeaderObj.createNewInstance());
					log.info("Created new notice header : " + savedNoticeHeader.getNoticeHeaderRid());
					boolean changeExists = false;
					String className = "delete-icon";
					String className1 = "add-row";
					String modifiedHtml = null;
					String baseHtml = null;
					if (notice.getBaseNoticeHtml() != null) {

						baseHtml = removeDivByClassName(notice.getBaseNoticeHtml(), className);
						baseHtml = removeDivByClassName(baseHtml, className1);
						baseHtml = pickTempTest3(baseHtml);
						baseHtml = pickTempBodyDiv(baseHtml);
						baseHtml = addSpacesAroundTags(baseHtml);

						if (notice.getChangedNoticeHtml() != null) {
							modifiedHtml = processTags(notice.getChangedNoticeHtml());
							modifiedHtml = removeDivByClassName(modifiedHtml, className);
							modifiedHtml = removeDivByClassName(modifiedHtml, className1);
							modifiedHtml = pickTempTest3(modifiedHtml);
							modifiedHtml = pickTempBodyDiv(modifiedHtml);
							modifiedHtml = addSpacesAroundTags(modifiedHtml);

							List<TemplateChangesTrackDTO> changedData = extractChanges(baseHtml, modifiedHtml);
							if (!changedData.isEmpty()) {
								changeExists = true;
								log.info("There are changes with respect to base template");
							}
						}
						createNotiecDetailRecord(savedNoticeHeader.getNoticeHeaderRid(), baseHtml, "V1", "Y", "N",
								changeExists ? "N" : "Y", auditObject);
						if (changeExists) {
							createNotiecDetailRecord(savedNoticeHeader.getNoticeHeaderRid(), modifiedHtml, "V2", "N",
									"N", "Y", auditObject);
						}

						StepOutputCategory outputCategory = this.stepOutputCategoryRepository
								.findByOutputCategoryCode("ADV");
						if (outputCategory != null) {
							EventOutput eventHeaderOutput = new EventOutput();
							eventHeaderOutput.setEventHeaderRid(eventHeader.getRidEventHeader());
							eventHeaderOutput.setOutputCategoryRid(outputCategory.getStepOutputCategoryRid());
							eventHeaderOutput.setOutputRid(savedNoticeHeader.getNoticeHeaderRid());
							eventHeaderOutput.setWorkflowStepRid(workflowStepRid);
							eventHeaderOutput.setIsWaivedOutput(notice.getIsWaivedOutput());
							eventHeaderOutput.setIsCarryForward(notice.getIsCarryForward());
							CommonUtils.createAuditFields(eventHeaderOutput, auditObject);
							EventOutput savedData = this.eventOutputRepository
									.save(eventHeaderOutput.createNewInstance());
							log.info("Created event output : " + savedData.getEventOutputRid());
						}

						if ("N".equals(isSave)) {
							generateOutputForNotCarryForwardedSteps(eventHeader.getRidEventHeader(), auditObject);
						}

					}

				} else {
					String modifiedHtml = null;

					if (notice.getChangedNoticeRid() != null && notice.getChangedNoticeHtml() != null) {
						NoticeDetail existingNoticeDetail = this.noticeDetailRepository
								.findById(notice.getChangedNoticeRid()).orElseThrow(() -> new CustomException("ERROR",
										"No Resource Found Exception", "MSG000", "Invalid Notice Detail RID"));
						if (existingNoticeDetail != null) {
							modifiedHtml = processTags(notice.getChangedNoticeHtml());
							modifiedHtml = pickTempTest3(modifiedHtml);
							modifiedHtml = addSpacesAroundTags(modifiedHtml);

							List<TemplateChangesTrackDTO> changedData = extractChanges(
									existingNoticeDetail.getNoticeHtml(), modifiedHtml);
							if (changedData.isEmpty()) {
								log.info(
										"No changes made to the notice , selected existing version as the current version");
								inactivateExistingFinalVersionNotice(existingNoticeDetail.getNoticeHeaderRid(),
										auditObject);
								existingNoticeDetail.setIsFinalVersion("Y");
								CommonUtils.moveCreateFieldsToUpdate(existingNoticeDetail, auditObject);
								this.noticeDetailRepository.save(existingNoticeDetail);
							} else {
								NoticeDetail highestVersionNoticeDetail = getHighestVersionNoticeDetailOfNoticeHeader(
										existingNoticeDetail.getNoticeHeaderRid());
								String nextVersion = getNextVersion(highestVersionNoticeDetail.getNoticeVersion());
								inactivateExistingFinalVersionNotice(existingNoticeDetail.getNoticeHeaderRid(),
										auditObject);
								createNotiecDetailRecord(existingNoticeDetail.getNoticeHeaderRid(), modifiedHtml,
										nextVersion, "N", "N", "Y", auditObject);
								log.info("Changes made to the notice . Creating the new version");
								log.info("New Version : " + nextVersion);
							}
						}

					}

					NoticeHeader noticeHeaderFetched = this.noticeHeaderRepository
							.findByEventHeaderRidAndNoticeTemplateRid(eventHeader.getRidEventHeader(),
									notice.getNoticeTemplateRid());

					if (noticeHeaderFetched != null) {
						EventOutput existingEventHeaderOutput = this.eventOutputRepository
								.findByOutputCategoryRid(noticeHeaderFetched.getNoticeHeaderRid());
						if (existingEventHeaderOutput != null && notice.getIsWaivedOutput() != null) {
							boolean equals = existingEventHeaderOutput.getIsWaivedOutput()
									.equals(notice.getIsWaivedOutput());
							if (!equals) {
								log.info("Updating the waived output status of : "
										+ existingEventHeaderOutput.getOutputRid() + " to : "
										+ notice.getIsWaivedOutput());
								existingEventHeaderOutput.setIsWaivedOutput(notice.getIsWaivedOutput());
								CommonUtils.moveCreateFieldsToUpdate(existingEventHeaderOutput, auditObject);
								this.eventOutputRepository.save(existingEventHeaderOutput);
							}

						}
					}

					if (!notice.getCcEmails().equals(noticeHeaderFetched.getCcEmailIds())) {
						noticeHeaderFetched.setCcEmailIds(notice.getCcEmails());
					}
					if (!notice.getToEmails().equals(noticeHeaderFetched.getToEmailIds())) {
						noticeHeaderFetched.setToEmailIds(notice.getToEmails());
					}
					if (!notice.getBccEmails().equals(noticeHeaderFetched.getBccEmailIds())) {
						noticeHeaderFetched.setBccEmailIds(notice.getBccEmails());
					}
					if (!notice.getFaxDetails().equals(noticeHeaderFetched.getFaxIds())) {
						noticeHeaderFetched.setFaxIds(notice.getFaxDetails());
					}
					CommonUtils.moveCreateFieldsToUpdate(noticeHeaderFetched, auditObject);
					this.noticeHeaderRepository.save(noticeHeaderFetched);

				}

			}

			log.info(!newSubmission ? "Pre-Advice Changed Successfully" : "Pre-Advice Created Successfully");
			return CommonUtils.successResponse(
					!newSubmission ? "Pre-Advice Changed Successfully" : "Pre-Advice Created Successfully", null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			log.error("Failed to process the input request");
			throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
					msgConfig.getDesc());
		}

	}

	private void createClone(NoticeHeader noticeHeader, EventHeader eventHeader) {
		String[] fetchedLoanRids = noticeHeader.getMaturityFacilityLoanRids().split(",");

		for (String loanRid : fetchedLoanRids) {
			if (!isEventHeaderPending(eventHeader, loanRid)) {
				EventHeader newlyCreatedEventHeader = createAndSaveEventHeader(eventHeader, loanRid);
				NoticeHeader newlyCreatedNoticeHeader = createAndSaveNoticeHeader(noticeHeader,eventHeader,
						newlyCreatedEventHeader);
				cloneAndSaveNoticeDetails(noticeHeader, newlyCreatedNoticeHeader);
				cloneAndSaveEventOutputs(eventHeader, newlyCreatedEventHeader, newlyCreatedNoticeHeader);
				cloneAndSaveNoticeDeliveryHistories(eventHeader, newlyCreatedEventHeader,newlyCreatedNoticeHeader);
				cloneAndSaveEventStepHistories(eventHeader, newlyCreatedEventHeader);
			}
		}
	}

	private void updateClone(NoticeHeader noticeHeaderFetched, EventHeader eventHeader) {
		String[] fetchedLoanRids = noticeHeaderFetched.getMaturityFacilityLoanRids().split(",");

		for (String loanRid : fetchedLoanRids) {
			EventHeader fetchedEventHeader = fetchActiveEventHeaderForBusinessObject(eventHeader.getRidEvent(),
					loanRid);
			if (fetchedEventHeader != null) {
				NoticeHeader fetchedNoticeHeader = this.noticeHeaderRepository
						.findByEventHeaderRid(fetchedEventHeader.getRidEventHeader());
				if (fetchedNoticeHeader != null) {
					NoticeHeader latestNoticeHeader = CommonUtils.mergeObjectsExcludingField(fetchedNoticeHeader,
							noticeHeaderFetched, "noticeHeaderRid", "eventHeaderRid", "maturityFacilityLoanRids");
					NoticeHeader updatedNoticeHeader = this.noticeHeaderRepository.save(latestNoticeHeader);
					cloneAndSaveNoticeDetails(noticeHeaderFetched, updatedNoticeHeader);
					cloneAndSaveEventOutputs(eventHeader, fetchedEventHeader, updatedNoticeHeader);
					cloneAndSaveEventStepHistories(eventHeader, fetchedEventHeader);
					cloneAndSaveNoticeDeliveryHistories(eventHeader, fetchedEventHeader,updatedNoticeHeader);
				}

			}

		}
	}

	private boolean isEventHeaderPending(EventHeader eventHeader, String loanRid) {
		EventHeader eventHeaderCheck = this.eventHeaderRepository
				.findByRidEventAndBusinessObjectRidAndStatus(eventHeader.getRidEvent(), loanRid, "PEND");
		return eventHeaderCheck != null;
	}

	private EventHeader createAndSaveEventHeader(EventHeader eventHeader, String loanRid) {
		EventHeader eventHeaderNewObj = eventHeader.createNewInstance();
		eventHeaderNewObj.setBusinessObjectRid(loanRid);

		List<EventHeader> eventHeaderList = this.eventHeaderRepository
				.findByRidEventAndBusinessObjectRid(eventHeader.getRidEvent(), loanRid);

		int defaultSeqNo = 0;
		int maxSeqNo = eventHeaderList.stream().map(EventHeader::getSeqNo).max(Integer::compareTo).orElse(defaultSeqNo)
				+ 1;
		eventHeaderNewObj.setSeqNo(maxSeqNo);
		eventHeaderNewObj.setCreateTimeStamp(eventHeader.getCreateTimeStamp());	
		return this.eventHeaderRepository.save(eventHeaderNewObj);
	}

	private NoticeHeader createAndSaveNoticeHeader(NoticeHeader noticeHeader, EventHeader eventHeader,EventHeader newlyCreatedEventHeader) {
		NoticeHeader noticeHeaderNewObj = noticeHeader.createNewInstance();
		noticeHeaderNewObj.setEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
		String modifiedLoanRids = modifyCommaSeparatedString(noticeHeader.getMaturityFacilityLoanRids(), newlyCreatedEventHeader.getBusinessObjectRid(),eventHeader.getBusinessObjectRid());
		noticeHeaderNewObj.setMaturityFacilityLoanRids(modifiedLoanRids);
		noticeHeaderNewObj.setCreateTimestamp(noticeHeader.getCreateTimestamp());
		return this.noticeHeaderRepository.save(noticeHeaderNewObj);
	}

	private void cloneAndSaveNoticeDetails(NoticeHeader noticeHeader, NoticeHeader newlyCreatedNoticeHeader) {
		List<NoticeDetail> noticeDetailsFetched = this.noticeDetailRepository
				.findByNoticeHeaderRid(noticeHeader.getNoticeHeaderRid());

		List<NoticeDetail> notices = this.noticeDetailRepository
				.findByNoticeHeaderRid(newlyCreatedNoticeHeader.getNoticeHeaderRid());
		this.noticeDetailRepository.deleteAll(notices);

		for (NoticeDetail noticeDetail : noticeDetailsFetched) {
			NoticeDetail noticeDetailNewObj = noticeDetail.createNewInstance();
			noticeDetailNewObj.setNoticeHeaderRid(newlyCreatedNoticeHeader.getNoticeHeaderRid());
			noticeDetailNewObj.setCreateTimestamp(noticeDetail.getCreateTimestamp());	
			this.noticeDetailRepository.save(noticeDetailNewObj);
		}
	}

	private void cloneAndSaveEventOutputs(EventHeader eventHeader, EventHeader newlyCreatedEventHeader,
			NoticeHeader newlyCreatedNoticeHeader) {
		List<EventOutput> eventOutputs = this.eventOutputRepository
				.findByEventHeaderRid(eventHeader.getRidEventHeader());

		List<EventOutput> outputs = this.eventOutputRepository
				.findByEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
		this.eventOutputRepository.deleteAll(outputs);

		for (EventOutput eventOutput : eventOutputs) {
			EventOutput eventOutputNewObj = eventOutput.createNewInstance();
			eventOutputNewObj.setEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
			eventOutputNewObj.setOutputRid(newlyCreatedNoticeHeader.getNoticeHeaderRid());
			eventOutputNewObj.setCreateTimestamp(eventOutput.getCreateTimestamp());	
			this.eventOutputRepository.save(eventOutputNewObj);
		}
	}

	private void cloneAndSaveNoticeDeliveryHistories(EventHeader eventHeader, EventHeader newlyCreatedEventHeader,NoticeHeader updatedNoticeHeader) {
		List<NoticeDeliveryHistory> noticeDeliveries = this.noticeDeliveryHistoryRepository
				.findByEventHeaderRid(eventHeader.getRidEventHeader());
 
		List<NoticeDeliveryHistory> fetchedData = this.noticeDeliveryHistoryRepository
				.findByEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
		if (!fetchedData.isEmpty()) {
			this.noticeDeliveryHistoryRepository.deleteAll(fetchedData);
		}
		
		NoticeDetail finalNoticeDetail = this.noticeDetailRepository.findByNoticeHeaderRidAndIsFinalVersion(updatedNoticeHeader.getNoticeHeaderRid(), "Y");		
		for (NoticeDeliveryHistory noticeDeliveryHistory : noticeDeliveries) {
			NoticeDeliveryHistory newNoticeDeliveryHistory = noticeDeliveryHistory.createNewInstance();
			newNoticeDeliveryHistory.setEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
			newNoticeDeliveryHistory.setNoticeDetailRid(finalNoticeDetail.getNoticeDetailRid());
			newNoticeDeliveryHistory.setCreateTimestamp(noticeDeliveryHistory.getCreateTimestamp());	
			this.noticeDeliveryHistoryRepository.save(newNoticeDeliveryHistory);
 
		}
 
	}

	private void cloneAndSaveEventStepHistories(EventHeader eventHeader, EventHeader newlyCreatedEventHeader) {
		List<EventStepHistory> eventSteps = this.eventStepHistoryRepository
				.findByEventHeaderRid(eventHeader.getRidEventHeader());

		List<EventStepHistory> steps = this.eventStepHistoryRepository
				.findByEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
		this.eventStepHistoryRepository.deleteAll(steps);

		for (EventStepHistory eventStepHistoryObj : eventSteps) {
			EventStepHistory eventStepHistoryNewObj = eventStepHistoryObj.createNewInstance();
			eventStepHistoryNewObj.setEventHeaderRid(newlyCreatedEventHeader.getRidEventHeader());
			eventStepHistoryNewObj.setCreateTimeStamp(eventStepHistoryObj.getCreateTimeStamp());
			this.eventStepHistoryRepository.save(eventStepHistoryNewObj);
		}
	}
	
	private String modifyCommaSeparatedString(String input, String removalValue, String additionalValue) {
		Set<String> values = Arrays.stream(input.split(",")).map(String::trim).collect(Collectors.toSet());
		values.remove(removalValue);
		values.add(additionalValue);
		return String.join(",", values);
	}

	private String removeTags(String word) {
		if (word == null) {
			return null;
		}
		word = word.replace("&gt;", ">");

		word = word.replace("&lt;", "<");

		word = word.replace("&amp;", "&");

		return word.replaceAll("<[^>]*>", "");
	}

	private String processTags(String input) {
		String[] tags = { "td" };
		for (String tag : tags) {
			input = processTag(input, tag);
		}
		return input;
	}

	private String processTag(String input, String tag) {
		Pattern pattern = Pattern.compile("(<" + tag + ".*?>)(.*?)(</" + tag + ">)");
		Matcher matcher = pattern.matcher(input);
		StringBuffer result = new StringBuffer();

		while (matcher.find()) {
			String content = matcher.group(2).replaceAll("&nbsp;", " ").trim();

			if (!content.startsWith(" ")) {
				content = " " + content;
			}
			if (!content.endsWith(" ")) {
				content = content + " ";
			}
			if (content.trim().isEmpty()) {
				content = " ";
			}

			matcher.appendReplacement(result, matcher.group(1) + Matcher.quoteReplacement(content) + matcher.group(3));
		}
		matcher.appendTail(result);

		return result.toString();
	}

	private NoticeDetail createNotiecDetailRecord(String noticeHeaderRid, String html, String versionNumber,
			String isBaseVersion, String isWaivedVersion, String isFinalVersion, Audit audit) {
		NoticeDetail noticeDetailObj = new NoticeDetail();
		noticeDetailObj.setNoticeHeaderRid(noticeHeaderRid);
		noticeDetailObj.setNoticeHtml(html);
		noticeDetailObj.setNoticeVersion(versionNumber);
		noticeDetailObj.setIsBaseVersion(isBaseVersion);
		noticeDetailObj.setIsWaivedVersion(isWaivedVersion);
		noticeDetailObj.setIsFinalVersion(isFinalVersion);
		CommonUtils.createAuditFields(noticeDetailObj, audit);
		NoticeDetail savedData = this.noticeDetailRepository.save(noticeDetailObj.createNewInstance());
		log.info("Created new notice detail : " + savedData.getNoticeDetailRid() + " of version : "
				+ savedData.getNoticeVersion());
		return savedData;
	}

	private List<TemplateChangesTrackDTO> extractChanges(String baseTemplate, String changedTemplate) {

		List<TemplateChangesTrackDTO> result = new ArrayList<>();
		if (baseTemplate == null || changedTemplate == null) {
			log.info("No content to compare");
			return result;
		}

		baseTemplate = pickTempBodyDiv(baseTemplate);
		changedTemplate = pickTempBodyDiv(changedTemplate);

		List<String> originalWords = Arrays.asList(baseTemplate.split("\\s+"));
		List<String> revisedWords = Arrays.asList(changedTemplate.split("\\s+"));

		Patch<String> patch = DiffUtils.diff(originalWords, revisedWords);

		for (AbstractDelta<String> delta : patch.getDeltas()) {
			Chunk<String> originalChunk = delta.getSource();
			Chunk<String> revisedChunk = delta.getTarget();

			switch (delta.getType()) {
			case CHANGE:
				result.add(TemplateChangesTrackDTO.builder().operationType("UPDATED")
						.oldValue(String.join(" ", originalChunk.getLines()))
						.newValue(String.join(" ", revisedChunk.getLines())).changedBy(null).changedTimeStamp(null)
						.build());
				break;
			case DELETE:
				result.add(TemplateChangesTrackDTO.builder().operationType("DELETED")
						.oldValue(String.join(" ", originalChunk.getLines())).newValue(null).changedBy(null)
						.changedTimeStamp(null).build());
				break;
			case INSERT:
				result.add(TemplateChangesTrackDTO.builder().operationType("INSERTED").oldValue(null)
						.newValue(String.join(" ", revisedChunk.getLines())).changedBy(null).changedTimeStamp(null)
						.build());
				break;
			}
		}
		for (TemplateChangesTrackDTO change : result) {
			String removeTags = removeTags(change.getOldValue());
			change.setOldValue(removeTags);

			String removeTags2 = removeTags(change.getNewValue());
			change.setNewValue(removeTags2);

			if (change.getNewValue() != null && change.getNewValue().contains("table-row")) {
				change.setNewValue("ADDED-NEW-ROW");
			}
		}
		log.info("Changes : " + result);
		return result;

	}

	private List<TemplateChangesTrackDTO> getPreviousVersionChanges(String noticeDetailRid) {
		NoticeDetail noticeDetail = this.noticeDetailRepository.findById(noticeDetailRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Detail RID"));

		String baseTemplate = noticeDetail.getNoticeHtml();
		String changedTemplate = null;

		String noticeVersion = noticeDetail.getNoticeVersion();
		if (noticeVersion.equals("V1")) {
			log.info("No previous version as the V1 is the only version");
			return new ArrayList<>();
		}
		String previousVersion = getPreviousVersion(noticeVersion);
		log.info("Previous Version : " + previousVersion);

		List<NoticeDetail> noticeDetails = this.noticeDetailRepository
				.findByNoticeHeaderRid(noticeDetail.getNoticeHeaderRid());
		if (!noticeDetails.isEmpty()) {
			NoticeDetail previousVersionNoticeDetail = noticeDetails.stream()
					.filter(each -> each.getNoticeVersion().equals(previousVersion)).findFirst().get();
			if (previousVersionNoticeDetail != null) {
				changedTemplate = previousVersionNoticeDetail.getNoticeHtml();
			}

		}

		if (baseTemplate != null && changedTemplate != null) {
			List<TemplateChangesTrackDTO> changes = extractChanges(changedTemplate, baseTemplate);
			for (TemplateChangesTrackDTO templateChangesTrackDTO : changes) {
				templateChangesTrackDTO.setChangedBy(prepareUserName(noticeDetail.getCreateUserId()));
				templateChangesTrackDTO.setChangedTimeStamp(noticeDetail.getCreateTimestamp());
			}
			return changes;
		}

		return new ArrayList<>();
	}

	private String getPreviousVersionChangeHighlightJSX(String noticeDetailRid) {
		NoticeDetail noticeDetail = this.noticeDetailRepository.findById(noticeDetailRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Detail RID"));

		String baseTemplate = noticeDetail.getNoticeHtml();
		String changedTemplate = null;

		String noticeVersion = noticeDetail.getNoticeVersion();
		if (noticeVersion.equals("V1") && baseTemplate != null) {
			return baseTemplate;
		}
		String previousVersion = getPreviousVersion(noticeVersion);

		List<NoticeDetail> noticeDetails = this.noticeDetailRepository
				.findByNoticeHeaderRid(noticeDetail.getNoticeHeaderRid());
		if (!noticeDetails.isEmpty()) {
			NoticeDetail previousVersionNoticeDetail = noticeDetails.stream()
					.filter(each -> each.getNoticeVersion().equals(previousVersion)).findFirst().get();
			if (previousVersionNoticeDetail != null) {
				changedTemplate = previousVersionNoticeDetail.getNoticeHtml();
			}

		}

		if (baseTemplate != null && changedTemplate != null) {
			return highlightChanges(changedTemplate, baseTemplate);
		}

		return baseTemplate;
	}

	private String highlightChanges(String oldContent, String newContent) {
		if (oldContent == null || newContent == null) {
			log.info("No content to compare");
			return "No content to compare.";
		}

		oldContent = pickTempBodyDiv(oldContent);
		newContent = pickTempBodyDiv(newContent);

		List<String> originalWords = Arrays.asList(oldContent.split("\\s+"));
		List<String> revisedWords = Arrays.asList(newContent.split("\\s+"));

		Patch<String> patch = DiffUtils.diff(originalWords, revisedWords);

		StringBuilder result = new StringBuilder();
		int lastOriginalIndex = 0;
		int lastRevisedIndex = 0;

		for (AbstractDelta<String> delta : patch.getDeltas()) {
			Chunk<String> originalChunk = delta.getSource();
			Chunk<String> revisedChunk = delta.getTarget();

			result.append(String.join(" ", originalWords.subList(lastOriginalIndex, originalChunk.getPosition())))
					.append(" ");

			if (delta.getType() == DeltaType.CHANGE || delta.getType() == DeltaType.DELETE) {
				result.append(" <span class='deleted'>").append(String.join(" ", originalChunk.getLines()))
						.append("</span> ");
			}

			if (delta.getType() == DeltaType.CHANGE || delta.getType() == DeltaType.INSERT) {
				result.append("<span class='inserted'>").append(String.join(" ", revisedChunk.getLines()))
						.append("</span> ");
			}

			lastOriginalIndex = originalChunk.getPosition() + originalChunk.size();
			lastRevisedIndex = revisedChunk.getPosition() + revisedChunk.size();
		}

		result.append(String.join(" ", originalWords.subList(lastOriginalIndex, originalWords.size())));

		String htmlContent = result.toString();

		htmlContent = htmlContent.replaceAll("<tr <span class='inserted'>", "<span class='inserted'><tr ");
		htmlContent = htmlContent.replaceAll("<tr</span>", "</span> <tr ");
		return htmlContent;
	}

	private String pickTempBodyDiv(String html) {
		Document document = Jsoup.parseBodyFragment(html);
		Elements tempBodyDivs = document.getElementsByClass("tempBody");

		if (!tempBodyDivs.isEmpty()) {
			Element tempBodyDiv = tempBodyDivs.first();
			return tempBodyDiv.html();
		} else {
			return html;
		}
	}

	private String pickTempTest3(String html1) {

		String html = html1;

		String[] classes = { "test1", "test2", "test3", "test4" };
		for (String className : classes) {
			Document document = Jsoup.parseBodyFragment(html);
			Elements tempBodyDivs = document.getElementsByClass(className);

			if (!tempBodyDivs.isEmpty()) {
				Element tempBodyDiv = tempBodyDivs.last();
				html = tempBodyDiv.html();
			}

		}
		return html;

	}

//	private String pickTempTest3(String html) {
//		Document document = Jsoup.parseBodyFragment(html);
//		Elements tempBodyDivs = document.getElementsByClass("test3");
//
//		if (!tempBodyDivs.isEmpty()) {
//			Element tempBodyDiv = tempBodyDivs.first();
//			return tempBodyDiv.html();
//		} else {
//			return html;
//		}
//	}

	private void generateOutputForNotCarryForwardedSteps(String eventHeaderRid, Audit auditObject) {

		StepOutputCategory outputCategory = this.stepOutputCategoryRepository.findByOutputCategoryCode("ADV");
		if (outputCategory != null) {
			List<EventOutput> eventOutputs = this.eventOutputRepository.findByEventHeaderRidAndOutputCategoryRid(
					eventHeaderRid, outputCategory.getStepOutputCategoryRid());

			List<EventOutput> filteredData = eventOutputs.stream()
					.filter(each -> each.getIsWaivedOutput().equals("N") && each.getIsCarryForward().equals("N"))
					.collect(Collectors.toList());
			log.info("Notices that can be dispatched in the input step : " + filteredData.size());

			noticeGenerator(eventHeaderRid, filteredData, auditObject, "N", null, "N");
			log.info("Dispatching the output in the initial step");
		} else {
			log.error("No step output category found");
		}

	}

	private File getFile(String fileName) {
		Path filePath = fileStorageLocation.resolve(fileName).normalize();
		File file = filePath.toFile();
		if (!file.exists()) {
			log.info("No file found with the name : " + fileName);
			return null;
		}
		log.info("File Found : " + fileName);
		return file;
	}

	@Override
	public Response compareNotices(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("COMPNOTICE")
				.activityName("Compare Notices").activityDescription("This api is used to compare notices").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		NoticeComparisionDTO result = new NoticeComparisionDTO();

		String baseNoticeRid = (String) map.get("baseNoticeRid");
		String changedNoticeRid = (String) map.get("changedNoticeRid");
		String baseNoticeHtmlContent = (String) map.get("baseNoticeHtmlContent");
		String changedNoticeHtmlContent = (String) map.get("changedNoticeHtmlContent");

		String noticeCreationUserRid = null;
		LocalDateTime noticeCreationTimeStamp = null;

		if (baseNoticeRid != null && changedNoticeRid != null) {

			NoticeDetail noticeDetail = this.noticeDetailRepository.findById(changedNoticeRid)
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
							"Invalid Notice Detail RID"));

			NoticeHeader noticeHeader = this.noticeHeaderRepository.findById(noticeDetail.getNoticeHeaderRid())
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
							"Invalid Notice Header RID"));

			result.setNoticeTempalteRid(noticeHeader.getNoticeTemplateRid());
			result.setBaseNoticeRid(baseNoticeRid);
			result.setCurrentNoticeRid(changedNoticeRid);

			noticeCreationUserRid = noticeDetail.getCreateUserId();
			noticeCreationTimeStamp = noticeDetail.getCreateTimestamp();

			baseNoticeHtmlContent = getHtmlForNoticeDetailRid(baseNoticeRid);
			changedNoticeHtmlContent = getHtmlForNoticeDetailRid(changedNoticeRid);
		}

		String className = "delete-icon";
		String className1 = "add-row";

		baseNoticeHtmlContent = removeDivByClassName(baseNoticeHtmlContent, className);
		baseNoticeHtmlContent = removeDivByClassName(baseNoticeHtmlContent, className1);
		baseNoticeHtmlContent = pickTempTest3(baseNoticeHtmlContent);
		baseNoticeHtmlContent = pickTempBodyDiv(baseNoticeHtmlContent);
		baseNoticeHtmlContent = addSpacesAroundTags(baseNoticeHtmlContent);

		changedNoticeHtmlContent = removeDivByClassName(changedNoticeHtmlContent, className);
		changedNoticeHtmlContent = removeDivByClassName(changedNoticeHtmlContent, className1);
		changedNoticeHtmlContent = pickTempTest3(changedNoticeHtmlContent);
		changedNoticeHtmlContent = pickTempBodyDiv(changedNoticeHtmlContent);
		changedNoticeHtmlContent = addSpacesAroundTags(changedNoticeHtmlContent);

		if (baseNoticeHtmlContent != null && changedNoticeHtmlContent != null) {
			List<TemplateChangesTrackDTO> changes = extractChanges(baseNoticeHtmlContent, changedNoticeHtmlContent);

			if (baseNoticeRid != null && changedNoticeRid != null) {
				for (TemplateChangesTrackDTO templateChangesTrackDTO : changes) {
					templateChangesTrackDTO.setChangedBy(prepareUserName(noticeCreationUserRid));
					templateChangesTrackDTO.setChangedTimeStamp(noticeCreationTimeStamp);
				}
			} else {
				for (TemplateChangesTrackDTO templateChangesTrackDTO : changes) {
					templateChangesTrackDTO.setChangedBy(prepareUserName(auditObject.getCreateUserId()));
					templateChangesTrackDTO.setChangedTimeStamp(LocalDateTime.now());
				}
			}

			String highlightChanges = highlightChanges(baseNoticeHtmlContent, changedNoticeHtmlContent);
			result.setCurrentNoticeFinalPreviewJSX(changedNoticeHtmlContent);
			result.setCurrentNoticeTrackChangesJSX(highlightChanges);
			result.setChanges(changes);
			return CommonUtils.successResponse("Comparision DTO fetched successfully", result);
		}
		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67, "process input request");
		log.error("Failed to process the input request");
		throw new CustomException(msgConfig.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_67,
				msgConfig.getDesc());
	}

	private String getHtmlForNoticeDetailRid(String noticeDetailRid) {
		NoticeDetail noticeDetail = this.noticeDetailRepository.findById(noticeDetailRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Detail RID"));
		return noticeDetail.getNoticeHtml();
	}

	private int extractVersionNumber(String versionString) {
		Pattern pattern = Pattern.compile("V(\\d+)");
		Matcher matcher = pattern.matcher(versionString);

		if (matcher.matches()) {
			return Integer.parseInt(matcher.group(1));
		} else {
			throw new IllegalArgumentException("Invalid version string: " + versionString);
		}
	}

	private String getPreviousVersion(String versionString) {
		int currentVersionNumber = Integer.parseInt(versionString.substring(1));
		int previousVersionNumber = currentVersionNumber - 1;
		return "V" + previousVersionNumber;
	}

	private String getNextVersion(String versionString) {
		int currentVersionNumber = Integer.parseInt(versionString.substring(1));
		int nextVersionNumber = currentVersionNumber + 1;
		return "V" + nextVersionNumber;
	}

	private NoticeDetail getHighestVersionNoticeDetailOfNoticeHeader(String noticeHeaderRid) {
		List<NoticeDetail> noticeDetails = this.noticeDetailRepository.findByNoticeHeaderRid(noticeHeaderRid);
		return noticeDetails.stream()
				.max(Comparator.comparingInt(each -> extractVersionNumber(each.getNoticeVersion()))).orElse(null);
	}

	private void inactivateExistingFinalVersionNotice(String noticeHeaderRid, Audit auditObject) {
		NoticeDetail finalVersionNotice = this.noticeDetailRepository
				.findByNoticeHeaderRidAndIsFinalVersion(noticeHeaderRid, "Y");
		if (finalVersionNotice != null) {
			finalVersionNotice.setIsFinalVersion("N");
			CommonUtils.moveCreateFieldsToUpdate(finalVersionNotice, auditObject);
			this.noticeDetailRepository.save(finalVersionNotice);
			log.info("Inactivating the existing final version : " + finalVersionNotice.getNoticeDetailRid());
		}
	}

	private void markAsFinalVersionNotice(String noticeDetailRid, Audit auditObject) {
		NoticeDetail finalVersionNotice = this.noticeDetailRepository.findById(noticeDetailRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Notice Detail RID"));
		if (finalVersionNotice != null) {
			finalVersionNotice.setIsFinalVersion("Y");
			CommonUtils.moveCreateFieldsToUpdate(finalVersionNotice, auditObject);
			this.noticeDetailRepository.save(finalVersionNotice);
			log.info("Marking as the final version : " + finalVersionNotice.getNoticeDetailRid());

		}
	}

	@Override
	public Response storeNoticePDFs(List<MultipartFile> files) {
		List<String> storedFileNames = new ArrayList<>();
		for (MultipartFile file : files) {
			String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
			try {
				if (originalFileName.contains("..")) {
					log.info("Filename contains invalid path sequence " + originalFileName);
					throw new RuntimeException("Filename contains invalid path sequence " + originalFileName);
				}
				Path targetLocation = this.fileStorageLocation.resolve(originalFileName);
				Files.copy(file.getInputStream(), targetLocation);
				storedFileNames.add(originalFileName);
			} catch (IOException ex) {
				log.error("Could not store file " + originalFileName + ". Please try again!", ex);
				throw new RuntimeException("Could not store file " + originalFileName + ". Please try again!", ex);
			}
		}
		log.info("Notice PDF's generated successfully {} ", storedFileNames);
		return CommonUtils.successResponseList("Notice PDF's generated successfully", storedFileNames);
	}

	@Override
	public Response loadEventOutputs(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("LOADEVEOUT").activityName("Load Event Outputs")
						.activityDescription("This api is used to load event outputs").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		List<NoticeInquireDTO> result = new ArrayList<>();

		String eventRid = (String) map.get("eventRid");
		String businessObjectRid = (String) map.get("businessObjectRid");
		String eventHeaderRid = (String) map.get("eventHeaderRid");

		log.info("Event RID: {}, Business Object RID: {}", eventRid, businessObjectRid);
		EventHeader eventHeader = null;

		if (eventHeaderRid != null) {
			eventHeader = this.eventHeaderRepository.findById(eventHeaderRid).orElse(null);

		} else {
			eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		}

		if (eventHeader != null) {
			StepOutputCategory outputCategory = this.stepOutputCategoryRepository.findByOutputCategoryCode("ADV");
			if (outputCategory != null) {
				List<EventOutput> eventOutputs = this.eventOutputRepository
						.findByEventHeaderRidAndOutputCategoryRidAndIsCarryForward(eventHeader.getRidEventHeader(),
								outputCategory.getStepOutputCategoryRid(), "Y");
				for (EventOutput eventOutput : eventOutputs) {
					NoticeInquireDTO obj = new NoticeInquireDTO();
					NoticeDetail noticeDetail = this.noticeDetailRepository
							.findByNoticeHeaderRidAndIsFinalVersion(eventOutput.getOutputRid(), "Y");
					String changedBy = noticeDetail.getCreateUserId();
					LocalDateTime changedTimeStamp = noticeDetail.getCreateTimestamp();

					NoticeHeader noticeHeader = this.noticeHeaderRepository.findById(eventOutput.getOutputRid())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
									"Invalid Notice Header RID"));

					obj.setNoticeHeaderRid(noticeHeader.getNoticeHeaderRid());
					obj.setCurrentNoticeRid(noticeDetail.getNoticeDetailRid());
					List<TemplateChangesTrackDTO> changes = getPreviousVersionChanges(
							noticeDetail.getNoticeDetailRid());
					for (TemplateChangesTrackDTO templateChangesTrackDTO : changes) {
						templateChangesTrackDTO.setChangedBy(changedBy);
						templateChangesTrackDTO.setChangedTimeStamp(changedTimeStamp);
					}
					obj.setChanges(changes);
					obj.setCurrentNoticeTrackChangesJSX(
							getPreviousVersionChangeHighlightJSX(noticeDetail.getNoticeDetailRid()));
					obj.setCurrentNoticeFinalPreviewJSX(noticeDetail.getNoticeHtml());
					obj.setNoticeTempalteRid(noticeHeader.getNoticeTemplateRid());
					obj.setWorkflowStepRid(eventOutput.getWorkflowStepRid());
					obj.setIsWaivedOutput(eventOutput.getIsWaivedOutput());
					obj.setAllVersions(fetchAllVersionsOfNoticeHeader(eventOutput.getOutputRid()));
					obj.setToEmails(noticeHeader.getToEmailIds());
					obj.setCcEmails(noticeHeader.getCcEmailIds());
					obj.setBccEmails(noticeHeader.getBccEmailIds());
					obj.setFaxDetails(noticeHeader.getFaxIds());
					String fileName = eventHeader.getRidEventHeader() + "_" + noticeDetail.getNoticeDetailRid()
							+ ".pdf";
					obj.setFileName(fileName);

					NoticeTemplate noticeTemplate = this.noticeTemplateRepository
							.findById(noticeHeader.getNoticeTemplateRid()).orElse(null);
					if (noticeTemplate != null) {

						StepOutputType stepOutputType = this.stepOutputTypeRepository
								.findById(noticeTemplate.getStepOutputTypeRid()).orElse(null);
						if (stepOutputType != null) {
							Map<String, Object> map2 = CommonUtils.getMap(noticeTemplate);
							map2.put("isBorrowerNotice", stepOutputType.getBorrowerIndicator());
							map2.put("isLenderNotice", stepOutputType.getLenderIndicator());
							obj.setActualData(map2);
						}

					}

					result.add(obj);
				}
				return CommonUtils.successResponseList("Event Outout Data Fetched Successfully", result);
			}
			log.error("No step output category found");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
					.msgCodeId("MSG000").msgDisplay("No step output category found").build());

		}
		log.error("No Event header record found");
		return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("No event header record found").build());
	}

	private EventHeader fetchActiveEventHeaderForBusinessObject(String eventRid, String businessObjectRid) {
		EventHeader eventHeader = this.eventHeaderRepository.findByRidEventAndBusinessObjectRidAndStatus(eventRid,
				businessObjectRid, "PEND");
		if (eventHeader != null) {
			log.info("Event Header Exists : " + eventHeader.getRidEventHeader());
			return eventHeader;
		}
		log.info("No Event Header Exists");
		return null;
	}

	private List<Map<String, Object>> fetchAllVersionsOfNoticeHeader(String noticeHeaderRid) {
		List<Map<String, Object>> result = new ArrayList<>();
		List<NoticeDetail> noticeDetails = this.noticeDetailRepository.findByNoticeHeaderRid(noticeHeaderRid);
		for (NoticeDetail noticeDetail : noticeDetails) {
			Map<String, Object> map = new HashMap<>();
			map.put("noticeDetailRid", noticeDetail.getNoticeDetailRid());
			map.put("noticeVersion", noticeDetail.getNoticeVersion());
			map.put("currentNoticeFinalPreviewJSX", noticeDetail.getNoticeHtml());
			map.put("currentNoticeTrackChangesJSX",
					getPreviousVersionChangeHighlightJSX(noticeDetail.getNoticeDetailRid()));
			map.put("changes", getPreviousVersionChanges(noticeDetail.getNoticeDetailRid()));
			map.put("isFinalVersion", noticeDetail.getIsFinalVersion());
			result.add(map);
		}
		return result;
	}

	@Override
	public Response executeApprovalChanges(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("EXEAPRLCHG")
						.activityName("Execute Approval Changes")
						.activityDescription("This api is used to execute approval changes").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventRid = (String) map.get("eventRid");
		String businessObjectRid = (String) map.get("businessObjectRid");
		Object noticeUpdateObj = map.get(Constants.DATA_ENTITY);

		log.info("Event RID: {}, Business Object RID: {}", eventRid, businessObjectRid);

		EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		if (eventHeader != null) {
			if (noticeUpdateObj instanceof List<?>) {
				for (Object noticeObject : (List<?>) noticeUpdateObj) {

					NoticeInquireDTO noticeInquireDTO = CommonUtils.extractObject(noticeObject, NoticeInquireDTO.class);
					EventOutput eventOutput = this.eventOutputRepository
							.findByOutputRid(noticeInquireDTO.getNoticeHeaderRid());

					NoticeDetail noticeDetailFinalVersion = this.noticeDetailRepository
							.findByNoticeHeaderRidAndIsFinalVersion(noticeInquireDTO.getNoticeHeaderRid(), "Y");

					NoticeHeader noticeHeader = this.noticeHeaderRepository
							.findById(noticeDetailFinalVersion.getNoticeHeaderRid())
							.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
									"Invalid Notice Header RID"));

					if (!noticeDetailFinalVersion.getNoticeDetailRid().equals(noticeInquireDTO.getCurrentNoticeRid())) {
						log.info("Final version got changes by reviewer for : "
								+ noticeDetailFinalVersion.getNoticeHeaderRid());
						inactivateExistingFinalVersionNotice(noticeInquireDTO.getNoticeHeaderRid(), auditObject);
						markAsFinalVersionNotice(noticeInquireDTO.getCurrentNoticeRid(), auditObject);
					}
					if (!noticeInquireDTO.getIsWaivedOutput().equals(eventOutput.getIsWaivedOutput())) {
						log.info("Waiver status of " + noticeDetailFinalVersion.getNoticeHeaderRid()
								+ " got changed from " + eventOutput.getIsWaivedOutput() + " to "
								+ noticeInquireDTO.getIsWaivedOutput());
						eventOutput.setIsWaivedOutput(noticeInquireDTO.getIsWaivedOutput());
						CommonUtils.moveCreateFieldsToUpdate(eventOutput, auditObject);
						this.eventOutputRepository.save(eventOutput);
					}

					if (!noticeInquireDTO.getCcEmails().equals(noticeHeader.getCcEmailIds())) {
						noticeHeader.setCcEmailIds(noticeInquireDTO.getCcEmails());
					}
					if (!noticeInquireDTO.getToEmails().equals(noticeHeader.getToEmailIds())) {
						noticeHeader.setToEmailIds(noticeInquireDTO.getToEmails());
					}
					if (!noticeInquireDTO.getBccEmails().equals(noticeHeader.getBccEmailIds())) {
						noticeHeader.setBccEmailIds(noticeInquireDTO.getBccEmails());
					}
					if (!noticeInquireDTO.getFaxDetails().equals(noticeHeader.getFaxIds())) {
						noticeHeader.setFaxIds(noticeInquireDTO.getFaxDetails());
					}
					CommonUtils.moveCreateFieldsToUpdate(noticeHeader, auditObject);
					this.noticeHeaderRepository.save(noticeHeader);
				}
				log.info("Approval Changes Updated Successfully");
				return CommonUtils.successResponse("Approval Changes Updated Successfully", null);

			}
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_67,
					"process input request");
			log.error("Failed to process the input request");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(msgConfig.getMsgType()).msgCodeId(MsgID.SM_MSG_ID_67)
							.msgDisplay(msgConfig.getDesc()).build());

		}
		log.error("No Event header record found");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("No Event header record found").build());
	}

	@Override
	public Response noticeDispatcher(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("NOTICEDISP").activityName("Notice Dispatcher")
						.activityDescription("This api is used to call notice dispatcher").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");

		log.info("Event Header RID: {} ", eventHeaderRid);

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid).orElse(null);
		if (eventHeader != null) {

			StepOutputCategory outputCategory = this.stepOutputCategoryRepository.findByOutputCategoryCode("ADV");

			if (outputCategory != null) {
				List<EventOutput> eventOutputs = this.eventOutputRepository
						.findByEventHeaderRidAndOutputCategoryRidAndIsCarryForwardAndIsWaivedOutput(
								eventHeader.getRidEventHeader(), outputCategory.getStepOutputCategoryRid(), "Y", "N");

				noticeGenerator(eventHeader.getRidEventHeader(), eventOutputs, auditObject, "N", null, "N");
//				eventHeader.setStatus("COMP");
//				CommonUtils.moveCreateFieldsToUpdate(eventHeader, auditObject);
//				this.eventHeaderRepository.save(eventHeader);
				log.info("Notice Dispatched Successfully");
				return CommonUtils.successResponse("Notice Dispatched Successfully", null);

			}
			log.error("No step output category found");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
					.msgCodeId("MSG000").msgDisplay("No step output category found").build());

		}
		log.error("No Event header record found");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("No Event header record found").build());

	}

	@Override
	public Response loadUnsubmittedData(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("LODUNSUBDT")
				.activityName("Loan Unsubmitted Data").activityDescription("This api is used to load unsubmitted data")
				.build(), auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventRid = (String) map.get("eventRid");
		String businessObjectRid = (String) map.get("businessObjectRid");

		log.info("Event RID: {}, Business Object RID: {}", eventRid, businessObjectRid);

		List<NoticeCreateDTO> result = new ArrayList<>();
		EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		if (eventHeader != null) {
			List<EventOutput> eventOutputs = this.eventOutputRepository
					.findByEventHeaderRid(eventHeader.getRidEventHeader());
			for (EventOutput eventOutput : eventOutputs) {
				NoticeHeader noticeHeader = this.noticeHeaderRepository.findById(eventOutput.getOutputRid())
						.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
								"Invalid Notice Header RID"));
				List<NoticeDetail> noticeDetails = this.noticeDetailRepository
						.findByNoticeHeaderRid(noticeHeader.getNoticeHeaderRid());
				String baseHtml = null;
				String changedHtml = null;

				for (NoticeDetail noticeDetail : noticeDetails) {
					if (noticeDetail.getNoticeVersion().equals("V1")) {
						baseHtml = noticeDetail.getNoticeHtml();
					}
					if (noticeDetail.getNoticeVersion().equals("V2")) {
						changedHtml = noticeDetail.getNoticeHtml();
					}

				}

				NoticeCreateDTO obj = new NoticeCreateDTO();
				obj.setNoticeTemplateRid(noticeHeader.getNoticeTemplateRid());
				obj.setBaseNoticeHtml(baseHtml);
				obj.setChangedNoticeHtml(changedHtml);
				obj.setIsCarryForward(eventOutput.getIsCarryForward());
				obj.setIsWaivedOutput(eventOutput.getIsWaivedOutput());
				obj.setToEmails(noticeHeader.getToEmailIds());
				obj.setCcEmails(noticeHeader.getCcEmailIds());
				obj.setBccEmails(noticeHeader.getBccEmailIds());
				result.add(obj);

			}
			log.info("Unsubmitted data fetched successfully");
			return CommonUtils.successResponseList("Unsubmitted data fetched successfully", result);
		}
		log.error("No Event header record found");
		return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("No Event header record found").build());

	}

	@SneakyThrows
	private void noticeGenerator(String eventHeaderRid, List<EventOutput> eventOutputs, Audit auditObject,
								 String isResend, String forwardEmails, String isForward) {
		EventHeader eventHeader = null;
		String fileName = null;
		File file = null;
		for (EventOutput eventOutput : eventOutputs) {

			eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
					.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
							"Invalid Event Header RID"));

			NoticeDetail finalNotice = this.noticeDetailRepository
					.findByNoticeHeaderRidAndIsFinalVersion(eventOutput.getOutputRid(), "Y");
			fileName = eventHeaderRid + "_" + finalNotice.getNoticeDetailRid() + ".pdf";

			file = getFile(fileName);
			log.info("File picked up from the uploads : " + file.getName());

			Map<String, Object> loanIqData = new HashMap<>();

			Map<String, Object> obj = new HashMap<>();
			obj.put("userId", AppConfig.convertUserRidToUserId(auditObject.getCreateUserId()));
			obj.put("suppressWarnigns", "Y");
			obj.put("busObjectRid", eventHeader.getBusinessObjectRid());
			Object loanObj = CommonUtils.getObjectFromMap(obj);
			Response loanData = this.fieldCodeService.getFieldCodesAndValue(loanObj);
			if (loanData.getStatusResponse().isSuccess()) {
				LiqLoanGeneralDTO object = CommonUtils.extractObject(loanData.getContent().get(0), LiqLoanGeneralDTO.class);
				String repricingDateExtractedFromLoanGeneralDetails = object.getRepricingDate();
				loanIqData = CommonUtils.getStringMapFromObject(
						object);
				loanIqData.put("repricingDateExtractedFromLoanGeneralDetails", repricingDateExtractedFromLoanGeneralDetails);
			}
			log.info("Loan IQ Data : " + loanIqData);

			String generatedNoticePassword = this.noticePasswordService.generateNoticePassword(loanIqData);
			this.emailTemplateService.sendMailAttachment(file, generatedNoticePassword, loanIqData,
					finalNotice.getNoticeDetailRid(), auditObject, isResend, forwardEmails, isForward,
					consolidatedMailIndicator);
			
		}


	}

	private void processMaturityLoans(NoticeHeader noticeHeaderFetched, EventHeader eventHeader) {
		NoticeDetail finalNotice = this.noticeDetailRepository
				.findByNoticeHeaderRidAndIsFinalVersion(noticeHeaderFetched.getNoticeHeaderRid(), "Y");
		String fileName = eventHeader.getRidEventHeader() + "_" + finalNotice.getNoticeDetailRid() + ".pdf";

		String[] fetchedLoanRids = noticeHeaderFetched.getMaturityFacilityLoanRids().split(",");

		for (String loanRid : fetchedLoanRids) {
			EventHeader fetchedEventHeader = fetchActiveEventHeaderForBusinessObject(eventHeader.getRidEvent(),
					loanRid);
			if (fetchedEventHeader != null) {
				NoticeHeader fetchedNoticeHeader = this.noticeHeaderRepository
						.findByEventHeaderRid(fetchedEventHeader.getRidEventHeader());
				if (fetchedNoticeHeader != null) {
					NoticeHeader latestNoticeHeader = CommonUtils.mergeObjectsExcludingField(fetchedNoticeHeader,
							noticeHeaderFetched, "noticeHeaderRid", "eventHeaderRid", "maturityFacilityLoanRids");
					NoticeHeader updatedNoticeHeader = this.noticeHeaderRepository.save(latestNoticeHeader);
					cloneAndSaveNoticeDetails(noticeHeaderFetched, updatedNoticeHeader);
					cloneAndSaveEventOutputs(eventHeader, fetchedEventHeader, updatedNoticeHeader);
					cloneAndSaveEventStepHistories(eventHeader, fetchedEventHeader);
					cloneAndSaveNoticeDeliveryHistories(eventHeader, fetchedEventHeader, updatedNoticeHeader);
					NoticeDetail finalNoticeDetail = this.noticeDetailRepository
							.findByNoticeHeaderRidAndIsFinalVersion(updatedNoticeHeader.getNoticeHeaderRid(), "Y");
					String newFileName = fetchedEventHeader.getRidEventHeader() + "_"
							+ finalNoticeDetail.getNoticeDetailRid() + ".pdf";
					if (fileName != null && newFileName != null) {
						copyFile(fileName, newFileName);
					}

				}
				if (!"PEND".equals(eventHeader.getStatus())) {
					fetchedEventHeader.setStatus(eventHeader.getStatus());
					EventHeader savedData = this.eventHeaderRepository.save(fetchedEventHeader);
					log.info("Event Header RID Completed : " + savedData.getRidEventHeader());
				}

			}

		}

	}

	@Override
	public Response resendNotice(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("RESENDNOT")
				.activityName("Resend the notice").activityDescription("This api is used to resend the notce").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Event Header RID"));
		if (eventHeader != null) {

			StepOutputCategory outputCategory = this.stepOutputCategoryRepository.findByOutputCategoryCode("ADV");

			if (outputCategory != null) {
				List<EventOutput> eventOutputs = this.eventOutputRepository
						.findByEventHeaderRidAndOutputCategoryRidAndIsWaivedOutput(eventHeader.getRidEventHeader(),
								outputCategory.getStepOutputCategoryRid(), "N");

				noticeGenerator(eventHeader.getRidEventHeader(), eventOutputs, auditObject, "Y", null, "N");
				log.info("Resent the notice successfully");
				return CommonUtils.successResponse("Resent the notice successfully", null);

			}
			log.error("No step output category found");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
					.msgCodeId("MSG000").msgDisplay("No step output category found").build());

		}
		log.error("Invalid Event header rid");
		return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("Invalid Event header rid").build());
	}

	@SneakyThrows
	@Override
	public Response fetchContactDetails(Object object) {
	    CommonFields field = commonUtils.getCommonFields(object);
	    if (!Constants.SUCCESS.equals(field.getMsg())) {
	        MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
	        return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
	                .msgType(msgResp.getMsgType())
	                .msgCodeId(msgResp.getId())
	                .msgDisplay(msgResp.getDesc())
	                .build());
	    }
	    String userRid = field.getUserRid();
 
	    Audit auditObject = CommonUtils.extractObject(object, Audit.class);
	    auditObject.setCreateUserId(userRid);
	    commonUtils.createAuditRecord(Audit.builder()
	            .moduleRid("001MODKQOXF2PH00000012520")
	            .subModuleRid("001SUM76DMPQ2700000011980")
	            .eventRid(null)
	            .userRid(userRid)
	            .activityCode("FETCHCONTC")
	            .activityName("Fetch contacts")
	            .activityDescription("This API is used to fetch the contacts")
	            .build(), auditObject, "CRE");
 
	    Response loanData = this.loanIqService.getContactDetails(object);
	    LiqBorrowerDTO borrowerDetails = (LiqBorrowerDTO) loanData.getContent().get(0);
 
	    List<Map<String, String>> borrowerContacts =  Optional.ofNullable(borrowerDetails.getContacts())
	                    .map(contacts -> extractContacts(contacts, borrowerDetails.getBorrowerFullName()))
	                    .orElse(Collections.emptyList());
	            
 
	    Map<String, Object> contactDetails = new HashMap<>();
	    contactDetails.put("borrowerContacts", borrowerContacts);
	    contactDetails.put("lenderContacts", new ArrayList<>());
 
	    return CommonUtils.successResponseMap("Fetched the contact details successfully", contactDetails);
	}

//	private List<Map<String, String>> extractContacts(List<LiqPartyContacts> contacts, String fullName) {
//		return contacts.stream().flatMap(contact -> contact.getNoticeMethods().stream())
//				.filter(noticeMethod -> "EMAIL".equals(noticeMethod.getNoticeMethodCode())).flatMap(noticeMethod -> {
//					return Arrays.stream(noticeMethod.getNoticeEmailAddress().split(";")).map(String::trim)
//							.map(email -> {
//								Map<String, String> obj = new HashMap<>();
//								obj.put("name", fullName);
//								obj.put("email", email);
//								return obj;
//							});
//				}).collect(Collectors.toList());
//	}
	
	private List<Map<String, String>> extractContacts(List<LiqPartyContacts> contacts, String fullName) {
		List<Map<String, String>> contactDetails = new ArrayList<>();

 
		if (contacts == null) {
			return contactDetails;
		}
 
		for (LiqPartyContacts contact : contacts) {
			if (contact.getNoticeMethods() == null) {
				continue;
			}

 
			for (LiqPartyContactNoticeMethods liqPartyContactNoticeMethods : contact.getNoticeMethods()) {

				String noticeMethodCode = liqPartyContactNoticeMethods.getNoticeMethodCode();
				if ("EMAIL".equals(noticeMethodCode)) {
					String emailAddressesString = liqPartyContactNoticeMethods.getNoticeEmailAddress();
					if (emailAddressesString != null) {
						String[] emailAddresses = emailAddressesString.split(";");
						for (String email : emailAddresses) {
							Map<String, String> obj = new HashMap<>();
							obj.put("name", fullName);
							obj.put("email", email.trim());
							contactDetails.add(obj);
						}
					}
				}


				if ("FAX".equals(noticeMethodCode)) {
					List<String> faxNumbersList = liqPartyContactNoticeMethods.getFaxNumbers();
					for (String liqFaxNumber : faxNumbersList) {
						if (liqFaxNumber != null) {
							Map<String, String> obj = new HashMap<>();
							obj.put("name", fullName);
							obj.put("fax",liqFaxNumber);
							contactDetails.add(obj);
						}

					}
				}
			}
		}

 
		return contactDetails;
	}

	

	@Override
	public Response forwardNotice(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("FORWDNOT").activityName("Forward the notice")
						.activityDescription("This api is used to forward the notice").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");
		String emails = (String) map.get("toEmails");

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid)
				.orElseThrow(() -> new CustomException("ERROR", "No Resource Found Exception", "MSG000",
						"Invalid Event Header RID"));
		if (eventHeader != null) {

			StepOutputCategory outputCategory = this.stepOutputCategoryRepository.findByOutputCategoryCode("ADV");

			if (outputCategory != null) {
				List<EventOutput> eventOutputs = this.eventOutputRepository
						.findByEventHeaderRidAndOutputCategoryRidAndIsWaivedOutput(eventHeader.getRidEventHeader(),
								outputCategory.getStepOutputCategoryRid(), "N");

				noticeGenerator(eventHeader.getRidEventHeader(), eventOutputs, auditObject, "Y", emails, "Y");
				log.info("Forwarded the notice successfully");
				return CommonUtils.successResponse("Forwarded the notice successfully", null);

			}
			log.error("No step output category found");
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
					.msgCodeId("MSG000").msgDisplay("No step output category found").build());

		}
		log.error("Invalid Event header rid");
		return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
				.msgCodeId("MSG000").msgDisplay("Invalid Event header rid").build());
	}

	public static String removeDivByClassName(String html, String className) {
		Document document = Jsoup.parse(html);
		Elements elements = document.getElementsByClass(className);
		for (Element element : elements) {
			element.remove();
		}
		Element body = document.body();
		return body.html();
	}

	@Override
	public Response abortPreAdvice(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("ABRTPREADV").activityName("Abort Pre-Advice")
						.activityDescription("This api is used to abort the pre-advice").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");
		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid).orElse(null);
		if (eventHeader != null) {
			if (!Constants.STATUS_PEND.equals(eventHeader.getStatus())) {
				log.error("Event is not eligible for aborting");
				return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder().msgType("ERROR")
						.msgCodeId("MSG000").msgDisplay("Event is not eligible for aborting").build());
			}
		}	
		eventHeader.setStatus("ABORT");
		this.eventHeaderRepository.save(eventHeader);
		log.info("Event aborted of event header : "+eventHeader.getRidEventHeader());

		
		NoticeHeader noticeHeader = this.noticeHeaderRepository.findByEventHeaderRid(eventHeaderRid);
		if (noticeHeader != null && noticeHeader.getMaturityFacilityLoanRids() != null) {
			String[] loanMaturityRids = noticeHeader.getMaturityFacilityLoanRids().split(",");

			for (String businessObjectRid : loanMaturityRids) {
				EventHeader newEventHeader = fetchActiveEventHeaderForBusinessObject("001EVEYORCIPRH00000012810",
						businessObjectRid);

				if (!Constants.STATUS_PEND.equals(newEventHeader.getStatus())) {
					log.error("Event is not eligible for aborting");
					return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL,
							StatusRespError.builder().msgType("ERROR").msgCodeId("MSG000")
									.msgDisplay("Event is not eligible for aborting").build());
				}

				newEventHeader.setStatus("ABORT");
				this.eventHeaderRepository.save(newEventHeader);
				log.info("Event aborted (child loans) of event header : "+newEventHeader.getRidEventHeader());

			}

		}
		
		
		
		log.info("Event Aborted Successfully");
		return CommonUtils.successResponse("Event Aborted Successfully", null);
		}

	private String addSpacesAroundTags(String html) {
		if (html == null) {
			return null;
		}

		html = html.replace("&nbsp;", " ");

		// Add space before start tags if there is no space before the previous value or
		// tag
		html = html.replaceAll("([^\\s])<", "$1 <");

		// Add space after start tags if there is no space
		html = html.replaceAll("(<[^/!][^>]*>)", "$1");

		// Add space before end tags if there is no space
		html = html.replaceAll(">([^<\\s])", "> $1");

		// Add space after end tags if there is no space before the next value or tag
		html = html.replaceAll(">([a-zA-Z0-9])", "> $1");
		return html;
	}

	@Override
	public Response getNoticeEmailDeliveryData(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("FORWDNOT").activityName("Forward the notice")
						.activityDescription("This api is used to forward the notice").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");

		List<NoticeDeliveryHistory> data = this.noticeDeliveryHistoryRepository.findByEventHeaderRid(eventHeaderRid);
		if (!data.isEmpty()) {
			return CommonUtils.successResponseList("Notice Delivery Hisotry Fetched Successfully", data);
		}

		NoticeHeader noticeHeader = this.noticeHeaderRepository.findByEventHeaderRid(eventHeaderRid);
		if (noticeHeader != null) {
			List<NoticeDetail> noticeDetails = this.noticeDetailRepository
					.findByNoticeHeaderRid(noticeHeader.getNoticeHeaderRid());
			
			for (NoticeDetail noticeDetail : noticeDetails) {
				List<NoticeDeliveryHistory> noticeDeliveryData = this.noticeDeliveryHistoryRepository
						.findByNoticeDetailRid(noticeDetail.getNoticeDetailRid());
				if (!noticeDeliveryData.isEmpty()) {
					return CommonUtils.successResponseList("Notice Delivery Hisotry Fetched Successfully",
							noticeDeliveryData);
				}
			}
		}
		return CommonUtils.successResponse("No Emails Dispatched", null);
	}

	@Override
	public Response loadEventsBasedOnStatus(Object object) {
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("LODEVTHDRS")
				.activityName("Loan Event Headers based on status")
				.activityDescription("This api is used to fetch the event headers data based on status").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String moduleRid = (String) map.get("moduleRid");
		String subModuleRid = (String) map.get("subModuleRid");
		String eventRid = (String) map.get("eventRid");
		String status = (String) map.get("status");
		String businessObjectRid = (String) map.get("businessObjectRid");

		List<EventHeader> eventHeaderData = this.eventHeaderRepository
				.findByRidModuleAndRidSubModuleAndRidEventAndBusinessObjectRid(moduleRid, subModuleRid, eventRid,
						businessObjectRid);
		if ("PEND".equals(status)) {
			return CommonUtils.successResponseList("Fetched pending data successfully", eventHeaderData.stream()
					.filter(each -> "PEND".equals(each.getStatus()) && "Y".equals(each.getIsSubmit())).map(each -> {
						each.setWorkflowRid(identifyWorkflowBasedOnEventHeader(each.getRidEventHeader()));
						return each;
					}).collect(Collectors.toList()));
		} else {
			return CommonUtils.successResponseList("Fetched completed data successfully",
					eventHeaderData
							.stream().filter(each -> !"PEND".equals(each.getStatus())
									&& !"ABORT".equals(each.getStatus()) && "Y".equals(each.getIsSubmit()))
							.map(each -> {
								each.setWorkflowRid(identifyWorkflowBasedOnEventHeader(each.getRidEventHeader()));
								return each;
							}).collect(Collectors.toList()));

		}
	}

	private String identifyWorkflowBasedOnEventHeader(String eventHeaderRid) {
		return this.eventStepHistoryRepository.findFirstByEventHeaderRid(eventHeaderRid)
				.map(EventStepHistory::getRidWorkflow).orElse(null);
	}
	
	private String prepareUserName(String userRid) {
		UsersEntity user = this.usersRepository.findById(userRid).orElse(null);
		if (user != null) {
			StringBuilder userNameBuilder = new StringBuilder();

			if (!CommonUtils.checkIfEmpty(user.getUserFirstName())) {
				userNameBuilder.append(user.getUserFirstName().trim());
			}
			if (!CommonUtils.checkIfEmpty(user.getUserMiddleName())) {
				if (userNameBuilder.length() > 0) {
					userNameBuilder.append(" ");
				}
				userNameBuilder.append(user.getUserMiddleName().trim());
			}
			if (!CommonUtils.checkIfEmpty(user.getUserLastName())) {
				if (userNameBuilder.length() > 0) {
					userNameBuilder.append(" ");
				}
				userNameBuilder.append(user.getUserLastName().trim());
			}

			return userNameBuilder.toString();
		}
		return null;
	}

	private void copyFile(String originalFileName, String newFileName) {
		try {
			originalFileName = StringUtils.cleanPath(originalFileName);
			newFileName = StringUtils.cleanPath(newFileName);

			Path originalFilePath = this.fileStorageLocation.resolve(originalFileName);
			Path newFilePath = this.fileStorageLocation.resolve(newFileName);

			if (!Files.exists(newFilePath) && Files.exists(originalFilePath)) {
				Files.copy(originalFilePath, newFilePath, StandardCopyOption.REPLACE_EXISTING);
				log.info("File {} copied to {} successfully.", originalFileName, newFileName);
			} else {
				log.info("File with name {} does not exist.", originalFileName);
			}

		} catch (IOException ex) {
			log.error("Could not copy file {} to {}. Please try again!", originalFileName, newFileName, ex);
		}
	}

	@Override
	public Response updateEventHeadersInNoticeDelivery() {
		List<NoticeDeliveryHistory> all = this.noticeDeliveryHistoryRepository.findAll();
		for (NoticeDeliveryHistory noticeDeliveryHistory : all) {
			String noticeDetailRid = noticeDeliveryHistory.getNoticeDetailRid();
			if (noticeDetailRid != null) {
				NoticeDetail noticeDetail = this.noticeDetailRepository.findById(noticeDetailRid).orElse(null);
				if (noticeDetail != null) {
					NoticeHeader noticeHeader = this.noticeHeaderRepository.findById(noticeDetail.getNoticeHeaderRid())
							.orElse(null);
					if (noticeHeader != null) {
						noticeDeliveryHistory.setEventHeaderRid(noticeHeader.getEventHeaderRid());
						this.noticeDeliveryHistoryRepository.save(noticeDeliveryHistory);

					}
				}
			}

		}

		return null;
	}

	@Override
	public Response createConsolidation(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("CRECONSDTN").activityName("Create Consolidation")
						.activityDescription("This api is used to create consolidation").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventRid = (String) map.get("eventRid");
		String businessObjectRid = (String) map.get("businessObjectRid");
		String alreayCreateCompleted = (String) map.get("alreayCreateCompleted");
		
		log.info("Event RID: {}, Business Object RID: {}, Already Create Completed: {}", eventRid, businessObjectRid,
				alreayCreateCompleted);

		EventHeader eventHeader = fetchActiveEventHeaderForBusinessObject(eventRid, businessObjectRid);
		if (eventHeader != null) {
			NoticeHeader noticeHeader = this.noticeHeaderRepository
					.findByEventHeaderRid(eventHeader.getRidEventHeader());
			if (noticeHeader != null && noticeHeader.getMaturityFacilityLoanRids() != null) {
				if ("N".equals(alreayCreateCompleted)) {
					createClone(noticeHeader, eventHeader);
					log.info("Consolidation created successfully");
					return CommonUtils.successResponse("Consolidation created successfully", null);
				} else {
					updateClone(noticeHeader, eventHeader);
					log.info("Consolidation updated successfully");
					return CommonUtils.successResponse("Consolidation updated successfully", null);
				}
			}
			else {
				log.info("No consolidation loan rids for this notice header");
				return CommonUtils.successResponse("No consolidation loan rids for this notice header", null);
			}

		} else {
			log.error("No Event Header Found");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder()
					.msgType(Constants.ERROR).msgCodeId("MSG000").msgDisplay("No Event Header Found").build());
		}

	}

	@Override
	public Response updateConsolidation(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("UPDCONSDTN").activityName("Update Consolidation")
						.activityDescription("This api is used to update consolidation").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String eventHeaderRid = (String) map.get("eventHeaderRid");
		log.info("Event Header Rid :  {} ", eventHeaderRid);

		EventHeader eventHeader = this.eventHeaderRepository.findById(eventHeaderRid).orElse(null);
		if (eventHeader != null) {
			NoticeHeader noticeHeader = this.noticeHeaderRepository
					.findByEventHeaderRid(eventHeader.getRidEventHeader());
			if (noticeHeader != null && noticeHeader.getMaturityFacilityLoanRids() != null) {
				processMaturityLoans(noticeHeader, eventHeader);
				log.info("Consolidation completed successfully");
				return CommonUtils.successResponse("Consolidation completed successfully", null);
			} else {
				log.info("No consolidation loan rids for this notice header");
				return CommonUtils.successResponse("No consolidation loan rids for this notice header", null);
			}

		} else {
			log.error("No Event Header Found");
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, StatusRespError.builder()
					.msgType(Constants.ERROR).msgCodeId("MSG000").msgDisplay("No Event Header Found").build());
		}
	}


	private List<Map<String,Object>> addExtraFeildForEvents(List<EventHeader> events) {
		List<Map<String,Object>> result = new ArrayList<>();
		for (EventHeader eventHeader : events) {
			Map<String, Object> map = CommonUtils.getMap(eventHeader);

			if (eventHeader.getRidEvent().equals("001EVEYORCIPRH00000012810")) {
				map.put("eventType", "Pre-Advice");
			} else if (eventHeader.getRidEvent().equals("001EVEM5LYKLE400000012240")) {
				map.put("eventType", "Loan Change");
			}
			map.put("type", "event");
			map.put("category", "PEND".equals(eventHeader.getStatus()) ? "pend" : "comp");
			map.put("loanRid",eventHeader.getBusinessObjectRid());
			map.put("eventHeaderRid",eventHeader.getRidEventHeader());
			result.add(map);

		}
		return result;
	}


	@SneakyThrows
	@Override
	public Response getLoanSubModuleDashBoardData(Object object) {

		String preAdviceEventRid = "001EVEYORCIPRH00000012810";

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("LONDASHDAT")
						.activityName("Loan SubModule Dashboard Data")
						.activityDescription("This api is used to get the loan submodule dashboard data").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String moduleRid = (String) map.get("moduleRid");
		String subModuleRid = (String) map.get("subModuleRid");

		log.info("Module RID: {}, Submodule RID: {}", moduleRid, subModuleRid);

		int totalLoansCount = (int) this.loanRepository.count();
		int activeLoansCount = totalLoansCount;
		int inactiveLoansCount = 0; // Modify this once loan submodule is ready
		int overDueLoansCount = 0; // Modify this once loan submodule is ready
		int performingLoansCount = 0; // Modify this once loan submodule is ready
		int dueTodayLoansCount = 0; // Modify this once loan submodule is ready
		
		CompletableFuture<Map<String, EventStatusDTO>> eventsFuture = CompletableFuture.supplyAsync(() -> {
			// some async computation
			Map<String, EventStatusDTO> eventsMap = new HashMap<>();
			log.info("Starting process event data....");

			List<EventHeader> preAdviceEventsData = this.eventHeaderRepository
					.findByRidModuleAndRidSubModuleAndRidEvent(moduleRid, subModuleRid, preAdviceEventRid);
			List<EventHeader> allEventsData = preAdviceEventsData;
			List<EventHeader> pastDueEventsData = new ArrayList<>(); // Modify this once past due submodule is ready
			List<EventHeader> loanChangeEventsData = new ArrayList<>(); // Modify this once loan submodule is ready

			EventStatusDTO allEvents = processEventDataForDashboard(allEventsData);
			log.info(
					"Total Events: {}, Complete Events: {},Pending Events: {}, Input Events: {}, Review Events: {}, Approve Events: {}",
					allEvents.getTotalEventsCount(), allEvents.getCompletedEventsCount(),
					allEvents.getPendingEventsCount(), allEvents.getInputEventsCount(),
					allEvents.getReviewEventsCount(), allEvents.getApproveEventsCount());

			EventStatusDTO preAdviceEvents = allEvents; // Modify this once other events are available
			log.info(
					"Total Events: {}, Complete Events: {}, Pending Events: {}, Input Events: {}, Review Events: {}, Approve Events: {}",
					preAdviceEvents.getTotalEventsCount(), preAdviceEvents.getCompletedEventsCount(),
					preAdviceEvents.getPendingEventsCount(), preAdviceEvents.getInputEventsCount(),
					preAdviceEvents.getReviewEventsCount(), preAdviceEvents.getApproveEventsCount());

			EventStatusDTO pastDueEvents = processEventDataForDashboard(pastDueEventsData);
			EventStatusDTO loanChangeEvents = processEventDataForDashboard(loanChangeEventsData);

			eventsMap.put("all", allEvents);
			eventsMap.put("preAdvice", preAdviceEvents);
			eventsMap.put("pastDue", pastDueEvents);
			eventsMap.put("loanChange", loanChangeEvents);
			return eventsMap;

		});
		
		
		CompletableFuture<Map<String, NoticeStatusDTO>> noticesFuture = CompletableFuture.supplyAsync(() -> {
			// some async computation
			Map<String, NoticeStatusDTO> noticeMap = new HashMap<>();

			log.info("Starting process notice data....");
			NoticeStatusDTO allNotices = processNoticeDataForDashboard(Arrays.asList(preAdviceEventRid));

			log.info("Total Notices: {}, Sent Notices : {}, Resent Notices: {}, Forward Notices: {}, Fail Notices: {}",
					allNotices.getTotalNoticesCount(), allNotices.getSentNoticesCount(),
					allNotices.getResendNoticesCount(), allNotices.getForwardNoticesCount(),
					allNotices.getFailedNoticesCount());

			NoticeStatusDTO preAdviceNotices = allNotices; // Modify this once other events are available

			log.info("Total Notices: {}, Sent Notices : {}, Resent Notices: {}, Forward Notices: {}, Fail Notices: {}",
					preAdviceNotices.getTotalNoticesCount(), preAdviceNotices.getSentNoticesCount(),
					preAdviceNotices.getResendNoticesCount(), preAdviceNotices.getForwardNoticesCount(),
					preAdviceNotices.getFailedNoticesCount());
			NoticeStatusDTO intentNotices = new NoticeStatusDTO(); // Modify this once intent notices are ready is ready
			NoticeStatusDTO rateSettingNotices = new NoticeStatusDTO(); // Modify this once rate setting notices are
																		// ready

			noticeMap.put("all", allNotices);
			noticeMap.put("preAdvice", preAdviceNotices);
			noticeMap.put("intent", intentNotices);
			noticeMap.put("rateSetting", rateSettingNotices);
			return noticeMap;
		});
		
		

		LoanSubModuleDashBoardDTO obj = new LoanSubModuleDashBoardDTO();
		obj.setTotalLoansCount(totalLoansCount);
		obj.setActiveLoansCount(activeLoansCount);
		obj.setInactiveLoansCount(inactiveLoansCount);
		obj.setOverDueLoansCount(overDueLoansCount);
		obj.setPerformingLoansCount(performingLoansCount);
		obj.setDueTodayLoansCount(dueTodayLoansCount);

		Map<String, EventStatusDTO> eventsMap = eventsFuture.get();
        obj.setAllEvents(eventsMap.get("all"));
        obj.setPreAdviceEvents(eventsMap.get("preAdvice"));
        obj.setPastDueEvents(eventsMap.get("pastDue"));
        obj.setLoanChangeEvents(eventsMap.get("loanChange"));

        Map<String,NoticeStatusDTO> noticeMap = noticesFuture.get();
        obj.setAllNotices(noticeMap.get("all"));
        obj.setPreAdviceNotices(noticeMap.get("preAdvice"));
        obj.setIntentNotices(noticeMap.get("intent"));
        obj.setRateSettingNotices(noticeMap.get("rateSetting"));
        
        
		return CommonUtils.successResponse("Loan submodule dashboard data fetched successfully", obj);
	}

	private List<EventHeader> filterCompletedEvents(List<EventHeader> fetchedData) {
		return fetchedData.stream().filter(each -> "Y".equals(each.getIsSubmit()) && !"PEND".equals(each.getStatus()))
				.collect(Collectors.toList());
	}

	private List<EventHeader> filterPendingEvents(List<EventHeader> fetchedData) {
		return fetchedData.stream().filter(each -> "Y".equals(each.getIsSubmit()) && "PEND".equals(each.getStatus()))
				.collect(Collectors.toList());
	}

	private EventStatusDTO processEventDataForDashboard(List<EventHeader> eventsData) {
		EventStatusDTO obj = new EventStatusDTO();

		obj.setTotalEvents(addExtraFeildForEvents(eventsData));
		obj.setTotalEventsCount(eventsData.size());

		obj.setCompletedEvents(addExtraFeildForEvents(filterCompletedEvents(eventsData)));
		obj.setCompletedEventsCount(obj.getCompletedEvents().size());

		List<EventHeader> pendingEvents = filterPendingEvents(eventsData);
		List<EventHeader> reviewEvents = new ArrayList<>();
		List<EventHeader> approveEvents = new ArrayList<>();

		for (EventHeader eventHeader : pendingEvents) {
			List<Object[]> data = this.eventHeaderRepository
					.findReviewAndApprovalStepsByEventHeader(eventHeader.getRidEventHeader());
			if (data.get(0) != null && data.get(0)[0] != null && "Y".equals(String.valueOf(data.get(0)[0]))) {
				reviewEvents.add(eventHeader);
			} else if (data.get(0) != null && data.get(0)[1] != null && "Y".equals(String.valueOf(data.get(0)[1]))) {
				approveEvents.add(eventHeader);
			}
		}

		List<EventHeader> inputEvents = CommonUtils
				.subtractLists(CommonUtils.subtractLists(pendingEvents, reviewEvents), approveEvents);

		obj.setPendingEvents(addExtraFeildForEvents(pendingEvents));
		obj.setPendingEventsCount(pendingEvents.size());

		obj.setReviewEvents(addExtraFeildForEvents(reviewEvents));
		obj.setReviewEventsCount(obj.getReviewEvents().size());

		obj.setApproveEvents(addExtraFeildForEvents(approveEvents));
		obj.setApproveEventsCount(obj.getApproveEvents().size());

		obj.setInputEvents(addExtraFeildForEvents(inputEvents));
		obj.setInputEventsCount(obj.getInputEvents().size());

		return obj;
	}

	private NoticeStatusDTO processNoticeDataForDashboard(List<String> eventRids) {
		List<Map<String, Object>> totalNotices = new ArrayList<>();

		totalNotices.addAll(getNoticeDeliveryHistoryAsMap(eventRids));

		List<Map<String, Object>> sentNotices = new ArrayList<>();
		List<Map<String, Object>> forwardNotices = new ArrayList<>();
		List<Map<String, Object>> resendNotices = new ArrayList<>();
		List<Map<String, Object>> failedNotices = new ArrayList<>();

		for (Map<String, Object> noticeDeliveryHistory : totalNotices) {
			if ("SUCCESS".equals(noticeDeliveryHistory.get("sentStatus"))
					&& "NEW".equals(noticeDeliveryHistory.get("emailType"))) {
				sentNotices.add(noticeDeliveryHistory);

			} else if ("SUCCESS".equals(noticeDeliveryHistory.get("sentStatus"))
					&& "FORWARD".equals(noticeDeliveryHistory.get("emailType"))) {
				forwardNotices.add(noticeDeliveryHistory);
			} else if ("SUCCESS".equals(noticeDeliveryHistory.get("sentStatus"))
					&& "RESEND".equals(noticeDeliveryHistory.get("emailType"))) {
				resendNotices.add(noticeDeliveryHistory);
			} else if ("FAIL".equals(noticeDeliveryHistory.get("sentStatus"))) {
				failedNotices.add(noticeDeliveryHistory);
			}
		}

		NoticeStatusDTO obj1 = new NoticeStatusDTO();
		obj1.setTotalNotices(totalNotices);
		obj1.setTotalNoticesCount(obj1.getTotalNotices().size());

		obj1.setSentNotices(sentNotices);
		obj1.setSentNoticesCount(obj1.getSentNotices().size());

		obj1.setForwardNotices(forwardNotices);
		obj1.setForwardNoticesCount(obj1.getForwardNotices().size());

		obj1.setResendNotices(resendNotices);
		obj1.setResendNoticesCount(obj1.getResendNotices().size());

		obj1.setFailedNotices(failedNotices);
		obj1.setFailedNoticesCount(obj1.getFailedNotices().size());

		return obj1;
	}

	public List<Map<String, Object>> getNoticeDeliveryHistoryAsMap(List<String> eventRids) {
		List<Object[]> results = noticeDeliveryHistoryRepository.findCustomNoticeDeliveryHistory(eventRids);
		List<Map<String, Object>> mapList = new ArrayList<>();

		for (Object[] result : results) {
			Map<String, Object> rowMap = new HashMap<>();
			rowMap.put("sentStatus", result[0]);
			rowMap.put("emailType", result[1]);
			rowMap.put("eventHeaderRid", result[2]);
			rowMap.put("noticeTemplateRid", result[3]);
			rowMap.put("eventStatus", result[4]);
			rowMap.put("loanRid", result[5]);
			rowMap.put("creationTimeStamp", result[6]);

			rowMap.put("eventType", "Pre-Advice");
			rowMap.put("type", "advices");
			rowMap.put("category", "PEND".equals((String) result[4]) ? "pend" : "comp");

			mapList.add(rowMap);
		}

		return mapList;
	}

//	@Override
//	public Response getQueueStatistics(Object object) {
//
//		String preAdviceEventRid = "001EVEYORCIPRH00000012810";
//
//		CommonFields field = commonUtils.getCommonFields(object);
//		if (!Constants.SUCCESS.equals(field.getMsg())) {
//			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
//			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
//					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
//		}
//		String userRid = field.getUserRid();
//
//		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
//		auditObject.setCreateUserId(userRid);
//		commonUtils.createAuditRecord(
//				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
//						.eventRid(null).userRid(userRid).activityCode("QUESTATS").activityName("Get Queue Statistics")
//						.activityDescription("This api is used to get the queue statistics").build(),
//				auditObject, "CRE");
//		Map<String, Object> map = CommonUtils.getMap(object);
//
//		String moduleRid = (String) map.get("moduleRid");
//		String subModuleRid = (String) map.get("subModuleRid");
//
//		log.info("Module RID: {}, Submodule RID: {}", moduleRid, subModuleRid);
//
//		List<String> completedEvents = this.eventHeaderRepository.findEventHeadersByEventRidAndStatus(preAdviceEventRid,
//				Arrays.asList("COMP", "ACTIV"));
//		List<String> pendingEvents = this.eventHeaderRepository.findEventHeadersByEventRidAndStatus(preAdviceEventRid,
//				Arrays.asList("PEND"));
//		
//		List<String> abortedEvents = this.eventHeaderRepository.findEventHeadersByEventRidAndStatus(preAdviceEventRid,
//				Arrays.asList("ABORT"));
//
//		List<String> reviewEvents = new ArrayList<>();
//		List<String> approveEvents = new ArrayList<>();
//		List<String> savedEvents = new ArrayList<>();
//		List<String> inputByRejectionEvents = new ArrayList<>();
//
//		PreAdviceQueueStatisticsDTO result = new PreAdviceQueueStatisticsDTO();
//
//		for (String eventHeader : pendingEvents) {
//
//			int count = this.eventStepHistoryRepository.findCountBasedOnEventHeaderRid(eventHeader);
//			if (count > 0) {
//				List<Object[]> data = this.eventHeaderRepository.findReviewAndApprovalStepsByEventHeader(eventHeader);
//
//				if (data!=null && !data.isEmpty() &&data.get(0) != null) {
//					Object[] obj = data.get(0);
//					if (obj[0] != null && "Y".equals(String.valueOf(obj[0]))) {
//						reviewEvents.add(eventHeader);
//					} else if (obj[1] != null && "Y".equals(String.valueOf(obj[1]))) {
//						approveEvents.add(eventHeader);
//					} else {
//						inputByRejectionEvents.add(eventHeader);
//					}
//				}
//
//			} else {
//				savedEvents.add(eventHeader);
//			}
//		}
//
//		Map<String, Integer> workflowStatus = new HashMap<>();
//		workflowStatus.put("inputCount", savedEvents.size() + inputByRejectionEvents.size());
//		workflowStatus.put("pendingApprovalCount", approveEvents.size() + reviewEvents.size());
//		workflowStatus.put("completedCount", completedEvents.size());
//		result.setWorkflowStatus(workflowStatus);
//
//		Map<String, Integer> eventStatus = new HashMap<>();
//		eventStatus.put("pendingCount", pendingEvents.size());
//		eventStatus.put("completedCount", completedEvents.size());
//		result.setEventStatus(eventStatus);
//
//		Map<String, Integer> queueStatus = new HashMap<>();
//		queueStatus.put("waitingForApprovalCount", approveEvents.size() + reviewEvents.size());
//		queueStatus.put("inputCount", savedEvents.size());
//		queueStatus.put("rejectionCount", inputByRejectionEvents.size());
//		result.setQueueStatus(queueStatus);
//		
//		
//		result.setInputQueueCount(savedEvents.size() + inputByRejectionEvents.size());	
//		result.setApprovalQueueCount(approveEvents.size() + reviewEvents.size());
//		result.setCompleteQueueCount(completedEvents.size());
//		result.setAbortQueueCount(abortedEvents.size());
//		
//		
//		log.info("Statistics : {} ",result);	
//		return CommonUtils.successResponse("Pre-Advice queue data fetched successfully", result);
//	}
//	
	
	@Override
	public Response getQueueStatistics(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("QUESTATS").activityName("Get Queue Statistics")
						.activityDescription("This api is used to get the queue statistics").build(),
				auditObject, "CRE");
		Map<String, Object> map = CommonUtils.getMap(object);

		String moduleRid = (String) map.get("moduleRid");
		String subModuleRid = (String) map.get("subModuleRid");

		log.info("Module RID: {}, Submodule RID: {}", moduleRid, subModuleRid);

//		List<PreAdviceQueueViewDTO> completedEvents = this.preAdviceQueueRepository.findByEventStatus("Completed");
		
		long completedEventsCount = this.preAdviceQueueRepository.countByEventStatus("Completed");
		
//		List<PreAdviceQueueViewDTO> abortedEvents = this.preAdviceQueueRepository.findByEventStatus("Aborted");
		
		long abortedEventsCount = this.preAdviceQueueRepository.countByEventStatus("Aborted");
		
//		List<PreAdviceQueueViewDTO> approvalEvents = this.preAdviceQueueRepository
//				.findByEventStatusInAndWorkflowStatusIn(Arrays.asList("Pending"), Arrays.asList("Review","Approval"));
		
		
		long approvalEventsCount = this.preAdviceQueueRepository
				.countByEventStatusInAndWorkflowStatusIn(Arrays.asList("Pending"), Arrays.asList("Review","Approval"));

//		List<PreAdviceQueueViewDTO> savedEvents = this.preAdviceQueueRepository
//				.findByEventStatusInAndWorkflowStatusIn(Arrays.asList("Pending"), Arrays.asList("Input"));
		
		long savedEventsCount = this.preAdviceQueueRepository
				.countByEventStatusInAndWorkflowStatusIn(Arrays.asList("Pending"), Arrays.asList("Input"));

//		List<PreAdviceQueueViewDTO> inputByRejectionEvents = this.preAdviceQueueRepository
//				.findByEventStatusInAndWorkflowStatusIn(Arrays.asList("Rejected"), Arrays.asList("Input"));
		
		long inputByRejectionEventsCount = this.preAdviceQueueRepository
				.countByEventStatusInAndWorkflowStatusIn(Arrays.asList("Rejected"), Arrays.asList("Input"));

		PreAdviceQueueStatisticsDTO result = new PreAdviceQueueStatisticsDTO();

		Map<String, Long> workflowStatus = new HashMap<>();
		workflowStatus.put("inputCount", savedEventsCount + inputByRejectionEventsCount);
		workflowStatus.put("pendingApprovalCount", approvalEventsCount);
		workflowStatus.put("completedCount", completedEventsCount);
		result.setWorkflowStatus(workflowStatus);

		Map<String, Long> eventStatus = new HashMap<>();
		eventStatus.put("pendingCount",
				savedEventsCount + inputByRejectionEventsCount + approvalEventsCount);
		eventStatus.put("completedCount", completedEventsCount);
		result.setEventStatus(eventStatus);

		Map<String, Long> queueStatus = new HashMap<>();
		queueStatus.put("waitingForApprovalCount", approvalEventsCount);
		queueStatus.put("inputCount", savedEventsCount);
		queueStatus.put("rejectionCount", inputByRejectionEventsCount);
		result.setQueueStatus(queueStatus);

		result.setInputQueueCount(savedEventsCount + inputByRejectionEventsCount);
		result.setApprovalQueueCount(approvalEventsCount);
		result.setCompleteQueueCount(completedEventsCount);
		result.setAbortQueueCount(abortedEventsCount);

		log.info("Statistics : {} ", result);
		return CommonUtils.successResponse("Pre-Advice queue data fetched successfully", result);
	}

	@Override
	public Response getQueueDashBoardData(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODKQOXF2PH00000012520").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("QUEUEDATA").activityName("Get Queue Data")
						.activityDescription("This api is used to get the queue data").build(),
				auditObject, "CRE");

		List<PreAdviceQueueViewDTO> fetchedData = this.preAdviceQueueRepository.findAll();

		List<PreAdviceQueueViewDTO> input = new ArrayList<>();
		List<PreAdviceQueueViewDTO> pendingForApproval = new ArrayList<>();
		List<PreAdviceQueueViewDTO> complete = new ArrayList<>();
		List<PreAdviceQueueViewDTO> abort = new ArrayList<>();

		for (PreAdviceQueueViewDTO preAdviceQueue : fetchedData) {
			if ("Aborted".equals(preAdviceQueue.getEventStatus())) {
				abort.add(preAdviceQueue);
			} else if ("Completed".equals(preAdviceQueue.getEventStatus())) {
				complete.add(preAdviceQueue);

			} else if ("Pending".equals(preAdviceQueue.getEventStatus())
					&& ("Approval".equals(preAdviceQueue.getWorkflowStatus())
							|| "Review".equals(preAdviceQueue.getWorkflowStatus()))) {
				pendingForApproval.add(preAdviceQueue);
			} else {
				input.add(preAdviceQueue);
			}
		}

		PreAdviceQueueDataDTO result = new PreAdviceQueueDataDTO();
		result.setPendingQueueInputDataCount(input.size());
		result.setPendingQueueInputData(input);

		result.setPendingQueueApprovalDataCount(pendingForApproval.size());
		result.setPendingQueueApprovalData(pendingForApproval);

		result.setEventStatusCompleteDataCount(complete.size());
		result.setEventStatusCompleteData(complete);

		result.setEventStatusAbortDataCount(abort.size());
		result.setEventStatusAbortData(abort);
		log.info("Counts : "+input.size()+" "+pendingForApproval.size()+" "+complete.size()+" "+abort.size());	
		return CommonUtils.successResponse("Pre-Advice queue data fetched successfully", result);
	}

	@Override
	public Response getQueueDashBoardDataBasedOnStatus(Object object) {

		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		Audit auditObject = CommonUtils.extractObject(object, Audit.class);
		auditObject.setCreateUserId(userRid);
		commonUtils.createAuditRecord(Audit.builder().moduleRid("001MODKQOXF2PH00000012520")
				.subModuleRid("001SUM76DMPQ2700000011980").eventRid(null).userRid(userRid).activityCode("QUEUEDATA")
				.activityName("Get Queue Data").activityDescription("This api is used to get the queue data").build(),
				auditObject, "CRE");

		Map<String, Object> map = CommonUtils.getMap(object);

		String status = (String) map.get("status");

		List<PreAdviceQueueViewDTO> result = new ArrayList<>();

		if ("Abort".equals(status)) {
			result = this.preAdviceQueueRepository.findByEventStatus("Aborted");
		} else if ("Complete".equals(status)) {
			result = this.preAdviceQueueRepository.findByEventStatus("Completed");
		} else if ("Approval".equals(status)) {

			result = this.preAdviceQueueRepository.findByEventStatusInAndWorkflowStatusIn(Arrays.asList("Pending"),
					Arrays.asList("Approval", "Review"));
		}

		else if ("Input".equals(status)) {
			result = this.preAdviceQueueRepository.findByEventStatusInAndWorkflowStatusIn(
					Arrays.asList("Pending", "Rejected"), Arrays.asList("Input"));
		}
		String msg = "Pre-Advice " + status + " queue data fetched successfully";
		log.info("Count of "+	status +" : "+result.size());

		log.info(msg);
		return CommonUtils.successResponseList(msg, result);
	}

}
