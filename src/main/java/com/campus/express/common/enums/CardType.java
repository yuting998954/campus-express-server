package com.campus.express.common.enums;

public enum CardType {
    STUDENT(1, "学生证"),
    ID_CARD(2, "身份证");

    private final int value;
    private final String label;

    CardType(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    public static CardType fromValue(int value) {
        for (CardType type : values()) {
            if (type.value == value) return type;
        }
        return null;
    }
}
