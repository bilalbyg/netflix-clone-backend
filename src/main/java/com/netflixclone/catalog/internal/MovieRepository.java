package com.netflixclone.catalog.internal;

import java.util.Optional;

interface MovieRepository extends CatalogContentRepository<Movie> {

	Optional<Movie> findFirstByFeaturedTrueOrderByCreatedAtDesc();
}
