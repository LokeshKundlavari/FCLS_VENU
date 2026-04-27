package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLoanRepaymentDTO {

    @JacksonXmlProperty(localName = "unpaidPrincipal")
    private double unpaidPrincipal;

    @JacksonXmlProperty(localName = "effectiveDate")
    private String effectiveDate;

    @JacksonXmlProperty(localName = "remainingBalance")
    private double remainingBalance;

}
