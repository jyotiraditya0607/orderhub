package com.orderhub.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {   // Spring injects this automatically
        this.repo = repo;
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> get(@PathVariable String code) {
        log.info("Stock lookup for {}", code);
        return repo.findById(code)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404)
                        .body(Map.of("error", "Product not found: " + code)));
    }

    public record ReserveRequest(int quantity) {}

    @PostMapping("/{code}/reserve")
    public ResponseEntity<?> reserve(@PathVariable String code, @RequestBody ReserveRequest req) {
        int updated = repo.reserve(code, req.quantity());
        if (updated == 0) {
            log.warn("Reservation failed for {} x{}", code, req.quantity());
            return ResponseEntity.status(409)
                    .body(Map.of("error", "Insufficient stock for " + code));
        }
        log.info("Reserved {} x{}", code, req.quantity());
        return ResponseEntity.ok(Map.of("productCode", code, "reserved", req.quantity()));
    }
}