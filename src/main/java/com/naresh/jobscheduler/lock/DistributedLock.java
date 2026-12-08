package com.naresh.jobscheduler.lock;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class DistributedLock {

    private final StringRedisTemplate redisTemplate;
    private final String instanceId = UUID.randomUUID().toString();

    public DistributedLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean tryLock(String key, Duration ttl) {
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, instanceId, ttl);
        return Boolean.TRUE.equals(acquired);
    }

    public void unlock(String key) {
        String owner = redisTemplate.opsForValue().get(key);
        if (instanceId.equals(owner)) {
            redisTemplate.delete(key);
        }
    }
}
