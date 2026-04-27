//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Version					                  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Raudha Ahmed                             	  //
//     Written on                       : 28 Dec 2023                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  // 
//                                                                                    //  
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;

import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_VERSION")
public class Version implements Serializable, GenericEntity<Version> {

	private static final long serialVersionUID = -6047895224977134048L;

	@Transient
	private String busObjectCode = "VER";
	
	@Id
	@Column(name = "VER_VERSION", length = 10)
	private String version;

	@Column(name = "VER_MODULE", length = 25)
	private String module;

	
	@Override
	public void update(Version source) {
		this.version = source.getVersion();
		this.module = source.getModule();
	}


	@Override
	public String getId() {
		return null;
	}


	@Override
	public Version createNewInstance() {
		return null;
	}

}
