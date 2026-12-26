package com.netflixclone.catalog.internal;

import java.util.List;
import java.util.Locale;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalog")
class HomeRowController {

	private final HomeRowRepository rows;

	HomeRowController(HomeRowRepository rows) {
		this.rows = rows;
	}

	/** Open to visitors: the landing page shows it before signing in. */
	@GetMapping("/trending")
	@Transactional(readOnly = true)
	ResponseEntity<HomeRowResponse> trending(Locale locale) {
		return ResponseEntity.of(rows.findFirstByLayoutOrderByPosition(RowLayout.TOP_TEN)
				.map(row -> HomeRowResponse.from(row, locale)));
	}

	@GetMapping("/rows")
	@Transactional(readOnly = true)
	List<HomeRowResponse> rows(Locale locale) {
		return rows.findAllByOrderByPosition().stream().map(row -> HomeRowResponse.from(row, locale)).toList();
	}
}
