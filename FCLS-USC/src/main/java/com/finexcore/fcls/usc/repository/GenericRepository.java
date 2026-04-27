package com.finexcore.fcls.usc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import com.finexcore.fcls.usc.data.model.GenericEntity;

@NoRepositoryBean
public interface GenericRepository<T extends GenericEntity<T>>
		extends JpaRepository<T, String>, QueryByExampleExecutor<T> , JpaSpecificationExecutor<T> {

}
