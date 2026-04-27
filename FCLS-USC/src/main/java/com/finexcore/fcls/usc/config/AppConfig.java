//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : AppConfig                   				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : To get the users data on start of the		  //
//											application            					  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.config;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.utils.Constants;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Data
@Slf4j
public class AppConfig {

    private final UsersRepository usersRepository;
    private final ApplicationContext context;
    private final ConfigurableEnvironment env;

    private static Map<String, String> userData;

    @PostConstruct
    public void init() {
        List<Object[]> userResults = usersRepository.findUserIdAndUserRid();
        userData = userResults.stream()
                .collect(Collectors.toMap(result -> (String) result[0], result -> (String) result[1]));
        log.info("Calling the Users Config Bean...");

        //Added By Charm 04June2024 to disable the swagger for the Prod environment
        Map<String, Object> props = Map.of(
                "springdoc.api-docs.enabled", false,
                "springdoc.swagger-ui.enabled", false
        );
        MapPropertySource propertySource = new MapPropertySource("springdocOverride", props);
        env.getPropertySources().addFirst(propertySource);
        log.info("Overriding properties: {}", props);
    }

    public String convertUserIdToUserRid(String userId) {
        String userRid = userData.get(userId);
        if (userRid == null) {
            loadUserData();
            userRid = userData.get(userId);
            if (userRid == null) {
                log.warn("UserRid is still null even after reloading data from the database for userId: {}", userId);
                throw new CustomException("FAIL", "Unhandled Exception", "MSG00", "Invalid User ID");
            }
        }
        return userRid;
    }

    //Modified By Charm 11March2024
    //To avoid throwing and use try-catch
    public String convertUserIdToUserRidCommon(String userId) {
        String userRid = userData.get(userId);
        if (userRid == null) {
            loadUserData();
            userRid = userData.get(userId);
            if (userRid == null) {
                log.warn("UserRid is still null even after reloading data from the database for userId: {}", userId);
                return Constants.INVALID;
            }
        }
        return userRid;
    }

    public static String convertUserRidToUserId(String userRid) {
        for (Map.Entry<String, String> entry : userData.entrySet()) {
            if (entry.getValue().equals(userRid)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void loadUserData() {
        List<Object[]> userResults = usersRepository.findUserIdAndUserRid();
        userData = userResults.stream()
                .collect(Collectors.toMap(result -> (String) result[0], result -> (String) result[1]));
    }

}
