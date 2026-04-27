package com.finexcore.fcls.usc.web;

import java.io.IOException;
import java.text.ParseException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.xml.sax.SAXException;
import org.springframework.web.bind.annotation.RequestBody;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.LoanIqService;

@CrossOrigin(origins = "*")
@RequestMapping("/Loan")
@RestController
public class LoanIqController {

	private final LoanIqService loanIqService;

	public LoanIqController(LoanIqService loanIqService) {
		this.loanIqService = loanIqService;
	}

	@GetMapping("/getAllLoan")
	public ResponseEntity<Response> fetchAllLoans() {
		return ResponseEntity.ok(this.loanIqService.getAllLoans());
	}

	@PostMapping("/getFilteredLoans")
	public ResponseEntity<Response> getFilteredBanks(@RequestBody Object object) {
		return ResponseEntity.ok(this.loanIqService.getFilteredLoans(object));
	}

	@PostMapping("/getLoanDetails")
	public ResponseEntity<Response> getLoanDetails(@RequestBody Object req)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
		return ResponseEntity.ok().body(this.loanIqService.getLoanData(req));
	}

//	@PostMapping("/getLoanRepaymentDetails")
//	public ResponseEntity<Response> getLoanRepaymentDetails(@RequestBody Object req) throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException, ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
//		return ResponseEntity.ok().body(this.loanIqService.getLoanRepaymentDetails(req));
//	}
//	
//	@PostMapping("/getLoanAccrualCycleDetails")
//	public ResponseEntity<Response> getLoanAccrualCycleDetails(@RequestBody Object req) throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException, ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
//		return ResponseEntity.ok().body(this.loanIqService.getLoanAccrualCycleDetails(req));
//	}
//	
//	@PostMapping("/getLoanLenderDetails")
//	public ResponseEntity<Response> getLoanLenderDetails(@RequestBody Object req) throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException, ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
//		return ResponseEntity.ok().body(this.loanIqService.getLoanLenderDetails(req));
//	}
}
