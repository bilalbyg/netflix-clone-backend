package com.netflixclone.catalog.internal;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

/** Reads films or series newest first. The id decides between titles created at the same moment. */
@NoRepositoryBean
interface CatalogContentRepository<T extends CatalogContent> extends JpaRepository<T, UUID> {

	List<T> findByOrderByCreatedAtDescIdDesc(Limit limit);

	@Query("""
			select c from #{#entityName} c
			where c.createdAt < :createdAt or (c.createdAt = :createdAt and c.id < :id)
			order by c.createdAt desc, c.id desc
			""")
	List<T> findAfter(Instant createdAt, UUID id, Limit limit);
}
