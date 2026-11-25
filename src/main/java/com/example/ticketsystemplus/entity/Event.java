
package com.example.ticketsystemplus.entity;

import java.math.BigDecimal;

public class Event {

    private Long id;

    private String name;

    private String venue;

    private BigDecimal price;

    public Event(Long id, String name, String venue, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.venue = venue;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
