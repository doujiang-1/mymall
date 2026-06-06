package org.koko.mymalldemo1.config;

import org.koko.mymalldemo1.component.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;

/**
 * Spring Security 配置类
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .cors().and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers(HttpMethod.OPTIONS).permitAll()
            // Swagger 白名单
            .antMatchers("/swagger-ui/**", "/swagger-ui/", "/swagger-resources/**", "/v3/api-docs/**", "/webjars/**", "/swagger-ui/index.html").permitAll()
            // 公共接口
            .antMatchers("/admin/login", "/user/login", "/user/register").permitAll()
            // 商品接口（公开浏览）
            .antMatchers("/product/**").permitAll()
            // 用户接口（管理员和用户都能访问）
            .antMatchers("/user/**").hasAnyRole("ADMIN", "USER")
            // 管理员接口
            .antMatchers("/admin/**").hasRole("ADMIN")
            // 订单接口（用户和管理员都能访问）
            .antMatchers("/order/**").hasAnyRole("ADMIN", "USER")
            // 其他接口需要登录
            .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public HttpFirewall allowDoubleSlashHttpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        return firewall;
    }
}