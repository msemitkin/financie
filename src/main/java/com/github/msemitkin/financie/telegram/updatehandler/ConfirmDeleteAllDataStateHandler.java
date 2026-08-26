package com.github.msemitkin.financie.telegram.updatehandler;

import com.github.msemitkin.financie.domain.TransactionService;
import com.github.msemitkin.financie.domain.User;
import com.github.msemitkin.financie.domain.UserService;
import com.github.msemitkin.financie.resources.ResourceService;
import com.github.msemitkin.financie.state.StateService;
import com.github.msemitkin.financie.state.StateType;
import com.github.msemitkin.financie.telegram.api.TelegramApi;
import com.github.msemitkin.financie.telegram.auth.UserContextHolder;
import com.github.msemitkin.financie.telegram.keyboard.KeyboardService;
import com.github.msemitkin.financie.telegram.updatehandler.matcher.UpdateMatcher;
import com.github.msemitkin.financie.telegram.util.UpdateUtil;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Locale;
import java.util.Set;

import static com.github.msemitkin.financie.telegram.util.UpdateUtil.getChatId;
import static com.github.msemitkin.financie.telegram.util.UpdateUtil.getMessage;

@Component
public class ConfirmDeleteAllDataStateHandler extends BaseUpdateHandler {
    private final UserService userService;
    private final StateService stateService;
    private final TelegramApi telegramApi;
    private final KeyboardService keyboardService;
    private final TransactionService transactionService;
    private final Set<String> confirmCommands = ResourceService.getValues("button.confirm-delete-all-data");
    private final Set<String> cancelCommands = ResourceService.getValues("button.cancel");

    public ConfirmDeleteAllDataStateHandler(
        UserService userService,
        StateService stateService,
        TelegramApi telegramApi,
        KeyboardService keyboardService,
        TransactionService transactionService
    ) {
        super(UpdateMatcher.userStateTypeUpdateMatcher(userService, stateService, StateType.CONFIRM_DELETE_ALL_DATA));
        this.userService = userService;
        this.stateService = stateService;
        this.telegramApi = telegramApi;
        this.keyboardService = keyboardService;
        this.transactionService = transactionService;
    }

    @Override
    protected void handleUpdate(Update update) {
        long senderTelegramId = UpdateUtil.getSenderTelegramId(update);
        User user = userService.getUserByTelegramId(senderTelegramId);
        Locale locale = UserContextHolder.getContext().locale();

        String incomingMessage = getMessage(update);
        Long chatId = getChatId(update);
        if (incomingMessage != null && confirmCommands.contains(incomingMessage)) {
            transactionService.deleteAllTransactions(user.id());
            StateType nextState = StateType.IDLE;
            telegramApi.execute(SendMessage.builder()
                .chatId(chatId)
                .text(ResourceService.getValue("delete-all-data.deleted-message", locale))
                .replyMarkup(keyboardService.getKeyboardForState(nextState, locale))
                .build());
            stateService.setStateType(user.id(), nextState);
        } else if (incomingMessage != null && cancelCommands.contains(incomingMessage)) {
            StateType nextState = StateType.IDLE;
            telegramApi.execute(SendMessage.builder()
                .chatId(chatId)
                .text(ResourceService.getValue("delete-all-data.cancelled-message", locale))
                .replyMarkup(keyboardService.getKeyboardForState(nextState, locale))
                .build());
            stateService.setStateType(user.id(), nextState);
        } else {
            telegramApi.execute(SendMessage.builder()
                .chatId(chatId)
                .text(ResourceService.getValue("settings.sorry-message", locale))
                .build());
        }
    }
}
