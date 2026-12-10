package com.smarthome.config;

import com.smarthome.entity.*;
import com.smarthome.repository.*;
import com.smarthome.service.ModeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

// заполняет пустую базу: права, роли, пользователи и демо-данные для показа
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final List<String> RESOURCES = List.of("ROOM", "DEVICE", "MODE", "REPORT", "USER", "ROLE");
    private static final List<String> OPERATIONS = List.of("READ", "WRITE", "DELETE");

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final DeviceRepository deviceRepository;
    private final ModeRepository modeRepository;
    private final DeviceReadingRepository readingRepository;
    private final ScheduleRepository scheduleRepository;
    private final ModeService modeService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo-data}")
    private boolean demoData;

    @Override
    @Transactional
    public void run(String... args) {
        if (permissionRepository.count() > 0) {
            log.info("Database already has data, skip init");
            return;
        }
        log.info("Empty database, creating roles and users");
        Map<String, Permission> permissions = new HashMap<>();
        for (String resource : RESOURCES) {
            for (String operation : OPERATIONS) {
                Permission p = permissionRepository.save(new Permission(resource, operation));
                permissions.put(p.getAuthority(), p);
            }
        }

        Role admin = role("ADMIN", permissions.values());
        Role manager = role("MANAGER", pick(permissions, "ROOM:READ", "ROOM:WRITE", "DEVICE:READ", "DEVICE:WRITE",
                "DEVICE:DELETE", "MODE:READ", "MODE:WRITE", "REPORT:READ"));
        Role user = role("USER", pick(permissions, "ROOM:READ", "DEVICE:READ", "MODE:READ"));

        User adminUser = user("admin", "admin123", admin);
        User managerUser = user("manager", "manager123", manager);
        user("user", "user1234", user);

        if (demoData) {
            createDemo(adminUser, managerUser);
        }
    }

    private void createDemo(User admin, User manager) {
        log.info("Creating demo rooms, devices and readings");
        try (InputStream in = new ClassPathResource("modes.yaml").getInputStream()) {
            modeService.importYaml(in);
        } catch (IOException e) {
            log.warn("Can not load default modes.yaml", e);
        }

        Room kitchen = room("Кухня-гостиная", manager);
        Room bedroom = room("Спальня", manager);
        Room study = room("Кабинет", admin);

        List<Device> devices = new ArrayList<>();
        devices.add(device("Свет в гостиной", kitchen, DeviceType.LIGHT, 60.0));
        devices.add(device("Свет над столом", kitchen, DeviceType.LIGHT, 40.0));
        devices.add(device("Колонки", kitchen, DeviceType.SPEAKERS, 120.0));
        devices.add(device("Чайник", kitchen, DeviceType.KETTLE, 2200.0));
        devices.add(device("Кофемашина", kitchen, DeviceType.COFFEE_MACHINE, 1450.0));
        devices.add(device("Микроволновка", kitchen, DeviceType.MICROWAVE, 900.0));
        devices.add(device("Ночник", bedroom, DeviceType.LIGHT, 15.0));
        devices.add(device("Умная колонка", bedroom, DeviceType.SPEAKERS, 30.0));
        devices.add(device("Настольная лампа", study, DeviceType.LIGHT, 25.0));
        devices.add(device("Колонки у компьютера", study, DeviceType.SPEAKERS, 40.0));

        modeRepository.findByType(ModeType.DINNER).ifPresent(kitchen::setMode);
        modeRepository.findByType(ModeType.STUDY).ifPresent(study::setMode);

        // по будням утром на кухне сам включается режим «Утро», вечером в кабинете «Учёба»
        Set<DayOfWeek> weekdays = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
        modeRepository.findByType(ModeType.MORNING).ifPresent(m -> schedule(kitchen, m, LocalTime.of(7, 0), weekdays));
        modeRepository.findByType(ModeType.STUDY).ifPresent(m -> schedule(study, m, LocalTime.of(18, 30), weekdays));

        Random random = new Random(42);
        for (Device device : devices) {
            generateHistory(device, random);
        }
    }

    // история за 7 дней, чтобы графики и отчёты были не пустые
    private void generateHistory(Device device, Random random) {
        LocalDateTime start = LocalDateTime.now().minusDays(7).withMinute(0).withSecond(0).withNano(0);
        boolean on = false;
        for (LocalDateTime t = start; t.isBefore(LocalDateTime.now().minusMinutes(30)); t = t.plusHours(1)) {
            int hour = t.getHour();
            LocalDateTime at = t.plusMinutes(random.nextInt(50));
            switch (device.getType()) {
                case KETTLE, MICROWAVE, COFFEE_MACHINE -> {
                    boolean busyHour = hour == 8 || hour == 13 || hour == 19 || (hour == 7 && device.getType() == DeviceType.COFFEE_MACHINE);
                    if (busyHour && random.nextDouble() < 0.7) {
                        reading(device, at, true, device.getPower() * (0.9 + random.nextDouble() * 0.1));
                        reading(device, at.plusMinutes(3 + random.nextInt(4)), false, 0.0);
                    }
                }
                default -> {
                    boolean shouldBeOn = (hour >= 18 && hour <= 23) || (hour >= 7 && hour <= 8);
                    if (device.getType() == DeviceType.SPEAKERS) {
                        shouldBeOn = shouldBeOn && random.nextDouble() < 0.6;
                    }
                    if (shouldBeOn != on) {
                        on = shouldBeOn;
                        double level = 0.4 + random.nextDouble() * 0.6;
                        reading(device, at, on, on ? device.getPower() * level : 0.0);
                    }
                }
            }
        }
        // текущее состояние: свет и колонки на кухне включены, как в режиме «Ужин»
        boolean activeNow = device.getRoom() != null && device.getRoom().getLocation().startsWith("Кухня")
                && (device.getType() == DeviceType.LIGHT || device.getType() == DeviceType.SPEAKERS);
        device.setActive(activeNow);
        reading(device, LocalDateTime.now().minusMinutes(5), activeNow, activeNow ? device.getPower() * 0.4 : 0.0);
    }

    private void reading(Device device, LocalDateTime at, boolean active, double power) {
        DeviceReading r = new DeviceReading();
        r.setDevice(device);
        r.setActive(active);
        r.setPower(Math.round(power * 10) / 10.0);
        r.setCreatedAt(at);
        readingRepository.save(r);
    }

    private void schedule(Room room, Mode mode, LocalTime time, Set<DayOfWeek> days) {
        Schedule schedule = new Schedule();
        schedule.setRoom(room);
        schedule.setMode(mode);
        schedule.setTime(time);
        schedule.setDays(new HashSet<>(days));
        scheduleRepository.save(schedule);
    }

    private Role role(String title, Collection<Permission> permissions) {
        Role role = new Role(title);
        role.setPermissions(new HashSet<>(permissions));
        return roleRepository.save(role);
    }

    private List<Permission> pick(Map<String, Permission> all, String... names) {
        return Arrays.stream(names).map(all::get).toList();
    }

    private User user(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(new HashSet<>(Set.of(role)));
        return userRepository.save(user);
    }

    private Room room(String location, User manager) {
        Room room = new Room();
        room.setLocation(location);
        room.setManager(manager);
        return roomRepository.save(room);
    }

    private Device device(String title, Room room, DeviceType type, double power) {
        Device device = new Device();
        device.setTitle(title);
        device.setRoom(room);
        device.setType(type);
        device.setPower(power);
        device = deviceRepository.save(device);
        room.getDevices().add(device);
        return device;
    }
}
