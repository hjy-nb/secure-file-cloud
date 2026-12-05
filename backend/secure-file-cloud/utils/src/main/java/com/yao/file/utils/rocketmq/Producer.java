package com.yao.file.utils.rocketmq;

import org.apache.rocketmq.spring.core.RocketMQTemplate;

import java.util.UUID;

/**
 * 消息生产者模板
 */
public class Producer {
    private final RocketMQTemplate rocketMQTemplate;

    public Producer(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    //同步发送消息
    public <T> void syncSend(T data, String topic, String tag,String serviceName) {
        Message<T> message= Message.<T>builder()
                .messageId(UUID.randomUUID().toString())
                .data(data)
                .serviceName(serviceName)
                .build();

        String flag=topic+":"+tag;

        rocketMQTemplate.syncSend(flag, message);
    }
}
