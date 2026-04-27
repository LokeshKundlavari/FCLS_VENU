package com.finexcore.fcls.usc.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.NoticeHeaderService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/noticeHeader")
@RestController
@RequiredArgsConstructor
public class NoticeHeaderController {

	private final NoticeHeaderService noticeHeaderService;

	@PostMapping("/checkPreAdiveEligibility")
	public ResponseEntity<Response> checkPreAdiveEligibility(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.checkPreAdiveEligibility(object));

	}

	@PostMapping("/createPreAdvice")
	public ResponseEntity<Response> createPreAdvice(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.createPreAdvice(object));

	}

	@PostMapping("/compareNotices")
	public ResponseEntity<Response> compareNotices(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.compareNotices(object));

	}

	@PostMapping("/loadEventOutputs")
	public ResponseEntity<Response> loadEventOutputs(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.loadEventOutputs(object));

	}

	@PostMapping("/executeApprovalChanges")
	public ResponseEntity<Response> executeApprovalChanges(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.executeApprovalChanges(object));

	}

	@PostMapping("/storeNoticePDFs")
	public ResponseEntity<Response> storeNoticePDFs(@RequestParam("files") List<MultipartFile> files) {
		return ResponseEntity.ok(this.noticeHeaderService.storeNoticePDFs(files));

	}

	@PostMapping("/noticeDispatcher")
	public ResponseEntity<Response> noticeDispatcher(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.noticeDispatcher(object));

	}

	@PostMapping("/loadUnsubmittedData")
	public ResponseEntity<Response> loadUnsubmittedData(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.loadUnsubmittedData(object));

	}

	@PostMapping("/resendNotice")
	public ResponseEntity<Response> resendNotice(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.resendNotice(object));

	}

	@PostMapping("/fetchContactDetails")
	public ResponseEntity<Response> fetchContactDetails(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.fetchContactDetails(object));

	}

	@PostMapping("/forwardNotice")
	public ResponseEntity<Response> forwardNotice(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.forwardNotice(object));

	}

	@PostMapping("/abortPreAdvice")
	public ResponseEntity<Response> abortPreAdvice(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.abortPreAdvice(object));

	}

	
	@PostMapping("/getNoticeEmailDeliveryData")
	public ResponseEntity<Response> getNoticeEmailDeliveryData(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.getNoticeEmailDeliveryData(object));

	}
	
	@PostMapping("/loadEventsBasedOnStatus")
	public ResponseEntity<Response> loadEventsBasedOnStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.loadEventsBasedOnStatus(object));

	}
	
	@GetMapping("/updateEventHeadersInNoticeDelivery")
	public ResponseEntity<Response> updateEventHeadersInNoticeDelivery() {
		return ResponseEntity.ok(this.noticeHeaderService.updateEventHeadersInNoticeDelivery());

	}

	@PostMapping("/createConsolidation")
	public ResponseEntity<Response> createConsolidation(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.createConsolidation(object));

	}

	@PostMapping("/updateConsolidation")
	public ResponseEntity<Response> updateConsolidation(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.updateConsolidation(object));

	}
	
//	@PostMapping("/getLoanBusinessObjectDashBoardData")
//	public ResponseEntity<Response> getLoanBusinessObjectDashBoardData(@RequestBody Object object) {
//		return ResponseEntity.ok(this.noticeHeaderService.getLoanBusinessObjectDashBoardData(object));
//
//	}

	@PostMapping("/getLoanSubModuleDashBoardData")
	public ResponseEntity<Response> getLoanSubModuleDashBoardData(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.getLoanSubModuleDashBoardData(object));

	}
	
//	@PostMapping("/getQueueStatistics")
//	public ResponseEntity<Response> getQueueData(@RequestBody Object object) {
//		return ResponseEntity.ok(this.noticeHeaderService.getQueueStatistics(object));
//
//	}

	@PostMapping("/getQueueStatistics")
	public ResponseEntity<Response> getQueueData(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.getQueueStatistics(object));

	}
	
	
	@PostMapping("/getQueueDashBoardData")
	public ResponseEntity<Response> getQueueDashBoardData(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.getQueueDashBoardData(object));

	}
	
	@PostMapping("/getQueueDashBoardDataBasedOnStatus")
	public ResponseEntity<Response> getQueueDashBoardDataBasedOnStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeHeaderService.getQueueDashBoardDataBasedOnStatus(object));

	}
	
	
}
