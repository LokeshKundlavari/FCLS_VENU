package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;

@Data
public class AccountType {
	
	@JacksonXmlProperty(localName = "remittanceMethod")
    private String remittanceMethod;
}
