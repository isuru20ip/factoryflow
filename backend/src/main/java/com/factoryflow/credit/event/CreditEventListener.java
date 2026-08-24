package com.factoryflow.credit.event;

import com.factoryflow.catalog.repository.InventoryRepository;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.repository.OrderRepository;
import com.factoryflow.scheduling.service.ProductionScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Listens for credit domain events and performs cross-domain side effects
 * in a separate transaction (AFTER_COMMIT phase).
 *
 * <p>This decouples the Credit domain from direct repository access
 * in the Catalog (Inventory) and Scheduling (ProductionScheduler) domains.</p>
 */
@Component
public class CreditEventListener {

    private static final Logger log = LoggerFactory.getLogger(CreditEventListener.class);

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductionScheduler productionScheduler;

    public CreditEventListener(
            OrderRepository orderRepository,
            InventoryRepository inventoryRepository,
            ProductionScheduler productionScheduler
    ) {
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
        this.productionScheduler = productionScheduler;
    }

    /**
     * After credit is approved and committed, schedule the production job.
     * Runs in a new transaction so failure here does not roll back the approval.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onCreditApproved(CreditRequestApprovedEvent event) {
        if (event.orderId() == null) return;

        try {
            Order order = orderRepository.findById(event.orderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found for production scheduling."));
            productionScheduler.schedule(order);
            log.info("Production job scheduled for order {} after credit approval.", event.orderId());
        } catch (Exception ex) {
            log.error("CRITICAL: Failed to schedule production for order {} after credit approval. Manual intervention required.",
                    event.orderId(), ex);
        }
    }

    /**
     * After credit is rejected and committed, release reserved inventory.
     * Runs in a new transaction so failure here does not roll back the rejection.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onCreditRejected(CreditRequestRejectedEvent event) {
        if (event.orderId() == null) return;

        try {
            Order order = orderRepository.findById(event.orderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found for inventory release."));

            order.getItems().forEach(item ->
                    inventoryRepository.findByProduct_Id(item.getProductId())
                            .ifPresent(inventory -> {
                                inventory.release(item.getQuantity());
                                inventoryRepository.save(inventory);
                            })
            );
            log.info("Inventory released for order {} after credit rejection.", event.orderId());
        } catch (Exception ex) {
            log.error("CRITICAL: Failed to release inventory for order {} after credit rejection. Manual intervention required.",
                    event.orderId(), ex);
        }
    }
}
