//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserRoleFunctionAccessController			  //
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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.UserRoleFunctionAccess;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserFunctionService;
import com.finexcore.fcls.usc.service.UserRoleFunctionAccessService;
import com.finexcore.fcls.usc.utils.CommonUtils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@CrossOrigin(origins = "*")
@RequestMapping("/functionAccess")
@RestController
public class UserRoleFunctionAccessController extends GenericController<UserRoleFunctionAccess> {
	
	@Value("${jwt.certificatePath}")
	private String certificatePath;
	
	@Value("${jwt.privateKeyPath}")
	private String privateKeyPath;

	private final UserRoleFunctionAccessService userRoleFunctionAccessService;

	public UserRoleFunctionAccessController(GenericRepository<UserRoleFunctionAccess> repository,
			UserRoleFunctionAccessService userRoleFunctionAccessService, UserFunctionService userFunctionService) {
		super(repository);
		this.userRoleFunctionAccessService = userRoleFunctionAccessService;

	}

	@PostMapping("/addAccessRights")
	public ResponseEntity<Response> addAccessRights(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.userRoleFunctionAccessService.addAccessRights(object));
	}

	@PostMapping("/fetchAccessRightsForLogin")
	public ResponseEntity<Response> fetchAccessRightsForLogin(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.userRoleFunctionAccessService.getAccessRightsOfUserRoleWhileLogin(object));
	}

	@PostMapping("/fetchAccessRightsForUpdate")
	public ResponseEntity<Response> fetchAccessRightsForUpdate(@RequestBody Object object) {
		return ResponseEntity.ok()
				.body(this.userRoleFunctionAccessService.getAccessRightsOfUserRoleWhileAssigning(object));
	}

	@PostMapping("/getRidsOfUserFunctionsWithAccessRights")
	public ResponseEntity<Response> getRidsOfUserFunctionsWithAccessRights(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleFunctionAccessService.getRidsOfUserFunctionsWithAccessRights(object));
	}

	@PostMapping("/mockLogin")
	public ResponseEntity<Response> mockLogin(@RequestBody Object object, HttpServletResponse response) {
		Response mocklogin = userRoleFunctionAccessService.mockLogin(object);
		if(mocklogin.getStatusResponse().isSuccess()) {
			Map<String, Object> functionResp = (Map<String, Object>) mocklogin.getContent().get(0);
	    	UsersEntity object2 = CommonUtils.extractObject(functionResp.get("user"), UsersEntity.class);
		    String token = object2.getToken();
		    System.out.println(token);
		    
//		    HttpHeaders headers = new HttpHeaders();
//		    headers.add("accesstoken",token);
		    Cookie cookie = new Cookie("accesstoken", token); 
		    cookie.setHttpOnly(true);
	        System.out.println("Extracted token: " + token);
		    // Prevent JavaScript access
		    cookie.setSecure(true);  
		    // Use 'true' in production with HTTPS
            cookie.setPath("/");      
		    // Set the cookie path
            cookie.setMaxAge(86400);  // 24 hours
		    // 1 hour expiration
		    response.addCookie(cookie);
		    
		}
		//return ResponseEntity.ok().body(mocklogin);
		return ResponseEntity.ok(this.userRoleFunctionAccessService.mockLogin(object));

	}
}
