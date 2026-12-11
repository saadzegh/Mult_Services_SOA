package fr.insa.inventory.controller;

import java.util.ArrayList;
import java.util.List;

//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import fr.insa.inventory.model.Product;

@RestController
@RequestMapping("/products")
public class InventoryRessource {
	
    //Simulation de la base de données
    private List<Product> products = new ArrayList<>();

    //Constructeur (on fait les stocks)
    public InventoryRessource() {
        products.add(new Product(1, "Ecran Tiplouf", 750.0, 10));
        products.add(new Product(2, "Souris Pikachu", 25.0, 30));
        products.add(new Product(3, "Clavier Salamèche", 85.0, 15));
    }

    //Récupérer tous les produits
    @GetMapping
    public List<Product> getProducts() {
        return products;
    }

    //Récupérer un produit par son ID
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable int id) {

        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }

        return null;
    }
    
    //Ajouter un produit
    @PostMapping
    public String addProduct(@RequestBody Product product) {

        for (Product p : products) {
            if (p.getId() == product.getId()) {
                return "Produit déjà existant";
            }
        }

        products.add(product);
        return "Produit ajouté avec succès";
    }

    //Modifier un produit
    @PutMapping("/{id}")
    public String updateProduct(@PathVariable int id, @RequestBody Product updatedProduct) {

        for (Product product : products) {
            if (product.getId() == id) {

                product.setName(updatedProduct.getName());
                product.setPrice(updatedProduct.getPrice());
                product.setQuantity(updatedProduct.getQuantity());

                return "Produit modifié avec succès";
            }
        }

        return "Produit introuvable";
    }

    //Supprimer un produit
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable int id) {

        for (Product product : products) {
            if (product.getId() == id) {
                products.remove(product);
                return "Produit supprimé avec succès";
            }
        }

        return "Produit introuvable";
    }

    //Vérifier la dispo d'un produit
    @GetMapping("/{id}/stock")
    public boolean checkStock(@PathVariable int id, @RequestParam int quantity) {

        for (Product product : products) {
            if (product.getId() == id) {
                return product.getQuantity() >= quantity
                       && quantity > 0;
            }
        }

        return false;
    }

	@PostMapping("/{id}/reserve")
	public synchronized boolean reserveStock(
	        @PathVariable int id,
	        @RequestParam int quantity) {
	
	    if (quantity <= 0) {
	        return false;
	    }
	
	    for (Product product : products) {
	
	        if (product.getId() == id) {
	
	            if (product.getQuantity() >= quantity) {
	
	                product.setQuantity(
	                    product.getQuantity() - quantity
	                );
	
	                return true;
	            }
	
	            return false;
	        }
	    }
	
	    return false;
	}
	
	
	@PostMapping("/{id}/release")
	public synchronized boolean releaseStock(
	        @PathVariable int id,
	        @RequestParam int quantity) {
	
	    if (quantity <= 0) {
	        return false;
	    }
	
	    for (Product product : products) {
	
	        if (product.getId() == id) {
	
	            product.setQuantity(
	                product.getQuantity() + quantity
	            );
	
	            return true;
	        }
	    }
	
	    return false;
	}

}