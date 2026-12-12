package com.gamestore.backend.config;

import com.gamestore.backend.model.Game;
import com.gamestore.backend.model.Role;
import com.gamestore.backend.model.User;
import com.gamestore.backend.repository.GameRepository;
import com.gamestore.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final GameRepository gameRepo;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository userRepo, GameRepository gameRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.gameRepo = gameRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() == 0) {
            User admin = new User();
            admin.setName("Administrador GameStore");
            admin.setEmail("admin@gamestore.cl");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole(Role.ROLE_ADMIN);

            User client = new User();
            client.setName("Cliente Prueba");
            client.setEmail("cliente@gamestore.cl");
            client.setPassword(encoder.encode("cliente123"));
            client.setRole(Role.ROLE_USER);

            userRepo.saveAll(List.of(admin, client));
        }

        if (gameRepo.count() == 0) {
            gameRepo.saveAll(List.of(
                createGame("The Witcher 3: Wild Hunt", "PC", 19990, 9990, true, 15, "RPG",
                    "Conviértete en Geralt de Rivia, un cazador de monstruos a sueldo en un mundo abierto masivo.",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/292030/header.jpg"),
                createGame("Elden Ring", "PS5", 54990, null, false, 3, "Acción",
                    "Levántate, Sinluz, y déjate guiar para esgrimir el poder del Círculo de Elden.",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg"),
                createGame("Halo Infinite", "Xbox", 39990, 24990, true, 12, "FPS",
                    "La legendaria saga de Halo regresa con la campaña del Jefe Maestro más amplia hasta la fecha.",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/1240440/header.jpg"),
                createGame("The Legend of Zelda: Tears of the Kingdom", "Switch", 59990, null, false, 2, "Aventura",
                    "Una épica aventura a través de la superficie y los cielos de Hyrule te espera.",
                    "https://upload.wikimedia.org/wikipedia/en/f/fb/The_Legend_of_Zelda_Tears_of_the_Kingdom_cover.jpg"),
                createGame("Cyberpunk 2077", "PC", 34990, 17490, true, 20, "RPG",
                    "Un RPG de acción y aventura en mundo abierto ambientado en la megalopolis de Night City.",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg"),
                createGame("God of War Ragnarök", "PS5", 59990, null, false, 8, "Acción",
                    "Kratos y Atreus deben viajar a cada uno de los nueve reinos en búsqueda de respuestas.",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/2322010/header.jpg")
            ));
        }
    }

    private Game createGame(String title, String platform, int price, Integer offerPrice, boolean isOffer,
                            int stock, String category, String desc, String img) {
        Game g = new Game();
        g.setTitle(title);
        g.setPlatform(platform);
        g.setPrice(price);
        g.setOfferPrice(offerPrice);
        g.setIsOffer(isOffer);
        g.setStock(stock);
        g.setCategory(category);
        g.setDescription(desc);
        g.setImage(img);
        return g;
    }
}