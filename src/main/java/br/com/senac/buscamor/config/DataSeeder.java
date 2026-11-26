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
                "Banheira, Cama king, Som ambiente, Smart TV, Ar-condicionado",
                "Um refúgio para farmar.",
                "A Aura foi pensada para fazer aquele 67 com intimidade. A banheira convida a elevar a aura, enquanto a cama king e o som ambiente completam uma atmosfera bem chad para o seu tempo ser só de vocês.",
                new BigDecimal("189.00"),
                "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto iris = criarQuarto(
                "02",
                "Suíte Íris",
                "Piscina privativa, Sauna, Frigobar, Cama king size, Smart TV",
                "Seu próprio espaço para respirar.",
                "Na Íris, cada detalhe foi desenhado para transformar algumas horas em uma experiência inesquecível. A piscina privativa e a sauna criam o ritmo; vocês escolhem como a noite termina.",
                new BigDecimal("289.00"),
                "https://images.unsplash.com/photo-1615874694520-474822394e73?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto eclipse = criarQuarto(
                "03",
                "Suíte Eclipse",
                "Hidro dupla, Teto solar, Smart TV, Som ambiente Bluetooth, Frigobar",
                "Quando o extraordinário vira rotina.",
                "A Eclipse é a escolha para ocasiões especiais. Da hidro dupla ao teto solar, a suíte combina tecnologia, conforto e uma estética envolvente para criar uma noite que merece ser lembrada.",
                new BigDecimal("399.00"),
                "https://images.unsplash.com/photo-1600607687920-4e2a09cf159d?auto=format&fit=crop&w=1600&q=88"
            );

            Quarto luna = criarQuarto(
                "04",
                "Suíte Luna",
                "Banheira de hidromassagem, Varanda, Frigobar, Cama king size, Wi-Fi de alta velocidade",
                "O lugar perfeito para se reconectar.",
                "A Luna oferece um ambiente sereno e acolhedor, ideal para quem busca um momento de paz. A banheira de hidromassagem ajuda a aliviar o estresse, enquanto a varanda proporciona uma visão panorâmica da cidade.",
                new BigDecimal("249.00"),
                "https://images.unsplash.com/photo-1615874694520-474822394e73?auto=format&fit=crop&w=1600&q=88"
            );

            quartoRepository.saveAll(List.of(aura, iris, eclipse, luna));
            System.out.println(">>> 4 suítes iniciais cadastradas no banco.");
        }
    }

    private Quarto criarQuarto(
        String numero,
        String nome,
        String caracteristicas,
        String tituloDescricao,
        String descricaoDetalhada,
        BigDecimal preco,
        String imagemUrl
    ) {
        Quarto quarto = new Quarto();
        quarto.setNumero(numero);
        quarto.setNome(nome);
        quarto.setCaracteristicas(caracteristicas);
        quarto.setTituloDescricao(tituloDescricao);
        quarto.setDescricaoDetalhada(descricaoDetalhada);
        quarto.setPrecoDiaria(preco);
        quarto.setImagemUrl(imagemUrl);
        quarto.setStatus(StatusQuarto.ATIVO);
        return quarto;
    }
}