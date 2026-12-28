package io.github.silius124.booker.data;

import io.github.silius124.booker.model.Booking;
import io.github.silius124.booker.model.BookingDates;

public final class TestData {

    private TestData(){}

    public static Booking sampleBooking(){
        return new Booking("Test", "User", 111, true, new BookingDates("2027-01-01", "2027-01-05"), "Breakfast");
    }

    public static Booking updateBooking(){
        return new Booking("Samw", "Update", 123, false, new BookingDates("2027-02-01", "2027-02-03"), "Dinner");
    }
}
