package com.order.product.UserOrder.controller;

import com.order.product.UserOrder.dto.CreateOrderRequest;
import com.order.product.UserOrder.dto.ErrorResponse;
import com.order.product.UserOrder.dto.OrderResponse;
import com.order.product.UserOrder.entity.OrderEntity;
import com.order.product.UserOrder.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "APIs for order creation and order lookup")
public class OrderController {

    private final OrderService orderService;

    @Operation(
            summary = "Get orders between two dates",
            description = "Returns all orders whose order date falls between the supplied start and end dates.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Orders fetched successfully",
                    content = @Content(
                            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class)),
                            examples = @ExampleObject(
                                    name = "Orders by date",
                                    value = """
                                            [
                                              {
                                                "username": "Kausik",
                                                "email": "kausik@example.com",
                                                "orderId": 101,
                                                "price": 499.99,
                                                "quantity": 2,
                                                "orderDate": "2026-07-10"
                                              }
                                            ]
                                            """))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid date range or request parameter",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "Invalid date",
                                    value = """
                                            {
                                              "message": "Invalid request parameter",
                                              "timestamp": "2026-07-10T10:30:00"
                                            }
                                            """)))
    })
    @GetMapping
    public List<OrderResponse> getOrders(
            @Parameter(description = "Start date in yyyy-MM-dd format", example = "2026-07-01")
            @RequestParam LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format", example = "2026-07-10")
            @RequestParam LocalDate endDate) {

        return orderService.getOrders(
                startDate,
                endDate);
    }

    @Operation(
            summary = "Get paged orders",
            description = "Returns a paginated list of orders with configurable page size, sort field, and sort direction.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Paged orders fetched successfully",
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Paged orders",
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "id": 101,
                                                  "price": 499.99,
                                                  "quantity": 2,
                                                  "orderDate": "2026-07-10"
                                                }
                                              ],
                                              "number": 0,
                                              "size": 5,
                                              "totalElements": 1,
                                              "totalPages": 1
                                            }
                                            """))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid paging or sorting parameter",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "Invalid paging",
                                    value = """
                                            {
                                              "message": "Invalid paging or sorting parameter",
                                              "timestamp": "2026-07-10T10:30:00"
                                            }
                                            """)))
    })
    @GetMapping("/paged")
    public Page<OrderEntity> getOrdersPaged(
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of records per page", example = "5")
            @RequestParam(defaultValue = "5") int size,
            @Parameter(description = "Field name to sort by", example = "orderDate")
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @Parameter(description = "Sort direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {

        return orderService.getOrders(
                page,
                size,
                sortBy,
                direction);
    }

    @Operation(
            summary = "Get orders by user ID",
            description = "Returns every order placed by the given user ID.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User orders fetched successfully",
                    content = @Content(
                            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class)),
                            examples = @ExampleObject(
                                    name = "User orders",
                                    value = """
                                            [
                                              {
                                                "username": "Kausik",
                                                "email": "kausik@example.com",
                                                "orderId": 101,
                                                "price": 499.99,
                                                "quantity": 2,
                                                "orderDate": "2026-07-10"
                                              }
                                            ]
                                            """))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid user ID",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "Invalid user",
                                    value = """
                                            {
                                              "message": "Invalid user ID",
                                              "timestamp": "2026-07-10T10:30:00"
                                            }
                                            """)))
    })
    @GetMapping("/user/{userId}")
    public List<OrderResponse> getOrdersByUserId(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long userId) {
        return orderService.getOrdersByUserId(userId);
    }

    @Operation(
            summary = "Create an order",
            description = "Creates a new order for an existing user and returns the created order details.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order created successfully",
                    content = @Content(
                            schema = @Schema(implementation = OrderResponse.class),
                            examples = @ExampleObject(
                                    name = "Created order",
                                    value = """
                                            {
                                              "username": "Kausik",
                                              "email": "kausik@example.com",
                                              "orderId": 101,
                                              "price": 499.99,
                                              "quantity": 2,
                                              "orderDate": "2026-07-10"
                                            }
                                            """))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order request",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "Invalid order",
                                    value = """
                                            {
                                              "message": "User not found",
                                              "timestamp": "2026-07-10T10:30:00"
                                            }
                                            """)))
    })
    @PostMapping
    public OrderResponse createOrder(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Order details to create",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = CreateOrderRequest.class),
                            examples = @ExampleObject(
                                    name = "Create order",
                                    value = """
                                            {
                                              "userId": 1,
                                              "price": 499.99,
                                              "quantity": 2,
                                              "orderDate": "2026-07-10"
                                            }
                                            """)))
            @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }
}
