package es.ugr.tienda.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()

                
                .requestMatchers(antMatcher("/"), antMatcher("/index"), antMatcher(HttpMethod.GET, "/products"),
                                 antMatcher("/login"), antMatcher("/css/**"), antMatcher("/error")).permitAll()
                
                .requestMatchers(antMatcher("/products/add"), antMatcher("/products/edit/**"),
                                 antMatcher("/products/delete/**"), antMatcher("/admin/**"),
                                 //solo para admin mas extricto 
                                 antMatcher("/h2-console/**")).hasRole("ADMIN")
                                .requestMatchers(antMatcher("/cart/**")).authenticated()

                
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/products/export")).hasRole("ADMIN")
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/products/**")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/warehouses/**")).permitAll()
                .requestMatchers(antMatcher("/api/products/**")).hasRole("ADMIN")
                .requestMatchers(antMatcher("/api/cart/**")).authenticated()             
                .requestMatchers(antMatcher("/api/orders/**")).authenticated()
                .requestMatchers(antMatcher("/api/auth/**")).authenticated()
                .anyRequest().authenticated()
            )
           
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/products")
                .permitAll()
            )
            
            .httpBasic(Customizer.withDefaults())
            
            .exceptionHandling(ex -> ex
                    
                    .defaultAuthenticationEntryPointFor(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), antMatcher("/api/**"))
                    
                    .defaultAuthenticationEntryPointFor(
                            new LoginUrlAuthenticationEntryPoint("/login"), AnyRequestMatcher.INSTANCE)
                )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            //Activo en la web. Solo lo desactiva para /h2-console/** y para la API /api/**
            .csrf(csrf -> csrf.ignoringRequestMatchers(antMatcher("/h2-console/**"), antMatcher("/api/**")))
            
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
