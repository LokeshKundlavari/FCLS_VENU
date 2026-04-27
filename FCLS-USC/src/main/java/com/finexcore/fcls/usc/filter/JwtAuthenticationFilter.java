package com.finexcore.fcls.usc.filter;
 
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.config.PropertiesConfig;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
 
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter { // interceptor
 
	@Value("${jwt.certificatePath}")
	private String certificatePath;
 
//	@Value("${jwt.privateKeyPath}")
//	private String privateKeyPath;
 
	@Value("${jwt.expirationMs}")

	private long jwtExpirationMs;
 
	// JwtAuthenticationFilter jwtAuthenticationFilter;
 
	private final UsersRepository usersRepository;
	private final ResourceLoader resourceLoader;
	private final PropertiesConfig prop;

 
	private final ObjectMapper objectMapper = new ObjectMapper();
 
	@Override

	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)

			throws ServletException, IOException {
 
		Boolean jwtStatus;
		String requestUri = request.getRequestURI();
		if (requestUri.equals("/fcls/user/login") || requestUri.startsWith("/fcls/swagger-ui") || requestUri.startsWith("/fcls/v3/api-docs") || requestUri.startsWith("/fcls/swagger-resources") || requestUri.startsWith("/fcls/webjars")
		|| requestUri.startsWith("/fcls/branch") || requestUri.startsWith("/fcls/department") || requestUri.startsWith("/fcls/labelDictionary") ||
		requestUri.startsWith("/fcls/ws") || requestUri.startsWith("/fcls/applicationVersion") || requestUri.startsWith("/fcls/utils") || requestUri.contains("/fcls/") || requestUri.startsWith("/fcls/static/")|| requestUri.startsWith("/fcls/functionAccess/mockLogin"))
		{
	        filterChain.doFilter(request, response);
	        return;
	    }
		Cookie[] cookies = request.getCookies();  
		String jwt = null;   
		if(cookies != null) {            
		  for(Cookie cookie : cookies) {			
			if(cookie.getName().equals("accesstoken")){
				jwt = cookie.getValue();
				}
		  }
		}
		if (StringUtils.isEmpty(jwt)) {// empty to true
			response.getWriter().write(errorResponse(response, "Unauthorized"));
 		 return;
		} else {
			try {
				jwtStatus = validateToken(jwt);
				if (jwtStatus==false) {
					response.getWriter().write(errorResponse(response, "Unauthorized"));
					return;
				} else {
					String juserId = getUserIDFromToken(jwt);
					if (StringUtils.isEmpty(juserId)) {// empty to true
						response.getWriter().write(errorResponse(response, "Bad Request"));
						return;
					} else {
						Boolean userStatus = isUserOnline(juserId, response);
						if (userStatus) {
							filterChain.doFilter(request, response);
						} else {
							response.getWriter().write(errorResponse(response, "Access Forbidden"));
							return;
						}
					}
				}
			} catch (Exception e) {
				log.info("Method Execution Error");
				return;
			}
		}
	}
	
	private Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = new ArrayList<>(); 
		return authorities;
	}
 
	// Validate token

	public boolean validateToken(String token) throws Exception {
		SignedJWT signedJWT = SignedJWT.parse(token);
		PublicKey publicKey = getPublicKeyFromCertificate();
		// Cast to RSAPublicKey
		RSAPublicKey rsaPublicKey = (RSAPublicKey) publicKey;
		// Create an RSAKey from the RSAPublicKey
		RSAKey rsaKey = new RSAKey.Builder(rsaPublicKey).build();
		RSASSAVerifier verifier = new RSASSAVerifier(rsaKey);
		// Verify the signature
		if (!signedJWT.verify(verifier)) {
			return false; // Token signature is invalid
		}
		// Check the claims
		JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
		return isTokenExpired(claims);
	}
 
	// Check if token is expired
	private boolean isTokenExpired(JWTClaimsSet claims) {
		Date expirationTime = claims.getExpirationTime();
		// Create a calendar instance and add 30 minutes to the current time
		// Assuming expirationTime is a Date object
		Calendar calendar = Calendar.getInstance();
		calendar.add(Calendar.HOUR, 24);
		Date twentyFourHoursLater = calendar.getTime();
		return expirationTime.before(twentyFourHoursLater);
	}
 
	// Read Public Key from Certificate for validation
	private PublicKey getPublicKeyFromCertificate() throws Exception {
		CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
		
//		Resource resource = resourceLoader.getResource(certificatePath);
//   	 	String ckey="D:/FCLS/fcls-service/jwtcertificates/wildcard.crt";
		String ckey = prop.getJwt().get("certificatePath");
		File certFile = new File(ckey);
		
		X509Certificate certificate = (X509Certificate) certFactory
				.generateCertificate(Files.newInputStream(certFile.toPath()));
		return certificate.getPublicKey();
	}

	// Extract userRID from token
	public String getUserIDFromToken(String token) throws Exception {
		SignedJWT signedJWT = SignedJWT.parse(token);
		return signedJWT.getJWTClaimsSet().getSubject();
	}
 
	public boolean isUserOnline(String userId, HttpServletResponse response) throws IOException {
		try {
			String uiUser = usersRepository.findUserIndicatorByUserId(userId);
			if (uiUser != null && "Y".equals(uiUser)) {
				return true;
			}
			return false;
		} catch (Exception e) {
			response.getWriter().write(errorResponse(response, "Unauthorized"));
			// Throw 401 Unauthorized exception if an error occurs
			// throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Failed to
			// retrieve user online status", e);
		}
		return false;
	}
 
	public String errorResponse(HttpServletResponse response, String msg) {
		StatusRespError errorBuild = StatusRespError.builder().msgType("ERROR").msgCodeId("MSG000").msgDisplay(msg)
				.build();
		log.error("Error occurred : {}", errorBuild);
		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		String jsonResponse = null;
		try {
			jsonResponse = objectMapper
					.writeValueAsString(CommonUtils.failResponse(InternalMsgRespEnum.FAILNOACCESS, errorBuild));
		} catch (JsonProcessingException e) {
			log.info("Sending Error Resopnse Exception");
		}
		return jsonResponse;
	}
}

 