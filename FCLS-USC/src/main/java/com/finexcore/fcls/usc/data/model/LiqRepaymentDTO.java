package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "LiqRepaymentDetails")
public class LiqRepaymentDTO {
	@XmlElement
    private double payment;
	@XmlElement
    private double interest;
	@XmlElement
    private double unpaidInterest;
	@XmlElement
    private double principal;
	@XmlElement
    private double unpaidPrincipal;
	@XmlElement
    private String actualDueDate;
	@XmlElement
    private String adjustedDueDate;
	@XmlElement
    private double remainingPrincipalBalance;
	@XmlElement
    private double hostBankPayment;
	@XmlElement
    private double hostBankInterest;
	@XmlElement
    private double hostBankUnpaidInterest;
	@XmlElement
    private double hostBankPrincipal;
	@XmlElement
    private double hostBankUnpaidPrincipal;
	@XmlElement
    private double hostBankRemaining;
	@XmlElement
    private double principalBilled;
	@XmlElement
    private String consolidationType;
	
}
