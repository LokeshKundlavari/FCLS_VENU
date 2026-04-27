//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TestController                              //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : July2023                                    //
//     Code Review by                   : Waliu Faleye                                //
//     Code Review on                   : 21Aug2023                                   //
//		Description                     : This class to perform test by using API to  //
//                                        trigger and perform the test.               //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.finexcore.fcls.usc.config.ObjectMapperConfig;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.entity.Loans;
import com.finexcore.fcls.usc.data.entity.NoticeTemplate;
import com.finexcore.fcls.usc.data.entity.StepOutputType;
import com.finexcore.fcls.usc.repository.EventHeaderRepository;
import com.finexcore.fcls.usc.repository.EventStepHistoryRepository;
import com.finexcore.fcls.usc.repository.LoanRepository;
import com.finexcore.fcls.usc.repository.NoticeDeliveryHistoryRepository;
import com.finexcore.fcls.usc.repository.NoticeTemplateRepository;
import com.finexcore.fcls.usc.repository.StepOutputTypeRepository;
import com.finexcore.fcls.usc.service.LoanIqService;
import com.finexcore.fcls.usc.utils.CommonUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/test")
@Tag(name = "Test APIs", description = "This endpoints is for testing purposes")
public class TestController {

	private final PropertiesConfig prop;
	private final CommonUtils commonUtils;
	private final StepOutputTypeRepository stepOutputTypeRepository;
	private final NoticeTemplateRepository noticeTemplateRepository;
	private final NoticeDeliveryHistoryRepository noticeDeliveryHistoryRepository;

	private final EventStepHistoryRepository eventStepHistoryRepository;
	private final LoanIqService loanIqService;
	private final LoanRepository loanRepository;

	private final EventHeaderRepository eventHeaderRepository;

	@RequestMapping(value = "/", method = RequestMethod.GET)
	@Operation(summary = "To check if service is up", description = "To be able to see if the service is up or not accessible", responses = {
			@ApiResponse(content = @Content(mediaType = "text", schema = @Schema(implementation = String.class))),
			@ApiResponse(responseCode = "400", description = "ALS Service is not accessible at the moment.") })
	public String index() throws Exception {
		return "FCLS System is up";
	}

