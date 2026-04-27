package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "LenderRepaymentConsolidation")
public class LiqLenderRepaymentConsolidationDTO {
	
	@JacksonXmlProperty(localName = "repricingDate")
    private String repricingDate;
	

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "LoanLenderRepayment")
    private List<LiqLoanLenderRepaymentDTO> loanLenderRepayment;
}
