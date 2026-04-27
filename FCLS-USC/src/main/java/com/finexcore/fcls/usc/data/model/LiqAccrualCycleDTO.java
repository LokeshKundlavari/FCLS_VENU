package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "LoanAccrualCycle")
public class LiqAccrualCycleDTO {
	
	@JacksonXmlProperty (localName = "cycleNumber")
	private int cycleNumber;
	
	@JacksonXmlProperty (localName = "startDate")
	private String startDate;
	
	@JacksonXmlProperty (localName = "endDate")
	private String endDate;
	
	@JacksonXmlProperty (localName = "dueDate")
	private String dueDate;
	
	@JacksonXmlProperty (localName = "cycleDue")
	private double cycleDue;
	
	@JacksonXmlProperty (localName = "accruedToDate")
	private double accruedToDate;
	
	@JacksonXmlProperty (localName = "paidToDate")
	private double paidToDate;
	
	@JacksonXmlProperty (localName = "adjustment")
	private double adjustment;
	
	@JacksonXmlProperty (localName = "manualAccrualAdjustment")
	private double manualAccrualAdjustment;
	
	@JacksonXmlProperty (localName = "amountPriorCycleAdjustment")
	private double amountPriorCycleAdjustment;
	
	@JacksonXmlProperty (localName = "billedAmount")
	private double billedAmount;
	
	@JacksonXmlProperty (localName = "projectedEocAccrual")
	private double projectedEocAccrual;
	
	@JacksonXmlProperty (localName = "projectedEocDue")
	private double projectedEocDue;
	
	@JacksonXmlElementWrapper(localName = "AccrualLineItem")
	@JacksonXmlProperty(localName = "AccrualLineItems")
	private List<LiqAccrrualCycleLineItems> accrualLineItems;
}
