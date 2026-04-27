//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SessionController					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023	                                  //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.web;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.Session;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusResp;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.SessionService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;


@CrossOrigin(origins = "*")
@RequestMapping("/session")
@RestController
public class SessionController extends GenericController<Session> {

	private final SessionService sessionService;

	public SessionController(GenericRepository<Session> repository, SessionService sessionService) {
		super(repository);
		this.sessionService = sessionService;
	}

//	@PostMapping("/update")
//	public ResponseEntity<Response> updateSession(@RequestBody Object object) {
//		return ResponseEntity.ok().body(this.sessionService.updateSession(object));
//	}
	
	@PostMapping("/update")
	public ResponseEntity<Response> updateSession(@RequestBody Map<String, Object> request, HttpServletResponse response) {
	    // Check if the request is a logout request
	    if ("LOGOUT".equalsIgnoreCase((String) request.get("sessionEndType"))) {
	        // Invalidate the accesstoken cookie
	        Cookie cookie = new Cookie("accesstoken", null);
	        cookie.setPath("/");
	        cookie.setMaxAge(0);  // This deletes the cookie
	        cookie.setHttpOnly(true);
	        cookie.setSecure(true);  // Use 'true' in production with HTTPS
	        response.addCookie(cookie);

	        // Call releaseSession if necessary
	        String userId = (String) request.get("userId");
	        sessionService.releaseSession(userId);
	        
	        // Create a StatusResp instance for success response
	        StatusResp statusResponse = StatusResp.builder()
	            .success(true)
	            .status("SUCCESS")
	            .message("Logged out successfully")
	            .build();

	        Response logoutResponse = new Response();
	        logoutResponse.setStatusResponse(statusResponse);
	        logoutResponse.setContent(null); // Or set any relevant content if needed

	        return ResponseEntity.ok(logoutResponse);
	    }

	    // Process the session update normally if logout is not requested
	    return ResponseEntity.ok().body(this.sessionService.updateSession(request));
	}

	
	@GetMapping("/release/{userId}")
	public ResponseEntity<String> updateSession(@PathVariable String userId) {
		return ResponseEntity.ok().body(this.sessionService.releaseSession(userId));
	}

}
