package com.example.kanban.auth

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.*
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.web.SecurityFilterChain
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import java.util.*

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(unique = true)
    val username: String,
    val password: String,
    val email: String
)

interface UserRepository : JpaRepository<User, Long> {
    fun findByUsername(username: String): User?
}

@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun passwordEncoder() = BCryptPasswordEncoder()

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests { 
                it.requestMatchers("/api/auth/**").permitAll()
                it.anyRequest().authenticated()
            }
            .httpBasic { it.disable() }
        return http.build()
    }
}

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["*"])
class AuthController(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder
) {
    private val jwtSecret = Keys.secretKeyFor(SignatureAlgorithm.HS256)

    @PostMapping("/signup")
    fun signup(@RequestBody user: User): Map<String, String> {
        if (userRepository.findByUsername(user.username) != null) {
            throw RuntimeException("Username already exists")
        }
        val encodedUser = user.copy(password = passwordEncoder.encode(user.password).toString())
        userRepository.save(encodedUser)
        return mapOf("message" to "User registered successfully")
    }

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: Map<String, String>): Map<String, String> {
        val username = loginRequest["username"] ?: throw RuntimeException("Username required")
        val password = loginRequest["password"] ?: throw RuntimeException("Password required")
        
        val user = userRepository.findByUsername(username) ?: throw RuntimeException("User not found")
        
        if (!passwordEncoder.matches(password, user.password)) {
            throw RuntimeException("Invalid password")
        }

        val token = Jwts.builder()
            .setSubject(username)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + 86400000)) // 1 day
            .signWith(jwtSecret)
            .compact()

        return mapOf("token" to token, "username" to username)
    }
}
