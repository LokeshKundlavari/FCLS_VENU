/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 
 */
@Entity
@Data
@Table(name = "TLS_MAPPING_CONFIG_DATA")
public class MappingConfigData implements GenericEntity<MappingConfigData> {

	/**
	 * 
	 */
	// private static final long serialVersionUID = -6384825506416770049L;

	@Id
	@Column(name = "MPD_RID_MAPPING_CONF_DATA", length = 20)
	private String mappingConfDataRid;

	@JoinColumn(name = "MPD_RID_MAPPING_CONFIG")
	@ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, targetEntity = MappingConfig.class)
	private MappingConfig mappingConfigRid;

	@Column(name = "MPC_NME_SRC_FIELD", length = 20)
	private String sourceFieldName;

	@Column(name = "MPC_NME_TAR_FIELD", length = 20)
	private String targetFieldName;

	@Override
	public void update(MappingConfigData source) {
		this.mappingConfDataRid = source.getMappingConfDataRid();
		this.mappingConfigRid = source.getMappingConfigRid();
		this.sourceFieldName = source.getSourceFieldName();
		this.targetFieldName = source.getTargetFieldName();

	}

	@JsonIgnore
	@Override
	public String getId() {
		return getMappingConfDataRid();
	}

	@Override
	public MappingConfigData createNewInstance() {
		MappingConfigData newInstance = new MappingConfigData();
		newInstance.update(this);
		return newInstance;
	}
}
