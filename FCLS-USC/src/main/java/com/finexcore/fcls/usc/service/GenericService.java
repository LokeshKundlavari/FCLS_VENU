/**
 * 
 */
package com.finexcore.fcls.usc.service;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.model.NotFound;
import com.finexcore.fcls.usc.repository.GenericRepository;

/**
 * 
 */
@Service
public abstract class GenericService<T extends GenericEntity<T>> {

	private final GenericRepository<T> repository;

	public GenericService(GenericRepository<T> repository) {
		this.repository = repository;
	}

	public Page<T> getPage(Pageable pageable) {
		return repository.findAll(pageable);
	}

	public T get(String id) throws NotFound {
		return repository.findById(id).orElseThrow(() -> new NotFound(id));
	}

	@Transactional
	public T update(T updated) throws NotFound {
		T dbDomain = get(updated.getId());
		dbDomain.update(updated);

		return repository.save(dbDomain);
	}

	@Transactional
	public T create(T newDomain) {
		T dbDomain = newDomain.createNewInstance();
		return repository.save(dbDomain);
	}

	@Transactional
	public void delete(String id) throws NotFound {
		// check if object with this id exists
		get(id);
		repository.deleteById(id);
	}

	public Page<T> find(T domain, Pageable pageable) {
		Example<T> example = Example.of(domain);
		return repository.findAll(example, pageable);
	}

	public long count() {
		return repository.count();
	}
}
