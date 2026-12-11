package fr.insa.customer.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import fr.insa.customer.model.Customer;

@RestController
@RequestMapping("/customers")
public class CustomerRessource {

    // Simulation de la base de données
    private List<Customer> customers = new ArrayList<>();

    // Initialisation des clients
    public CustomerRessource() {
        customers.add(new Customer(1, "Pikachu", "hachage@gmail.com"));
        customers.add(new Customer(2, "Bidoof", "arceus@gmail.com"));
        customers.add(new Customer(3, "Tiplouf", "raquaza@gmail.com"));
    }

    // 1. Consulter tous les clients
    @GetMapping
    public List<Customer> getCustomers() {
        return customers;
    }

    // 2. Consulter un client par son identifiant
    @GetMapping("/{id}")
    public Customer getCustomer(@PathVariable int id) {

        for (Customer customer : customers) {
            if (customer.getId() == id) {
                return customer;
            }
        }

        return null;
    }

    // 3. Ajouter un client
    @PostMapping
    public String addCustomer(@RequestBody Customer customer) {

        for (Customer c : customers) {
            if (c.getId() == customer.getId()) {
                return "Client déjà existant";
            }
        }

        customers.add(customer);
        return "Client ajouté avec succès";
    }

    // 4. Modifier un client
    @PutMapping("/{id}")
    public String updateCustomer(@PathVariable int id,
                                 @RequestBody Customer updatedCustomer) {

        for (Customer customer : customers) {
            if (customer.getId() == id) {

                customer.setName(updatedCustomer.getName());
                customer.setEmail(updatedCustomer.getEmail());

                return "Client modifié avec succès";
            }
        }

        return "Client introuvable";
    }

    // 5. Supprimer un client
    @DeleteMapping("/{id}")
    public String deleteCustomer(@PathVariable int id) {

        for (Customer customer : customers) {
            if (customer.getId() == id) {
                customers.remove(customer);
                return "Client supprimé avec succès";
            }
        }

        return "Client introuvable";
    }
}
