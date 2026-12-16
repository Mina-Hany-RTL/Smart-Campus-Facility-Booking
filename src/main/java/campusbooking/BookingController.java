package campusbooking;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/** MVC controller coordinating console I/O, facade queries, and booking commands. */
public final class BookingController {
    private static final String OPTION_REGISTER = "1";
    private static final String OPTION_BROWSE_FACILITIES = "2";
    private static final String OPTION_VIEW_FREE_SLOTS = "3";
    private static final String OPTION_BOOK = "4";
    private static final String OPTION_LIST_BOOKINGS = "5";
    private static final String OPTION_CANCEL = "6";
    private static final String OPTION_COMPLETE = "7";
    private static final String OPTION_EXIT = "8";

    private final CampusBookingFacade facade;
    private final ConsoleView view;

    public BookingController(CampusBookingFacade facade, ConsoleView view) {
        this.facade = Objects.requireNonNull(facade, "facade");
        this.view = Objects.requireNonNull(view, "view");
    }

    public void start() {
        view.showWelcome(Main.DEMO_DATE);
        boolean running = true;
        while (running) {
            view.showMenu();
            String choice = view.readMenuChoice();
            if (choice == null) {
                view.showMessage("Exiting Campus Facility Booking.");
                break;
            }
            running = handleMenuChoice(choice);
        }
    }

    private boolean handleMenuChoice(String choice) {
        try {
            switch (choice) {
                case OPTION_REGISTER -> handleRegisterUser();
                case OPTION_BROWSE_FACILITIES -> handleBrowseFacilities();
                case OPTION_VIEW_FREE_SLOTS -> handleViewFreeSlots();
                case OPTION_BOOK -> handleBook();
                case OPTION_LIST_BOOKINGS -> handleListUserBookings();
                case OPTION_CANCEL -> handleCancel();
                case OPTION_COMPLETE -> handleComplete();
                case OPTION_EXIT -> {
                    view.showMessage("Goodbye.");
                    return false;
                }
                default -> view.showError(
                        "Invalid menu choice '" + choice + "'. Please enter a number from 1 to 8.");
            }
        } catch (DateTimeParseException ex) {
            view.showError("Invalid date/time format. Use " + ConsoleView.DATE_TIME_PATTERN
                    + " (example: " + Main.DEMO_DATE + " 10:00).");
        } catch (NumberFormatException ex) {
            view.showError("Invalid number input. Please enter a whole number.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            String message = ex.getMessage();
            view.showError((message == null || message.isBlank())
                    ? ex.getClass().getSimpleName()
                    : message);
        }
        return true;
    }

    private void handleRegisterUser() {
        String userId = view.readText("User ID: ");
        String name = view.readText("Full name: ");
        UserCategory category = view.readUserCategory();
        facade.registerUser(userId, name, category);
        view.showUserRegistered(userId, name, category);
    }

    private void handleBrowseFacilities() {
        List<Facility> facilities = facade.browseFacilities();
        view.showFacilities(facilities);
    }

    private void handleViewFreeSlots() {
        String facilityId = view.readText("Facility ID: ");
        List<TimeSlot> freeSlots = facade.viewFreeSlots(facilityId);
        view.showFreeSlots(facilityId, freeSlots);
    }

    private void handleBook() {
        String userId = view.readText("User ID: ");
        String facilityId = view.readText("Facility ID: ");
        LocalDateTime start = view.readDateTime("Start time");
        LocalDateTime end = view.readDateTime("End time");
        int attendeeCount = view.readInt("Attendee count: ");

        TimeSlot slot = new TimeSlot(start, end);
        executeCommand(new BookCommand(facade, userId, facilityId, slot, attendeeCount));
    }

    private void handleListUserBookings() {
        String userId = view.readText("User ID: ");
        List<Booking> bookings = facade.listUserBookings(userId);
        view.showUserBookings(userId, bookings);
    }

    private void handleCancel() {
        String userId = view.readText("User ID: ");
        String bookingId = view.readText("Booking ID: ");
        executeCommand(new CancelCommand(facade, userId, bookingId));
    }

    private void handleComplete() {
        String userId = view.readText("User ID: ");
        String bookingId = view.readText("Booking ID: ");
        executeCommand(new CompleteCommand(facade, userId, bookingId));
    }

    void executeCommand(BookingCommand command) {
        Objects.requireNonNull(command, "command");
        command.execute();
    }
}
