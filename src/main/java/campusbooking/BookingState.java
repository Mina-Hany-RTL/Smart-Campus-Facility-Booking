package campusbooking;

public interface BookingState {
        void cancel();
        void complete();
        boolean isActive();
        String getStatus();
    
}
