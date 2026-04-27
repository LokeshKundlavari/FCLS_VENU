package com.finexcore.fcls.usc.service;

import java.io.IOException;
import java.text.ParseException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import org.xml.sax.SAXException;

import com.finexcore.fcls.usc.data.model.Response;

public interface LoanIqService {
	public Response getLoanData(Object req)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException;

	public Response getContactDetails(Object req)
			throws IOException, XPathExpressionException, ClassNotFoundException, InstantiationException,
			IllegalAccessException, ClassCastException, SAXException, ParserConfigurationException, ParseException;

	public Response getAllLoans();

	public Response getFilteredLoans(Object object);
}
