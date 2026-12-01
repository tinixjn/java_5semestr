package ua.kpi.comsys.vthreads;

import java.time.LocalDate;

public record SearchQuery(
        String origin,
        String destination,
        LocalDate date
) {
    public SearchQuery {
        if (origin == null || !origin.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("origin must be a 3-letter uppercase IATA code");
        }
        if (destination == null || !destination.matches("[A-Z]{3}") || destination.equals(origin)) {
            throw new IllegalArgumentException("destination must be a valid IATA code different from origin");
        }
        LocalDate today = LocalDate.now();
        if (date == null || date.isBefore(today) || date.isAfter(today.plusYears(1))) {
            throw new IllegalArgumentException("date must be between today and one year in the future");
        }
    }
}