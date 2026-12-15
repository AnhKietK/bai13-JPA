package murach.business;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProductID")
    private Integer productId;

    @Column(name = "ProductCode", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "ProductDescription", nullable = false, length = 150)
    private String description;

    @Column(name = "ProductPrice", nullable = false, precision = 7, scale = 2)
    private BigDecimal price;

    protected Product() {}

    public Product(String code, String description, BigDecimal price) {
        this.code = code;
        this.description = description;
        this.price = price;
    }
}
