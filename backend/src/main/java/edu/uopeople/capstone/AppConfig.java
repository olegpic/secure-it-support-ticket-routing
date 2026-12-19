package edu.uopeople.capstone;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

@Configuration
@EnableMethodSecurity
public class AppConfig {
    @Bean
    DataSource dataSource(@Value("${app.db.path}") String dbPath) throws Exception {
        Path path = Path.of(dbPath).toAbsolutePath();
        Files.createDirectories(path.getParent());
        DriverManagerDataSource source = new DriverManagerDataSource();
        source.setDriverClassName("org.sqlite.JDBC");
        source.setUrl("jdbc:sqlite:" + path);
        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    InMemoryUserDetailsManager users(org.springframework.core.env.Environment env, PasswordEncoder encoder) {
        List<UserDetails> users = new java.util.ArrayList<>();
        addUser(users, env, encoder, "APP_REQUESTER_A", "REQUESTER");
        addUser(users, env, encoder, "APP_REQUESTER_B", "REQUESTER");
        addUser(users, env, encoder, "APP_AGENT", "AGENT");
        addUser(users, env, encoder, "APP_ADMIN", "ADMIN");
        return new InMemoryUserDetailsManager(users);
    }

    private void addUser(List<UserDetails> users, org.springframework.core.env.Environment env,
                         PasswordEncoder encoder, String prefix, String role) {
        String name = env.getProperty(prefix + "_USERNAME", "");
        String password = env.getProperty(prefix + "_PASSWORD", "");
        if (!name.isBlank() && !password.isBlank()) {
            users.add(User.withUsername(name).password(encoder.encode(password)).roles(role).build());
        }
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.requestMatchers("/health", "/ui/**").permitAll()
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    RestClient classifierRestClient(@Value("${app.classifier.url}") String url,
                                    @Value("${app.classifier.timeout-ms}") int timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }
}
