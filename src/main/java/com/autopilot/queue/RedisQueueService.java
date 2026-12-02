package com.autopilot.queue;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisQueueService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String DEPLOYMENT_QUEUE = "autopilot:deployments";
    private final BlockingQueue<String> inMemoryQueue = new LinkedBlockingQueue<>();

    public void enqueue(String deploymentId) {
        try {
            redisTemplate.opsForList().rightPush(DEPLOYMENT_QUEUE, deploymentId);
        } catch (Exception e) {
            log.warn("Redis is unavailable; falling back to in-memory queue for deployment {}: {}", deploymentId, e.getMessage());
            inMemoryQueue.offer(deploymentId);
        }
    }

    public String dequeueBlocking() {
        String fromMemory = inMemoryQueue.poll();
        if (fromMemory != null) {
            return fromMemory;
        }

        try {
            return redisTemplate.opsForList()
                    .leftPop(DEPLOYMENT_QUEUE, Duration.ofSeconds(5));
        } catch (Exception e) {
            try {
                return inMemoryQueue.poll(2, TimeUnit.SECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
    }
}
