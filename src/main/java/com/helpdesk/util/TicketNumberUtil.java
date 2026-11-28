package com.helpdesk.util;

import java.time.Year;

public final class TicketNumberUtil {
    private TicketNumberUtil() {}

    public static String format(int ticketId) {
        return String.format("INC-%d-%04d", Year.now().getValue(), ticketId);
    }
}