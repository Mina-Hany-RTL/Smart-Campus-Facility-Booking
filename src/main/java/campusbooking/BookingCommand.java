package campusbooking;

/** Command abstraction for state-changing booking operations. */
public interface BookingCommand {
    void execute();
}
