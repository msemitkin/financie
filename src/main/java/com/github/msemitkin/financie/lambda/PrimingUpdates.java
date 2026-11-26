package com.github.msemitkin.financie.lambda;

import java.util.List;

final class PrimingUpdates {
    /**
     * Telegram id and chat id that no real user or chat has. Telegram rejects messages to it.
     */
    static final long PRIMING_ID = 0;

    static final List<String> MESSAGES = List.of(
        message("/start"),
        message("10 priming"),
        message("Сьогодні")
    );

    private PrimingUpdates() {
    }

    static String message(String text) {
        return """
            {"update_id":0,"message":{"message_id":1,"date":1700000000,"text":"%s",\
            "chat":{"id":%d,"type":"private"},\
            "from":{"id":%d,"is_bot":false,"first_name":"Priming","language_code":"uk"}}}"""
            .formatted(text, PRIMING_ID, PRIMING_ID);
    }
}
