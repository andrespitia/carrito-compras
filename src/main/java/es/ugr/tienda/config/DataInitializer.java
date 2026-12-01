package es.ugr.tienda.config;

import es.ugr.tienda.model.Product;
import es.ugr.tienda.model.Usuario;
import es.ugr.tienda.repository.ProductRepository;
import es.ugr.tienda.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;


@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           ProductRepository productRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            
            usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"), "ADMIN"));
            usuarioRepository.save(new Usuario("usuario", passwordEncoder.encode("usuario123"), "USER"));
        }

        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                new Product("Aceite de oliva 1 L", new BigDecimal("9.95"),
                        "Aceite de oliva virgen extra de Jaén, prensado en frío.", 20),
                new Product("Café molido 250 g", new BigDecimal("3.40"),
                        "Café 100 % arábica de tueste natural.", 35),
                new Product("Pan de pueblo 800 g", new BigDecimal("2.80"),
                        "Pan de masa madre cocido en horno de leña.", 12),
                new Product("Queso Pera 400 g", new BigDecimal("8.75"),
                        "Queso de pasta blanda con forma de pera.", 8),
                new Product("Miel 500 g", new BigDecimal("6.20"),
                        "Miel de flores de la Alpujarra.", 10)
            ));
        }
    }
}
