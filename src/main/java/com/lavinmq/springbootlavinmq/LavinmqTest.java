package com.lavinmq.springbootlavinmq;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.event.Level;
import org.springframework.amqp.rabbit.annotation.Argument;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LavinmqTest implements ApplicationRunner {


    @Resource
    private RabbitTemplate rabbitTemplate;


    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "test-queue"),
            exchange = @Exchange(
                    name = "test-exchange",
                    type = "x-delayed-message",
                    arguments = @Argument(name = "x-delayed-type", value = "topic")
            ),
            key = "test"))
    public void listener(MessageInfo messageInfo) {
        long realReceiveTime = System.currentTimeMillis();
        long diff = realReceiveTime - messageInfo.getExpectReceiveTime();
        Level level = diff > 1000 ? Level.WARN : Level.INFO;
        log.atLevel(level).log("offset:{}ms expectReceiveTime:{}  realReceiveTime:{} diff:{}ms", messageInfo.getOffset(), messageInfo.getExpectReceiveTime(), realReceiveTime, diff);
    }


    private void doSendMessage() {
        for (int i = 10; i > 0; i--) {
            long offset = i * 3_000L;
            long expectReceiveTime = System.currentTimeMillis() + offset;
            rabbitTemplate.convertAndSend("test-exchange", "test", new MessageInfo(expectReceiveTime, offset), message -> {
                message.getMessageProperties().setHeader("x-delay", offset);
                return message;
            });
        }
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        while (true) {
            doSendMessage();
            Thread.sleep(10_000);
        }
    }
}
