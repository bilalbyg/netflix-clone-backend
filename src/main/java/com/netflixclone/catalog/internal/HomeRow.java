package com.netflixclone.catalog.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "home_row")
class HomeRow {

	@Id
	@GeneratedValue
	private UUID id;

	@ElementCollection
	@CollectionTable(name = "home_row_translation", joinColumns = @JoinColumn(name = "row_id"))
	@MapKeyColumn(name = "locale", length = 2)
	@Column(name = "title", length = 200)
	private Map<String, String> titles = new HashMap<>();

	private String title;

	private int position;

	@jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
	private RowLayout layout;

	@OneToMany
	@JoinColumn(name = "row_id")
	@OrderBy("position")
	private List<HomeRowItem> items;

	UUID getId() {
		return id;
	}

	String getTitle(Locale locale) {
		return titles.getOrDefault(locale.getLanguage(), title);
	}

	int getPosition() {
		return position;
	}

	RowLayout getLayout() {
		return layout;
	}

	List<HomeRowItem> getItems() {
		return items;
	}
}
