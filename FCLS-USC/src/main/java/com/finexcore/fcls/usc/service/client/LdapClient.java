package com.finexcore.fcls.usc.service.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.entity.ServiceRequestResponseEntity;
import com.finexcore.fcls.usc.data.model.LoginReq;
import com.finexcore.fcls.usc.data.model.LoginResp;
import com.finexcore.fcls.usc.service.LoggingServiceOlder;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class LdapClient {

    @Value("${mock.api.url}")
    private String mockApi;

    final private LoggingServiceOlder loggingService;
    final RestTemplate restTemplate = new RestTemplate();

    public LoginResp LdapConnect(LoginReq req){
        ServiceRequestResponseEntity serviceRequestResponse = new ServiceRequestResponseEntity();

        try{
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.setContentType(MediaType.APPLICATION_JSON);
            String url = mockApi + "/security/ldap/login";
            HttpEntity<LoginReq> requestEntity = new HttpEntity<>(req, headers);
            ResponseEntity<LoginResp> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, LoginResp.class);
            LoginResp loginResp = responseEntity.getBody();

            serviceRequestResponse.setSvcReqResRid(UniqueIDGenerator.generateID("001","SRR"));
            serviceRequestResponse.setRequest(new ObjectMapper().writeValueAsString(req));
            serviceRequestResponse.setResponse(new ObjectMapper().writeValueAsString(loginResp));
            serviceRequestResponse.setOwnerRid("LDAP Service");

            serviceRequestResponse.setCreateUserId(Constants.LOGGING_DEFAULT_USER);
            serviceRequestResponse.setCreateCountry(Constants.LOGGING_DEFAULT_CNTRY);
            serviceRequestResponse.setCreateLocation(Constants.LOGGING_DEFAULT_LOC);
            serviceRequestResponse.setCreateIP(Constants.LOGGING_DEFAULT_IP);
            loggingService.saveServiceLogging(serviceRequestResponse);
            return loginResp;

        }catch (Exception ex){
            log.info("Error in calling ldap service : " + ex.getMessage());
            ex.printStackTrace();
        }
        return LoginResp.builder().status("Failed").message("Login Failed").build();
    }
}
