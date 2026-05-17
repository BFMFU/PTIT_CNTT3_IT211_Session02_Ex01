package app.product.session02.controller;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    @Getter
    @Setter
    @AllArgsConstructor
    static class Product {
        private String id;
        private String name;
        private double price;
    }

    @GetMapping("/hot-products")
    public List<Product> getHotProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("HP001", "Áo thun 'Code is Life'", 199.000));
        products.add(new Product("HP002", "Móc khóa 'Bug Free'", 99.000));

        // CÁCH ĐÚNG: Trả về List<Product> trực tiếp
        // Spring Boot sẽ tự động sử dụng Jackson để serialize thành JSON
        return products;
    }
}



