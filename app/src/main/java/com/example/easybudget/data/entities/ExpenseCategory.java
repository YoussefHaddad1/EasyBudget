package com.example.easybudget.data.entities;

public enum ExpenseCategory {
    NOURRITURE,
    TRANSPORT,
    LOISIR,
    AUTRE;

    public String displayName() {
        switch (this) {
            case NOURRITURE:
                return "Nourriture";
            case TRANSPORT:
                return "Transport";
            case LOISIR:
                return "Loisir";
            case AUTRE:
            default:
                return "Autre";
        }
    }

    public static ExpenseCategory fromString(String value) {
        for (ExpenseCategory category : values()) {
            if (category.displayName().equals(value)) {
                return category;
            }
        }
        return AUTRE;
    }
}

