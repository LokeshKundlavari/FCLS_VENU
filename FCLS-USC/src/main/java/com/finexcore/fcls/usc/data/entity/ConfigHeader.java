//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ConfigHeader                                //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : Aug2023                                     //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
@Table(name = "TLS_CONFIG_HEADER")
public class ConfigHeader implements Serializable, GenericEntity<ConfigHeader> {

	private static final long serialVersionUID = 120124643163839027L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "CON";

	@Id
	@Column(name = "CON_RID_CONFIG", length = 25)
	private String configRid;

	@Column(name = "CON_CDE_CONFIG_TYPE", length = 10)
	private String configType;

	@Column(name = "CON_DSC_CONFIG_DESCRIPTION", length = 1023)
	private String configDesc;

	@Override
	public void update(ConfigHeader source) {
		this.configType = source.getConfigType();
		this.configDesc = source.getConfigDesc();
	}

	@Override
	public String getId() {
		return this.getConfigRid();
	}

	@Override
	public ConfigHeader createNewInstance() {
		ConfigHeader newInstance = new ConfigHeader();
		newInstance.setConfigRid(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
