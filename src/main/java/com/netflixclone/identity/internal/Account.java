package com.netflixclone.identity.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "account")
class Account {

	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 100)
	private String passwordHash;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	/** Null until the user has proved that the email is theirs. */
	private Instant emailVerifiedAt;

	protected Account() {
	}

	Account(String email, String passwordHash) {
		this.email = email;
		this.passwordHash = passwordHash;
	}

	UUID getId() {
		return id;
	}

	String getPasswordHash() {
		return passwordHash;
	}

	String getEmail() {
		return email;
	}

	boolean isEmailVerified() {
		return emailVerifiedAt != null;
	}
}
