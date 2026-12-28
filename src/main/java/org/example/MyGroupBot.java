package org.example;

import okhttp3.OkHttpClient;
import org.apache.logging.log4j.LogManager;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMember;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;



public class MyGroupBot implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = (Logger) LogManager.getLogger(MyGroupBot.class);
    private final OzExcelStore store;
    OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();
    private final TelegramClient telegramClient =
            new OkHttpTelegramClient(http,
                    "6240157156:AAHgh9jXYU9lfkkOlEyA3YiTlUFc-OHSN90");
    private final ReplyRetryQueue retryQueue= new ReplyRetryQueue(telegramClient);;


    public MyGroupBot(OzExcelStore store) {
        this.store = store;
    }

    /** Запуск фонового потока повторной отправки — вызывается из Main один раз */
    public void startRetryQueue() {
        retryQueue.start();
    }

    @Override
    public void consume(Update update) {
        try {
            handleMessage(update);
        } catch (Exception e) {
            log.error("Ошибка обработки апдейта: {}", update.getUpdateId(), e);
        }
    }

    private void handleMessage(Update update) {
        // Смотрим только текстовые сообщения
        //System.out.println("Апдейт: " + update);
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        //проверяем не от бота-ли сообщение
        if (Boolean.TRUE.equals(update.getMessage().getFrom().getIsBot())) {
            return;
        }

        String text = update.getMessage().getText().trim();
        long chatId = update.getMessage().getChatId();

        if (text.equalsIgnoreCase("/reset")) {
            boolean isPrivate = update.getMessage().getChat().getType().equals("private");

            if (isPrivate) {
                store.reset();
                sendReply(chatId, "Таблица очищена. Счёт начат заново.");
            } else {
                // В группе — проверяем права администратора
                try {
                    ChatMember member = telegramClient.execute(
                            GetChatMember.builder()
                                    .chatId(chatId)
                                    .userId(update.getMessage().getFrom().getId())
                                    .build());
                    String status = member.getStatus(); // "creator", "administrator", "member"...
                    if (status.equals("creator") || status.equals("administrator")) {
                        store.reset();
                        sendReply(chatId, "Таблица очищена. Счёт начат заново.");
                    } else {
                        sendReply(chatId, "Сброс доступен только администраторам группы.");
                    }
                } catch (TelegramApiException e) {
                    log.error(e.getMessage());
                }
            }
            return;
        }


        if (text.trim().startsWith("ОЗ:")) {
            OzRecord record = OzParser.parse(text);
            if (record != null) {
                store.add(record);
                String reply = "Записано: " + record.getName()
                        + ", " + record.getZel()
                        + ", " + record.getTipSnar()
                        + " → подано " + record.getRashodPodano()
                        + ", фактически " + record.getRashodFact();
                sendReply(update.getMessage().getChatId(), reply);
            } else {
                sendReply(update.getMessage().getChatId(),
                        "Не понял формат. Нужен: ОЗ: Магазин Продавец Товар Продано\\Остаток");
            }
            return;
        }

        Message message = update.getMessage();
        text = message.getText();
        String author = message.getFrom().getUserName();

        // Пример обработки: эхо-ответ с указанием автора
        String answer = "Пользователь @" + author + " написал: " + text;
//        SendMessage request = SendMessage.builder()
//                .chatId(chatId)
//                .text(answer)
//                .build();

        System.out.println(answer);
//        try {
//            telegramClient.execute(request);
//        } catch (TelegramApiException e) {
//            Logger.getLogger(MyGroupBot.class.getName()).info(e.getMessage());
//        }
    }

    private void sendReply(long chatId, String text) {
        retryQueue.sendOrQueue(SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build());
    }
}
