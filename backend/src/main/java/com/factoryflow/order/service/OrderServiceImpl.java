package com.factoryflow.order.service;

import com.factoryflow.catalog.entity.Product;
import com.factoryflow.catalog.repository.ProductRepository;
import com.factoryflow.common.service.CurrencyConversionService;
import com.factoryflow.config.OrderProperties;
import com.factoryflow.credit.entity.CreditLine;
import com.factoryflow.credit.entity.CreditRequest;
import com.factoryflow.credit.repository.CreditLineRepository;
import com.factoryflow.credit.repository.CreditRequestRepository;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ConflictException;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.identity.entity.enums.RoleName;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.service.UserLoader;
import com.factoryflow.order.dto.EstimateOrderRequest;
import com.factoryflow.order.dto.OrderItemRequest;
import com.factoryflow.order.dto.OrderItemResponse;
import com.factoryflow.order.dto.OrderResponse;
import com.factoryflow.order.dto.PlaceOrderRequest;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderItem;
import com.factoryflow.order.entity.OrderStatus;
import com.factoryflow.order.entity.OrderStatusHistory;
import com.factoryflow.order.entity.OrderType;
import com.factoryflow.order.entity.PaymentMethod;
import com.factoryflow.order.repository.OrderRepository;
import com.factoryflow.order.repository.OrderStatusHistoryRepository;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;
import com.factoryflow.scheduling.service.LeadTimeEstimationService;
import com.factoryflow.scheduling.service.ProductionScheduler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final UserLoader userLoader;
    private final ProductRepository productRepository;
    private final OrderItemBuilder orderItemBuilder;
    private final OrderFeeCalculator orderFeeCalculator;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final CreditLineRepository creditLineRepository;
    private final CreditRequestRepository creditRequestRepository;
    private final CurrencyConversionService currencyConversionService;
    private final LeadTimeEstimationService leadTimeEstimationService;
    private final ProductionScheduler productionScheduler;
    private final OrderNumberGenerator orderNumberGenerator;
    private final OrderProperties orderProperties;

    public OrderServiceImpl(
            UserLoader userLoader,
            ProductRepository productRepository,
            OrderItemBuilder orderItemBuilder,
            OrderFeeCalculator orderFeeCalculator,
            OrderRepository orderRepository,
            OrderStatusHistoryRepository orderStatusHistoryRepository,
            CreditLineRepository creditLineRepository,
            CreditRequestRepository creditRequestRepository,
            CurrencyConversionService currencyConversionService,
            LeadTimeEstimationService leadTimeEstimationService,
            ProductionScheduler productionScheduler,
            OrderNumberGenerator orderNumberGenerator,
            OrderProperties orderProperties
    ) {
        this.userLoader = userLoader;
        this.productRepository = productRepository;
        this.orderItemBuilder = orderItemBuilder;
        this.orderFeeCalculator = orderFeeCalculator;
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.creditLineRepository = creditLineRepository;
        this.creditRequestRepository = creditRequestRepository;
        this.currencyConversionService = currencyConversionService;
        this.leadTimeEstimationService = leadTimeEstimationService;
        this.productionScheduler = productionScheduler;
        this.orderNumberGenerator = orderNumberGenerator;
        this.orderProperties = orderProperties;
    }

    @Override
    @Transactional(readOnly = true)
    public LeadTimeEstimateResponse estimate(EstimateOrderRequest request, String username) {
        userLoader.getActiveUser(username);

        List<UUID> productIds = request.items()
                .stream()
                .map(OrderItemRequest::productId)
                .distinct()
                .toList();

        List<Product> products = productRepository.findAllById(productIds);

        if (products.size() != productIds.size()) {
            throw new ResourceNotFoundException("One or more products could not be found.");
        }

        products.forEach(product -> {
            if (!product.isActive()) {
                throw new BadRequestException("Product " + product.getSku() + " is not active.");
            }
        });

        int totalUnits = request.items()
                .stream()
                .mapToInt(OrderItemRequest::quantity)
                .sum();

        return leadTimeEstimationService.estimate(totalUnits, request.orderType());
    }

    @Override
    public OrderResponse placeOrder(PlaceOrderRequest request, String username) {
        User buyer = userLoader.getActiveUser(username);

        List<OrderItem> orderItems = orderItemBuilder.buildAndReserveItems(request.items(), request.currency());
        long subtotal = orderItems.stream().mapToLong(OrderItem::getLineTotalMinor).sum();

        long fee = orderFeeCalculator.calculateFee(request.orderType(), subtotal, orderProperties.fastTrackFeeBasisPoints());
        long discount = 0L;
        long tax = 0L;
        long total = subtotal + fee + tax - discount;

        long baseTotal = currencyConversionService.convertToBaseCurrency(
                request.currency(),
                total
        );

        String orderNumber = generateUniqueOrderNumber();

        Order order = Order.create(
                orderNumber,
                buyer.getId(),
                request.orderType(),
                request.paymentMethod(),
                request.currency(),
                orderProperties.baseCurrency(),
                subtotal,
                fee,
                discount,
                tax,
                total,
                baseTotal
        );

        orderItems.forEach(order::addItem);

        order = orderRepository.saveAndFlush(order);

        orderStatusHistoryRepository.save(
                OrderStatusHistory.create(
                        order.getId(),
                        null,
                        OrderStatus.ORDER_PLACED,
                        buyer.getId(),
                        "Order placed."
                )
        );

        LeadTimeEstimateResponse estimate;

        if (request.paymentMethod() == PaymentMethod.CREDIT_LINE) {
            CreditLine creditLine = creditLineRepository
                    .findByBuyerIdAndCurrency(buyer.getId(), request.currency())
                    .filter(CreditLine::isActive)
                    .orElse(null);

            if (creditLine != null && creditLine.getAvailableCreditMinor() >= total) {
                creditLine.reserve(total);
                creditLineRepository.save(creditLine);

                order.transitionTo(OrderStatus.QUEUED_IN_PRODUCTION);
                orderRepository.save(order);

                orderStatusHistoryRepository.save(
                        OrderStatusHistory.create(
                                order.getId(),
                                OrderStatus.ORDER_PLACED,
                                OrderStatus.QUEUED_IN_PRODUCTION,
                                buyer.getId(),
                                "Credit line reserved."
                        )
                );

                estimate = productionScheduler.schedule(order);
            } else {
                order.transitionTo(OrderStatus.CREDIT_PENDING);
                orderRepository.save(order);

                orderStatusHistoryRepository.save(
                        OrderStatusHistory.create(
                                order.getId(),
                                OrderStatus.ORDER_PLACED,
                                OrderStatus.CREDIT_PENDING,
                                buyer.getId(),
                                "Credit approval required."
                        )
                );

                CreditRequest creditRequest = CreditRequest.create(
                        buyer.getId(),
                        order.getId(),
                        total,
                        request.currency(),
                        "Credit line required for order " + order.getOrderNumber() + "."
                );

                creditRequestRepository.save(creditRequest);

                estimate = leadTimeEstimationService.estimate(
                        order.getTotalUnits(),
                        order.getOrderType()
                );
            }
        } else {
            order.transitionTo(OrderStatus.QUEUED_IN_PRODUCTION);
            orderRepository.save(order);

            orderStatusHistoryRepository.save(
                    OrderStatusHistory.create(
                            order.getId(),
                            OrderStatus.ORDER_PLACED,
                            OrderStatus.QUEUED_IN_PRODUCTION,
                            buyer.getId(),
                            "Standard checkout accepted."
                    )
            );

            estimate = productionScheduler.schedule(order);
        }

        return toResponse(order, estimate);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId, String username) {
        User user = userLoader.getActiveUser(username);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        boolean owner = order.getBuyerId().equals(user.getId());

        boolean staff = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() != RoleName.BUYER_LOCAL
                                && role.getName() != RoleName.BUYER_OVERSEAS
                );

        if (!owner && !staff) {
            throw new AccessDeniedException("You do not have access to this order.");
        }

        return toResponse(order, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> listMyOrders(String username, Pageable pageable) {
        User buyer = userLoader.getActiveUser(username);

        return orderRepository.findByBuyerId(buyer.getId(), pageable)
                .map(order -> toResponse(order, null));
    }

    @Override
    public OrderResponse cancelOrder(UUID orderId, String username) {
        User buyer = userLoader.getActiveUser(username);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        if (!order.getBuyerId().equals(buyer.getId())) {
            throw new AccessDeniedException("You do not have access to this order.");
        }

        if (order.getStatus() != OrderStatus.ORDER_PLACED
                && order.getStatus() != OrderStatus.CREDIT_PENDING) {
            throw new ConflictException(
                    "Order cannot be cancelled in its current status: " + order.getStatus() + "." +
                    " Only orders in ORDER_PLACED or CREDIT_PENDING status can be cancelled."
            );
        }

        OrderStatus previousStatus = order.getStatus();
        order.transitionTo(OrderStatus.CANCELLED);
        orderRepository.save(order);

        orderStatusHistoryRepository.save(
                OrderStatusHistory.create(
                        order.getId(),
                        previousStatus,
                        OrderStatus.CANCELLED,
                        buyer.getId(),
                        "Order cancelled by buyer."
                )
        );

        // Release reserved inventory
        orderItemBuilder.releaseReservedInventory(order);

        return toResponse(order, null);
    }

    private String generateUniqueOrderNumber() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = orderNumberGenerator.generate();

            if (!orderRepository.existsByOrderNumber(candidate)) {
                return candidate;
            }
        }

        throw new ConflictException("Unable to generate a unique order number.");
    }

    private OrderResponse toResponse(Order order, LeadTimeEstimateResponse estimate) {
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getProductSku(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPriceMinor(),
                        item.getCurrency(),
                        item.getLineTotalMinor()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getOrderType(),
                order.getPaymentMethod(),
                order.getCurrency(),
                order.getSubtotalAmountMinor(),
                order.getFeeAmountMinor(),
                order.getDiscountAmountMinor(),
                order.getTaxAmountMinor(),
                order.getTotalAmountMinor(),
                order.getBaseCurrency(),
                order.getBaseTotalAmountMinor(),
                order.getPlacedAt(),
                items,
                estimate
        );
    }
}
