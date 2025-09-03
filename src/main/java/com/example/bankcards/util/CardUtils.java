package com.example.bankcards.util;

public class CardUtils {

    public static String maskCardNumber(Long cardNumber) {
        String str = cardNumber.toString();
        return "**** **** **** " + str.substring(str.length() - 4);
    }
}
