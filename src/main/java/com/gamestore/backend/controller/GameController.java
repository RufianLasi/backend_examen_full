package com.gamestore.backend.controller;

import com.gamestore.backend.model.Game;
import com.gamestore.backend.repository.GameRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@Tag(name = "Videojuegos (CRUD)", description = "Gestión del catálogo de GameStore")
@SecurityRequirement(name = "bearerAuth")
public class GameController {

    private final GameRepository gameRepo;

    public GameController(GameRepository gameRepo) {
        this.gameRepo = gameRepo;
    }

    @GetMapping
    @Operation(summary = "Listar todos los videojuegos")
    public List<Game> getAll() {
        return gameRepo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener videojuego por ID")
    public ResponseEntity<Game> getById(@PathVariable Long id) {
        return gameRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nuevo videojuego (Solo ADMIN)")
    public Game create(@RequestBody Game game) {
        return gameRepo.save(game);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar videojuego (Solo ADMIN)")
    public ResponseEntity<Game> update(@PathVariable Long id, @RequestBody Game updated) {
        return gameRepo.findById(id).map(game -> {
            game.setTitle(updated.getTitle());
            game.setPlatform(updated.getPlatform());
            game.setPrice(updated.getPrice());
            game.setOfferPrice(updated.getOfferPrice());
            game.setIsOffer(updated.getIsOffer());
            game.setStock(updated.getStock());
            game.setCategory(updated.getCategory());
            game.setDescription(updated.getDescription());
            game.setImage(updated.getImage());
            return ResponseEntity.ok(gameRepo.save(game));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar videojuego (Solo ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!gameRepo.existsById(id)) return ResponseEntity.notFound().build();
        gameRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}