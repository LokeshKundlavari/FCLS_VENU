//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RestrictedPasswordController			      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.entity.RestrictedPassword;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.RestrictedPasswordService;

import lombok.SneakyThrows;

@CrossOrigin(origins = "*")
@RequestMapping("/restrictedPassword")
@RestController
public class RestrictedPasswordController extends GenericController<RestrictedPassword> {

	private final RestrictedPasswordService restrictedPasswordService;

	public RestrictedPasswordController(GenericRepository<RestrictedPassword> repository,
			RestrictedPasswordService restrictedPasswordService) {
		super(repository);
		this.restrictedPasswordService = restrictedPasswordService;
	}

	@SneakyThrows
	@PostMapping("/uploadFile")
	public ResponseEntity<Response> uploadFile(@RequestParam("file") MultipartFile file,
			@RequestParam String createUserId, @RequestParam String createCountry, @RequestParam String createLocation,
			@RequestParam String createIP, @RequestParam String userId, @RequestParam String suppressWarnings,@RequestParam String updateIndicator, @RequestParam String eventHeaderRid) {
		Map<String, Object> obj = new HashMap<>();
		obj.put("createUserId", createUserId);
		obj.put("createCountry", createCountry);
		obj.put("createLocation", createLocation);
		obj.put("createIP", createIP);
		obj.put("userId", userId);
		obj.put("suppressWarnings", suppressWarnings);
		obj.put("updateIndicator", updateIndicator);
		obj.put("eventHeaderRid", eventHeaderRid);
		ObjectMapper objectMapper = new ObjectMapper();
		String jsonString = objectMapper.writeValueAsString(obj);
		Object object = objectMapper.readValue(jsonString, Object.class);

		return ResponseEntity.ok(this.restrictedPasswordService.uploadFile(file, object));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivate(@RequestBody Object restrictedPasswordReq) {
		return ResponseEntity.ok(this.restrictedPasswordService.activateOrInactivate(restrictedPasswordReq));

	}
}
