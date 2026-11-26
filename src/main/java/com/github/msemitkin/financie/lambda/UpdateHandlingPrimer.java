package com.github.msemitkin.financie.lambda;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.msemitkin.financie.telegram.UpdateReceivedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.telegram.telegrambots.meta.api.objects.Update;

/**
 * Runs typical updates through the handler chain before the SnapStart snapshot is taken,
 * so classes are loaded and initialized in the snapshot rather than on the first user request.
 * All database changes are rolled back; Telegram rejects the replies because the chat does not exist.
 */
@Component
public class UpdateHandlingPrimer {
    private static final Logger logger = LoggerFactory.getLogger(UpdateHandlingPrimer.class);

    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate rollbackOnlyTransaction;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UpdateHandlingPrimer(
        ApplicationEventPublisher eventPublisher,
        PlatformTransactionManager transactionManager
    ) {
        this.eventPublisher = eventPublisher;
        this.rollbackOnlyTransaction = new TransactionTemplate(transactionManager);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (SnapStart.isSnapshotInit()) {
            prime();
        }
    }

    public void prime() {
        long start = System.nanoTime();
        logger.info("Priming update handling for SnapStart; errors about Telegram chat {} are expected",
            PrimingUpdates.PRIMING_ID);
        try {
            rollbackOnlyTransaction.executeWithoutResult(status -> {
                status.setRollbackOnly();
                for (String json : PrimingUpdates.MESSAGES) {
                    eventPublisher.publishEvent(new UpdateReceivedEvent(parse(json)));
                }
            });
            logger.info("Update handling primed in {} ms", (System.nanoTime() - start) / 1_000_000);
        } catch (Exception e) {
            logger.warn("Update handling priming failed", e);
        }
    }

    private Update parse(String json) {
        try {
            return objectMapper.readValue(json, Update.class);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid priming update", e);
        }
    }
}
