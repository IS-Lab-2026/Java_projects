/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.currencyconverter;

import java.math.BigDecimal;
import java.util.HashMap;

public class RateStore {

    private static final HashMap<String, BigDecimal> rates =
            new HashMap<>();

    static {
        rates.put("USD", new BigDecimal("1"));
        rates.put("RWF", new BigDecimal("1450"));
        rates.put("EUR", new BigDecimal("0.92"));
        rates.put("GBP", new BigDecimal("0.79"));
        rates.put("KES", new BigDecimal("129"));
        rates.put("UGX", new BigDecimal("3700"));
    }

    public static BigDecimal getRate(String currency) {
        return rates.get(currency);
    }

    public static void setRate(String currency, BigDecimal rate) {
        rates.put(currency, rate);
    }

    public static void removeRate(String currency) {
        rates.remove(currency);
    }
}

    

