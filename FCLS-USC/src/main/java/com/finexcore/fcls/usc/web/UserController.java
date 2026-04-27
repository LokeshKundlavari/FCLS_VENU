//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserController							  //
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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.LoginResp;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserService;
import com.finexcore.fcls.usc.utils.CommonUtils;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;

@CrossOrigin(origins = "*")
@RequestMapping("/user")
@RestController
@Tag(name = "User APIs", description = "Endpoints for User Login")
public class UserController extends GenericController<UsersEntity> {

	private final UserService userService;
	
	@Value("${jwt.certificatePath}")
	private String certificatePath;
	
	@Value("${jwt.privateKeyPath}")
	private String privateKeyPath;

	public UserController(GenericRepository<UsersEntity> repository, UserService userService) {
		super(repository);
		this.userService = userService;
	}

//	@Autowired
//	private RequestMappingHandlerMapping requestMappingHandlerMapping;

//	@Autowired
//	private UserService userService;

	@PostMapping("/register")
	public ResponseEntity<Response> registerUser(@RequestBody Object registerReqDTO) {
		return ResponseEntity.ok().body(userService.createUser(registerReqDTO));
	}

	@PostMapping("/login")
	public ResponseEntity<Response> login(@RequestBody Object object, HttpServletResponse response) {
	   	    Response login = userService.login(object);
	    if(login.getStatusResponse().isSuccess()) {
	    	UsersEntity object2 = CommonUtils.extractObject(login.getContent().get(0), UsersEntity.class);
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
		    return ResponseEntity.ok().body(login);

	    }else {
		    return ResponseEntity.ok().body(login);

	    }
	    // Assuming successResponse is the method returning the response body
	}   

	@PostMapping("/login/external/ldap")
	public ResponseEntity<LoginResp> loginExternal(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.loginExternalLdap(object));
	}

	@PostMapping("/generateOtp")
	public ResponseEntity<Response> generateOTP(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.generateOTP(object));
	}

	@PostMapping("/verifyOtp")
	public ResponseEntity<Response> verifyOTP(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.verifyOTP(object));
	}

	@PostMapping("/forgotPassword")
	public ResponseEntity<Response> forgotPassword(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.forgotPassword(object));
	}

	@PostMapping("/resetPassword")
	public ResponseEntity<Response> resetPassword(@RequestBody Object resetPasswordReqDTO) {
		return ResponseEntity.ok().body(userService.resetPassword(resetPasswordReqDTO));
	}

	@PostMapping("/changePassword")
	public ResponseEntity<Response> changePassword(@RequestBody Object resetPasswordReqDTO) {
		return ResponseEntity.ok().body(userService.changePassword(resetPasswordReqDTO));
	}

	@PostMapping("/validatePasswordPolicy")
	public ResponseEntity<Response> checkPasswordPolicies(@RequestBody Object resetPasswordReqDTO) {
		return ResponseEntity.ok().body(userService.checkPasswordPolicies(resetPasswordReqDTO));
	}

	@PostMapping("/autoGeneratePassword")
	public ResponseEntity<Response> generatePasswords() {
		return ResponseEntity.ok(userService.generatePassword());
	}

	@PostMapping("/lockOrUnlockUser")
	public ResponseEntity<Response> lockOrUnlockUser(@RequestParam String userRid, @RequestParam String lockType) {
		return ResponseEntity.ok(userService.lockOrUnlcokUser(userRid, lockType));
	}

	@PostMapping("/actOrInactUser")
	public ResponseEntity<Response> activateOrInactivateUser(@RequestParam String userRid,
			@RequestParam String actType) {
		return ResponseEntity.ok(userService.activateOrInactivateUser(userRid, actType));
	}

	@GetMapping("/fetchUsers")
	public ResponseEntity<Response> fetchUsers(@RequestParam String filterType) {
		return ResponseEntity.ok(userService.fetchUsers(filterType));
	}

	@PostMapping("/inactivateUsersBasedOnMaxInactiveAge")
	public ResponseEntity<Response> inactivateUsers() {
		return ResponseEntity.ok(userService.InactivateUsersBasedOnMaxInactiveAge());
	}

	@PostMapping("/validate")
	public ResponseEntity<Response> validateUser(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.validateUser(object));
	}

	@GetMapping("/getManagers")
	public ResponseEntity<Response> getAllManagers() {
		return ResponseEntity.ok(userService.getAllManagers());
	}

	@PostMapping("/getUserInquireData")
	public ResponseEntity<Response> getUserInquireData(@RequestBody Object object) {
		return ResponseEntity.ok().body(userService.getUserInquireData(object));
	}

	@PostMapping("/getFilteredUsers")
	public ResponseEntity<Response> getFilteredUsers(@RequestBody Object object) {
		return ResponseEntity.ok(userService.getFilteredUsers(object));
	}

	@PostMapping("/initiateUpdateUser")
	public ResponseEntity<Response> initiateUpdateUser(@RequestBody Object object) {
		return ResponseEntity.ok(userService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateUser")
	public ResponseEntity<Response> completeUpdateUser(@RequestBody Object object) {
		return ResponseEntity.ok(userService.completeUpdate(object));
	}

	@PostMapping("/compareUserInquireDTO")
	public ResponseEntity<Response> compareUserInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(userService.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(userService.updateBusinessObjectStatus(object));
	}

	@PostMapping("/createUserBasedOnDTO")
	public ResponseEntity<Response> createUserBasedOnDTO(@RequestBody Object object) {
		return ResponseEntity.ok(userService.createUserBasedOnDTO(object));
	}

	@PostMapping("/getFilteredUsersWithPagination")
	public ResponseEntity<Response> getFilteredUsersWithPagination(@RequestBody Object object) {
		return ResponseEntity.ok(userService.searchUsers(object));
	}

	@PostMapping("/passwordDispatch")
	public ResponseEntity<Response> passwordDispatch(@RequestBody Object object) {
		return ResponseEntity.ok(userService.passwordDispatch(object));
	}

}
