//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BulkUploadController					      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Raudha Ahmed	                              //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.BulkUploadService;

import lombok.SneakyThrows;

@CrossOrigin(origins = "*")
@RequestMapping("/bulkUpload")
@RestController
public class BulkUploadController {

	private final BulkUploadService bulkUploadService;

	public BulkUploadController(BulkUploadService bulkUploadService) {

		this.bulkUploadService = bulkUploadService;
	}
	
	@SneakyThrows
	@PostMapping("/uploadUserFile")
	public ResponseEntity<Response> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam String suppressWarnings
			, @RequestParam String userId
			, @RequestParam String createUserId, @RequestParam String createCountry, @RequestParam String createLocation
			, @RequestParam String createIP) {
		
        Map<String, Object> params = new HashMap<>();
        params.put("suppressWarnings", suppressWarnings);
        params.put("userId", userId);
        params.put("createUserId", createUserId);
        params.put("createCountry", createCountry);
        params.put("createLocation", createLocation);
        params.put("createIP", createIP);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(params);
		Object object = objectMapper.readValue(jsonString, Object.class);
		return ResponseEntity.ok(bulkUploadService.uploadFile(file, object));
	}
}
