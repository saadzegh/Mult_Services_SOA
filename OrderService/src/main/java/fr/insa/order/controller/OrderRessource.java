package fr.insa.order.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import fr.insa.order.model.Order;
import fr.insa.order.model.OrderItem;

@RestController
@RequestMapping("/orders")
public class OrderRessource {

    // Simulation de la base de données
    private List<Order> orders = new ArrayList<>();

    // Initialisation des commandes
    public OrderRessource() {

        List<OrderItem> items1 = Arrays.asList(
            new OrderItem(1, 2),
            new OrderItem(2, 1)
        );

        List<OrderItem> items2 = Arrays.asList(
            new OrderItem(3, 5)
        );

        orders.add(new Order(101, 1, items1, "PENDING"));
        orders.add(new Order(102, 2, items2, "PENDING"));
    }

    // 1. Récupérer toutes les commandes
    @GetMapping
    public List<Order> getOrders() {
        return orders;
    }

    // 2. Récupérer une commande par son ID
    @GetMapping("/{id}")
    public Order getOrder(@PathVariable int id) {

        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }

        return null;
    }

    // 3. Récupérer les commandes en attente
    @GetMapping("/pending")
    public List<Order> getPendingOrders() {

        List<Order> pending = new ArrayList<>();

        for (Order order : orders) {
            if (order.getStatus().equals("PENDING")) {
                pending.add(order);
            }
        }

        return pending;
    }

    // 4. Ajouter une commande
    @PostMapping
    public String addOrder(@RequestBody Order order) {

        for (Order o : orders) {
            if (o.getId() == order.getId()) {
                return "Commande déjà existante";
            }
        }

        if (order.getCustomerId() <= 0) {
            return "Identifiant client invalide";
        }

        if (!validItems(order.getItems())) {
            return "Liste des articles invalide";
        }

        order.setStatus("PENDING");
        orders.add(order);

        return "Commande ajoutée avec succès";
    }

    // 5. Modifier une commande
    @PutMapping("/{id}")
    public String updateOrder(
            @PathVariable int id,
            @RequestBody Order updatedOrder) {

        for (Order order : orders) {

            if (order.getId() == id) {

                if (!order.getStatus().equals("PENDING")) {
                    return "Commande non modifiable";
                }

                if (updatedOrder.getCustomerId() <= 0 ||
                    !validItems(updatedOrder.getItems())) {
                    return "Données invalides";
                }

                order.setCustomerId(
                    updatedOrder.getCustomerId()
                );

                order.setItems(updatedOrder.getItems());

                return "Commande modifiée avec succès";
            }
        }

        return "Commande introuvable";
    }

    // 6. Supprimer une commande
    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable int id) {

        for (int i = 0; i < orders.size(); i++) {

            if (orders.get(i).getId() == id) {

                if (!orders.get(i).getStatus()
                            .equals("PENDING")) {
                    return "Commande non supprimable";
                }

                orders.remove(i);

                return "Commande supprimée avec succès";
            }
        }

        return "Commande introuvable";
    }

    // 7. Modifier le statut d'une commande
    @PutMapping("/{id}/status")
    public String updateOrderStatus(
            @PathVariable int id,
            @RequestParam String status) {

        if (!status.equals("PENDING") &&
            !status.equals("CONFIRMED") &&
            !status.equals("CANCELLED")) {
            return "Statut invalide";
        }

        for (Order order : orders) {

            if (order.getId() == id) {

                if (order.getStatus().equals("CANCELLED")) {
                    return "Commande déjà annulée";
                }

                if (order.getStatus().equals("CONFIRMED")) {
                    return "Commande déjà confirmée";
                }

                order.setStatus(status);

                return "Statut modifié avec succès";
            }
        }

        return "Commande introuvable";
    }

    // Vérification des articles
    private boolean validItems(List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            return false;
        }

        for (OrderItem item : items) {

            if (item == null ||
                item.getProductId() <= 0 ||
                item.getQuantity() <= 0) {
                return false;
            }
        }

        return true;
    }
}
