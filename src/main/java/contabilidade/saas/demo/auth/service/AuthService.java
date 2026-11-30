package contabilidade.saas.demo.auth.service;

import contabilidade.saas.demo.auth.dto.AuthResponse;
import contabilidade.saas.demo.auth.dto.LoginRequest;
import contabilidade.saas.demo.auth.dto.RegisterRequest;
import contabilidade.saas.demo.auth.dto.UserResponse;
import contabilidade.saas.demo.auth.exception.InvalidCredentialsException;
import contabilidade.saas.demo.auth.exception.UserAlreadyExistsException;
import contabilidade.saas.demo.security.JwtService;
import contabilidade.saas.demo.user.entity.User;
import contabilidade.saas.demo.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException();
        }
        User user = new User(request.name(), request.email(), passwordEncoder.encode(request.password()));
        try {
            User createdUser = userRepository.save(user);
            return createAuthResponse(createdUser);
        } catch (DataIntegrityViolationException exception) {
            throw new UserAlreadyExistsException();
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {
        UserResponse userResponse = new UserResponse(user.getId(), user.getName(), user.getEmail());
        return new AuthResponse(userResponse, jwtService.generateToken(user.getId()));
    }
}
