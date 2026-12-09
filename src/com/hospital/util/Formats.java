package com.hospital.util;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formats {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private Formats() {}
}
