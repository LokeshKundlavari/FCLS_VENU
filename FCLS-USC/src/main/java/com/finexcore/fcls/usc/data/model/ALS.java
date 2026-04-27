package com.finexcore.fcls.usc.data.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.finexcore.fcls.usc.data.ClassLabel;
import com.finexcore.fcls.usc.data.ClassLabelType;
import com.finexcore.fcls.usc.data.types.BaseBusinessObject;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ClassLabel(businessObject = "ALS", code = "ALS", description = "ALS Generic Object", type = ClassLabelType.BusinessObject)
public class ALS extends BaseBusinessObject implements GenericEntity<ALS> {

	private String ownerType;
	private String dueType;
	private String facilityRid;
	private Integer agingDays;
	private Integer graceDays;
	private String forceDebitAllowed;
	private LocalDate dueDate;
	private String accountCurrency;
	private String huntRid;
	private Double amountSettled;
	private String settledAccountStatus;
	private String paymentXid;
	private String dealRid;
	private String settlementRid;
	private String dueCategory;
	private String holdAllowed;
	private BigDecimal availableAmount;
	private String ownerName;
	private Double exchangeRate;
	private String settlementStatus;
	private String paymentOrder;
	private String settlementAccountNo;
	private String partialDebitAllowed;
	private String huntAllowed;
	private String facilityName;
	private LocalDate settledDate;
	private String holdRid;
	private String balanceCheckRid;
	private String settlementType;
	private String accountType;
	private String dueCurrency;
	private String settlementOrder;
	private String valueDate;
	private BigDecimal settledAmt;
	private String customerName;
	private String customerRid;
	private String dealName;
	private String balanceCheckAllowed;
	private BigDecimal dueAmount;
	private String customerXid;
	private String settlementAccountRid;
	private String userRid;
	private String ownerRid;
	private String dueRid;

	@Override
	public void update(ALS source) {
	}

	@Override
	public String getId() {
		return null;
	}

	@Override
	public ALS createNewInstance() {
		return null;
	}

	@Override
	protected BaseBusinessObject getClassInstance() {
		return null;
	}

	@Override
	protected String getBusObjectCode() {
		return null;
	}

}
