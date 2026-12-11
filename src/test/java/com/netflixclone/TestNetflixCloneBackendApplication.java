package com.netflixclone;

import org.springframework.boot.SpringApplication;

public class TestNetflixCloneBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(NetflixCloneBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
