/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.currencyconverter;

import java.util.ArrayList;

public class FavouriteStore {

    private static final ArrayList<String[]> favourites =
            new ArrayList<>();

    public static void addFavourite(String from, String to) {

        for (String[] pair : favourites) {

            if (pair[0].equals(from) && pair[1].equals(to)) {
                return;
            }
        }

        favourites.add(new String[]{from, to});
    }

    public static ArrayList<String[]> getFavourites() {

        return favourites;
    }

    public static void removeFavourite(int index) {

        if (index >= 0 && index < favourites.size()) {
            favourites.remove(index);
        }
    }
}


