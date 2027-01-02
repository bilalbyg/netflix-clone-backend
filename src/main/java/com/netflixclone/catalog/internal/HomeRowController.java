package com.netflixclone.catalog.internal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Limit;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
	HomeRowPageResponse rows(@RequestParam(required = false) String cursor,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit, Locale locale) {
		Limit oneMore = Limit.of(limit + 1);
		List<HomeRow> found = cursor == null ? rows.findByOrderByPosition(oneMore)
				: rows.findByPositionGreaterThanOrderByPosition(HomeRowCursor.decode(cursor).position(), oneMore);
		return HomeRowPageResponse.from(found, limit, locale);
	}
}
