package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)

public class LiqLoanLenderRepaymentDTO {
	
	@JacksonXmlProperty(localName = "loanRid")
    private String loanRid;
	
	@JacksonXmlProperty(localName = "subPricingOption")
    private String subPricingOption;
	
	@JacksonXmlProperty(localName = "loanCurrency")
    private String loanCurrency;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "LenderShareDetails")
    private List<LiqLenderShareDetailsDTO> lenderShareDetails;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "LoanRepayment")
    private List<LiqLoanRepaymentDTO> loanRepayment;
     
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "LenderInterestDetails")
    private List<LiqLenderIntrestDTO> lenderIntrest;
    
}
