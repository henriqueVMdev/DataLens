package br.senai.datalens.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Segurança da API: login livre, todo o resto exige token JWT no header Authorization: Bearer <token>
@Configuration
public class SegurancaConfig {

	private final SecretKey chave;

	// monta a chave HMAC a partir do segredo; falha logo na subida se o segredo for curto demais
	public SegurancaConfig(@Value("${jwt.segredo}") String segredo) {
		byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalStateException("JWT_SEGREDO precisa ter pelo menos 32 caracteres.");
		}
		this.chave = new SecretKeySpec(bytes, "HmacSHA256");
	}

	// regras de acesso: API sem sessão (stateless), sem CSRF (não usa cookie), só /auth/login, /auth/cadastro e GET /saude são públicos
	@Bean
	SecurityFilterChain regrasDeAcesso(HttpSecurity http) throws Exception {
		return http
				.cors(Customizer.withDefaults())
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(rotas -> rotas
						.requestMatchers(HttpMethod.POST, "/auth/login", "/auth/cadastro").permitAll()
						.requestMatchers(HttpMethod.GET, "/saude").permitAll()
						.requestMatchers("/error").permitAll()
						.anyRequest().authenticated())
				.oauth2ResourceServer(recurso -> recurso.jwt(jwt -> {}))
				.build();
	}

	// CORS: só os endereços do front em CORS_ORIGENS (separados por vírgula) podem chamar a API pelo navegador
	@Bean
	CorsConfigurationSource corsConfigurationSource(@Value("${cors.origens}") List<String> origens) {
		CorsConfiguration regras = new CorsConfiguration();
		regras.setAllowedOrigins(origens);
		regras.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		regras.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
		fonte.registerCorsConfiguration("/**", regras);
		return fonte;
	}

	// assina os tokens gerados no login
	@Bean
	public JwtEncoder jwtEncoder() {
		return NimbusJwtEncoder.withSecretKey(chave).build();
	}

	// confere a assinatura e a validade dos tokens recebidos
	@Bean
	public JwtDecoder jwtDecoder() {
		return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
	}

}
