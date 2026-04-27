/**
 * 
 */
package com.finexcore.fcls.usc.service;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.model.MappingConfigData;
import com.finexcore.fcls.usc.repository.GenericRepository;

/**
 * 
 */
@Service
public class MappingConfigDataService extends GenericService<MappingConfigData> {

	public MappingConfigDataService(GenericRepository<MappingConfigData> repository) {
		super(repository);
	}

}
