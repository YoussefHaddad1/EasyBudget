package com.example.easybudget.utils;

import java.util.Arrays;
import java.util.List;

public class CategoryManager {
    public static final List<String> CATEGORIES = Arrays.asList(
        "Nourriture",
        "Transport",
        "Loisir",
        "Autre"
    );

    public static boolean isValidCategory(String category) {
        return CATEGORIES.contains(category);
    }

    public static String getDefaultCategory() {
        return CATEGORIES.get(0);
    }
}

