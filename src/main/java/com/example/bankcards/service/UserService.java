package com.example.bankcards.service;

import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Сервис для управления пользователями.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Конструктор сервиса для инициализации зависимостей.
     *
     * @param userRepository репозиторий пользователей
     * @param roleRepository репозиторий ролей
     * @param passwordEncoder кодировщик паролей
     */
    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Создаёт нового пользователя.
     *
     * @param userDto данные пользователя
     * @return DTO созданного пользователя
     * @throws RuntimeException если имя пользователя уже существует
     */
    @Transactional
    public UserDto createUser(UserDto userDto) {
        if (userRepository.findByUsername(userDto.getUsername()) != null) {
            throw new RuntimeException("Username already exists");
        }
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        Role userRole = roleRepository.findByName("USER");
        user.setRoles(Set.of(userRole));
        User savedUser = userRepository.save(user);
        return new UserDto(savedUser.getId(), savedUser.getUsername());
    }

    /**
     * Получает список всех пользователей.
     *
     * @return список DTO пользователей
     */
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserDto(user.getId(), user.getUsername()))
                .collect(Collectors.toList());
    }

    /**
     * Получает пользователя по ID.
     *
     * @param id ID пользователя
     * @return DTO пользователя
     * @throws CardNotFoundException если пользователь не найден
     */
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("User not found"));
        return new UserDto(user.getId(), user.getUsername());
    }

    /**
     * Удаляет пользователя по ID.
     *
     * @param id ID пользователя
     * @throws CardNotFoundException если пользователь не найден
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("User not found"));
        userRepository.delete(user);
    }
}
