package org.example;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.logging.Logger;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        OzExcelStore store = new OzExcelStore();
        store.load(); // читаем существующий oz.xlsx, если он есть
        try {
            MyGroupBot bot=new MyGroupBot(store);
            TelegramBotsLongPollingApplication botsApplication =
                    new TelegramBotsLongPollingApplication();
            botsApplication.registerBot("6240157156:AAHgh9jXYU9lfkkOlEyA3YiTlUFc-OHSN90", bot);
            bot.startRetryQueue();
            System.out.println("Бот запущен!(Для сброса таблицы отправить боту команду - /reset)");
            Thread.currentThread().join(); // держим процесс живым — бот опрашивает Telegram
        } catch (Exception e) {
            Logger.getLogger(Main.class.getName()).info(e.getMessage());
        }
    }
}
