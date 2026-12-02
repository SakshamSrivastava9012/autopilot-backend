package com.autopilot.controller;

import com.autopilot.entity.DeploymentLog;
import com.autopilot.service.log.DeploymentLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * SSE endpoint for real-time deployment log streaming.
 */
@RestController
@RequestMapping("/deploy")
public class DeploymentLogController {

    private static final Logger log = LoggerFactory.getLogger(DeploymentLogController.class);

    private final DeploymentLogService logService;
    private final RedisMessageListenerContainer listenerContainer;

    public DeploymentLogController(DeploymentLogService logService, RedisMessageListenerContainer listenerContainer) {
        this.logService = logService;
        this.listenerContainer = listenerContainer;
    }

    /**
     * SSE stream endpoint — long-lived connection for real-time logs.
     */

//    this is where the real logs coming from but i still doubut that something failing in between because
//    the work has been is not 8/10 accurate as per my rating if we foward we can move this good  i am will  be creating new branch
    @GetMapping(value = "/{id}/logs/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLogs(@PathVariable String id) {

        // 10 minutes timeout — deployments can take a while
        SseEmitter emitter = new SseEmitter(600_000L);

        // ── 1. Replay historical logs (catch-up) ────────────────────────
        try {
            List<DeploymentLog> history = logService.getLogsForDeployment(id);
            for (DeploymentLog entry : history) {
                emitter.send(SseEmitter.event()
                        .name("log")
                        .data(entry, MediaType.APPLICATION_JSON));
            }
        } catch (IOException e) {
            log.error("Failed to send historical logs for deployment {}", id);
            emitter.completeWithError(e);
            return emitter;
        }

        // ── 2. Unified log dispatcher (works for in-memory and Redis) ────
        Consumer<String> logConsumer = payload -> {
            try {
                // Sentinel: pipeline finished
                if ("__COMPLETE__".equals(payload)) {
                    emitter.send(SseEmitter.event()
                            .name("complete")
                            .data("{\"status\":\"complete\"}"));
                    emitter.complete();
                    return;
                }

                // Normal log entry (JSON)
                emitter.send(SseEmitter.event()
                        .name("log")
                        .data(payload, MediaType.APPLICATION_JSON));

            } catch (IOException e) {
                log.debug("SSE client disconnected for deployment {}", id);
                emitter.completeWithError(e);
            } catch (IllegalStateException e) {
                log.debug("Emitter already completed for deployment {}", id);
            }
        };

        // Always register in-memory listener so local logs stream in real-time
        logService.addListener(id, logConsumer);

        // Also register Redis pub/sub if available (gracefully handles offline Redis)
        String channel = DeploymentLogService.channelFor(id);
        ChannelTopic topic = new ChannelTopic(channel);
        MessageListener redisListener = (message, pattern) -> {
            logConsumer.accept(new String(message.getBody()));
        };

        try {
            listenerContainer.addMessageListener(redisListener, topic);
        } catch (Exception e) {
            log.warn("Redis pub/sub is not reachable, using in-memory log streaming: {}", e.getMessage());
        }

        // ── 3. Cleanup on disconnect / timeout / completion ─────────────
        Runnable cleanup = () -> {
            logService.removeListener(id, logConsumer);
            try {
                listenerContainer.removeMessageListener(redisListener, topic);
            } catch (Exception ignored) {}
            log.debug("Cleaned up log listeners for deployment {}", id);
        };

        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        return emitter;
    }


    /**
     * REST endpoint to fetch all logs for a deployment (non-streaming, for history).
     */
    @GetMapping("/{id}/logs")
    public List<DeploymentLog> getLogs(@PathVariable String id) {
        return logService.getLogsForDeployment(id);
    }
}
