package com.netflixclone.catalog.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "movie")
class Movie extends CatalogContent {
}
