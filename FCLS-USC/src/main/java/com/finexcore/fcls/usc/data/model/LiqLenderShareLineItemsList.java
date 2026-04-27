package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "lineItems")
public class LiqLenderShareLineItemsList {

	@JacksonXmlProperty(localName = "numberOfDays")
    private String numberOfDays;
}
