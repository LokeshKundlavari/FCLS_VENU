package com.finexcore.fcls.usc.data.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.finexcore.fcls.usc.config.KeyValueListDeserializer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqRemittanceInstructions {
	    
	    @JacksonXmlProperty(localName = "preAdviceRiUsd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiUsd;

	    @JacksonXmlProperty(localName = "preAdviceRiAed")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiAed;

	    @JacksonXmlProperty(localName = "preAdviceRiAud")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiAud;

	    @JacksonXmlProperty(localName = "preAdviceRiBhd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiBhd;

	    @JacksonXmlProperty(localName = "preAdviceRiCad")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiCad;

	    @JacksonXmlProperty(localName = "preAdviceRiChf")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiChf;

	    @JacksonXmlProperty(localName = "preAdviceRiDkk")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiDkk;

	    @JacksonXmlProperty(localName = "preAdviceRiDzd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiDzd;

	    @JacksonXmlProperty(localName = "preAdviceRiEgp")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiEgp;

	    @JacksonXmlProperty(localName = "preAdviceRiEur")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiEur;

	    @JacksonXmlProperty(localName = "preAdviceRiGbp")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiGbp;

	    @JacksonXmlProperty(localName = "preAdviceRiHkd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiHkd;

	    @JacksonXmlProperty(localName = "preAdviceRiJod")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiJod;

	    @JacksonXmlProperty(localName = "preAdviceRiJpy")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiJpy;

	    @JacksonXmlProperty(localName = "preAdviceRiKrw")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiKrw;

	    @JacksonXmlProperty(localName = "preAdviceRiKwd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiKwd;

	    @JacksonXmlProperty(localName = "preAdviceRiMyr")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiMyr;

	    @JacksonXmlProperty(localName = "preAdviceRiNok")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiNok;

	    @JacksonXmlProperty(localName = "preAdviceRiNzd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiNzd;

	    @JacksonXmlProperty(localName = "preAdviceRiOmr")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiOmr;

	    @JacksonXmlProperty(localName = "preAdviceRiQar")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiQar;

	    @JacksonXmlProperty(localName = "preAdviceRiSar")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiSar;

	    @JacksonXmlProperty(localName = "preAdviceRiSek")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiSek;

	    @JacksonXmlProperty(localName = "preAdviceRiSgd")
	    @JsonDeserialize(using = KeyValueListDeserializer.class)
	    private List<Map<String, String>> preAdviceRiSgd;

	}

