/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 
 */
@Entity
@Data
@Table(name = "TLS_MAPPING_CONFIG")
public class MappingConfig implements GenericEntity<MappingConfig> {

	/**
	 * 
	 */
	// private static final long serialVersionUID = -4359619412326229419L;

	@Id
	@Column(name = "MPC_RID_MAPPING_CONFIG", length = 20)
	private String mappingConfigRid;

	@Column(name = "MPC_CDE_MAPPING_CONFIG", length = 10)
	private String mappingConfigCode;

	@Column(name = "MPC_DSC_MAPPING_CONFIG", length = 256)
	private String mappingConfigDescription;

	@Column(name = "MPC_RID_MAPPING_EVENT", length = 10)
	private String mappingConfigEventRid;

	// @JsonIgnore
	// @OneToMany(mappedBy = "mappingConfigRid", fetch = FetchType.EAGER,
	// targetEntity = MappingConfigData.class, cascade = CascadeType.ALL)
	// @OneToMany(mappedBy = "mappingConfigRid")
	// Set<MappingConfigData> mappingData;

	@Override
	public void update(MappingConfig source) {
		this.mappingConfigCode = source.getMappingConfigCode();
		this.mappingConfigDescription = source.getMappingConfigDescription();
		this.mappingConfigRid = source.getMappingConfigRid();
		this.mappingConfigEventRid = source.getMappingConfigEventRid();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getMappingConfigRid();
	}

	@Override
	public MappingConfig createNewInstance() {
		MappingConfig newInstance = new MappingConfig();
		newInstance.update(this);

		return newInstance;
	}
}
