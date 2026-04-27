//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SwaggerConfig                               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : July2023                                    //
//      Code Review by                  : Waliu Faleye                                //
//      Code Review on                  : 21Aug2023                                   //
//		Description                     : This class to customize the values in       //
//                                        Swagger UI for documentation purposes       //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SwaggerConfig {
	
	private final PropertiesConfig prop;
	
	@Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title(prop.getSwagger().get("title"))
                .description(prop.getSwagger().get("desc"))
                .version(prop.getSwagger().get("version"))
                .license(new License().name(prop.getSwagger().get("licenseTitle")).url(prop.getSwagger().get("licenseUrl"))))
                .externalDocs(new ExternalDocumentation()
                .description(prop.getSwagger().get("contactDesc"))
                .url(prop.getSwagger().get("contactWebsite")));
    }


	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// enabling swagger-ui part for visual documentation
		registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
		registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
	}

}
