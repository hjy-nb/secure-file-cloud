package com.yao.file.utils.rocketmq;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

/**
 * 消费者基类
 */
public abstract class BaseConsumer<T> {
    protected final StringRedisTemplate stringRedisTemplate;

    public BaseConsumer(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void doMessage(Message<T> message) {
        String key=message.getServiceName()+":"+message.getMessageId();

        //返回包装类型
        Boolean isExist=stringRedisTemplate.opsForValue().setIfAbsent(key,"true", Duration.ofMinutes(5));

        if(!Boolean.TRUE.equals(isExist)) return;

        //建议加try-catch因为可能要加出现异常的其他处理，或抛受检异常
        try {
            doConsume(message.getData());
        } catch (Exception e) {
            System.out.println("消费失败：" + e.getMessage());

            stringRedisTemplate.delete(key);  //删除key,失败时删除让其他消息重新消费，成功不删防止重复消费

            throw e;
        }
    }

    public abstract void doConsume(T data);
}
