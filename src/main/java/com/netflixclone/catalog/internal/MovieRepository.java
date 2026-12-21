package com.netflixclone.catalog.internal;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface MovieRepository extends JpaRepository<Movie, UUID> {

	Optional<Movie> findFirstByFeaturedTrueOrderByCreatedAtDesc();
}
