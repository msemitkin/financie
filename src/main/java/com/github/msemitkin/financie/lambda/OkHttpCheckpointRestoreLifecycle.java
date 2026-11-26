package com.github.msemitkin.financie.lambda;

import okhttp3.OkHttpClient;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

/**
 * Spring stops lifecycle beans before a SnapStart snapshot and starts them after restore.
 * Dropping pooled connections on stop keeps dead sockets to the Telegram API out of the snapshot.
 */
@Component
public class OkHttpCheckpointRestoreLifecycle implements SmartLifecycle {
    private final OkHttpClient okHttpClient;
    private volatile boolean running;

    public OkHttpCheckpointRestoreLifecycle(OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    @Override
    public void start() {
        running = true;
    }

    @Override
    public void stop() {
        okHttpClient.connectionPool().evictAll();
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
