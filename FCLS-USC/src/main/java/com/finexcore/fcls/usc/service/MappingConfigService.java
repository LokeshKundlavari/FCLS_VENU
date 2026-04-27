/**
 * 
 */
package com.finexcore.fcls.usc.service;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.model.MappingConfig;
import com.finexcore.fcls.usc.repository.GenericRepository;

/**
 * 
 */
@Service
public class MappingConfigService extends GenericService<MappingConfig> {

	public MappingConfigService(GenericRepository<MappingConfig> repository) {
		super(repository);
	}

}
