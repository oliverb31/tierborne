package com.ollie.tierborne.kingdom;

public enum KingdomOffice {
    CONSTRUCTION_AND_HOUSING("construction_and_housing", "Minister of Construction and Housing"),
    FOREIGN_AFFAIRS("foreign_affairs", "Minister of Foreign Affairs"),
    DEFENCE("defence", "Minister of Defence"),
    AGRICULTURE("agriculture", "Minister of Agriculture");

    private final String id;
    private final String title;

    KingdomOffice(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    static KingdomOffice byId(String id) {
        for (KingdomOffice office : values()) {
            if (office.id.equals(id)) return office;
        }
        return null;
    }
}
