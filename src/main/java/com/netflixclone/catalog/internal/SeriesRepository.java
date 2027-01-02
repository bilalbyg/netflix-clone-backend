package com.netflixclone.catalog.internal;

import java.util.Optional;

interface SeriesRepository extends CatalogContentRepository<Series> {

	Optional<Series> findFirstByFeaturedTrueOrderByCreatedAtDesc();
}
