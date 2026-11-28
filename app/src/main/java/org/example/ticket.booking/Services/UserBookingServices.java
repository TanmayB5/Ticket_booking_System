package ticket.booking.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingServices {
    private User user;
    private List<User> userList;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    private static final String USERS_PATH = "app/src/main/java/org/example/ticket.booking/localdb/users.json";

    public UserBookingServices() throws IOException {
        File users = new File(USERS_PATH);
        userList = OBJECT_MAPPER.readValue(users, new TypeReference<List<User>>() {});
    }

    public boolean loginUser(User candidate) {
        Optional<User> foundUser = userList.stream()
                .filter(existing -> existing.getName().equals(candidate.getName())
                        && UserServiceUtil.checkPassword(candidate.getPassword(), existing.getHashedPassword()))
                .findFirst();
        user = foundUser.orElse(null);
        return user != null;
    }

    public boolean signUp(User newUser) throws IOException {
        boolean alreadyRegistered = userList.stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(newUser.getName()));
        if (alreadyRegistered) {
            return false;
        }
        userList.add(newUser);
        saveUserListToFile();
        user = newUser;
        return true;
    }

    private void saveUserListToFile() throws IOException {
        OBJECT_MAPPER.writeValue(new File(USERS_PATH), userList);
    }

    public void fetchBookings() {
        if (user == null) {
            System.out.println("Please log in first.");
            return;
        }
        user.printTickets();
    }

    public boolean cancelBooking(String ticketId) throws IOException {
        if (user == null || ticketId == null || ticketId.isEmpty()) {
            return false;
        }
        boolean removed = user.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(ticketId));
        if (removed) {
            saveUserListToFile();
        }
        return removed;
    }

    public List<Train> getTrains(String source, String destination) throws IOException {
        TrainService trainService = new TrainService();
        return trainService.searchTrains(source, destination);
    }

    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    public boolean bookTrainSeat(Train train, int row, int seat) throws IOException {
        List<List<Integer>> seats = train.getSeats();
        if (seats == null || row < 0 || row >= seats.size()
                || seat < 0 || seat >= seats.get(row).size() || seats.get(row).get(seat) != 0) {
            return false;
        }
        seats.get(row).set(seat, 1);
        train.setSeats(seats);
        new TrainService().updateTrain(train);
        return true;
    }
}


