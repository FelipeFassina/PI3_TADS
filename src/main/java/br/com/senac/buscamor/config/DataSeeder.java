package br.com.senac.buscamor.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.StatusQuarto;
import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.repository.QuartoRepository;
import br.com.senac.buscamor.repository.UsuarioRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final QuartoRepository quartoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
        UsuarioRepository usuarioRepository,
        QuartoRepository quartoRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.quartoRepository = quartoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByRole(UserRole.ADMIN)) {
            Usuario admin = new Usuario(
                "Administrador Principal",
                "admin@buscamor.com.br",
                "000.000.000-00",
                passwordEncoder.encode("Admin@123"),
                "(11) 99999-9999",
                UserRole.ADMIN
            );
            usuarioRepository.save(admin);
            System.out.println(">>> Primeiro ADMIN criado: admin@buscamor.com.br / Admin@123");
        }

        if (quartoRepository.count() == 0) {
            Quarto aura = criarQuarto(
                "01",
                "Suíte Aura",
                "Banheira · Cama king · Som ambiente. Uma pausa elegante para dois, com luz suave e texturas naturais.",
                new BigDecimal("189.00"),
                "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto iris = criarQuarto(
                "02",
                "Suíte Íris",
                "Piscina privativa · Sauna · Frigobar. Amplitude, água e calor para deixar o mundo lá fora.",
                new BigDecimal("289.00"),
                "https://images.unsplash.com/photo-1615874694520-474822394e73?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto eclipse = criarQuarto(
                "03",
                "Suíte Eclipse",
                "Hidro dupla · Teto solar · Smart TV. Design envolvente e espaço para celebrar sem pressa.",
                new BigDecimal("399.00"),
                "https://images.unsplash.com/photo-1600607687920-4e2a09cf159d?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto luna = criarQuarto(
                "04",
                "Suíte Luna",
                "Banheira de hidromassagem · Varanda · Frigobar. Um refúgio tranquilo para relaxar e se reconectar.",
                new BigDecimal("249.00"),
                "https://images.unsplash.com/photo-1615874694520-474822394e73?auto=format&fit=crop&w=1600&q=88"
            );

            quartoRepository.saveAll(List.of(aura, iris, eclipse, luna));
            System.out.println(">>> 4 suítes iniciais cadastradas no banco H2.");
        }
    }

    private Quarto criarQuarto(String numero, String nome, String descricao, BigDecimal preco, String imagemUrl) {
        Quarto quarto = new Quarto();
        quarto.setNumero(numero);
        quarto.setNome(nome);
        quarto.setDescricao(descricao);
        quarto.setPrecoDiaria(preco);
        quarto.setImagemUrl(imagemUrl);
        quarto.setStatus(StatusQuarto.ATIVO);
        return quarto;
    }
}