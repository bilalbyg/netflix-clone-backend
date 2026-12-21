package com.netflixclone.catalog.internal;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SeriesRepository extends JpaRepository<Series, UUID> {

	Optional<Series> findFirstByFeaturedTrueOrderByCreatedAtDesc();
}
