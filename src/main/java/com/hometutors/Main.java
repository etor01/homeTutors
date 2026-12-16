package com.hometutors;

import com.hometutors.repository.BookingRepository;
import com.hometutors.repository.ClientRepository;
import com.hometutors.repository.TeacherRepository;
import com.hometutors.repository.WardRepository;
import com.hometutors.repository.inmemory.InMemoryBookingRepository;
import com.hometutors.repository.inmemory.InMemoryClientRepository;
import com.hometutors.repository.inmemory.InMemoryTeacherRepository;
import com.hometutors.repository.inmemory.InMemoryWardRepository;
import com.hometutors.repository.seed.TeacherSeedData;
import com.hometutors.service.BookingPolicy;
import com.hometutors.service.BookingService;
import com.hometutors.service.ClientService;
import com.hometutors.service.TeacherService;
import com.hometutors.service.impl.BookingServiceImpl;
import com.hometutors.service.impl.ClientServiceImpl;
import com.hometutors.service.impl.TeacherServiceImpl;
import com.hometutors.ui.console.ConsoleApp;
import com.hometutors.ui.console.ConsoleIO;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.Clock;
import java.time.ZoneId;

/**
 * Composition root: builds the object graph (repositories, then services, then UI)
 * and starts the console application. No other class creates its own dependencies.
 */
public final class Main {

    /** Session times are entered and checked in Ghana local time. */
    private static final ZoneId GHANA_TIME_ZONE = ZoneId.of("Africa/Accra");

    private Main() {
    }

    public static void main(String[] args) {
        TeacherRepository teacherRepository = new InMemoryTeacherRepository();
        ClientRepository clientRepository = new InMemoryClientRepository();
        WardRepository wardRepository = new InMemoryWardRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        TeacherSeedData.seed(teacherRepository);

        BookingPolicy bookingPolicy = new BookingPolicy(Clock.system(GHANA_TIME_ZONE));
        TeacherService teacherService = new TeacherServiceImpl(teacherRepository);
        ClientService clientService = new ClientServiceImpl(clientRepository, wardRepository);
        BookingService bookingService = new BookingServiceImpl(
                bookingRepository, clientRepository, wardRepository, teacherRepository, bookingPolicy);

        ConsoleIO io = new ConsoleIO(
                new BufferedReader(new InputStreamReader(System.in, Charset.defaultCharset())), System.out);
        new ConsoleApp(io, teacherService, clientService, bookingService).run();
    }
}
