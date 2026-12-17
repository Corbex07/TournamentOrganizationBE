package nl.fontys.tournamentorganization.bll.services;

import nl.fontys.tournamentorganization.Api.DTOs.User.AuthResponseDTO;
import nl.fontys.tournamentorganization.Api.DTOs.User.UserLoginRequestDTO;
import nl.fontys.tournamentorganization.Api.DTOs.User.UserRegistrationRequestDTO;
import nl.fontys.tournamentorganization.bll.Domains.UserDomain;
import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.UserRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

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

    public void register(UserRegistrationRequestDTO requestDTO) {

        if (userRepository.existsByEmail(requestDTO.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        if (userRepository.existsByUsername(requestDTO.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String passwordHash = passwordEncoder.encode(requestDTO.password());

        UserDomain userDomain = new UserDomain(
                requestDTO.username(),
                requestDTO.email(),
                passwordHash
        );
        userDomain.setRole(
                requestDTO.isOrganiser()
                        ? Roles.Organiser
                        : Roles.User
        );

        userRepository.save(userDomain);
    }

    public UserDomain authenticate(UserLoginRequestDTO requestDTO) {

        UserDomain user = userRepository
                .findByEmail(requestDTO.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                requestDTO.password(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        return user;
    }

    public AuthResponseDTO login(UserLoginRequestDTO requestDTO) {
        UserDomain userDomain = authenticate(requestDTO);

        String token = jwtService.generateToken(userDomain);

        ResponseCookie cookie =  ResponseCookie
                .from("accessToken", token)
                .domain("localhost")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofHours(24))
                .build();

        return new AuthResponseDTO(HttpHeaders.SET_COOKIE, cookie.toString());
    }


}
