package com.orderhub.inventory;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductRepository extends JpaRepository<Product, String> {

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stock = p.stock - :qty " +
            "WHERE p.productCode = :code AND p.stock >= :qty")
    int reserve(@Param("code") String code, @Param("qty") int qty);
}