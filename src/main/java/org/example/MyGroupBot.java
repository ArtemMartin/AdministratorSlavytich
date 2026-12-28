package org.example;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.logging.Logger;


public class MyGroupBot implements LongPollingSingleThreadUpdateConsumer {
    private final OzExcelStore store;
    private final TelegramClient telegramClient =
            new OkHttpTelegramClient("6240157156:AAHgh9jXYU9lfkkOlEyA3YiTlUFc-OHSN90");

    public MyGroupBot(OzExcelStore store) {
        this.store = store;
    }

    @Override
    public void consume(Update update) {
        // Смотрим только текстовые сообщения
        //System.out.println("Апдейт: " + update);
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        //проверяем не от бота-ли сообщение
        if (Boolean.TRUE.equals(update.getMessage().getFrom().getIsBot())) {
            return;
        }

        String text = update.getMessage().getText();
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
        long chatId = message.getChatId();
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
        try {
            telegramClient.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .build());
        } catch (TelegramApiException e) {
            Logger.getLogger(MyGroupBot.class.getName()).info(e.getMessage());
        }
    }
}
