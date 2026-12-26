package com.netflixclone.identity.internal;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

/** Updates write one column only: saving a whole account could undo a change made at the same moment. */
interface AccountRepository extends JpaRepository<Account, UUID> {

	boolean existsByEmail(String email);

	Optional<Account> findByEmail(String email);

	@Modifying(clearAutomatically = true)
	@Transactional
	@Query("update Account a set a.passwordHash = :passwordHash where a.id = :id")
	void changePassword(UUID id, String passwordHash);

	@Modifying(clearAutomatically = true)
	@Transactional
	@Query("update Account a set a.emailVerifiedAt = :now where a.id = :id and a.emailVerifiedAt is null")
	void markEmailVerified(UUID id, Instant now);
}
