package com.netflixclone.identity.internal;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Signs an account out on many devices at once. Access tokens stay valid until they expire. */
@Service
class EndAccountSessions {

	private final JdbcClient jdbc;

	EndAccountSessions(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	// TODO race condition in both methods, see docs/learning/identity-races.md, exercise 2
	@Transactional
	void endAll(UUID accountId) {
		jdbc.sql("delete from refresh_token where device_id in (select id from device where account_id = ?)")
				.param(accountId)
				.update();
	}

	@Transactional
	void endAllExcept(UUID accountId, UUID clientDeviceId) {
		jdbc.sql("""
				delete from refresh_token
				where device_id in (select id from device where account_id = ? and client_device_id <> ?)
				""")
				.params(accountId, clientDeviceId)
				.update();
	}
}
