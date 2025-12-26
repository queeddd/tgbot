package org.example;

import org.checkerframework.checker.units.qual.C;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.sql.*;
import java.util.List;
import java.util.Objects;

public class Main extends TelegramLongPollingBot {

    @Override
    public String getBotUsername() {
        return "hubabubashakalaka_bot";
    }

    @Override
    public String getBotToken() {
        return "8054015942:AAG9plyHCLXJikAer3pMIIwdIJn0D8NYfja";
    }

    @Override
    public void onUpdateReceived(Update update) {

        System.out.print(update);

        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatId = update.getMessage().getChatId().toString();
            String messageText = update.getMessage().getText();

            if (Objects.equals(messageText, "/start")){
                sendMessageWithButtons(chatId, "Hello", closeAndActionButton());
            }

        } else if (!update.hasMessage() || !update.getMessage().hasText()) {
            if (update.hasCallbackQuery()) {
                Long chatId = update.getCallbackQuery().getMessage().getChatId();
                CallbackQuery msg = update.getCallbackQuery();
                User user = msg.getFrom();
                Integer msgId = msg.getMessage().getMessageId();
                String callbackData = update.getCallbackQuery().getData();

                switch (callbackData) {
                    case "CLOSE_MESSAGE" -> {
                        DeleteMessage deleteMessage = new DeleteMessage();
                        deleteMessage.setChatId(chatId.toString());
                        deleteMessage.setMessageId(msgId);
                        try {
                            execute(deleteMessage);
                        } catch (TelegramApiException e) {
                            e.printStackTrace();
                        }
                    }
                    case "ACTION" -> {
                        SendPhoto sendPhoto = new SendPhoto();
                        sendPhoto.setChatId(chatId);
                        sendPhoto.setCaption("dfdsgdf");
                        sendPhoto.setPhoto(new InputFile("https://avatars.mds.yandex.net/i?id=43f1a029d98aef8cb0091dba04947086_l-5292126-images-thumbs&n=27&h=480&w=480"));
                        sendPhoto.setReplyMarkup(closeAndActionButton());
                        try {
                            execute(sendPhoto);
                        } catch (TelegramApiException e) {
                            e.printStackTrace();
                        }
                    }
                    default -> {}
                }
            }
        }
    }


    public static void main(String[] args) throws Exception {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(new Main());
        System.out.println("🤖 Бот запущен!");

        Backend backend = new Backend();
        backend.initializationDataBase();

        backend.doPackage(1);

    }

    public void sendMessage(String chatId, String textMessage) {
            SendMessage message = new SendMessage();
            message.setChatId(chatId);
            message.setText(textMessage);
            message.setParseMode("HTML");
            message.disableNotification();
            try {
                execute(message);
            } catch (Exception e) {
                System.out.println("Ошибка создания сообщения!");
                e.printStackTrace();
            }
        }

    public void sendMessageWithButtons(String chatId, String textMessage, InlineKeyboardMarkup buttons){
            SendMessage message = new SendMessage();
            message.setChatId(chatId);
            message.setText(textMessage);
            message.setParseMode("HTML");
            message.setReplyMarkup(buttons);
            message.disableNotification();
            try {
                execute(message);
            } catch (Exception e) {
                System.out.println("Ошибка создания сообщения!");
                e.printStackTrace();
           }
    }

    public InlineKeyboardMarkup closeAndActionButton() {
        InlineKeyboardButton button1 = new InlineKeyboardButton("Закрыть");
        button1.setCallbackData("CLOSE_MESSAGE");

        InlineKeyboardButton button2 = new InlineKeyboardButton("Действие");
        button2.setCallbackData("ACTION");

        List<InlineKeyboardButton> row1 = List.of(button1);
        List<InlineKeyboardButton> row2 = List.of(button2);
        List<List<InlineKeyboardButton>> keyboard = List.of(row1, row2);
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        inlineKeyboardMarkup.setKeyboard(keyboard);
        return inlineKeyboardMarkup;
    }
}
