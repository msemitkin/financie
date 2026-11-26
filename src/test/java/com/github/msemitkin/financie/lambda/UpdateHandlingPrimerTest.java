package com.github.msemitkin.financie.lambda;

import com.github.msemitkin.financie.FinancieApplication;
import com.github.msemitkin.financie.LocalDatabaseInitializer;
import com.github.msemitkin.financie.persistence.repository.TransactionRepository;
import com.github.msemitkin.financie.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

@SpringBootTest(
    classes = FinancieApplication.class,
    properties = {
        "bot.telegram.token=test",
        "bot.telegram.webhook-secret-token=test",
        "com.github.msemitkin.financie.googlemapsplatform.api-key=AIzaTest"
    }
)
@ContextConfiguration(initializers = LocalDatabaseInitializer.class)
class UpdateHandlingPrimerTest {
    static {
        // same as FinancieApplication.main; Postgres rejects some JVM default zones (e.g. Europe/Kiev)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Autowired
    private UpdateHandlingPrimer primer;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @MockBean
    private TelegramClient telegramClient;

    @Test
    void primingRunsHandlersAndLeavesNoDataBehind() throws Exception {
        long transactionsBefore = transactionRepository.count();

        primer.prime();

        verify(telegramClient, atLeast(PrimingUpdates.MESSAGES.size())).execute(any(BotApiMethod.class));
        assertNull(userRepository.getUserEntityByTelegramId(PrimingUpdates.PRIMING_ID));
        assertEquals(transactionsBefore, transactionRepository.count());
    }
}
