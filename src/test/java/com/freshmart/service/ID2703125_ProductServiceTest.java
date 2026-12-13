
package com.freshmart.service;

import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ID2703125_ProductServiceTest {

    private ID2703125_Inventory inventory;
    private ID2703125_ProductService productService;

    @BeforeEach
    void setUp() {
        inventory = new ID2703125_Inventory();
        productService = new ID2703125_ProductService(inventory);
    }

    private ID2703125_Product createProduct(
            String id,
            String name,
            ID2703125_ProductCategory category,
            String price,
            int quantity,
            ID2703125_StockStatus status) {

        return new ID2703125_Product(
                id,
                name,
                category,
                new BigDecimal(price),
                quantity,
                status
        );
    }

    @Test
    void shouldRejectNullInventory() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ID2703125_ProductService(null)
        );
    }

    @Test
    void shouldAddProductSuccessfully() {
        ID2703125_Product product = createProduct(
                "P001", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "150.00", 50,
                ID2703125_StockStatus.IN_STOCK
        );

        productService.addProduct(product);

        assertEquals(1, productService.getProductCount());
        assertSame(product, productService.getProductById("P001"));
    }

    @Test
    void shouldRejectNullProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.addProduct(null)
        );
    }

    @Test
    void shouldRejectDuplicateProductId() {
        ID2703125_Product first = createProduct(
                "P001", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "150", 50,
                ID2703125_StockStatus.IN_STOCK
        );

        ID2703125_Product duplicate = createProduct(
                "P001", "Apple",
                ID2703125_ProductCategory.FRUITS,
                "250", 30,
                ID2703125_StockStatus.IN_STOCK
        );

        productService.addProduct(first);

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.addProduct(duplicate)
        );
    }

    @Test
    void shouldFindProductById() {
        ID2703125_Product product = createProduct(
                "P002", "Apple",
                ID2703125_ProductCategory.FRUITS,
                "250", 30,
                ID2703125_StockStatus.IN_STOCK
        );

        productService.addProduct(product);

        assertSame(product, productService.getProductById("P002"));
    }

    @Test
    void shouldRejectUnknownProductId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProductById("UNKNOWN")
        );
    }

    @Test
    void shouldUpdateProductSuccessfully() {
        productService.addProduct(createProduct(
                "P003", "Milk",
                ID2703125_ProductCategory.DAIRY,
                "500", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.updateProduct(
                "P003",
                "Fresh Milk",
                ID2703125_ProductCategory.DAIRY,
                new BigDecimal("550")
        );

        ID2703125_Product updated =
                productService.getProductById("P003");

        assertEquals("Fresh Milk", updated.getProductName());
        assertEquals(new BigDecimal("550"), updated.getUnitPrice());
    }

    @Test
    void shouldRejectUpdateForUnknownProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateProduct(
                        "UNKNOWN",
                        "Updated Product",
                        ID2703125_ProductCategory.FRUITS,
                        new BigDecimal("200")
                )
        );
    }

    @Test
    void shouldRejectInvalidProductUpdate() {
        productService.addProduct(createProduct(
                "P004", "Soap",
                ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS,
                "300", 15,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateProduct(
                        "P004",
                        "",
                        ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS,
                        new BigDecimal("350")
                )
        );
    }

    @Test
    void shouldRemoveProductSuccessfully() {
        productService.addProduct(createProduct(
                "P005", "Banana",
                ID2703125_ProductCategory.FRUITS,
                "100", 40,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.removeProduct("P005");

        assertEquals(0, productService.getProductCount());

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProductById("P005")
        );
    }

    @Test
    void shouldRejectRemovingUnknownProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.removeProduct("UNKNOWN")
        );
    }

    @Test
    void shouldUpdateStockQuantity() {
        productService.addProduct(createProduct(
                "P006", "Rice",
                ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS,
                "250", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.updateStockQuantity("P006", 100);

        assertEquals(
                100,
                productService.getProductById("P006").getStockQuantity()
        );
    }

    @Test
    void shouldRejectNegativeStockQuantity() {
        productService.addProduct(createProduct(
                "P007", "Potato",
                ID2703125_ProductCategory.VEGETABLES,
                "180", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStockQuantity("P007", -5)
        );
    }

    @Test
    void shouldRejectStockUpdateForUnknownProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStockQuantity("UNKNOWN", 10)
        );
    }

    @Test
    void shouldUpdateStockStatus() {
        productService.addProduct(createProduct(
                "P008", "Orange",
                ID2703125_ProductCategory.FRUITS,
                "200", 10,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.updateStockStatus(
                "P008",
                ID2703125_StockStatus.LOW_STOCK
        );

        assertEquals(
                ID2703125_StockStatus.LOW_STOCK,
                productService.getProductById("P008").getStockStatus()
        );
    }

    @Test
    void shouldRejectNullStockStatus() {
        productService.addProduct(createProduct(
                "P009", "Cheese",
                ID2703125_ProductCategory.DAIRY,
                "600", 10,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStockStatus("P009", null)
        );
    }

    @Test
    void shouldRejectStockStatusUpdateForUnknownProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStockStatus(
                        "UNKNOWN",
                        ID2703125_StockStatus.OUT_OF_STOCK
                )
        );
    }

    @Test
    void shouldReturnAllProducts() {
        productService.addProduct(createProduct(
                "P010", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "150", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.addProduct(createProduct(
                "P011", "Apple",
                ID2703125_ProductCategory.FRUITS,
                "250", 30,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertEquals(2, productService.getAllProducts().size());
    }

    @Test
    void shouldFilterProductsByCategory() {
        productService.addProduct(createProduct(
                "P012", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "150", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.addProduct(createProduct(
                "P013", "Potato",
                ID2703125_ProductCategory.VEGETABLES,
                "180", 30,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.addProduct(createProduct(
                "P014", "Apple",
                ID2703125_ProductCategory.FRUITS,
                "250", 40,
                ID2703125_StockStatus.IN_STOCK
        ));

        List<ID2703125_Product> result =
                productService.getProductsByCategory(
                        ID2703125_ProductCategory.VEGETABLES
                );

        assertEquals(2, result.size());
    }

    @Test
    void shouldSearchProductsByNameIgnoringCase() {
        productService.addProduct(createProduct(
                "P015", "Fresh Apple",
                ID2703125_ProductCategory.FRUITS,
                "250", 30,
                ID2703125_StockStatus.IN_STOCK
        ));

        List<ID2703125_Product> result =
                productService.searchProducts("APPLE");

        assertEquals(1, result.size());
        assertEquals("Fresh Apple", result.get(0).getProductName());
    }

    @Test
    void shouldSearchProductsById() {
        productService.addProduct(createProduct(
                "P016", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "150", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        List<ID2703125_Product> result =
                productService.searchProducts("P016");

        assertEquals(1, result.size());
        assertEquals("P016", result.get(0).getProductId());
    }

    @Test
    void shouldReturnEmptyListForBlankSearch() {
        productService.addProduct(createProduct(
                "P017", "Rice",
                ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS,
                "250", 20,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertTrue(productService.searchProducts(" ").isEmpty());
    }

    @Test
    void shouldReturnCorrectProductCount() {
        productService.addProduct(createProduct(
                "P018", "Milk",
                ID2703125_ProductCategory.DAIRY,
                "500", 10,
                ID2703125_StockStatus.IN_STOCK
        ));

        productService.addProduct(createProduct(
                "P019", "Soap",
                ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS,
                "300", 15,
                ID2703125_StockStatus.IN_STOCK
        ));

        assertEquals(2, productService.getProductCount());
    }
}
