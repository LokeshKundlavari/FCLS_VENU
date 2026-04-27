//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StatusRepository.java                       //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 06June2024           						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.finexcore.fcls.usc.data.entity.StatusEntity;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusRepository extends GenericRepository<StatusEntity> {

    @Query("SELECT e FROM StatusEntity e WHERE UPPER(e.statusName) = UPPER(:name)")
    String getStatusCodeByName(@Param("name") String statusName);

    boolean existsByStatusCode(String statusCode);

    boolean existsByStatusName(String statusName);
}