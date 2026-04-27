//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ObjectMapperConfig                   		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Create the object mapper using jackson      //
//                                                                                    //
//************************************************************************************//



package com.finexcore.fcls.usc.config;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ObjectMapperConfig {

    private static final ObjectMapper objectMapper = createObjectMapper();

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    private static ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }
}
