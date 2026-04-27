package com.finexcore.fcls.usc.service.impl;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.finexcore.fcls.usc.config.AppConfig;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.Loans;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.model.CommonFields;
import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.LiqAccrualCycleDTO;
import com.finexcore.fcls.usc.data.model.LiqAdditionalData;
import com.finexcore.fcls.usc.data.model.LiqBaseRateDetails;
import com.finexcore.fcls.usc.data.model.LiqBorrowerDTO;
import com.finexcore.fcls.usc.data.model.LiqConsolidateAccrualCycle;
import com.finexcore.fcls.usc.data.model.LiqFacilityAdditionalData;
import com.finexcore.fcls.usc.data.model.LiqFacilityRepricingFrequenciesList;
import com.finexcore.fcls.usc.data.model.LiqFaxNumber;
import com.finexcore.fcls.usc.data.model.LiqLenderDTO;
import com.finexcore.fcls.usc.data.model.LiqLenderIntrestDTO;
import com.finexcore.fcls.usc.data.model.LiqLenderRepaymentConsolidationDTO;
import com.finexcore.fcls.usc.data.model.LiqLenderShareDetailsDTO;
import com.finexcore.fcls.usc.data.model.LiqLenderShareLineItems;
import com.finexcore.fcls.usc.data.model.LiqListOfConsolidatedLoans;
import com.finexcore.fcls.usc.data.model.LiqLoanAdditionalData;
import com.finexcore.fcls.usc.data.model.LiqLoanCodes;
import com.finexcore.fcls.usc.data.model.LiqLoanDTO;
import com.finexcore.fcls.usc.data.model.LiqLoanGeneralDTO;
import com.finexcore.fcls.usc.data.model.LiqLoanLenderRepaymentDTO;
import com.finexcore.fcls.usc.data.model.LiqLoanRates;
import com.finexcore.fcls.usc.data.model.LiqLoanRepaymentDTO;
import com.finexcore.fcls.usc.data.model.LiqRemittanceInstructions;
import com.finexcore.fcls.usc.data.model.LiqRepaymentDTO;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.FilterConditionRepository;
import com.finexcore.fcls.usc.repository.LoanRepository;
import com.finexcore.fcls.usc.repository.UserTablePreferenceRepository;
import com.finexcore.fcls.usc.service.LoanIqService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.FilterEvaluator;
import com.finexcore.fcls.usc.utils.MsgID;

