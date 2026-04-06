package com.minimarketplace.service;

import com.minimarketplace.dto.request.OrderCreateRequest;
import com.minimarketplace.dto.request.OrderItemRequest;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.entity.Product;
import com.minimarketplace.entity.User;
import com.minimarketplace.enums.OrderStatus;
import com.minimarketplace.exception.InsufficientStockException;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.exception.UnauthorizedOperationException;
import com.minimarketplace.mapper.OrderMapper;
import com.minimarketplace.repository.CustomerOrderRepository;
import com.minimarketplace.repository.ProductRepository;
import com.minimarketplace.service.impl.OrderServiceImpl;
import com.minimarketplace.strategy.OrderStatusStrategy;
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
 * Unit tests for OrderService.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

        static {
                System.setProperty("net.bytebuddy.experimental", "true");
        }

    @Mock
    private CustomerOrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserService userService;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private List<OrderStatusStrategy> orderStatusStrategies;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User buyer;
    private User seller;
    private Product product;
    private CustomerOrder order;
    private OrderCreateRequest orderCreateRequest;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        buyer = User.builder()
                .id(1L)
                .fullName("Alice Buyer")
                .email("buyer@test.com")
                .build();

        seller = User.builder()
                .id(2L)
                .fullName("John Seller")
                .email("seller@test.com")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .active(true)
                .seller(seller)
                .build();

        order = CustomerOrder.builder()
                .id(1L)
                .buyer(buyer)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("999.99"))
                .build();

        OrderItemRequest itemRequest = OrderItemRequest.builder()
                .productId(1L)
                .quantity(1)
                .build();

        orderCreateRequest = OrderCreateRequest.builder()
                .items(Arrays.asList(itemRequest))
                .build();

        orderResponse = OrderResponse.builder()
                .id(1L)
                .buyerId(1L)
                .status("PENDING")
                .totalAmount(new BigDecimal("999.99"))
                .build();
    }

    @Test
    @DisplayName("Place order - Success")
    void placeOrder_Success() {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(buyer);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);
        when(orderMapper.toResponse(order)).thenReturn(orderResponse);

        // Act
        OrderResponse result = orderService.placeOrder(orderCreateRequest, 1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(orderRepository, times(1)).save(any(CustomerOrder.class));
    }

    @Test
    @DisplayName("Place order - Insufficient stock")
    void placeOrder_InsufficientStock() {
        // Arrange
        product.setStockQuantity(0); // No stock available
        when(userService.getUserById(1L)).thenReturn(buyer);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> orderService.placeOrder(orderCreateRequest, 1L))
                .isInstanceOf(InsufficientStockException.class);
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    @DisplayName("Place order - Product not found")
    void placeOrder_ProductNotFound() {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(buyer);
        when(productRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> orderService.placeOrder(orderCreateRequest, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Place order - Buyer not found")
    void placeOrder_BuyerNotFound() {
        // Arrange
        when(userService.getUserById(999L))
                .thenThrow(new ResourceNotFoundException("User", "id", 999L));

        // Act & Assert
        assertThatThrownBy(() -> orderService.placeOrder(orderCreateRequest, 999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Get order by ID - Success for buyer")
    void getOrderById_SuccessForBuyer() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toResponse(order)).thenReturn(orderResponse);

        // Act
        OrderResponse result = orderService.getOrderById(1L, 1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Get order by ID - Unauthorized user")
    void getOrderById_UnauthorizedUser() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // Act & Assert
        assertThatThrownBy(() -> orderService.getOrderById(1L, 999L))
                .isInstanceOf(UnauthorizedOperationException.class);
    }

    @Test
    @DisplayName("Get orders by buyer - Success")
    void getOrdersByBuyer_Success() {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(buyer);
        when(orderRepository.findByBuyerId(1L)).thenReturn(Arrays.asList(order));
        when(orderMapper.toResponse(order)).thenReturn(orderResponse);

        // Act
        List<OrderResponse> result = orderService.getOrdersByBuyer(1L);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
    }
}
