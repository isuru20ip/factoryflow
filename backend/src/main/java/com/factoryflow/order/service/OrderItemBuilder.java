package com.factoryflow.order.service;

import com.factoryflow.catalog.entity.Inventory;
import com.factoryflow.catalog.entity.Product;
import com.factoryflow.catalog.entity.ProductPrice;
import com.factoryflow.catalog.repository.InventoryRepository;
import com.factoryflow.catalog.repository.ProductPriceRepository;
import com.factoryflow.catalog.repository.ProductRepository;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.order.dto.OrderItemRequest;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderItem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates order items, checks active status and prices, reserves inventory,
 * and builds the {@link OrderItem} list.
 * Extracted from {@link OrderServiceImpl} to apply Single Responsibility.
 */
@Component
public class OrderItemBuilder {

    private final ProductRepository productRepository;
    private final ProductPriceRepository productPriceRepository;
    private final InventoryRepository inventoryRepository;

    public OrderItemBuilder(
            ProductRepository productRepository,
            ProductPriceRepository productPriceRepository,
            InventoryRepository inventoryRepository
    ) {
        this.productRepository = productRepository;
        this.productPriceRepository = productPriceRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Validates each item, reserves inventory, and returns the built {@link OrderItem} list.
     * Must be called within an active transaction.
     *
     * @param items    the requested items
     * @param currency the order currency
     * @return list of built order items with reserved inventory
     */
    @Transactional
    public List<OrderItem> buildAndReserveItems(List<OrderItemRequest> items, String currency) {
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemRequest : items) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            if (!product.isActive()) {
                throw new BadRequestException(
                        "Product " + product.getSku() + " is not active."
                );
            }

            ProductPrice price = productPriceRepository
                    .findByProduct_IdAndCurrencyAndActiveTrue(product.getId(), currency)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No active price found for product " + product.getSku()
                                    + " in currency " + currency + "."
                    ));

            Inventory inventory = inventoryRepository
                    .findByProduct_Id(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory is not configured for product " + product.getSku() + "."
                    ));

            inventory.reserve(itemRequest.quantity());
            inventoryRepository.save(inventory);

            OrderItem orderItem = OrderItem.create(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    itemRequest.quantity(),
                    price.getUnitPriceMinor(),
                    currency
            );

            orderItems.add(orderItem);
        }

        return orderItems;
    }
    /**
     * Releases inventory reservations for all items in the given order.
     * Must be called within an active transaction.
     *
     * @param order the order whose reserved inventory should be released
     */
    @Transactional
    public void releaseReservedInventory(Order order) {
        order.getItems().forEach(item ->
                inventoryRepository.findByProduct_Id(item.getProductId())
                        .ifPresent(inventory -> {
                            inventory.release(item.getQuantity());
                            inventoryRepository.save(inventory);
                        })
        );
    }
}