import jakarta.transaction.Transactional;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LoanIqServiceImpl implements LoanIqService {

	private final AppConfig appConfig;
	private final MsgConfigService msgService;
	private final CommonUtils commonUtils;
	private final PropertiesConfig prop;
	private final LoanRepository loanRepository;
	private final ReferenceFormatServiceImpl referenceFormatImpl;
	private final RuleEngineServiceImpl ruleEngineServiceImpl;
	private final FilterConditionRepository filterConditionRepository;
	private final UserTablePreferenceRepository userTablePreferenceRepository;

//	private final Map<String, String> arrPricingOptionMapping = new HashMap<>() {{
//        put("CIARR", "Compounded In Arrears");
//        put("DRTWC", "Daily Rate With Compounding");
//        put("SIARR", "Simple ARR");
//        put("SAVRG", "Simple Average");
//    }};	

	@Override
	public Response getAllLoans() {
		List<Loans> fetchedData = this.loanRepository.findAll();
		if (fetchedData.isEmpty()) {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Bank");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponse(msgConfig.getDesc(), null);
		} else {
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Banks");
			log.info(msgConfig.getDesc());
			return CommonUtils.successResponseList(msgConfig.getDesc(), fetchedData);
		}

	}

	@Override
	public Response getFilteredLoans(Object object) {

		Map<String, Object> map = CommonUtils.getMap(object);
		String msg = "Fetched the Loans filtered data successfully";
		CommonFields field = commonUtils.getCommonFields(object);
		if (!Constants.SUCCESS.equals(field.getMsg())) {
			MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, field.getMsg());
			return CommonUtils.failResponse(InternalMsgRespEnum.FAILVAL, StatusRespError.builder()
					.msgType(msgResp.getMsgType()).msgCodeId(msgResp.getId()).msgDisplay(msgResp.getDesc()).build());
		}
		String userRid = field.getUserRid();

		String subModuleRid = (String) map.get("subModuleRid");
		String filterRid = (String) map.get("filterRid");
		UserTableFilter userFilter = CommonUtils.extractObject(object, UserTableFilter.class);
		userFilter.setCreateUserId(userRid);

		commonUtils.createAuditRecord(
				Audit.builder().moduleRid("001MODPGLMRM8S00000012590").subModuleRid("001SUM76DMPQ2700000011980")
						.eventRid(null).userRid(userRid).activityCode("LOANFLTDTA")
						.activityName("Fetch Loan filtered data")
						.activityDescription("This api is used to fetch the filtered data of Loans").build(),
				userFilter, "CRE");

		List<Loans> entireData = this.loanRepository.findAll();

		UserTableFilter filter = commonUtils.filterAnalyzer(userRid, subModuleRid, filterRid);

		if (filter != null) {
			List<Loans> filteredData = null;
			List<FilterCondition> filterConditions = this.filterConditionRepository.findByUserTableFilterRid(filter);
			if (!filterConditions.isEmpty()) {
				FilterEvaluator<Loans> filterEvaluator = new FilterEvaluator<>(filterConditions);
				filteredData = loanRepository.findAll(filterEvaluator.buildSpecification());
			} else {
				filteredData = entireData;
			}
			List<UserTablePreference> preferences = this.userTablePreferenceRepository
					.findByUserTableFilterRid(filter.getUserTableFilterRid());
			if (!preferences.isEmpty()) {
				List<String> columnNames = preferences.stream().map(each -> each.getFieldCode())
						.collect(Collectors.toList());
				List<Map<String, Object>> filterEntities = CommonUtils.filterEntities(filteredData, columnNames);
				log.info(msg);
				return CommonUtils.successResponseList(msg, filterEntities);
			}
			log.info(msg);
			return CommonUtils.successResponseList(msg, filteredData);

		} else {
			log.info("Fetched the banks data successfully");
			return CommonUtils.successResponse("Fetched the banks data successfully", entireData);
		}

	}

	public Response getLoanData(Object req)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {

		log.info("Liq - get Loan Details Started");
		Map<String, Object> map = CommonUtils.getMap(req);
		Object reqObject = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		String loanRid = (String) map.get("loanRid");
		String arrPricingOptions = prop.getPricingOptions().get("arr");
		String rateBasisFromProp = prop.getRateBasis().get("mappings");
		Map<String, Integer> rateBasisMap = new HashMap<>();

		log.info("Loan Rid : " + loanRid);

		if (rateBasisFromProp != null) {
			String[] entries = rateBasisFromProp.split(",");
			for (String entry : entries) {
				String[] parts = entry.split(":");
				rateBasisMap.put(parts[0], Integer.parseInt(parts[1]));
			}
		}

		List<String> arrPricingOptionsList = Arrays.asList(arrPricingOptions.split(","));
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		if (loanRid == null || loanRid.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Laon Rid");
			StatusRespError errorBuild = StatusRespError.builder().msgType(msgConfig1.getMsgType())
					.msgCodeId(msgConfig1.getId()).msgDisplay(msgConfig1.getDesc()).build();
			log.error("Error occurred : {}", errorBuild);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERRORNORES, errorBuild);
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		Audit audit = CommonUtils.extractObject(req, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("module rid").subModuleRid("sub module rid")
				.eventRid(null).userRid(userRid).activityCode("FETREPDET").activityName("Get Loan Lender Details")
				.activityDescription("Get Loan Lender Details from Loan Iq").build(), audit, "GET");

		LiqLoanDTO loanDTO = new LiqLoanDTO();
		LiqAdditionalData additionalData = new LiqAdditionalData();
		loanDTO.setLoanGeneralDetails(getLoanDetails(loanRid));
		loanDTO.setFrequencies(getFacilityRepricingFrequency(loanRid));
		loanDTO.setLenderLineItems(getLenderShareLineItems(loanRid));
		loanDTO.setLenderDetails(getLoanLenderDetails(loanRid));
		loanDTO.setConsolidateAccrualCycle(getConsolidateAccrualCycle(loanRid));
		loanDTO.setRepaymentDetails(getLoanRepaymentDetails(loanRid));
		loanDTO.setAccrualCycleDetails(getLoanAccrualCycleDetails(loanRid));
		loanDTO.setBaseRateDetails(getLoanBaseRateDetails(loanRid));
		loanDTO.setBorrowerDetails(getBorrowerDetails(loanRid));
		loanDTO.setRatesDetails(getLoanRatesDetails(loanRid));
		loanDTO.setCodesDetails(getLoanCodesDetails(loanRid));
		loanDTO.setLenderRepaymentConsolidation(getLenderRepaymentConsolidation(loanRid));
		additionalData.setLoanAdditionalData(getLoanAdditionalDetails(loanRid));
		additionalData.setFacilityAdditionalData(getFacilityAdditionalDetails(loanRid));
		loanDTO.setAdditionalData(additionalData);
//		List <LiqFaxNumber> faxNumbers = new ArrayList<>();
		if (arrPricingOptionsList.size() > 0) {
			loanDTO.getLoanGeneralDetails().setAllPricingOptions(arrPricingOptionsList);
		}
		if (rateBasisMap.size() > 0 && loanDTO.getRatesDetails() != null) {
			String rateBasis = loanDTO.getRatesDetails().getRateBasisDescription();
			if (rateBasisMap.containsKey(rateBasis))
				loanDTO.getLoanGeneralDetails().setRateBasisDays(rateBasisMap.get(rateBasis));
			else
				loanDTO.getLoanGeneralDetails().setRateBasisDays(360);
		}
		if (loanDTO.getAdditionalData().getFacilityAdditionalData().getFacilityType() != null) {
			String facilityType = loanDTO.getAdditionalData().getFacilityAdditionalData().getFacilityType()
					.replaceAll(" ", "");
			loanDTO.getAdditionalData().getFacilityAdditionalData().setFacilityType(facilityType);

		}
		if (loanDTO.getLoanGeneralDetails().getAccountType() != null) {
			boolean containsDDA = loanDTO.getLoanGeneralDetails().getAccountType().stream()
					.anyMatch(account -> "DDA".equals(account.getRemittanceMethod()));
			loanDTO.getLoanGeneralDetails().setFabAccountAvailable(containsDDA);
		}
		loanDTO.getBorrowerDetails().setPreAdiviceRemittanceInstructions(
				extractRemittanceForCurrency(loanDTO.getBorrowerDetails().getRemittanceInstructions(),
						loanDTO.getLoanGeneralDetails().getCurrency()));
		List<LiqLenderShareDetailsDTO> finalLenderDetailsList = new ArrayList<>();
		if (loanDTO.getLoanGeneralDetails().getPricingOption() != null) {
			loanDTO.getLoanGeneralDetails()
					.setPricingoptiondesc(loanDTO.getLoanGeneralDetails().getPricingoptiondesc());
		}
		if (loanDTO.getLoanGeneralDetails().getAlternateReferenceRatesCalcMethod() != null) {
			loanDTO.getLoanGeneralDetails().setArrPricingOptionDesc(
					prop.getRateType().get(loanDTO.getLoanGeneralDetails().getAlternateReferenceRatesCalcMethod()));
		} else {
			log.debug("Liq - getAlternateReferenceRatesCalcMethod is null");
		}
		
	

		List<String> consolidatedLoanRids = new ArrayList<>();

		if (arrPricingOptionsList.contains(loanDTO.getLoanGeneralDetails().getPricingOption())) {
			log.debug("Liq - Fetched Loan is ARR Loan");
			consolidatedLoanRids.add(loanRid);
		} else {
			log.debug("Liq - Fetched Loan is Non ARR Loan");
			if (loanDTO.getConsolidateAccrualCycle() != null) {
				if (loanDTO.getConsolidateAccrualCycle().getLoans() != null) {
					for (LiqListOfConsolidatedLoans loan : loanDTO.getConsolidateAccrualCycle().getLoans()) {
						if (loan != null) {
							if (loan.getRepricingDate().equals(loanDTO.getLoanGeneralDetails().getRepricingDate())
									&& loan.getCurrency().equals(loanDTO.getLoanGeneralDetails().getCurrency())
									&& !arrPricingOptionsList.contains(loan.getPricingOptions())) {
								consolidatedLoanRids.add(loan.getLoanRid());

							}
						}
					}
				}

			}
		}
		log.debug("Liq - Consolidated Loan Rids : " + consolidatedLoanRids);

		if (loanDTO.getLenderRepaymentConsolidation() != null) {
			String repricingDate = loanDTO.getLenderRepaymentConsolidation().getRepricingDate();
			if (loanDTO.getLenderRepaymentConsolidation().getLoanLenderRepayment() != null) {
				List<LiqLenderShareDetailsDTO> lenderDetails = loanDTO.getLenderRepaymentConsolidation().getLoanLenderRepayment().stream()
							.filter(lender -> lender.getLoanRid().equals(loanRid)).findFirst().get().getLenderShareDetails();
				for (LiqLenderShareDetailsDTO lenderObject : lenderDetails) {

					double sum = 0;
					double remainingSum = 0;
					double interestSum = 0;
					String lenderRid = lenderObject.getLenderRid();
					String lenderLocation=lenderObject.getLenderLocation();
					LiqLenderShareDetailsDTO finalLenderDetails = new LiqLenderShareDetailsDTO();
					if (loanDTO.getLenderRepaymentConsolidation().getLoanLenderRepayment() != null) {
						for (LiqLoanLenderRepaymentDTO loanLenderRepayment : loanDTO.getLenderRepaymentConsolidation()
								.getLoanLenderRepayment()) {

							if (consolidatedLoanRids.contains(loanLenderRepayment.getLoanRid())) {
								if (loanLenderRepayment.getLenderShareDetails() != null) {
									double lenderSharePercent = loanLenderRepayment.getLenderShareDetails().stream()
										    .filter(lender -> lender.getLenderRid().equals(lenderRid) && lender.getLenderLocation().equals(lenderLocation))
										    .findFirst()
										    .get()
										    .getLenderSharePercent();

									if (loanLenderRepayment != null && loanLenderRepayment.getLoanRepayment() != null) {
										Optional<LiqLoanRepaymentDTO> matchedUnpaidPrincipal = loanLenderRepayment
												.getLoanRepayment().stream().filter(loanRepayment -> loanRepayment
														.getEffectiveDate().equals(repricingDate))
												.findFirst();
										if (matchedUnpaidPrincipal.isPresent()) {
											if (loanLenderRepayment != null
													&& loanLenderRepayment.getLenderIntrest() != null) {

												double totalLenderInterest = loanLenderRepayment.getLenderIntrest()
													    .stream()
													    .filter(lender -> lender.getLenderRid().equals(lenderRid) 
													        && lender.getAccrualDueDate().equals(repricingDate) 
													        && lender.getLenderLocation().equals(lenderLocation))
													    .mapToDouble(LiqLenderIntrestDTO::getIntrestAmount)
													    .sum();

												interestSum += totalLenderInterest;

											}
											sum += (matchedUnpaidPrincipal.get().getUnpaidPrincipal())
													* lenderSharePercent;
											remainingSum += (matchedUnpaidPrincipal.get().getRemainingBalance())
													* lenderSharePercent;
											finalLenderDetails = lenderObject;
											finalLenderDetails.setTotalPrincipalAmount(sum);
											finalLenderDetails.setTotalInterestAmount(interestSum);
											finalLenderDetails.setTotalRemainingBalance(remainingSum);
										} else {
											if (loanLenderRepayment.getLenderIntrest() != null) {
												double totalLenderInterest = loanLenderRepayment.getLenderIntrest()
													    .stream()
													    .filter(lender -> lender.getLenderRid().equals(lenderRid) 
													        && lender.getAccrualDueDate().equals(repricingDate) 
													        && lender.getLenderLocation().equals(lenderLocation))
													    .mapToDouble(LiqLenderIntrestDTO::getIntrestAmount)
													    .sum();
												interestSum += totalLenderInterest;
												finalLenderDetails = lenderObject;
												finalLenderDetails.setTotalInterestAmount(interestSum);
											}

										}
									} else {
										if (loanLenderRepayment != null
												&& loanLenderRepayment.getLenderIntrest() != null) {

											double totalLenderInterest = loanLenderRepayment.getLenderIntrest()
												    .stream()
												    .filter(lender -> lender.getLenderRid().equals(lenderRid) 
												        && lender.getAccrualDueDate().equals(repricingDate) 
												        && lender.getLenderLocation().equals(lenderLocation))
												    .mapToDouble(LiqLenderIntrestDTO::getIntrestAmount)
												    .sum();
											interestSum += totalLenderInterest;
											finalLenderDetails = lenderObject;
											finalLenderDetails.setTotalInterestAmount(interestSum);
										}
									}
								} else {
									String loanRidWOLenderDetails = loanLenderRepayment.getLoanRid();
									consolidatedLoanRids.remove(loanRidWOLenderDetails);
								}
							}
						}
					}
					finalLenderDetailsList.add(finalLenderDetails);

				}
			}
		} else {
			log.debug("Liq - loanDTO.getLenderRepaymentConsolidation() is null ");
		}

		if (finalLenderDetailsList.size() > 0) {
			loanDTO.setLenderShareDetails(finalLenderDetailsList);
		} else {
			log.debug("Liq - finalLenderDetailsList.size() is empty");
		}

//		if (loanDTO.getConsolidateAccrualCycle() != null) {
//			String repricingDate = loanDTO.getLoanGeneralDetails().getRepricingDate();
//			if (repricingDate != null && !repricingDate.isBlank() && !arrPricingOptions.contains(loanDTO.getLoanGeneralDetails().getPricingOption())) {
//				loanDTO.setMaturingFacilityLoanRids(loanDTO.getConsolidateAccrualCycle().getLoans().stream().filter(
//						loan -> !loan.getLoanRid().equals(loanRid) && loan.getRepricingDate().equals(repricingDate))
//						.map(LiqListOfConsolidatedLoans::getLoanRid).collect(Collectors.joining(",")));
//
//			}
//		} else {
//			log.debug("Liq - loanDTO.getConsolidateAccrualCycle() no Loan is consolidated");
//		}
//		String repDate = loanDTO.getLoanGeneralDetails().getRepricingDate();
//		loanDTO.getConsolidateAccrualCycle().setLoans(loanDTO.getConsolidateAccrualCycle().getLoans().stream().filter(
//						loan -> !loan.getLoanRid().equals(loanRid) && loan.getRepricingDate().equals(repDate))
//						.collect(Collectors.toList()));
//		loanDTO = addAdditionalData(loanDTO);
		List<String> fclsLoanRids = new ArrayList<>();
		for (LiqListOfConsolidatedLoans consolidatedLoan : loanDTO.getConsolidateAccrualCycle().getLoans()) {
			String repricingDate = loanDTO.getLoanGeneralDetails().getRepricingDate();
			String loanCurrency = consolidatedLoan.getCurrency();
			if (repricingDate.equals(consolidatedLoan.getRepricingDate()) && loanCurrency.equals(loanDTO.getLoanGeneralDetails().getCurrency())) {
			   if(consolidatedLoanRids.contains(consolidatedLoan.getLoanRid())){
				Loans loanEntity = this.loanRepository.findByLegacyRid(consolidatedLoan.getLoanRid());
				if (loanEntity == null) {
					Loans loanData = new Loans();
					loanData.setLegacyRid(consolidatedLoan.getLoanRid());
					loanData.setLegacyReference(consolidatedLoan.getAlias());
					loanData.setLoanReference(
							this.referenceFormatImpl.generateReferenceNumberBackend("001MODPGLMRM8S00000012590",
									"001SUM76DMPQ2700000011980", CommonUtils.getMap(loanDTO.getLoanGeneralDetails())));

					loanData.setFacilityName(loanDTO.getLoanGeneralDetails().getFacilityName());
					loanData.setDealName(loanDTO.getLoanGeneralDetails().getDealName());
					loanData.setCustomerShortName(loanDTO.getLoanGeneralDetails().getBorrowerShortName());
					loanData.setCurrency(loanCurrency);
					loanData.setCreateTimestamp(LocalDateTime.now());
					loanData.setCreateUserId(appConfig.convertUserIdToUserRid(userId));

					loanData = this.loanRepository.save(loanData.createNewInstance());
					if (loanRid.equals(consolidatedLoan.getLoanRid())) {
						loanDTO.setLoanFclsRid(loanData.getLoanRid());
						loanDTO.setLoanRid(loanRid);
						loanDTO.setFclsLoanReferenceNumber(loanData.getLoanReference());
					}
					fclsLoanRids.add(loanData.getLoanRid());
				} else {
					updateLoanTable(loanEntity, loanDTO , loanCurrency);
					fclsLoanRids.add(loanEntity.getLoanRid());
					if (loanRid.equals(consolidatedLoan.getLoanRid())) {
						loanDTO.setLoanFclsRid(loanEntity.getLoanRid());
						loanDTO.setLoanRid(loanRid);
						loanDTO.setFclsLoanReferenceNumber(loanEntity.getLoanReference());
					}
				}
			   }
			}
		}
		loanDTO.setConsolidatedRids(consolidatedLoanRids);
//		consolidatedLoanRids.remove(loanRid);		
		loanDTO.setMaturingFacilityLoanRids(String.join(",",consolidatedLoanRids));	
		if (!fclsLoanRids.isEmpty()) {
			loanDTO.setMaturingFacilityFclsRids(fclsLoanRids);
		} else {
			log.debug("Liq - fclsLoanRids.isEmpty() is empty");
		}

		if (CommonUtils.isNull(loanDTO)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Loan Details");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		} else {
			log.debug("Liq - loanDTO is null");
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Loan Details");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), loanDTO);

	}

	private void updateLoanTable(Loans loanEntity, LiqLoanDTO loanDTO, String loanCurrency) {
		loanEntity.setFacilityName(loanDTO.getLoanGeneralDetails().getFacilityName());
		loanEntity.setDealName(loanDTO.getLoanGeneralDetails().getDealName());
		loanEntity.setCustomerShortName(loanDTO.getLoanGeneralDetails().getBorrowerShortName());
		loanEntity.setCurrency(loanCurrency);
		this.loanRepository.save(loanEntity);
	}

	public static List<Map<String, String>> extractRemittanceForCurrency(LiqRemittanceInstructions instructions,
			String currencyCode) {
		// Convert currency code to camel case (e.g., USD -> Usd)
		String camelCaseCurrencyCode = convertToCamelCase(currencyCode);

		// Construct the field name
		String fieldName = "preAdviceRi" + camelCaseCurrencyCode;

		try {
			// Get the field using reflection
			Field field = LiqRemittanceInstructions.class.getDeclaredField(fieldName);

			// Ensure the field is accessible
			field.setAccessible(true);

			// Get the value of the field
			Object value = field.get(instructions);

			// Cast the value to the expected type and return it
			return Optional.ofNullable((List<Map<String, String>>) value).orElse(List.of());

		} catch (NoSuchFieldException | IllegalAccessException e) {
			// Handle exceptions and return an empty list if field not found or inaccessible
			return List.of();
		}
	}

	/**
	 * Converts a string to camel case.
	 *
	 * @param str The string to convert.
	 * @return The camel case version of the string.
	 */
	private static String convertToCamelCase(String str) {
		if (str == null || str.isEmpty()) {
			return str;
		}
		// Convert the first character to uppercase and the rest to lowercase
		return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
	}
	
	public Response getLoanGeneralDetails(Object req)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object reqObject = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		String loanRid = (String) map.get("loanRid");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		if (loanRid == null || loanRid.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Loan Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		Audit audit = CommonUtils.extractObject(req, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("module rid").subModuleRid("sub module rid")
				.eventRid(null).userRid(userRid).activityCode("FETREPDET").activityName("Get Loan Lender Details")
				.activityDescription("Get Loan Lender Details from Loan Iq").build(), audit, "GET");

		LiqLoanGeneralDTO generalDetails = getLoanDetails(loanRid);

//			loanDTO = addAdditionalData(loanDTO);

		if (CommonUtils.isNull(generalDetails)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Loan Details");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Loan Details");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), generalDetails);

	}


	public Response getContactDetails(Object req)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
		Map<String, Object> map = CommonUtils.getMap(req);
		Object reqObject = map.get(Constants.DATA_ENTITY);
		String userId = (String) map.get("userId");
		String loanRid = (String) map.get("loanRid");
		if (userId == null || userId.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "User ID");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		if (loanRid == null || loanRid.isBlank()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Loan Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		String userRid = appConfig.convertUserIdToUserRid(userId);
		// String suppressWarnings = (String) map.get("suppressWarnings");//uncomment
		// when needed
		Audit audit = CommonUtils.extractObject(req, Audit.class);
		audit.setUserRid(userRid);

		commonUtils.createAuditRecord(Audit.builder().moduleRid("module rid").subModuleRid("sub module rid")
				.eventRid(null).userRid(userRid).activityCode("FETREPDET").activityName("Get Loan Lender Details")
				.activityDescription("Get Loan Lender Details from Loan Iq").build(), audit, "GET");

		LiqBorrowerDTO borrowerDetails = getBorrowerDetails(loanRid);

//			loanDTO = addAdditionalData(loanDTO);

		if (CommonUtils.isNull(borrowerDetails)) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_43, "Loan Details");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}

		MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_49, "Loan Details");
		log.info(msgConfig.getDesc());
		return CommonUtils.successResponse(msgConfig.getDesc(), borrowerDetails);

	}

	public List<LiqLenderDTO> getLoanLenderDetails(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Lender Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/lenderDetails.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				log.debug("Liq - xml String is null " + strXml);
				throw new Exception();
			}
			log.debug("Liq - Loan Lender Details - Source response " + strXml);

			List<LiqLenderDTO> fetchedLoanData = convertXmlToList(strXml, LiqLenderDTO.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Lender Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Facility Additional Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Loan Lender Details Script is null");
		}

	}

	public List<LiqAccrualCycleDTO> getLoanAccrualCycleDetails(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Accrual Cycle Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/accrualCycle.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				log.debug("Liq - xml String is null " + strXml);
				return new ArrayList<LiqAccrualCycleDTO>();
			}
			log.debug("Liq - Loan Accrual Cycle Details - Source response " + strXml);

			List<LiqAccrualCycleDTO> fetchedLoanData = convertXmlToList(strXml, LiqAccrualCycleDTO.class);
			if (fetchedLoanData == null) {
				MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48,
						"Loan Repayment Details");
				throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
						msgConfig1.getDesc());
			}
			log.debug("Liq - Loan Accrual Cycle Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Accrual Cycle Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Accrual Cycle Details Script is null");
		}

	}

	public LiqBaseRateDetails getLoanBaseRateDetails(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Base Rate Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/baseRateDetails.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				throw new Exception();
			}
			log.debug("Liq - Loan Base Rate Details - Source response " + strXml);

			LiqBaseRateDetails fetchedLoanData = convertXmlToDto(strXml, LiqBaseRateDetails.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Base Rate Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Base Rate Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Base Rate Details Script is null");
		}

	}

	public List<LiqFacilityRepricingFrequenciesList> getFacilityRepricingFrequency(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Faclity Repricing Frequency Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/facilityRepricingFrequencies.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				log.debug("Liq - xml String is null " + strXml);
				throw new Exception();
			}
			log.debug("Liq - Loan Facility Repricing Frequency Details - Source response " + strXml);

			List<LiqFacilityRepricingFrequenciesList> fetchedLoanData = convertXmlToList(strXml,
					LiqFacilityRepricingFrequenciesList.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Facility Repricing Frequency Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Facility Repricing Frequency Details for Loan ID: {}",
					loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Facility Repricing Frequency Details Script is null");
		}

	}

	public List<LiqLenderShareLineItems> getLenderShareLineItems(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Lender Share Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/lenderShareLineItems.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				log.debug("Liq - xml String is null " + strXml);
				throw new Exception();
			}
			log.debug("Liq - Loan Lender Share Details - Source response " + strXml);

			List<LiqLenderShareLineItems> fetchedLoanData = convertXmlToList(strXml, LiqLenderShareLineItems.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Lender Share Details - XML to DTO Conversion " + fetchedLoanData);
			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetchin Lender Share Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Lender Share Details Script is null");
		}

	}

	public LiqConsolidateAccrualCycle getConsolidateAccrualCycle(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Consolidated Accrual Cycle Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/consolidateLoanAccrualCycles.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				throw new Exception();
			}
			log.debug("Liq - Loan Consolidated Accrual Cycle Details - Source response " + strXml);

			LiqConsolidateAccrualCycle fetchedLoanData = convertXmlToDto(strXml, LiqConsolidateAccrualCycle.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Consolidated Accrual Cycle Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Consolidated Accrual Cycle Details for Loan ID: {}", loanRid,
					e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Consolidated Accrual Cycle Details Script is null");
		}

	}

	public List<LiqRepaymentDTO> getLoanRepaymentDetails(String loanRid)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException {
		log.info("Liq - Loan Repayment Schedule Details");
		try {
			String loanScript = readXQueryFromFile("liq-Scripts/repaymentSchedule.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);
			if (strXml.isBlank()) {
				log.debug("Liq - xml String is null " + strXml);
				throw new Exception();
			}
			log.debug("Liq - Loan Repayment Schedule Details - Source response " + strXml);

			List<LiqRepaymentDTO> fetchedLoanData = convertXmlToList(strXml, LiqRepaymentDTO.class);
			if (fetchedLoanData == null) {
				throw new Exception();
			}
			log.debug("Liq - Loan Repayment Schedule Details - XML to DTO Conversion " + fetchedLoanData);

			return fetchedLoanData;
		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Repayment Schedule Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Repayment Schedule Details Script is null");
		}

	}

	public LiqLoanGeneralDTO getLoanDetails(String loanRid) {
		log.info("Liq - Fetching Loan General Details for Loan ID: {}", loanRid);

		try {
			// Read and execute XQuery for loan details
			String loanScript = readXQueryFromFile("liq-Scripts/loanGeneral.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			// Check if XML string is empty
			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);

			// Convert XML to DTO
			LiqLoanGeneralDTO fetchedLoanData = convertXmlToDto(strXml, LiqLoanGeneralDTO.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}
			if (fetchedLoanData != null) {
				if (!fetchedLoanData.getLoanStatus().isEmpty() && fetchedLoanData.getLoanStatus().equals("PEND")) {
					log.error("Pre Advise cannot be generated for Pending Loans for Loan ID: {}", loanRid);
		            throw new CustomException("ERROR", "Pending Loan Ex	ception", "MSG001", 
		                                      "Pre Advise cannot be generated for Pending Loans");
				}
			}

			log.debug("Liq - Loan General Details successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		}catch (CustomException e) {
	        log.error("Liq - Custom Error occurred for Loan ID: {}", loanRid, e);
	        throw e;
		}catch (Exception e) {
			log.error("Liq - Error occurred while fetching Loan General Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Loan General Details Script is null");
		}
	}

	public LiqBorrowerDTO getBorrowerDetails(String loanRid) {
		log.info("Liq - Fetching Borrower Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/borrowerDetails.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqBorrowerDTO fetchedLoanData = convertXmlToDto(strXml, LiqBorrowerDTO.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Borrower Details successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Borrower Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Borrower Details Script is null");
		}
	}

	public LiqLoanRates getLoanRatesDetails(String loanRid) {
		log.info("Liq - Fetching Loan Rates Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/loanRates.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqLoanRates fetchedLoanData = convertXmlToDto(strXml, LiqLoanRates.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Loan Rates successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Loan Rates Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Loan Rates Details Script is null");
		}
	}

	public LiqLoanCodes getLoanCodesDetails(String loanRid) {
		log.info("Liq - Fetching Loan Codes Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/loanCodes.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqLoanCodes fetchedLoanData = convertXmlToDto(strXml, LiqLoanCodes.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Loan Codes successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Loan Codes Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Loan Codes Details Script is null");
		}
	}

	public LiqLoanAdditionalData getLoanAdditionalDetails(String loanRid) {
		log.info("Liq - Fetching Loan Additional Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/additionalData.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqLoanAdditionalData fetchedLoanData = convertXmlToDto(strXml, LiqLoanAdditionalData.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}
			if(fetchedLoanData.getRiReference() == null) {
				fetchedLoanData.setRiReference("");

			}

			log.debug("Liq - Loan Additional Details successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Loan Additional Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Loan Additional Details Script is null");
		}
	}

	public LiqFacilityAdditionalData getFacilityAdditionalDetails(String loanRid) {
		log.info("Liq - Fetching Facility Additional Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/facilityAddtionalData.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqFacilityAdditionalData fetchedLoanData = convertXmlToDto(strXml, LiqFacilityAdditionalData.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Facility Additional Details successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Facility Additional Details for Loan ID: {}", loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Facility Additional Details Script is null");
		}
	}

	public LiqLenderRepaymentConsolidationDTO getLenderRepaymentConsolidation(String loanRid) {
		log.info("Liq - Fetching Lender Repayment Consolidation Details for Loan ID: {}", loanRid);

		try {
			String loanScript = readXQueryFromFile("liq-Scripts/lenderConsolidation.xqy").replace("$param1",
					" \"" + loanRid + "\" ");
			String xmlString = wrapInXQueryXMLAPIRequest(loanScript);
			String response = xmlApiTransaction(xmlString);
			String strXml = unwrapXQueryResultFromXMLAPIResponse(response);

			if (strXml.isBlank()) {
				log.debug("Liq - Empty XML String returned for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Successfully fetched XML response for Loan ID: {}", loanRid);
			LiqLenderRepaymentConsolidationDTO fetchedLoanData = convertXmlToDto(strXml,
					LiqLenderRepaymentConsolidationDTO.class);
			if (fetchedLoanData == null) {
				log.error("Liq - XML to DTO conversion failed for Loan ID: {}", loanRid);
				throw new Exception();
			}

			log.debug("Liq - Lender Repayment Consolidation successfully converted for Loan ID: {}", loanRid);
			return fetchedLoanData;

		} catch (Exception e) {
			log.error("Liq - Error occurred while fetching Lender Repayment Consolidation Details for Loan ID: {}",
					loanRid, e);
			throw new CustomException("ERROR", "No Resource Found Exception", "MSG000",
					"XQuery Result for Lender Repayment Consolidation Script is null");
		}
	}

	public static String readXQueryFromFile(String scriptName) throws IOException {
		// Read the contents of the file into a string
		try (InputStream inputStream = LoanIqServiceImpl.class.getClassLoader().getResourceAsStream(scriptName);
				Scanner scanner = new Scanner(inputStream)) {
			StringBuilder stringBuilder = new StringBuilder();
			while (scanner.hasNextLine()) {
				stringBuilder.append(scanner.nextLine()).append("\n");
			}
			return stringBuilder.toString();
		}
	}

	public static <T> T convertXmlToDto(String xmlString, Class<T> clazz) {
		try {
			XmlMapper xmlMapper = new XmlMapper();
//			xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			return xmlMapper.readValue(xmlString, clazz);
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static <T> List<T> convertXmlToList(String xmlString, Class<T> clazz) {
		try {
			XmlMapper xmlMapper = new XmlMapper();
			return xmlMapper.readValue(xmlString,
					xmlMapper.getTypeFactory().constructCollectionType(List.class, clazz));
		} catch (IOException e) {
			e.printStackTrace();
			return new ArrayList<>();
		}

	}

	public static LiqLoanAdditionalData convertXmlToAdditionalDTO(String xmlString) {
		try {
			JAXBContext jaxbContext = JAXBContext.newInstance(LiqLoanAdditionalData.class);
			Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
			return (LiqLoanAdditionalData) unmarshaller.unmarshal(new StringReader(xmlString));
		} catch (JAXBException e) {
			e.printStackTrace();
			return null;
		}
	}

	private static String wrapInXQueryXMLAPIRequest(String xqString) throws UnsupportedEncodingException {
		return "<?xml version=\"1.0\" encoding=\"UTF-8\"?> \r\n" + "<!DOCTYPE RunXQuery SYSTEM \"RunXQuery.dtd\"> \r\n"
				+ "<RunXQuery \r\n" + " version=\"1.0\" \r\n" + " query=\"" + URLEncoder.encode(xqString, "UTF-8")
				+ "\"/>";
	}

	private String xmlApiTransaction(String xmlString) throws IOException {

		URL obj = new URL(prop.getLiq().get("webServiceUrl"));

		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setRequestMethod("POST");
		con.setDoOutput(true);
		OutputStream os = con.getOutputStream();
		os.write(xmlString.getBytes());
		os.flush();
		os.close();

		int responseCode = con.getResponseCode();
		StringBuffer response = new StringBuffer();
		if (responseCode == HttpURLConnection.HTTP_OK) { // success
			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
		}

//		String decodedResponse = URLDecoder.decode(response.toString(), "UTF-8");
//
//        return decodedResponse;
		return response.toString();
	}

	private String unwrapXQueryResultFromXMLAPIResponse(String xmlResponse) throws IOException, SAXException,
			XPathExpressionException, UnsupportedEncodingException, ParserConfigurationException,
			ClassNotFoundException, InstantiationException, IllegalAccessException, ClassCastException, ParseException {

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		InputStream baStream = new ByteArrayInputStream(xmlResponse.getBytes());
		// InputStream inputStream = new InputStream(baStream);
		DocumentBuilder builder = dbf.newDocumentBuilder();
		Document doc = builder.parse(baStream);
		dbf.setValidating(false);
		XPathFactory xpf = XPathFactory.newInstance();
		XPath xp = xpf.newXPath();
		// XPathExpression expr = xp.compile(xpathVal);
		NodeList nodes = (NodeList) (xp.evaluate("//RunXQueryResults/@queryResult", doc, XPathConstants.NODESET));
		String result = URLDecoder.decode(nodes.item(0).getTextContent(), "UTF-8");
		final Pattern pattern = Pattern.compile("<liqInfo>(.+?)</liqInfo>", Pattern.DOTALL);
		final Matcher matcher = pattern.matcher(result);
		if (!matcher.find()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Loan Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
		// log.info(matcher.group(1));
		String strRespObj = matcher.group(1).replaceAll("[\\r\\n]", "");
		// log.info("strRespObj: " + strRespObj);
		return strRespObj;
	}

	private String unwrapXQueryResultFromXMLAPIResponseUsingPattern(String xmlResponse, String strPattern)
			throws IOException, SAXException, XPathExpressionException, UnsupportedEncodingException,
			ParserConfigurationException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, ParseException {

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		InputStream baStream = new ByteArrayInputStream(xmlResponse.getBytes());
// InputStream inputStream = new InputStream(baStream);
		DocumentBuilder builder = dbf.newDocumentBuilder();
		Document doc = builder.parse(baStream);
		dbf.setValidating(false);
		XPathFactory xpf = XPathFactory.newInstance();
		XPath xp = xpf.newXPath();
// XPathExpression expr = xp.compile(xpathVal);
		NodeList nodes = (NodeList) (xp.evaluate("//RunXQueryResults/@queryResult", doc, XPathConstants.NODESET));
		String result = URLDecoder.decode(nodes.item(0).getTextContent(), "UTF-8");
		final Pattern pattern = Pattern.compile("<" + strPattern + ">(.+?)</" + strPattern + ">", Pattern.DOTALL);
		final Matcher matcher = pattern.matcher(result);
		if (!matcher.find()) {
			MsgConfigResponse msgConfig1 = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_48, "Loan Rid");
			throw new CustomException(msgConfig1.getMsgType(), "Internal Server Error", MsgID.SM_MSG_ID_43,
					msgConfig1.getDesc());
		}
// log.info(matcher.group(1));
		String strRespObj = matcher.group(1).replaceAll("[\\s|\\r\\n]", "");
// log.info("strRespObj: " + strRespObj);
		return strRespObj;
	}

	public static String formatPricingOptionDesc(String rateString) {
		// Remove everything after and including the opening parenthesis
//	        String cleanedString = rateString.replaceAll("\\(.*\\)$", "");

		// Insert spaces before each uppercase letter (except the first one)
		StringBuilder formattedString = new StringBuilder();
		for (int i = 0; i < rateString.length(); i++) {
			char currentChar = rateString.charAt(i);
			if (i > 0 && (Character.isUpperCase(currentChar) || currentChar == '(')) {
				formattedString.append(' ');
			}
			formattedString.append(currentChar);
		}
		return formattedString.toString();
	}

//	private LiqLoanDTO addAdditionalData(LiqLoanDTO loanDTO) {
//		Map<String, String> nonFabAccountWithIbanRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.getNonFabAccountWithIbanRiUSD();
//		nonFabAccountWithIbanRiUSD.put("label", "nonFabAccountWithIban");
//		nonFabAccountWithIbanRiUSD.put("currency", "USD");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.setNonFabAccountWithIbanRiUSD(nonFabAccountWithIbanRiUSD);
//
//		Map<String, String> nonFabAccountRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.getNonFabAccountRiUSD();
//		nonFabAccountRiUSD.put("label", "nonFabAccount");
//		nonFabAccountRiUSD.put("currency", "USD");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions().setNonFabAccountRiUSD(nonFabAccountRiUSD);
//
//		Map<String, String> paymentViaCentralBankWithIbanRiAED = loanDTO.getBorrowerDetails()
//				.getRemittanceInstructions().getPaymentViaCentralBankWithIbanRiAED();
//		paymentViaCentralBankWithIbanRiAED.put("label", "paymentViaCentralBankWithIban");
//		paymentViaCentralBankWithIbanRiAED.put("currency", "AED");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.setPaymentViaCentralBankWithIbanRiAED(paymentViaCentralBankWithIbanRiAED);
//
//		Map<String, String> scriptedNoticeDdRemittanceInstructionsUSD = loanDTO.getBorrowerDetails()
//				.getRemittanceInstructions().getScriptedNoticeDdRemittanceInstructionsUSD();
//		scriptedNoticeDdRemittanceInstructionsUSD.put("label", "scriptedNoticeDd");
//		scriptedNoticeDdRemittanceInstructionsUSD.put("currency", "USD");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.setScriptedNoticeDdRemittanceInstructionsUSD(scriptedNoticeDdRemittanceInstructionsUSD);
//
//		Map<String, String> nafuraRiAED = loanDTO.getBorrowerDetails().getRemittanceInstructions().getNafuraRiAED();
//		nafuraRiAED.put("label", "nafura");
//		nafuraRiAED.put("currency", "AED");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions().setNafuraRiAED(nafuraRiAED);
//
//		Map<String, String> paymentViaCentralBankRiAED = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.getPaymentViaCentralBankRiAED();
//		paymentViaCentralBankRiAED.put("label", "paymentViaCentralBank");
//		paymentViaCentralBankRiAED.put("currency", "AED");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.setPaymentViaCentralBankRiAED(paymentViaCentralBankRiAED);
//
//		Map<String, String> agencySuspenseAccountNafuraRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.getAgencySuspenseAccountNafuraRiUSD();
//		agencySuspenseAccountNafuraRiUSD.put("label", "agencySuspenseAccountNafura");
//		agencySuspenseAccountNafuraRiUSD.put("currency", "USD");
//		loanDTO.getBorrowerDetails().getRemittanceInstructions()
//				.setAgencySuspenseAccountNafuraRiUSD(agencySuspenseAccountNafuraRiUSD);
//
//		List<LiqLenderDTO> result = new ArrayList<>();
//		List<LiqLenderDTO> lenderDetails = loanDTO.getLenderDetails();
//		for (LiqLenderDTO liqLenderDTO : lenderDetails) {
//
//			Map<String, String> nonFabAccountWithIbanRiUSD1 = liqLenderDTO.getRemittanceInstructions()
//					.getNonFabAccountWithIbanRiUSD();
//			nonFabAccountWithIbanRiUSD1.put("label", "nonFabAccountWithIban");
//			nonFabAccountWithIbanRiUSD1.put("currency", "USD");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions()
//					.setNonFabAccountWithIbanRiUSD(nonFabAccountWithIbanRiUSD1);
//
//			Map<String, String> nonFabAccountRiUSD1 = liqLenderDTO.getRemittanceInstructions().getNonFabAccountRiUSD();
//			nonFabAccountRiUSD1.put("label", "nonFabAccount");
//			nonFabAccountRiUSD1.put("currency", "USD");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions().setNonFabAccountRiUSD(nonFabAccountRiUSD1);
//
//			Map<String, String> paymentViaCentralBankWithIbanRiAED1 = liqLenderDTO.getRemittanceInstructions()
//					.getPaymentViaCentralBankWithIbanRiAED();
//			paymentViaCentralBankWithIbanRiAED1.put("label", "paymentViaCentralBankWithIban");
//			paymentViaCentralBankWithIbanRiAED1.put("currency", "AED");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions()
//					.setPaymentViaCentralBankWithIbanRiAED(paymentViaCentralBankWithIbanRiAED1);
//
//			Map<String, String> scriptedNoticeDdRemittanceInstructionsUSD1 = liqLenderDTO.getRemittanceInstructions()
//					.getScriptedNoticeDdRemittanceInstructionsUSD();
//			scriptedNoticeDdRemittanceInstructionsUSD1.put("label", "scriptedNoticeDd");
//			scriptedNoticeDdRemittanceInstructionsUSD1.put("currency", "USD");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions()
//					.setScriptedNoticeDdRemittanceInstructionsUSD(scriptedNoticeDdRemittanceInstructionsUSD1);
//
//			Map<String, String> nafuraRiAED1 = liqLenderDTO.getRemittanceInstructions().getNafuraRiAED();
//			nafuraRiAED1.put("label", "nafura");
//			nafuraRiAED1.put("currency", "AED");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions().setNafuraRiAED(nafuraRiAED1);
//
//			Map<String, String> paymentViaCentralBankRiAED1 = liqLenderDTO.getRemittanceInstructions()
//					.getPaymentViaCentralBankRiAED();
//			paymentViaCentralBankRiAED1.put("label", "paymentViaCentralBank");
//			paymentViaCentralBankRiAED1.put("currency", "AED");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions()
//					.setPaymentViaCentralBankRiAED(paymentViaCentralBankRiAED1);
//
//			Map<String, String> agencySuspenseAccountNafuraRiUSD1 = liqLenderDTO.getRemittanceInstructions()
//					.getAgencySuspenseAccountNafuraRiUSD();
//			agencySuspenseAccountNafuraRiUSD1.put("label", "agencySuspenseAccountNafura");
//			agencySuspenseAccountNafuraRiUSD1.put("currency", "USD");
//			loanDTO.getBorrowerDetails().getRemittanceInstructions()
//					.setAgencySuspenseAccountNafuraRiUSD(agencySuspenseAccountNafuraRiUSD1);
//
//			result.add(liqLenderDTO);
//		}
//		loanDTO.setLenderDetails(result);
//
//		return loanDTO;
//
//	}

//	private LiqLoanDTO addAdditionalData(LiqLoanDTO loanDTO) {
//		BiConsumer<Map<String, String>, String> addLabelAndCurrency = (map, fieldName) -> {
//			if (map != null) {
//				String label = fieldName.substring(0, fieldName.length() - 3);
//				String currency = fieldName.substring(fieldName.length() - 3);
//				map.put("label", label);
//				map.put("currency", currency);
//			}
//		};
//
//		LiqRemittanceInstructions remittanceInstructions = loanDTO.getBorrowerDetails().getRemittanceInstructions();
//
//		addLabelAndCurrency.accept(remittanceInstructions.getNonFabAccountWithIbanRiUSD(),
//				"nonFabAccountWithIbanRiUSD");
//		addLabelAndCurrency.accept(remittanceInstructions.getNonFabAccountRiUSD(), "nonFabAccountRiUSD");
//		addLabelAndCurrency.accept(remittanceInstructions.getPaymentViaCentralBankWithIbanRiAED(),
//				"PaymentViaCentralBankWithIbanRiAED");
//		addLabelAndCurrency.accept(remittanceInstructions.getScriptedNoticeDdRemittanceInstructionsUSD(),
//				"scriptedNoticeDdRemittanceInstructionsUSD");
//		addLabelAndCurrency.accept(remittanceInstructions.getNafuraRiAED(), "nafuraRiAED");
//		addLabelAndCurrency.accept(remittanceInstructions.getPaymentViaCentralBankRiAED(),
//				"paymentViaCentralBankRiAED");
//		addLabelAndCurrency.accept(remittanceInstructions.getAgencySuspenseAccountNafuraRiUSD(),
//				"agencySuspenseAccountNafuraRiUSD");
//
//		List<LiqLenderDTO> lenderDetails = loanDTO.getLenderDetails();
//		for (LiqLenderDTO liqLenderDTO : lenderDetails) {
//			LiqRemittanceInstructions lenderRemittanceInstructions = liqLenderDTO.getRemittanceInstructions();
//
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getNonFabAccountWithIbanRiUSD(),
//					"nonFabAccountWithIbanRiUSD");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getNonFabAccountRiUSD(), "nonFabAccountRiUSD");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getPaymentViaCentralBankWithIbanRiAED(),
//					"PaymentViaCentralBankWithIbanRiAED");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getScriptedNoticeDdRemittanceInstructionsUSD(),
//					"scriptedNoticeDdRemittanceInstructionsUSD");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getNafuraRiAED(), "nafuraRiAED");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getPaymentViaCentralBankRiAED(),
//					"paymentViaCentralBankRiAED");
//			addLabelAndCurrency.accept(lenderRemittanceInstructions.getAgencySuspenseAccountNafuraRiUSD(),
//					"agencySuspenseAccountNafuraRiUSD");
//		}
//
//		return loanDTO;
//	}

//	private LiqLoanDTO addAdditionalData(LiqLoanDTO loanDTO) {
//	    Map<String, String> nonFabAccountWithIbanRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	            .getNonFabAccountWithIbanRiUSD();
//	    if (nonFabAccountWithIbanRiUSD != null) {
//	        nonFabAccountWithIbanRiUSD.put("label", "nonFabAccountWithIban");
//	        nonFabAccountWithIbanRiUSD.put("currency", "USD");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                .setNonFabAccountWithIbanRiUSD(nonFabAccountWithIbanRiUSD);
//	    }
//
//	    Map<String, String> nonFabAccountRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	            .getNonFabAccountRiUSD();
//	    if (nonFabAccountRiUSD != null) {
//	        nonFabAccountRiUSD.put("label", "nonFabAccount");
//	        nonFabAccountRiUSD.put("currency", "USD");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions().setNonFabAccountRiUSD(nonFabAccountRiUSD);
//	    }
//
//	    Map<String, String> paymentViaCentralBankWithIbanRiAED = loanDTO.getBorrowerDetails()
//	            .getRemittanceInstructions().getPaymentViaCentralBankWithIbanRiAED();
//	    if (paymentViaCentralBankWithIbanRiAED != null) {
//	        paymentViaCentralBankWithIbanRiAED.put("label", "paymentViaCentralBankWithIban");
//	        paymentViaCentralBankWithIbanRiAED.put("currency", "AED");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                .setPaymentViaCentralBankWithIbanRiAED(paymentViaCentralBankWithIbanRiAED);
//	    }
//
//	    Map<String, String> scriptedNoticeDdRemittanceInstructionsUSD = loanDTO.getBorrowerDetails()
//	            .getRemittanceInstructions().getScriptedNoticeDdRemittanceInstructionsUSD();
//	    if (scriptedNoticeDdRemittanceInstructionsUSD != null) {
//	        scriptedNoticeDdRemittanceInstructionsUSD.put("label", "scriptedNoticeDd");
//	        scriptedNoticeDdRemittanceInstructionsUSD.put("currency", "USD");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                .setScriptedNoticeDdRemittanceInstructionsUSD(scriptedNoticeDdRemittanceInstructionsUSD);
//	    }
//
//	    Map<String, String> nafuraRiAED = loanDTO.getBorrowerDetails().getRemittanceInstructions().getNafuraRiAED();
//	    if (nafuraRiAED != null) {
//	        nafuraRiAED.put("label", "nafura");
//	        nafuraRiAED.put("currency", "AED");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions().setNafuraRiAED(nafuraRiAED);
//	    }
//
//	    Map<String, String> paymentViaCentralBankRiAED = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	            .getPaymentViaCentralBankRiAED();
//	    if (paymentViaCentralBankRiAED != null) {
//	        paymentViaCentralBankRiAED.put("label", "paymentViaCentralBank");
//	        paymentViaCentralBankRiAED.put("currency", "AED");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                .setPaymentViaCentralBankRiAED(paymentViaCentralBankRiAED);
//	    }
//
//	    Map<String, String> agencySuspenseAccountNafuraRiUSD = loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	            .getAgencySuspenseAccountNafuraRiUSD();
//	    if (agencySuspenseAccountNafuraRiUSD != null) {
//	        agencySuspenseAccountNafuraRiUSD.put("label", "agencySuspenseAccountNafura");
//	        agencySuspenseAccountNafuraRiUSD.put("currency", "USD");
//	        loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                .setAgencySuspenseAccountNafuraRiUSD(agencySuspenseAccountNafuraRiUSD);
//	    }
//
//	    List<LiqLenderDTO> result = new ArrayList<>();
//	    List<LiqLenderDTO> lenderDetails = loanDTO.getLenderDetails();
//	    for (LiqLenderDTO liqLenderDTO : lenderDetails) {
//
//	        Map<String, String> nonFabAccountWithIbanRiUSD1 = liqLenderDTO.getRemittanceInstructions()
//	                .getNonFabAccountWithIbanRiUSD();
//	        if (nonFabAccountWithIbanRiUSD1 != null) {
//	            nonFabAccountWithIbanRiUSD1.put("label", "nonFabAccountWithIban");
//	            nonFabAccountWithIbanRiUSD1.put("currency", "USD");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                    .setNonFabAccountWithIbanRiUSD(nonFabAccountWithIbanRiUSD1);
//	        }
//
//	        Map<String, String> nonFabAccountRiUSD1 = liqLenderDTO.getRemittanceInstructions().getNonFabAccountRiUSD();
//	        if (nonFabAccountRiUSD1 != null) {
//	            nonFabAccountRiUSD1.put("label", "nonFabAccount");
//	            nonFabAccountRiUSD1.put("currency", "USD");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions().setNonFabAccountRiUSD(nonFabAccountRiUSD1);
//	        }
//
//	        Map<String, String> paymentViaCentralBankWithIbanRiAED1 = liqLenderDTO.getRemittanceInstructions()
//	                .getPaymentViaCentralBankWithIbanRiAED();
//	        if (paymentViaCentralBankWithIbanRiAED1 != null) {
//	            paymentViaCentralBankWithIbanRiAED1.put("label", "paymentViaCentralBankWithIban");
//	            paymentViaCentralBankWithIbanRiAED1.put("currency", "AED");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                    .setPaymentViaCentralBankWithIbanRiAED(paymentViaCentralBankWithIbanRiAED1);
//	        }
//
//	        Map<String, String> scriptedNoticeDdRemittanceInstructionsUSD1 = liqLenderDTO.getRemittanceInstructions()
//	                .getScriptedNoticeDdRemittanceInstructionsUSD();
//	        if (scriptedNoticeDdRemittanceInstructionsUSD1 != null) {
//	            scriptedNoticeDdRemittanceInstructionsUSD1.put("label", "scriptedNoticeDd");
//	            scriptedNoticeDdRemittanceInstructionsUSD1.put("currency", "USD");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                    .setScriptedNoticeDdRemittanceInstructionsUSD(scriptedNoticeDdRemittanceInstructionsUSD1);
//	        }
//
//	        Map<String, String> nafuraRiAED1 = liqLenderDTO.getRemittanceInstructions().getNafuraRiAED();
//	        if (nafuraRiAED1 != null) {
//	            nafuraRiAED1.put("label", "nafura");
//	            nafuraRiAED1.put("currency", "AED");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions().setNafuraRiAED(nafuraRiAED1);
//	        }
//
//	        Map<String, String> paymentViaCentralBankRiAED1 = liqLenderDTO.getRemittanceInstructions()
//	                .getPaymentViaCentralBankRiAED();
//	        if (paymentViaCentralBankRiAED1 != null) {
//	            paymentViaCentralBankRiAED1.put("label", "paymentViaCentralBank");
//	            paymentViaCentralBankRiAED1.put("currency", "AED");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                    .setPaymentViaCentralBankRiAED(paymentViaCentralBankRiAED1);
//	        }
//
//	        Map<String, String> agencySuspenseAccountNafuraRiUSD1 = liqLenderDTO.getRemittanceInstructions()
//	                .getAgencySuspenseAccountNafuraRiUSD();
//	        if (agencySuspenseAccountNafuraRiUSD1 != null) {
//	            agencySuspenseAccountNafuraRiUSD1.put("label", "agencySuspenseAccountNafura");
//	            agencySuspenseAccountNafuraRiUSD1.put("currency", "USD");
//	            loanDTO.getBorrowerDetails().getRemittanceInstructions()
//	                    .setAgencySuspenseAccountNafuraRiUSD(agencySuspenseAccountNafuraRiUSD1);
//	        }
//
//	        result.add(liqLenderDTO);
//	    }
//	    loanDTO.setLenderDetails(result);
//
//	    return loanDTO;
//	}

}
