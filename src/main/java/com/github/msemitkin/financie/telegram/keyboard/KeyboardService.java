package com.github.msemitkin.financie.telegram.keyboard;

import com.github.msemitkin.financie.resources.ResourceService;
import com.github.msemitkin.financie.state.StateType;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

import java.util.Locale;

import static com.github.msemitkin.financie.telegram.util.KeyboardUtil.keyboard;
import static com.github.msemitkin.financie.telegram.util.KeyboardUtil.requestLocationButton;
import static com.github.msemitkin.financie.telegram.util.KeyboardUtil.row;
import static com.github.msemitkin.financie.telegram.util.KeyboardUtil.textButton;

@Service
public class KeyboardService {

    public ReplyKeyboardMarkup getKeyboardForState(StateType stateType, Locale locale) {
        return switch (stateType) {
            case NONE, IDLE -> keyboard(
                row(textButton(ResourceService.getValue("button.today", locale)),
                    textButton(ResourceService.getValue("button.this-month", locale))),
                row(textButton(ResourceService.getValue("button.menu", locale)))
            );
            case MENU -> keyboard(
                row(textButton(ResourceService.getValue("button.import", locale)),
                    textButton(ResourceService.getValue("button.export", locale))),
                row(textButton(ResourceService.getValue("button.settings", locale)),
                    textButton(ResourceService.getValue("button.contact-us", locale)),
                    textButton(ResourceService.getValue("button.help", locale))),
                row(textButton(ResourceService.getValue("button.back", locale)))
            );
            case SETTINGS -> keyboard(
                row(requestLocationButton(ResourceService.getValue("button.change-timezone", locale))),
                row(textButton(ResourceService.getValue("button.delete-all-data", locale))),
                row(textButton(ResourceService.getValue("button.back", locale)))
            );
            case IMPORT, ADD_TRANSACTION -> keyboard(
                row(textButton(ResourceService.getValue("button.cancel", locale)))
            );
            case CONFIRM_DELETE_ALL_DATA -> keyboard(
                row(textButton(ResourceService.getValue("button.confirm-delete-all-data", locale))),
                row(textButton(ResourceService.getValue("button.cancel", locale)))
            );
        };
    }
}
