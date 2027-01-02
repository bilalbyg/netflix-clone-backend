package com.netflixclone.catalog.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

interface HomeRowRepository extends JpaRepository<HomeRow, UUID> {

	List<HomeRow> findByOrderByPosition(Limit limit);

	List<HomeRow> findByPositionGreaterThanOrderByPosition(int position, Limit limit);

	Optional<HomeRow> findFirstByLayoutOrderByPosition(RowLayout layout);
}
