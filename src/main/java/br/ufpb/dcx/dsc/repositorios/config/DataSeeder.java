package br.ufpb.dcx.dsc.repositorios.config;

import br.ufpb.dcx.dsc.repositorios.models.User;
import br.ufpb.dcx.dsc.repositorios.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Verifica se já existe um usuário administrador
        User adminUser = userRepository.findByUsername("admin");
        
        if (adminUser == null) {
            // Cria o usuário administrador padrão
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNome("Administrador");
            admin.setEmail("admin@repositorios.com");
            admin.setAdmin(true);
            
            userRepository.save(admin);
            System.out.println("Usuário administrador criado: username=admin, password=admin123");
        } else {
            System.out.println("Usuário administrador já existe: username=admin");
        }
    }
}
