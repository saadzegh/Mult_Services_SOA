package fr.insa.orchestrator.controller;


import java.util.ArrayList;
import java.util.List;

import org.springframework.web.client.RestClientException;

import fr.insa.orchestrator.model.Customer;
import fr.insa.orchestrator.model.Order;
import fr.insa.orchestrator.model.OrderItem;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/orchestrator")
public class OrchestratorResource {

    //private RestTemplate restTemplate = new RestTemplate();
	@Autowired
	private RestTemplate restTemplate;

    // Vérifier l'existence d'un client
    @GetMapping("/customer/{id}")
    public String checkCustomer(@PathVariable int id) {

        String url = "http://customer-service/customers/" + id;

        String response =
            restTemplate.getForObject(url, String.class);

        if (response == null || response.isBlank()) {
            return "Client introuvable";
        }

        return response;
    }

    // Vérifier la disponibilité d'un produit
    @GetMapping("/stock/{id}/{quantity}")
    public boolean checkStock(
            @PathVariable int id,
            @PathVariable int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String url = "http://inventory-service/products/"
                     + id + "/stock?quantity=" + quantity;

        Boolean available =
            restTemplate.getForObject(url, Boolean.class);

        return Boolean.TRUE.equals(available);
    }


	private void releaseReservations(List<OrderItem> reserved) {
	
	    for (OrderItem item : reserved) {
	
	        String releaseUrl =
	            "http://inventory-service/products/"
	            + item.getProductId()
	            + "/release?quantity="
	            + item.getQuantity();
	
	        try {
	            restTemplate.postForObject(
	                releaseUrl, null, Boolean.class
	            );
	        } catch (RestClientException e) {
	            System.out.println(
	                "Echec de compensation du produit "
	                + item.getProductId()
	            );
	        }
	    }
	}



	@PostMapping("/orders")
	public String createOrder(@RequestBody Order order) {
	
	    // 1. Vérifier les données reçues
	
	    if (order.getId() <= 0 ||
	        order.getCustomerId() <= 0 ||
	        order.getItems() == null ||
	        order.getItems().isEmpty()) {
	
	        return "Commande invalide";
	    }
	
	    for (OrderItem item : order.getItems()) {
	        if (item == null ||
	            item.getProductId() <= 0 ||
	            item.getQuantity() <= 0) {
	            return "Article invalide";
	        }
	    }
	
	    // Mémoriser les réservations réussies
	    List<OrderItem> reserved = new ArrayList<>();
	
	    try {
	
	        // 2. Vérifier l'existence du client
	
	        String customerUrl =
	            "http://customer-service/customers/"
	            + order.getCustomerId();
	
	        Customer customer = restTemplate.getForObject(
	            customerUrl, Customer.class
	        );
	
	        if (customer == null ||
	            customer.getId() != order.getCustomerId()) {
	            return "Client introuvable";
	        }
	
	        // 3. Vérifier si la commande existe déjà
	
	        String orderUrl = "http://order-service/orders";
	
	        Order existing = restTemplate.getForObject(
	            orderUrl + "/" + order.getId(),
	            Order.class
	        );
	
	        if (existing != null) {
	            return "Commande déjà existante";
	        }
	
	        // 4. Vérifier le stock de chaque produit
	
	        boolean stockAvailable = true;
	
	        for (OrderItem item : order.getItems()) {
	
	            String stockUrl =
	                "http://inventory-service/products/"
	                + item.getProductId()
	                + "/stock?quantity="
	                + item.getQuantity();
	
	            Boolean available =
	                restTemplate.getForObject(
	                    stockUrl, Boolean.class
	                );
	
	            if (!Boolean.TRUE.equals(available)) {
	                stockAvailable = false;
	                break;
	            }
	        }
	
	        // 5. Créer la commande PENDING
	
	        order.setStatus("PENDING");
	
	        String result = restTemplate.postForObject(
	            orderUrl, order, String.class
	        );
	
	        if (!"Commande ajoutée avec succès".equals(result)) {
	            return "Création refusée : " + result;
	        }
	
	        // 6. Si stock insuffisant : rester PENDING
	
	        if (!stockAvailable) {
	            return "Commande " + order.getId()
	                 + " créée : en attente d'approvisionnement";
	        }
	
	        // 7. Réserver chaque article
	
	        for (OrderItem item : order.getItems()) {
	
	            String reserveUrl =
	                "http://inventory-service/products/"
	                + item.getProductId()
	                + "/reserve?quantity="
	                + item.getQuantity();
	
	            Boolean success = restTemplate.postForObject(
	                reserveUrl, null, Boolean.class
	            );
	
	            if (!Boolean.TRUE.equals(success)) {
	
	                releaseReservations(reserved);
	
	                return "Commande " + order.getId()
	                     + " en attente : réservation impossible";
	            }
	
	            reserved.add(item);
	        }
	
	        // 8. Confirmer la commande
	
	        String statusUrl =
	            orderUrl + "/" + order.getId()
	            + "/status?status=CONFIRMED";
	
	        restTemplate.put(statusUrl, null);
	
	        Order confirmed = restTemplate.getForObject(
	            orderUrl + "/" + order.getId(),
	            Order.class
	        );
	
	        if (confirmed != null &&
	            "CONFIRMED".equals(confirmed.getStatus())) {
	
	            return "Commande " + order.getId()
	                 + " confirmée avec succès";
	        }
	
	        releaseReservations(reserved);
	
	        return "Commande non confirmée : "
	             + "réservations compensées";
	
	    } catch (RestClientException e) {
	
	        releaseReservations(reserved);
	
	        return "Erreur de communication : "
	             + e.getMessage();
	    }
	}

}
