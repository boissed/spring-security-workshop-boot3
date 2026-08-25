package wf.garnier.devoxx;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		return http
				.authenticationProvider(danielAuthenticationProvider())
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/error", "/login", "/login-error").permitAll()
						.requestMatchers("/favicon.ico").permitAll()  // Optional if covered by static resources
						.requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
						.anyRequest().authenticated()
				)
				.httpBasic(httpBasic -> {})  // Empty lambda instead of withDefaults()
				.formLogin(form -> {})
				.oauth2Login(oauth2 -> oauth2
						.withObjectPostProcessor(new RateLimiteAuthenticationProviderProcessor<>(
								org.springframework.security.oauth2.client.oidc.authentication.OidcAuthorizationCodeAuthenticationProvider.class))
				)
				.with(new RobotAccountConfigurer(), robot -> robot
						.password("beep-boop")
						.password("boop-beep")
				)
				.build();
	}

	@Bean
	public UserDetailsService userDetailsService() {
		UserDetails user = User.builder()
				.username("user")
				.password("{noop}password")  // {noop} for plain text password in demo
				.roles("USER")
				.build();

		return new InMemoryUserDetailsManager(user);
	}

	@Bean
	public AuthenticationProvider danielAuthenticationProvider() {
		return new DanielAuthenticationProvider();
	}

	@Bean
	public AuthenticationProvider robotAuthenticationProvider() {
		return new RobotAuthenticationProvider("beep-boop", "boop-beep");
	}
}