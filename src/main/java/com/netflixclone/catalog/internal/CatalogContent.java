package com.netflixclone.catalog.internal;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

/** Columns that {@link Movie} and {@link Series} share. Not an entity and has no table of its own. */
@MappedSuperclass
abstract class CatalogContent {

	@Id
	@GeneratedValue
	private UUID id;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 2000)
	private String description;

	@Column(nullable = false, length = 300)
	private String attribution;

	@Column(nullable = false, length = 500)
	private String attributionUrl;

	@Column(nullable = false)
	private int releaseYear;

	@Column(nullable = false, length = 50)
	private String genre;

	@Column(nullable = false, length = 20)
	private String maturityRating;

	@Column(length = 500)
	private String imageUrl;

	private boolean featured;

	private boolean top10;

	@jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
	@Column(length = 30)
	private Badge badge;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	UUID getId() {
		return id;
	}

	String getName() {
		return name;
	}

	String getDescription() {
		return description;
	}

	String getAttribution() {
		return attribution;
	}

	String getAttributionUrl() {
		return attributionUrl;
	}

	int getReleaseYear() {
		return releaseYear;
	}

	String getGenre() {
		return genre;
	}

	String getMaturityRating() {
		return maturityRating;
	}

	boolean isTop10() {
		return top10;
	}

	Badge getBadge() {
		return badge;
	}

	String getImageUrl() {
		return imageUrl;
	}
}
