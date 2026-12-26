package com.netflixclone.identity.internal;

import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

/** Decides which requests need an access token. New API paths need one unless they are listed here. */
@Configuration
class ProtectRequests {

	private static final String EMAIL_VERIFIED = "EMAIL_VERIFIED";

	@Bean
	SecurityFilterChain apiSecurity(HttpSecurity http,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) throws Exception {
		return http
				// The API reads its token from a header, which other sites cannot send. The refresh cookie is SameSite.
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.logout(AbstractHttpConfigurer::disable)
				.requestCache(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(requests -> requests
						.requestMatchers(AuthController.PATH + "/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/v1/catalog/trending").permitAll()
						.requestMatchers("/api/v1/me/**").authenticated()
						.requestMatchers("/api/**").hasAuthority(EMAIL_VERIFIED)
						// Health, API documentation and error pages, as before.
						.anyRequest().permitAll())
				.oauth2ResourceServer(server -> server
						.jwt(jwt -> jwt.jwtAuthenticationConverter(authorities()))
						.authenticationEntryPoint((request, response, e) ->
								errors.resolveException(request, response, null, new NotSignedInException()))
						.accessDeniedHandler((request, response, e) ->
								errors.resolveException(request, response, null, new EmailNotVerifiedException())))
				.build();
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey jwtKey) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(AccessTokens.ISSUER));
		return decoder;
	}

	private static JwtAuthenticationConverter authorities() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter((Jwt jwt) ->
				Boolean.TRUE.equals(jwt.getClaimAsBoolean(AccessTokens.EMAIL_VERIFIED))
						? AuthorityUtils.createAuthorityList(EMAIL_VERIFIED)
						: List.of());
		return converter;
	}
}
