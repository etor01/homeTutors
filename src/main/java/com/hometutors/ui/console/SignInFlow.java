package com.hometutors.ui.console;

import com.hometutors.domain.Client;
import com.hometutors.domain.PhoneNumbers;
import com.hometutors.service.ClientService;

import java.util.Objects;
import java.util.Optional;

/**
 * Identifies a client by phone number, offering to register them if the number is new.
 */
final class SignInFlow {

    private final ConsoleIO io;
    private final ClientService clientService;

    SignInFlow(ConsoleIO io, ClientService clientService) {
        this.io = Objects.requireNonNull(io);
        this.clientService = Objects.requireNonNull(clientService);
    }

    /** Returns the signed-in client, or empty if the user went back. */
    Optional<Client> run() {
        Optional<String> phoneNumber = readPhoneNumberOrBack();
        if (phoneNumber.isEmpty()) {
            return Optional.empty();
        }
        Optional<Client> existing = clientService.findByPhoneNumber(phoneNumber.get());
        if (existing.isPresent()) {
            io.println("Welcome back, %s!".formatted(existing.get().fullName()));
            return existing;
        }
        io.println("No account found for %s.".formatted(phoneNumber.get()));
        if (!io.confirm("Would you like to register")) {
            return Optional.empty();
        }
        return Optional.of(register(phoneNumber.get()));
    }

    private Client register(String phoneNumber) {
        String fullName = io.readNonBlank("Your full name: ");
        String address = io.readNonBlank("Address where sessions will take place: ");
        Client client = clientService.registerClient(fullName, phoneNumber, address);
        io.println("Registration complete. Welcome, %s!".formatted(client.fullName()));
        return client;
    }

    private Optional<String> readPhoneNumberOrBack() {
        while (true) {
            String input = io.readLine("Phone number (0 to go back): ");
            if (input.equals(ConsoleIO.BACK)) {
                return Optional.empty();
            }
            if (PhoneNumbers.isValid(input)) {
                return Optional.of(PhoneNumbers.normalise(input));
            }
            io.println("Phone number must be " + PhoneNumbers.FORMAT_HINT + ".");
        }
    }
}
