package com.gamestore.backend.controller;

import com.gamestore.backend.model.Game;
import com.gamestore.backend.model.Order;
import com.gamestore.backend.model.OrderItem;
import com.gamestore.backend.model.User;
import com.gamestore.backend.repository.GameRepository;
import com.gamestore.backend.repository.OrderRepository;
import com.gamestore.backend.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Órdenes de Compra", description = "Creación e historial de compras")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public OrderController(OrderRepository orderRepository,
                           UserRepository userRepository,
                           GameRepository gameRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva orden de compra")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> body, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();

        Order order = new Order();
        order.setOrderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setDate(LocalDateTime.now());
        order.setCustomerName(user.getName());
        order.setCustomerEmail(user.getEmail());

        List<OrderItem> orderItems = new ArrayList<>();
        int total = 0;

        Object itemsObj = body.get("items");
        if (itemsObj instanceof List<?> itemsList) {
            for (Object itemObj : itemsList) {
                if (itemObj instanceof Map<?, ?> itemMap) {
                    Object gameIdObj = itemMap.get("gameId") != null ? itemMap.get("gameId") : itemMap.get("productId");
                    Object qtyObj = itemMap.get("quantity");

                    if (gameIdObj != null && qtyObj != null) {
                        Long gameId = Long.valueOf(gameIdObj.toString());
                        int quantity = Integer.parseInt(qtyObj.toString());

                        Game game = gameRepository.findById(gameId).orElse(null);
                        if (game != null && quantity > 0) {
                            Integer effectivePrice = (Boolean.TRUE.equals(game.getIsOffer()) && game.getOfferPrice() != null)
                                    ? game.getOfferPrice()
                                    : game.getPrice();

                            OrderItem oi = new OrderItem();
                            oi.setGameId(game.getId());
                            oi.setTitle(game.getTitle());
                            oi.setUnitPrice(effectivePrice);
                            oi.setQuantity(quantity);
                            oi.setOrder(order);

                            orderItems.add(oi);
                            total += effectivePrice * quantity;
                        }
                    }
                }
            }
        }

        if (orderItems.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "La orden debe contener al menos un videojuego válido."));
        }

        order.setItems(orderItems);
        order.setTotal(total);

        Order saved = orderRepository.save(order);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener órdenes del usuario autenticado")
    public ResponseEntity<?> myOrders(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();
        List<Order> orders = orderRepository.findByCustomerEmail(auth.getName());
        return ResponseEntity.ok(orders);
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes (Solo ADMIN)")
    public ResponseEntity<List<Order>> allOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }
}