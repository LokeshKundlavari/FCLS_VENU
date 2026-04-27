/**
 * 
 */
package com.finexcore.fcls.usc.web;

import java.util.List;

import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.data.domain.Example;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.model.MappingConfig;
import com.finexcore.fcls.usc.data.model.MappingConfigData;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.repository.MappingConfigDataRepository;
import com.finexcore.fcls.usc.repository.MappingConfigRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 */
@Slf4j
@RestController
@RequestMapping("/api/mappingConfig")
public class MappingConfigController extends GenericController<MappingConfig> {

	private final MappingConfigDataRepository dataRepo;

	private final MappingConfigRepository mcRepo;

	public MappingConfigController(GenericRepository<MappingConfig> repository, MappingConfigDataRepository dataRepo,
			MappingConfigRepository mcRepo) {
		super(repository);
		this.dataRepo = dataRepo;
		this.mcRepo = mcRepo;
	}

	@PostMapping("/mappingDetails/{mappingCode}")
	public ResponseEntity<Object> mapDetails(@RequestBody Object reqObj, @PathVariable String mappingCode) {
		Object resObj = new Object();
		String jsonStr = "{";
		ObjectMapper objMapper = new ObjectMapper();
		try {
			log.info(mappingCode);
			MappingConfig mcd = new MappingConfig();
			mcd.setMappingConfigCode(mappingCode);
			List<MappingConfig> mcdList = mcRepo.findAll(Example.of(mcd));
			log.info(mcdList.size()+"");
			if (mcdList != null && !mcdList.isEmpty()) {
				MappingConfig mc = mcdList.get(0);
				// log.info(mc.getMappingData().size());
				int i = 0;
				MappingConfigData mcData = new MappingConfigData();
				mcData.setMappingConfigRid(mc);
				List<MappingConfigData> mcDataList = dataRepo.findAll(Example.of(mcData));
				for (MappingConfigData configData : mcDataList) {
					Object propValue = PropertyUtils.getProperty(reqObj, configData.getSourceFieldName());
					if (propValue != null) {
						log.info(PropertyUtils.getPropertyType(reqObj, configData.getSourceFieldName())+"");
						jsonStr = jsonStr + " " + "\"" + configData.getTargetFieldName() + "\":" + "\"" + propValue
								+ "\"";
						if (i > 0) {
							jsonStr = jsonStr + ",";
						}
						i++;
					}
				}
			}
			if (!"{".equals(jsonStr)) {
				jsonStr = jsonStr + " " + "}";
				resObj = objMapper.readValue(jsonStr, Object.class);
			} else {
				resObj = objMapper.readValue("{}", Object.class);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return ResponseEntity.ok(resObj);
	}
}
