package com.finexcore.fcls.usc.data.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.finexcore.fcls.usc.data.AttributeType;
import com.finexcore.fcls.usc.data.ClassLabel;
import com.finexcore.fcls.usc.data.ClassLabelType;
import com.finexcore.fcls.usc.data.Label;
import com.finexcore.fcls.usc.data.types.BaseBusinessObject;

import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ClassLabel(businessObject = "CUS", code = "CUS", description = "Customer Entity", type = ClassLabelType.BusinessObject)
@Table(name = "TLS_CUSTOMER_TEST_ENTITY")
public class CustomerBussinessEvent extends BaseBusinessObject implements GenericEntity<CustomerBussinessEvent>{
	@Id
	@Label(value = "Customer RID", code = "RID", type = AttributeType.String)
	private String rid;

	@Label(value = "Customer First Name", code = "CFN", type = AttributeType.String)
	private String customerFirstName;

	@Label(value = "Customer Last Name", code = "CLN", type = AttributeType.String)
	private String customerLastName;
	
	@Label(value = "Customer Branch Name", code = "CBN", type = AttributeType.String)
	private String customerBranchName;
	
	@Label(value = "Customer Department", code = "CDP", type = AttributeType.String)
	private String customerDepartment;
	
	@Label(value = "Customer CIF", code = "CIF", type = AttributeType.Integer)
	private int customerCif;
	
	@Label(value = "Branch Number", code = "BRN", type = AttributeType.Integer)
	private int branchNumber=0;
	
	@Label(value = "Customer Currency", code = "CCY", type = AttributeType.Currency)
	private String customerCurrency;
	
	@Label(value = "Branch Currency", code = "BCY", type = AttributeType.Currency)
	private String branchCurrency;
	
	@Label(value = "Customer Loan Amount", code = "AMT", type = AttributeType.Amount)
	private BigDecimal customerLoanAmount;
	
	@Label(value = "Customer Available Amount", code = "AVA", type = AttributeType.Amount)
	private BigDecimal customerAvailableAmount;
	
	@Label(value = "Customer Loan Approval Date", code = "DTE", type = AttributeType.Date)
	private LocalDate customerLoanApprovalDate;
	
	@Label(value = "Customer Approval Timestamp", code = "TSP", type = AttributeType.Timestamp)
	private LocalDateTime approvalTimeStamp;
	
	@Label(value = "Loan Creation Timestamp", code = "TSP", type = AttributeType.Timestamp)
	private LocalDateTime loanCreationTimeStamp;

	@Override
	protected BaseBusinessObject getClassInstance() {
		return this;
	}

	@Override
	protected String getBusObjectCode() {
		return "CUS";
	}

	@Override
	public void update(CustomerBussinessEvent source) {

	}

	@Override
	public String getId() {
		return null;
	}

	@Override
	public CustomerBussinessEvent createNewInstance() {
		return null;
	}

}
