package com.notas.app.presentation.common;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formata datas no estilo do Notes: "10:20", "Ontem", "Segunda-feira", "17/12/26". */
public final class NoteDateFormatter {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm", PT_BR);
    private final DateTimeFormatter weekday = DateTimeFormatter.ofPattern("EEEE", PT_BR);
    private final DateTimeFormatter shortDate = DateTimeFormatter.ofPattern("dd/MM/yy", PT_BR);
    private final DateTimeFormatter full =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy 'às' HH:mm", PT_BR);

    private final String yesterdayLabel;

    public NoteDateFormatter(String yesterdayLabel) {
        this.yesterdayLabel = yesterdayLabel;
    }

    public String formatShort(long epochMillis) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime dateTime = toLocal(epochMillis, zone);
        LocalDate date = dateTime.toLocalDate();
        LocalDate today = LocalDate.now(zone);
        if (date.equals(today)) {
            return time.format(dateTime);
        }
        if (date.equals(today.minusDays(1))) {
            return yesterdayLabel;
        }
        if (date.isAfter(today.minusDays(7))) {
            return capitalize(weekday.format(dateTime));
        }
        return shortDate.format(dateTime);
    }

    public String formatFull(long epochMillis) {
        return full.format(toLocal(epochMillis, ZoneId.systemDefault()));
    }

    private static LocalDateTime toLocal(long epochMillis, ZoneId zone) {
        return Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDateTime();
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(PT_BR) + text.substring(1);
    }
}
