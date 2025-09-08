package com.example.bankcards.controller;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Set;

/**
 * Контроллер для управления аутентификацией и регистрацией пользователей.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String jwtSecret;
    private final long jwtExpiration;

    /**
     * Конструктор контроллера для инициализации зависимостей.
     *
     * @param userRepository репозиторий пользователей
     * @param roleRepository репозиторий ролей
     * @param passwordEncoder кодировщик паролей
     * @param jwtSecret секретный ключ для JWT
     * @param jwtExpiration время жизни JWT-токена
     */
    public AuthController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${jwt.secret}") String jwtSecret,
                          @Value("${jwt.expiration}") long jwtExpiration) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtSecret = jwtSecret;
        this.jwtExpiration = jwtExpiration;
    }

    /**
     * Регистрирует нового пользователя и возвращает JWT-токен.
     *
     * @param user данные пользователя
     * @return JWT-токен
     * @throws RuntimeException если имя пользователя уже существует
     */
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        if(userRepository.findByUsername(user.getUsername()) != null){
            throw new RuntimeException("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role userRole = roleRepository.findByName("USER");
        user.setRoles(Set.of(userRole));
        userRepository.save(user);
        return generateToken(user.getUsername());
    }

    /**
     * Выполняет вход пользователя и возвращает JWT-токен.
     *
     * @param loginRequest данные для входа (имя пользователя и пароль)
     * @return JWT-токен
     * @throws RuntimeException если данные пользователя некорректны
     */
    @PostMapping("/login")
    public String login(@RequestBody User loginRequest){
        User user = userRepository.findByUsername(loginRequest.getUsername());
        if(user != null && passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
            return generateToken(user.getUsername());
        }
        throw new RuntimeException("Invalid data of user");
    }

    /**
     * Генерирует JWT-токен для указанного имени пользователя.
     *
     * @param username имя пользователя
     * @return сгенерированный JWT-токен
     */
    private String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }
}
