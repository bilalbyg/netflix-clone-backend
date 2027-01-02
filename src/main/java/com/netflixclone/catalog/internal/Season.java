package com.netflixclone.catalog.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "season")
class Season {

	@Id
	@GeneratedValue
	private UUID id;

	@Column(nullable = false)
	private int number;

	@OneToMany
	@JoinColumn(name = "season_id", nullable = false)
	@OrderBy("number")
	private List<Episode> episodes = new ArrayList<>();

	UUID getId() {
		return id;
	}

	int getNumber() {
		return number;
	}

	List<Episode> getEpisodes() {
		return episodes;
	}
}
