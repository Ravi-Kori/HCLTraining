package com.hospital.model;

/** A booking attempt either succeeds or is rejected with a reason. */
public sealed interface BookingResult permits BookingResult.Booked, BookingResult.Rejected {

    record Booked(Appointment appointment) implements BookingResult {}

    record Rejected(String reason) implements BookingResult {}
}
