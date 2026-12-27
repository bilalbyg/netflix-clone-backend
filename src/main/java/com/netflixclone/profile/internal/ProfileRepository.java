package com.netflixclone.profile.internal;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProfileRepository extends JpaRepository<Profile, UUID> {

	List<Profile> findByAccountIdOrderByCreatedAtAscIdAsc(UUID accountId);

	long countByAccountId(UUID accountId);
}
