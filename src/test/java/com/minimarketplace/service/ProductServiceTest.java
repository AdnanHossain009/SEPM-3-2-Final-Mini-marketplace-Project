package com.minimarketplace.service;

import com.minimarketplace.dto.request.ProductCreateRequest;
import com.minimarketplace.dto.request.ProductUpdateRequest;
import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.entity.Category;
import com.minimarketplace.entity.Product;
import com.minimarketplace.entity.User;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.exception.UnauthorizedOperationException;
import com.minimarketplace.mapper.ProductMapper;
import com.minimarketplace.repository.ProductRepository;
import com.minimarketplace.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService.
 * Tests business logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private User seller;
    private Category category;
    private Product product;
    private ProductCreateRequest createRequest;
    private ProductUpdateRequest updateRequest;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        seller = User.builder()
                .id(1L)
                .fullName("John Seller")
                .email("seller@test.com")
                .build();

        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("High-performance laptop")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .active(true)
                .seller(seller)
                .category(category)
                .build();

        createRequest = ProductCreateRequest.builder()
                .name("Laptop")
                .description("High-performance laptop")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .categoryId(1L)
                .build();

        updateRequest = ProductUpdateRequest.builder()
                .name("Updated Laptop")
                .price(new BigDecimal("899.99"))
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Laptop")
                .price(new BigDecimal("999.99"))
                .build();
    }

    @Test
    @DisplayName("Create product - Success")
    void createProduct_Success() {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(seller);
        when(categoryService.getCategoryById(1L)).thenReturn(category);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // Act
        ProductResponse result = productService.createProduct(createRequest, 1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Create product - Seller not found")
    void createProduct_SellerNotFound() {
        // Arrange
        when(userService.getUserById(anyLong()))
                .thenThrow(new ResourceNotFoundException("User", "id", 999L));

        // Act & Assert
        assertThatThrownBy(() -> productService.createProduct(createRequest, 999L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Update product - Success")
    void updateProduct_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // Act
        ProductResponse result = productService.updateProduct(1L, updateRequest, 1L);

        // Assert
        assertThat(result).isNotNull();
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("Update product - Product not found")
    void updateProduct_ProductNotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.updateProduct(999L, updateRequest, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    @DisplayName("Update product - Unauthorized seller")
    void updateProduct_UnauthorizedSeller() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> productService.updateProduct(1L, updateRequest, 999L))
                .isInstanceOf(UnauthorizedOperationException.class)
                .hasMessageContaining("not authorized");
    }

    @Test
    @DisplayName("Delete product - Success")
    void deleteProduct_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productRepository).delete(product);

        // Act
        productService.deleteProduct(1L, 1L);

        // Assert
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    @DisplayName("Delete product - Unauthorized seller")
    void deleteProduct_UnauthorizedSeller() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> productService.deleteProduct(1L, 999L))
                .isInstanceOf(UnauthorizedOperationException.class);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    @DisplayName("Get product by ID - Success")
    void getProductById_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // Act
        ProductResponse result = productService.getProductById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Get product by ID - Not found")
    void getProductById_NotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Get all active products - Success")
    void getAllActiveProducts_Success() {
        // Arrange
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByActiveTrue()).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // Act
        List<ProductResponse> result = productService.getAllActiveProducts();

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Search products - Success")
    void searchProducts_Success() {
        // Arrange
        List<Product> products = Arrays.asList(product);
        when(productRepository.searchByNameContaining("Laptop")).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // Act
        List<ProductResponse> result = productService.searchProducts("Laptop");

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
    }
}
