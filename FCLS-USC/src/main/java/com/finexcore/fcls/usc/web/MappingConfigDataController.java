/**
 * 
 */
package com.finexcore.fcls.usc.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.model.MappingConfigData;
import com.finexcore.fcls.usc.repository.GenericRepository;

/**
 * 
 */
@RestController
@RequestMapping("/api/mappingConfigData")
public class MappingConfigDataController extends GenericController<MappingConfigData> {

	public MappingConfigDataController(GenericRepository<MappingConfigData> repository) {
		super(repository);
	}

}
