package com.factoryflow.credit.service;

import com.factoryflow.catalog.repository.InventoryRepository;
import com.factoryflow.credit.dto.CreditRequestResponse;
import com.factoryflow.credit.dto.CreateCreditRequestRequest;
import com.factoryflow.credit.entity.CreditLine;
import com.factoryflow.credit.entity.CreditRequest;
import com.factoryflow.credit.entity.CreditRequestStatus;
import com.factoryflow.credit.repository.CreditLineRepository;
import com.factoryflow.credit.repository.CreditRequestRepository;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ConflictException;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.service.UserLoader;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderStatus;
import com.factoryflow.order.entity.OrderStatusHistory;
import com.factoryflow.order.repository.OrderRepository;
import com.factoryflow.order.repository.OrderStatusHistoryRepository;
import com.factoryflow.scheduling.entity.ProductionJob;
import com.factoryflow.scheduling.entity.ProductionJobStatus;
import com.factoryflow.scheduling.repository.ProductionJobRepository;
import com.factoryflow.scheduling.service.ProductionScheduler;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CreditServiceImpl implements CreditService {

    private final UserLoader userLoader;
    private final CreditRequestRepository creditRequestRepository;
    private final CreditLineRepository creditLineRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductionJobRepository productionJobRepository;
    private final ProductionScheduler productionScheduler;

    public CreditServiceImpl(
            UserLoader userLoader,
            CreditRequestRepository creditRequestRepository,
            CreditLineRepository creditLineRepository,
            OrderRepository orderRepository,
            OrderStatusHistoryRepository orderStatusHistoryRepository,
            InventoryRepository inventoryRepository,
            ProductionJobRepository productionJobRepository,
            ProductionScheduler productionScheduler
    ) {
        this.userLoader = userLoader;
        this.creditRequestRepository = creditRequestRepository;
        this.creditLineRepository = creditLineRepository;
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.productionJobRepository = productionJobRepository;
        this.productionScheduler = productionScheduler;
    }

    @Override
    public CreditRequestResponse create(CreateCreditRequestRequest request, String username) {
        User buyer = userLoader.getActiveUser(username);

        UUID orderId = request.orderId();

        if (orderId != null) {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

            if (!order.getBuyerId().equals(buyer.getId())) {
                throw new AccessDeniedException("You do not have access to this order.");
            }

            if (order.getStatus() != OrderStatus.CREDIT_PENDING) {
                throw new ConflictException("Order is not awaiting credit approval.");
            }

            if (!order.getCurrency().equals(request.currency())) {
                throw new ConflictException("Credit request currency must match order currency.");
            }
        }

        CreditRequest creditRequest = CreditRequest.create(
                buyer.getId(),
                orderId,
                request.requestedAmountMinor(),
                request.currency(),
                request.reason()
        );

        return toResponse(creditRequestRepository.save(creditRequest));
    }

    @Override
    public CreditRequestResponse approve(UUID creditRequestId, String username) {
        User manager = userLoader.getActiveUser(username);

        CreditRequest creditRequest = creditRequestRepository.findById(creditRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Credit request not found."));

        if (creditRequest.getStatus() != CreditRequestStatus.PENDING) {
            throw new ConflictException("Credit request has already been decided.");
        }

        creditRequest.approve(manager.getId());

        CreditLine creditLine = creditLineRepository
                .findByBuyerIdAndCurrency(creditRequest.getBuyerId(), creditRequest.getCurrency())
                .orElseGet(() -> CreditLine.create(
                        creditRequest.getBuyerId(),
                        creditRequest.getCurrency(),
                        0L
                ));

        creditLine.activate();
        creditLine.increaseLimit(creditRequest.getRequestedAmountMinor());
        creditLineRepository.save(creditLine);

        if (creditRequest.getOrderId() != null) {
            Order order = orderRepository.findById(creditRequest.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked order not found."));

            if (order.getStatus() == OrderStatus.CREDIT_PENDING) {
                if (!order.getCurrency().equals(creditLine.getCurrency())) {
                    throw new ConflictException("Credit line currency does not match order currency.");
                }

                creditLine.reserve(order.getTotalAmountMinor());
                creditLineRepository.save(creditLine);

                order.transitionTo(OrderStatus.QUEUED_IN_PRODUCTION);
                orderRepository.save(order);

                orderStatusHistoryRepository.save(
                        OrderStatusHistory.create(
                                order.getId(),
                                OrderStatus.CREDIT_PENDING,
                                OrderStatus.QUEUED_IN_PRODUCTION,
                                manager.getId(),
                                "Credit request approved."
                        )
                );

                productionScheduler.schedule(order);
            }
        }

        return toResponse(creditRequestRepository.save(creditRequest));
    }

    @Override
    public CreditRequestResponse reject(UUID creditRequestId, String username) {
        User manager = userLoader.getActiveUser(username);

        CreditRequest creditRequest = creditRequestRepository.findById(creditRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Credit request not found."));

        if (creditRequest.getStatus() != CreditRequestStatus.PENDING) {
            throw new ConflictException("Credit request has already been decided.");
        }

        creditRequest.reject(manager.getId());

        if (creditRequest.getOrderId() != null) {
            Order order = orderRepository.findById(creditRequest.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked order not found."));

            if (order.getStatus() == OrderStatus.CREDIT_PENDING) {
                releaseInventory(order);

                productionJobRepository.findByOrderId(order.getId())
                        .ifPresent(job -> {
                            if (job.getStatus() != ProductionJobStatus.COMPLETED) {
                                job.cancel();
                                productionJobRepository.save(job);
                            }
                        });

                order.transitionTo(OrderStatus.CANCELLED);
                orderRepository.save(order);

                orderStatusHistoryRepository.save(
                        OrderStatusHistory.create(
                                order.getId(),
                                OrderStatus.CREDIT_PENDING,
                                OrderStatus.CANCELLED,
                                manager.getId(),
                                "Credit request rejected."
                        )
                );
            }
        }

        return toResponse(creditRequestRepository.save(creditRequest));
    }

    private void releaseInventory(Order order) {
        order.getItems().forEach(item ->
                inventoryRepository.findByProduct_Id(item.getProductId())
                        .ifPresent(inventory -> inventory.release(item.getQuantity()))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CreditRequestResponse> listByStatus(CreditRequestStatus status, String username) {
        userLoader.getActiveUser(username);

        return creditRequestRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CreditRequestResponse toResponse(CreditRequest creditRequest) {
        return new CreditRequestResponse(
                creditRequest.getId(),
                creditRequest.getBuyerId(),
                creditRequest.getOrderId(),
                creditRequest.getRequestedAmountMinor(),
                creditRequest.getCurrency(),
                creditRequest.getStatus(),
                creditRequest.getReason(),
                creditRequest.getRequestedAt(),
                creditRequest.getDecidedAt(),
                creditRequest.getDecidedBy()
        );
    }
}