	@RequestMapping(value = "/trigger", method = RequestMethod.GET, produces = MediaType.TEXT_PLAIN_VALUE)
	@Operation(summary = "To perform testing", description = "To be able to see if the service is up or not accessible", responses = {
			@ApiResponse(content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE, schema = @Schema(implementation = String.class))) })
	public String trigger() throws Exception {
		log.error("Test-log-error....");
		log.debug("Test-log-debug....");
		log.info("Test-log-info....");
		// log.info("property value: " +
		// Integer.valueOf(prop.getUser().get("failed_attempts")));

		// Test functions
		// buildJson();

//		preAdviceService.getQueueData("001EVH3XO66ZGE00000012160");

		return "Test done. Check the console logs.";
	}

	public void buildJson() {
		ObjectMapper objectMapper = new ObjectMapper();

		// Create modules array
		ArrayNode modulesArray = JsonNodeFactory.instance.arrayNode();
		for (int i = 0; i < 2; i++) {
			ObjectNode moduleNode = JsonNodeFactory.instance.objectNode();
			moduleNode.put("rid", "m123123");
			moduleNode.put("ridCode", "asdf");
			moduleNode.put("name", "test test test");
			modulesArray.add(moduleNode);
		}

		// Create subModules array
		ArrayNode subModulesArray = JsonNodeFactory.instance.arrayNode();
		for (int i = 0; i < 2; i++) {
			ObjectNode subModuleNode = JsonNodeFactory.instance.objectNode();
			subModuleNode.put("ridModule", "m123123");

			ObjectNode subModuleDetailsNode = JsonNodeFactory.instance.objectNode();
			subModuleDetailsNode.put("rid", "m123123");
			subModuleDetailsNode.put("code", "asdf");
			subModuleDetailsNode.put("name", "test test test");

			subModuleNode.set("subModule", subModuleDetailsNode);
			subModulesArray.add(subModuleNode);
		}

		// Create events array
		ArrayNode eventsArray = JsonNodeFactory.instance.arrayNode();
		for (int i = 0; i < 2; i++) {
			ObjectNode eventNode = JsonNodeFactory.instance.objectNode();
			eventNode.put("ridSubModule", "m123123");

			ObjectNode eventDetailsNode = JsonNodeFactory.instance.objectNode();
			eventDetailsNode.put("rid", "m123123");
			eventDetailsNode.put("ridCode", "asdf");
			eventDetailsNode.put("name", "test test test");

			eventNode.set("event", eventDetailsNode);
			eventsArray.add(eventNode);
		}

		// Create the main object
		ObjectNode mainNode = JsonNodeFactory.instance.objectNode();
		mainNode.set("modules", modulesArray);
		mainNode.set("subModules", subModulesArray);
		mainNode.set("events", eventsArray);

		try {
			String jsonString = objectMapper.writeValueAsString(mainNode);
			System.out.println(jsonString);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@PostMapping("/map")
	@SneakyThrows
	public void map(@RequestBody Object object) {
		ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper();
		String jsonString = objectMapper.writeValueAsString(object);

		JsonNode rootNode = objectMapper.readTree(jsonString);

		Map<String, String> keyValueMap = new HashMap<>();
		extractFields(rootNode, "", keyValueMap);

		// Print the key-value pairs
		for (Map.Entry<String, String> entry : keyValueMap.entrySet()) {
			System.out.println(entry.getKey() + " : " + entry.getValue());
		}
	}

	private static void extractFields(JsonNode node, String prefix, Map<String, String> keyValueMap) {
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
			keyValueMap.put(prefix.substring(prefix.lastIndexOf('.') + 1),
					node.isTextual() ? node.textValue() : node.toString());
		}
	}

	@PostMapping("/evaluator")
	@SneakyThrows
	public boolean SPLEvaluator(@RequestParam String rulePattern) {
		ExpressionParser parser = new SpelExpressionParser();
		Expression exp = parser.parseExpression(rulePattern);

		boolean result = (Boolean) exp.getValue();
		log.info("Rule result is " + result);
		return result;
	}

	@PostMapping("/getBusinessMap")
	public Map<String, Object> getBusinessMap(@RequestParam String id) {
		return commonUtils.fetchBusinessObjectMap(id);
	}

	@PostMapping("/extractEmails")
	public static List<String> extractEmails(String emailData) {
		List<String> emailList = new ArrayList<>();
		Pattern pattern = Pattern.compile("\\(([^)]+)\\)");
		Matcher matcher = pattern.matcher(emailData);

		while (matcher.find()) {
			emailList.add(matcher.group(1));
			System.out.println(matcher.group(1));
		}
		return emailList;
	}

	@PostMapping("/extractMap")
	public Map<String, String> extractNameEmailMap(@RequestParam String emailData) {
		Map<String, String> emailMap = new LinkedHashMap<>();
		Pattern pattern = Pattern.compile("\\s*([^()]+)\\s*\\(([^)]+)\\)\\s*");

		String[] entries = emailData.split(",");

		for (String entry : entries) {
			Matcher matcher = pattern.matcher(entry.trim());
			if (matcher.find()) {
				String name = matcher.group(1).trim();
				String email = matcher.group(2).trim();
				emailMap.put(name, email);
			}
		}

		return emailMap;
	}

	@PostMapping("/test1")
	public Object test() {
		NoticeTemplate noticeTemplate = this.noticeTemplateRepository.findById("001NOTTS7GJ2C700000012130")
				.orElse(null);
		StepOutputType stepOutputType = this.stepOutputTypeRepository.findById("001SOTO9BC4ZQ400000012230")
				.orElse(null);
		if (stepOutputType != null) {
			Map<String, Object> map2 = CommonUtils.getMap(noticeTemplate);
			map2.put("isBorrowerNotice", stepOutputType.getBorrowerIndicator());
			map2.put("isLenderNotice", stepOutputType.getLenderIndicator());
			Object data = CommonUtils.getObjectFromMap(map2);
			return data;
		}
		return stepOutputType;
	}

	@PostMapping("/updateBusinessObjectStatusAutomatically")
	public Object updateBusinessObjectStatusAutomatically(@RequestParam String businessObjectRid) {
		return commonUtils.updateBusinessObjectStatusAutomatically(businessObjectRid, "ACTIV", "COMP");
	}

	@GetMapping("/updateLoanData")
	public void updateLoanData() {
		List<Loans> all = this.loanRepository.findAll();
		for (Loans loan : all) {
			Map<String, String> obj = new HashMap<>();
			obj.put("userId", "FINEX1079");
			obj.put("loanRid", loan.getLegacyRid());
			try {
				this.loanIqService.getLoanData(obj);
			} catch (Exception e) {
				System.out.println("Issue with Loan RID : " + loan.getLegacyRid());
				log.info("Issue with Loan RID : " + loan.getLegacyRid());
			}

		}

	}

	// Interset Calulations

	public enum Frequency {
		DAILY, MONTHLY, QUARTERLY, SEMI_ANNUALLY, ANNUALLY
	}

	public enum RateBasis {
		ACTUAL_BY_360, ACTUAL_BY_365, ACTUAL_BY_252
	}

	public enum Accrue {
		TO_ADJUSTED_DUE_DATE, THRU_ADJUSTED_DUE_DATE, TO_ACTUAL_DUE_DATE, THRU_ACTUAL_DUE_DATE
	}

	public enum CalculationMethod {
		SIMPLE_INTEREST, UNDEFINED1, UNDEFINED2
	}

	private static final Map<LocalDate, LocalDate> HOLIDAY_TO_BUSINESS_DATE_MAP = new HashMap<>();

	static {
		HOLIDAY_TO_BUSINESS_DATE_MAP.put(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2)); // New Year's Day
		HOLIDAY_TO_BUSINESS_DATE_MAP.put(LocalDate.of(2024, 12, 25), LocalDate.of(2024, 12, 26)); // Christmas
		HOLIDAY_TO_BUSINESS_DATE_MAP.put(LocalDate.of(2024, 8, 15), LocalDate.of(2024, 8, 16)); // Independence Day
	}

	public static class Cycle {
		private LocalDate startDate;
		private LocalDate endDate;
		private LocalDate actualDueDate;
		private LocalDate adjustedDueDate;
		private int numberOfDays;

		public Cycle(LocalDate startDate, LocalDate endDate, LocalDate actualDueDate, LocalDate adjustedDueDate,
				int numberOfDays) {
			this.startDate = startDate;
			this.endDate = endDate;
			this.actualDueDate = actualDueDate;
			this.adjustedDueDate = adjustedDueDate;
			this.numberOfDays = numberOfDays;
		}

		public String formatDates(DateTimeFormatter formatter) {
			return "Cycle [startDate=" + startDate.format(formatter) + ", endDate=" + endDate.format(formatter)
					+ ", actualDueDate=" + actualDueDate.format(formatter) + ", adjustedDueDate="
					+ adjustedDueDate.format(formatter) + ", numberOfDays=" + numberOfDays + "]";
		}

	}

	// New

	public static class InterestPeriod {
		private LocalDate startDate;
		private LocalDate endDate;
		private BigDecimal baseRate;
		private BigDecimal spreadRate;
		private BigDecimal penaltySpread;
		private BigDecimal additionalSpread;
		private BigDecimal racSpread;

		public InterestPeriod(LocalDate startDate, LocalDate endDate, BigDecimal baseRate, BigDecimal spreadRate,
				BigDecimal penaltySpread, BigDecimal additionalSpread, BigDecimal racSpread) {
			this.startDate = startDate;
			this.endDate = endDate;
			this.baseRate = baseRate;
			this.spreadRate = spreadRate;
			this.penaltySpread = penaltySpread;
			this.additionalSpread = additionalSpread;
			this.racSpread = racSpread;
		}

		public LocalDate getStartDate() {
			return startDate;
		}

		public LocalDate getEndDate() {
			return endDate;
		}

		public BigDecimal getBaseRate() {
			return baseRate;
		}

		public BigDecimal getSpreadRate() {
			return spreadRate;
		}

		public BigDecimal getPenaltySpread() {
			return penaltySpread;
		}

		public BigDecimal getAdditionalSpread() {
			return additionalSpread;
		}

		public BigDecimal getRacSpread() {
			return racSpread;
		}
	}

	public class InterestPortionDTO {
		private LocalDate periodStartDate;
		private LocalDate periodEndDate;
		private BigDecimal interestAmount;

		private BigDecimal baseRate;
		private BigDecimal spreadRate;
		private BigDecimal penaltySpread;
		private BigDecimal additionalSpread;
		private BigDecimal racSpread;
		private BigDecimal allInRate;

		private int numberOfDays;

		public InterestPortionDTO(LocalDate periodStartDate, LocalDate periodEndDate, BigDecimal interestAmount,
				BigDecimal baseRate, BigDecimal spreadRate, BigDecimal penaltySpread, BigDecimal additionalSpread,
				BigDecimal racSpread, BigDecimal allInRate, int numberOfDays) {
			super();
			this.periodStartDate = periodStartDate;
			this.periodEndDate = periodEndDate;
			this.interestAmount = interestAmount;
			this.baseRate = baseRate;
			this.spreadRate = spreadRate;
			this.penaltySpread = penaltySpread;
			this.additionalSpread = additionalSpread;
			this.racSpread = racSpread;
			this.allInRate = allInRate;
			this.numberOfDays = numberOfDays;
		}

		public LocalDate getPeriodStartDate() {
			return periodStartDate;
		}

		public LocalDate getPeriodEndDate() {
			return periodEndDate;
		}

		public BigDecimal getInterestAmount() {
			return interestAmount;
		}

		public String getBaseRateAsPercentage() {
			return formatAsPercentage(baseRate);
		}

		public String getSpreadRateAsPercentage() {
			return formatAsPercentage(spreadRate);
		}

		public String getPenaltySpreadAsPercentage() {
			return formatAsPercentage(penaltySpread);
		}

		public String getAdditionalSpreadAsPercentage() {
			return formatAsPercentage(additionalSpread);
		}

		public String getRacSpreadAsPercentage() {
			return formatAsPercentage(racSpread);
		}

		public String getAllInRateAsPercentage() {
			return formatAsPercentage(allInRate);
		}

		private String formatAsPercentage(BigDecimal rate) {
			return rate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP) + "%";
		}

		public int getNumberOfDays() {
			return numberOfDays;
		}

	}

	public class CycleInterestDTO {
		private LocalDate cycleStartDate;
		private LocalDate cycleEndDate;

		private LocalDate actualDueDate;
		private LocalDate adjustedDueDate;
		private int numberOfDays;

		private BigDecimal totalInterestAmount;
		private List<InterestPortionDTO> interestPortions;

		public CycleInterestDTO(LocalDate cycleStartDate, LocalDate cycleEndDate, LocalDate actualDueDate,
				LocalDate adjustedDueDate, int numberOfDays, BigDecimal totalInterestAmount,
				List<InterestPortionDTO> interestPortions) {
			super();
			this.cycleStartDate = cycleStartDate;
			this.cycleEndDate = cycleEndDate;

			this.actualDueDate = actualDueDate;
			this.adjustedDueDate = adjustedDueDate;
			this.numberOfDays = numberOfDays;
			this.totalInterestAmount = totalInterestAmount;
			this.interestPortions = interestPortions;
		}

		public LocalDate getCycleStartDate() {
			return cycleStartDate;
		}

		public LocalDate getCycleEndDate() {
			return cycleEndDate;
		}

		public LocalDate getActualDueDate() {
			return actualDueDate;
		}

		public LocalDate getAdjustedDueDate() {
			return adjustedDueDate;
		}

		public int getNumberOfDays() {
			return numberOfDays;
		}

		public BigDecimal getTotalInterestAmount() {
			return totalInterestAmount;
		}

		public List<InterestPortionDTO> getInterestPortions() {
			return interestPortions;
		}

	}

	private static final int SCALE = 2;

	@GetMapping("/dateEvaluator")
	public void dateEvaluator() {
		LocalDate loanStartDate = LocalDate.of(2023, 7, 30);
		LocalDate maturityDate = LocalDate.of(2024, 10, 10);
		Frequency frequency = Frequency.MONTHLY;
		Accrue accrue = Accrue.TO_ADJUSTED_DUE_DATE;

		List<Cycle> cycles = calculateEmiCycles(loanStartDate, maturityDate, frequency, accrue);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yy");

		for (Cycle cycle : cycles) {
			System.out.println(cycle.formatDates(formatter));
		}
	}

	public List<Cycle> calculateEmiCycles(LocalDate loanStartDate, LocalDate maturityDate, Frequency frequency,
			Accrue accrue) {
		List<Cycle> emiCycles = new ArrayList<>();

		LocalDate currentStartDate = loanStartDate;
		boolean firstCycle = true;
		while (!currentStartDate.isAfter(maturityDate)) {
			if (!firstCycle) {
				currentStartDate = currentStartDate.minusDays(1); // Start the next cycle one day before the due date
			}
			firstCycle = false;
			LocalDate actualDueDate = calculateNextDueDate(currentStartDate, frequency);

			if (frequency != Frequency.DAILY) {
				actualDueDate = adjustedToValidStartDate(loanStartDate, actualDueDate);
			}

			if (actualDueDate.isAfter(maturityDate)) {
				actualDueDate = maturityDate;
			}

			LocalDate adjustedDueDate = holidayCalendar(actualDueDate);

			LocalDate endDate = getEndDate(actualDueDate, adjustedDueDate, accrue);

			int numberOfDays = calculateNumberOfDays(currentStartDate, endDate);
			emiCycles.add(new Cycle(currentStartDate, endDate, actualDueDate, adjustedDueDate, numberOfDays));

			currentStartDate = getNextStartDate(actualDueDate, adjustedDueDate, accrue);

		}

		return emiCycles;
	}

	private LocalDate getNextStartDate(LocalDate actualDueDate, LocalDate adjustedDueDate, Accrue accrue) {
		switch (accrue) {
		case TO_ADJUSTED_DUE_DATE:
			return adjustedDueDate.plusDays(1);
		case THRU_ADJUSTED_DUE_DATE:
			return adjustedDueDate.plusDays(2);
		case TO_ACTUAL_DUE_DATE:
			return actualDueDate.plusDays(1);
		case THRU_ACTUAL_DUE_DATE:
			return actualDueDate.plusDays(2);
		default:
			throw new IllegalArgumentException("Invalid accrue value: " + accrue);
		}
	}

	private LocalDate getEndDate(LocalDate actualDueDate, LocalDate adjustedDueDate, Accrue accrue) {
		switch (accrue) {
		case TO_ADJUSTED_DUE_DATE:
			return adjustedDueDate.minusDays(1);
		case THRU_ADJUSTED_DUE_DATE:
			return adjustedDueDate;
		case TO_ACTUAL_DUE_DATE:
			return actualDueDate.minusDays(1);
		case THRU_ACTUAL_DUE_DATE:
			return actualDueDate;
		default:
			throw new IllegalArgumentException("Invalid accrue value: " + accrue);
		}
	}

	private LocalDate calculateNextDueDate(LocalDate currentStartDate, Frequency frequency) {
		switch (frequency) {
		case DAILY:
			return currentStartDate.plusDays(1);
		case MONTHLY:
			return currentStartDate.plusMonths(1);
		case QUARTERLY:
			return currentStartDate.plusMonths(3);
		case SEMI_ANNUALLY:
			return currentStartDate.plusMonths(6);
		case ANNUALLY:
			return currentStartDate.plusYears(1);
		default:
			throw new IllegalArgumentException("Invalid frequency: " + frequency);
		}
	}

	private int getRateBasisValue(RateBasis rateBasis) {
		return switch (rateBasis) {
		case ACTUAL_BY_360 -> 360;
		case ACTUAL_BY_365 -> 365;
		case ACTUAL_BY_252 -> 252;
		default -> throw new IllegalArgumentException("Unsupported rate basis: " + rateBasis);
		};
	}

	public int calculateNumberOfDays(LocalDate startDate, LocalDate endDate) {
		return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
	}

	public LocalDate adjustedToValidStartDate(LocalDate startDate, LocalDate date) {
		int originalDayOfMonth = startDate.getDayOfMonth();
		int maxDayOfMonth = date.lengthOfMonth();
		int adjustedDayOfMonth = Math.min(originalDayOfMonth, maxDayOfMonth);
		return date.withDayOfMonth(adjustedDayOfMonth);
	}

	public LocalDate holidayCalendar(LocalDate date) {
		LocalDate calculatedWeekDay = null;
		if (date.getDayOfWeek() == DayOfWeek.SATURDAY) {
			calculatedWeekDay = date.plusDays(2);
		} else if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
			calculatedWeekDay = date.plusDays(1);
		} else {
			calculatedWeekDay = date;
		}

		return HOLIDAY_TO_BUSINESS_DATE_MAP.getOrDefault(calculatedWeekDay, calculatedWeekDay);

	}

	public BigDecimal calculateInterest(BigDecimal principal, BigDecimal baseRate, BigDecimal spreadRate,
			BigDecimal penaltySpread, BigDecimal additionalSpread, BigDecimal racSpread, int numberOfDays,
			int rateBasis, CalculationMethod calculationMethod) {
		BigDecimal interest = null;
		if (calculationMethod == CalculationMethod.SIMPLE_INTEREST) {
			BigDecimal totalRate = baseRate.add(spreadRate).add(penaltySpread).add(additionalSpread).add(racSpread);
			interest = principal.multiply(totalRate).multiply(new BigDecimal(numberOfDays))
					.divide(new BigDecimal(rateBasis), SCALE, RoundingMode.HALF_UP);
		} else {
			interest = new BigDecimal(0);
		}
		return interest.setScale(SCALE, RoundingMode.HALF_UP);
	}

	public List<CycleInterestDTO> calculateInterestForCyclesWithDetails(List<InterestPeriod> interestPeriods,
			List<Cycle> cycles, BigDecimal principalAmount, int rateBasis, CalculationMethod calculationMethod) {
		List<CycleInterestDTO> cycleInterestDTOList = new ArrayList<>();

		for (Cycle cycle : cycles) {
			BigDecimal totalCycleInterest = BigDecimal.ZERO;
			List<InterestPortionDTO> interestPortions = new ArrayList<>();

			for (InterestPeriod interestPeriod : interestPeriods) {
				if (!cycle.startDate.isAfter(interestPeriod.getEndDate())
						&& !cycle.endDate.isBefore(interestPeriod.getStartDate())) {

					LocalDate periodStart = cycle.startDate.isAfter(interestPeriod.getStartDate()) ? cycle.startDate
							: interestPeriod.getStartDate();
					LocalDate periodEnd = cycle.endDate.isBefore(interestPeriod.getEndDate()) ? cycle.endDate
							: interestPeriod.getEndDate();

					int numberOfDaysInPeriod = calculateNumberOfDays(periodStart, periodEnd);

					BigDecimal interestForPeriod = calculateInterest(principalAmount, interestPeriod.getBaseRate(),
							interestPeriod.getSpreadRate(), interestPeriod.getPenaltySpread(),
							interestPeriod.getAdditionalSpread(), interestPeriod.getRacSpread(), numberOfDaysInPeriod,
							rateBasis, calculationMethod);

					totalCycleInterest = totalCycleInterest.add(interestForPeriod);
					interestPortions.add(new InterestPortionDTO(periodStart, periodEnd, interestForPeriod,
							interestPeriod.getBaseRate(), interestPeriod.getSpreadRate(),
							interestPeriod.getPenaltySpread(), interestPeriod.getAdditionalSpread(),
							interestPeriod.getRacSpread(),
							interestPeriod.getBaseRate().add(interestPeriod.getSpreadRate())
									.add(interestPeriod.getPenaltySpread()).add(interestPeriod.getAdditionalSpread())
									.add(interestPeriod.getRacSpread()),
							numberOfDaysInPeriod));
				}
			}

			cycleInterestDTOList.add(new CycleInterestDTO(cycle.startDate, cycle.endDate, cycle.actualDueDate,
					cycle.adjustedDueDate, cycle.numberOfDays, totalCycleInterest, interestPortions));
		}

		return cycleInterestDTOList;
	}

	@GetMapping("/dateEvaluatorWithInterestCalculation")
	public List<CycleInterestDTO> dateEvaluatorWithInterestCalculation(
			@Parameter(description = "Loan start date in format yyyy-MM-dd (e.g., 2023-07-10)", required = true) @RequestParam String loanStartDateStr,
			@Parameter(description = "Maturity date in format yyyy-MM-dd (e.g., 2024-10-10)", required = true) @RequestParam String maturityDateStr,
			@RequestParam Frequency frequency, @RequestParam Accrue accrue, @RequestParam BigDecimal principalAmount,
			@RequestParam RateBasis rateBasis,
			@Parameter(description = "Base rate as a percentage (e.g., for 5%, enter 0.05)", required = true) @RequestParam BigDecimal baseRate,

			@Parameter(description = "Spread rate as a percentage (e.g., for 2%, enter 0.02)", required = true) @RequestParam BigDecimal spreadRate,

			@Parameter(description = "Penalty spread as a percentage (e.g., for 1.5%, enter 0.015)", required = true) @RequestParam BigDecimal penaltySpread,

			@Parameter(description = "Additional spread as a percentage (e.g., for 1.25%, enter 0.0125)", required = true) @RequestParam BigDecimal additionalSpread,

			@Parameter(description = "RAC spread as a percentage (e.g., for 1.75%, enter 0.0175)", required = true) @RequestParam BigDecimal racSpread,
			@RequestParam CalculationMethod calculationMethod) {
		LocalDate loanStartDate = LocalDate.parse(loanStartDateStr);
		LocalDate maturityDate = LocalDate.parse(maturityDateStr);

		List<Cycle> cycles = calculateEmiCycles(loanStartDate, maturityDate, frequency, accrue);

		List<InterestPeriod> interestPeriods = new ArrayList<>();
		interestPeriods.add(new InterestPeriod(loanStartDate, maturityDate, baseRate, spreadRate, penaltySpread,
				additionalSpread, racSpread));

		int intRateBasis = getRateBasisValue(rateBasis);

		List<CycleInterestDTO> cycleInterestDTOList = calculateInterestForCyclesWithDetails(interestPeriods, cycles,
				principalAmount, intRateBasis, calculationMethod);

		return cycleInterestDTOList;
	}

	@GetMapping("/dateEvaluatorWithInterestCalculation1")
	public List<CycleInterestDTO> dateEvaluatorWithInterestCalculation1(
			@Parameter(description = "Loan start date in format yyyy-MM-dd (e.g., 2023-07-10)", required = true) @RequestParam String loanStartDateStr,
			@Parameter(description = "Maturity date in format yyyy-MM-dd (e.g., 2024-10-10)", required = true) @RequestParam String maturityDateStr,
			@RequestParam Frequency frequency, @RequestParam Accrue accrue, @RequestParam BigDecimal principalAmount,
			@RequestParam RateBasis rateBasis, @RequestParam CalculationMethod calculationMethod) {
		LocalDate loanStartDate = LocalDate.parse(loanStartDateStr);
		LocalDate maturityDate = LocalDate.parse(maturityDateStr);

		List<Cycle> cycles = calculateEmiCycles(loanStartDate, maturityDate, frequency, accrue);

		List<InterestPeriod> interestPeriods = new ArrayList<>();
		interestPeriods.add(new InterestPeriod(LocalDate.of(2023, 07, 10), LocalDate.of(2023, 12, 31),
				new BigDecimal("0.04"), new BigDecimal("0.02"), new BigDecimal("0.0150"), new BigDecimal("0.0125"),
				new BigDecimal("0.0175")));
		interestPeriods.add(new InterestPeriod(LocalDate.of(2024, 01, 01), LocalDate.of(2024, 10, 10),
				new BigDecimal("0.04"), new BigDecimal("0.035"), new BigDecimal("0.0150"), new BigDecimal("0.0125"),
				new BigDecimal("0.0175")));

		int intRateBasis = getRateBasisValue(rateBasis);

		List<CycleInterestDTO> cycleInterestDTOList = calculateInterestForCyclesWithDetails(interestPeriods, cycles,
				principalAmount, intRateBasis, calculationMethod);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yy");

		for (CycleInterestDTO cycleInterestDTO : cycleInterestDTOList) {
			System.out.println("Cycle Start: " + cycleInterestDTO.getCycleStartDate().format(formatter)
					+ ", Cycle End: " + cycleInterestDTO.getCycleEndDate().format(formatter) + ", Actual Due Date: "
					+ cycleInterestDTO.getActualDueDate().format(formatter) + ", Adjusted Due Date: "
					+ cycleInterestDTO.getAdjustedDueDate().format(formatter) + ", Number of Days: "
					+ cycleInterestDTO.getNumberOfDays() + ", Total Interest: "
					+ cycleInterestDTO.getTotalInterestAmount());

			if (!cycleInterestDTO.getInterestPortions().isEmpty()) {
				for (InterestPortionDTO portion : cycleInterestDTO.getInterestPortions()) {
					System.out.println("  - Sub-Period Start: " + portion.getPeriodStartDate().format(formatter)
							+ ", End: " + portion.getPeriodEndDate().format(formatter) + ", Interest: "
							+ portion.getInterestAmount() + ", Base Rate: " + portion.getBaseRateAsPercentage()
							+ ", Spread Rate: " + portion.getSpreadRateAsPercentage() + ", Penalty Spread: "
							+ portion.getPenaltySpreadAsPercentage() + ", Additional Spread: "
							+ portion.getAdditionalSpreadAsPercentage() + ", RAC Spread: "
							+ portion.getRacSpreadAsPercentage() + ", All-In Rate: "
							+ portion.getAllInRateAsPercentage() + ", No.of Days: " + portion.getNumberOfDays());
				}
			} else {
				System.out.println("  No sub-periods.");
			}
		}

		return cycleInterestDTOList;
	}

	@GetMapping("/round")
	public BigDecimal round(BigDecimal value, String roundingType, int scale) {
		switch (roundingType.toLowerCase()) {
		case "half_up":
			return value.setScale(scale, RoundingMode.HALF_UP);
		case "half_even":
			return value.setScale(scale, RoundingMode.HALF_EVEN);
		case "up":
			return value.setScale(scale, RoundingMode.CEILING);
		case "down":
			return value.setScale(scale, RoundingMode.FLOOR);
		case "nearest_whole":
			return value.setScale(0, RoundingMode.HALF_UP);
		case "truncate":
			return value.setScale(scale, RoundingMode.DOWN);
		default:
			throw new IllegalArgumentException("Unknown rounding type: " + roundingType);
		}
	}

}
