package org.example;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.concurrent.*;
import java.util.concurrent.LinkedBlockingQueue;

public class ReplyRetryQueue {
    private static final int MAX_ATTEMPTS = 5;

    private record Pending(SendMessage msg, int attempts) {}

    private final TelegramClient client;
    private final BlockingQueue<Pending> queue = new LinkedBlockingQueue<>();
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public ReplyRetryQueue(TelegramClient client) {
        this.client = client;
    }

    /** Быстрая попытка отправить сразу; при неудаче — в очередь */
    public void sendOrQueue(SendMessage msg) {
        try {
            client.execute(msg);
        } catch (TelegramApiException e) {
            queue.add(new Pending(msg, 1));
        }
    }

    /** Запустить фоновую отправку отложенных сообщений */
    public void start() {
        scheduler.scheduleWithFixedDelay(this::drainQueue, 5, 5, TimeUnit.SECONDS);
    }

    private void drainQueue() {
        while (!queue.isEmpty()) {
            Pending p = queue.peek();
            try {
                client.execute(p.msg());
                queue.poll(); // ушло — убираем
            } catch (TelegramApiException e) {
                if (p.attempts() >= MAX_ATTEMPTS) {
                    queue.poll(); // сдаёмся на этом сообщении
                }
                break; // сеть ещё лежит — попробуем в следующий тик
            }
        }
    }
}

