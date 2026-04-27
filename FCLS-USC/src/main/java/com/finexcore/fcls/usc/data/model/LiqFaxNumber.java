package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;
@Data
public class LiqFaxNumber {
	@JacksonXmlProperty(localName = "noticeFaxNumber")
    private String noticeFaxNumber;
}
