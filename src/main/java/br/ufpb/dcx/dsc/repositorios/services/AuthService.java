package br.ufpb.dcx.dsc.repositorios.services;

import br.ufpb.dcx.dsc.repositorios.dto.ChangePasswordRequestDTO;
import br.ufpb.dcx.dsc.repositorios.dto.LoginRequestDTO;
import br.ufpb.dcx.dsc.repositorios.dto.LoginResponseDTO;
import br.ufpb.dcx.dsc.repositorios.models.User;
import br.ufpb.dcx.dsc.repositorios.repository.UserRepository;
import br.ufpb.dcx.dsc.repositorios.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponseDTO authenticate(LoginRequestDTO loginRequest) {
        // Autentica com o Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // Busca o usuário para obter informações adicionais
        User user = userRepository.findByUsername(loginRequest.getUsername());
        
        // Gera o token JWT
        String token = jwtUtil.generateToken(loginRequest.getUsername());

        return new LoginResponseDTO(token, user.getUsername(), user.isAdmin());
    }

    public void changePassword(ChangePasswordRequestDTO changePasswordRequest) {
        User user = userRepository.findByUsername(changePasswordRequest.getUsername());
        if (user == null) {
            throw new RuntimeException("Usuário não encontrado");
        }

        // Verifica se a senha atual está correta
        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Senha atual incorreta");
        }

        // Criptografa e salva a nova senha
        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);
    }
}
