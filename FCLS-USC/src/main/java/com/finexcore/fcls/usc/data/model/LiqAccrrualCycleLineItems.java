package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@Data
public class LiqAccrrualCycleLineItems {

	@XmlElement
	private String amountBalance;
	@XmlElement
	private String startDate;
	@XmlElement
	private String endDate;
	@XmlElement
	private double amountAccrued;
	@XmlElement
	private int numberOfDays;
	@XmlElement
	private double allInRate;
}
