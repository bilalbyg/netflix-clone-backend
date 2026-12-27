package com.netflixclone.profile.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "profile")
class Profile {

	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Column(nullable = false, updatable = false)
	private UUID accountId;

	@Column(nullable = false, length = 50)
	private String name;

	@Column(name = "is_kids", nullable = false)
	private boolean kids;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Avatar avatar;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Profile() {
	}

	Profile(UUID accountId, String name, boolean kids, Avatar avatar) {
		this.accountId = accountId;
		this.name = name;
		this.kids = kids;
		this.avatar = avatar;
	}

	UUID getId() {
		return id;
	}

	String getName() {
		return name;
	}

	boolean isKids() {
		return kids;
	}

	Avatar getAvatar() {
		return avatar;
	}
}
