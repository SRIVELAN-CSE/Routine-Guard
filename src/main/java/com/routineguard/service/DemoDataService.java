package com.routineguard.service;

import com.routineguard.entity.Admin;
import com.routineguard.entity.Alert;
import com.routineguard.entity.LocationLog;
import com.routineguard.entity.Routine;
import com.routineguard.entity.SafetyCheck;
import com.routineguard.entity.TrustedContact;
import com.routineguard.entity.User;
import com.routineguard.repository.AdminRepository;
import com.routineguard.repository.AlertRepository;
import com.routineguard.repository.LocationLogRepository;
import com.routineguard.repository.RoutineRepository;
import com.routineguard.repository.SafetyCheckRepository;
import com.routineguard.repository.TrustedContactRepository;
import com.routineguard.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DemoDataService implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TrustedContactRepository trustedContactRepository;
    private final RoutineRepository routineRepository;
    private final LocationLogRepository locationLogRepository;
    private final SafetyCheckRepository safetyCheckRepository;
    private final AlertRepository alertRepository;
    private final AdminRepository adminRepository;

    public DemoDataService(UserRepository userRepository,
                           TrustedContactRepository trustedContactRepository,
                           RoutineRepository routineRepository,
                           LocationLogRepository locationLogRepository,
                           SafetyCheckRepository safetyCheckRepository,
                           AlertRepository alertRepository,
                           AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.trustedContactRepository = trustedContactRepository;
        this.routineRepository = routineRepository;
        this.locationLogRepository = locationLogRepository;
        this.safetyCheckRepository = safetyCheckRepository;
        this.alertRepository = alertRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setFullName("System Admin");
            adminRepository.save(admin);
        }

        if (userRepository.count() > 0) {
            return;
        }

        User user = new User();
        user.setFullName("Aarav Sharma");
        user.setEmail("aarav@example.com");
        user.setPhone("9876543210");
        user.setPassword("password");
        user.setHomeAddress("Chennai");
        userRepository.save(user);

        TrustedContact contact1 = new TrustedContact();
        contact1.setUser(user);
        contact1.setName("Priya Sharma");
        contact1.setRelation("Mother");
        contact1.setPhone("9999911111");
        contact1.setEmail("priya@example.com");
        trustedContactRepository.save(contact1);

        TrustedContact contact2 = new TrustedContact();
        contact2.setUser(user);
        contact2.setName("Rahul Sharma");
        contact2.setRelation("Brother");
        contact2.setPhone("8888811111");
        contact2.setEmail("rahul@example.com");
        trustedContactRepository.save(contact2);

        Routine routine1 = new Routine();
        routine1.setUser(user);
        routine1.setRoutineName("College Morning Routine");
        routine1.setExpectedPlace("Campus");
        routine1.setExpectedArrivalTime(LocalTime.of(9, 0));
        routine1.setDepartureTime(LocalTime.of(16, 0));
        routine1.setAllowedDelayMinutes(15);
        routineRepository.save(routine1);

        Routine routine2 = new Routine();
        routine2.setUser(user);
        routine2.setRoutineName("Evening Home Return");
        routine2.setExpectedPlace("Home");
        routine2.setExpectedArrivalTime(LocalTime.of(19, 0));
        routine2.setDepartureTime(LocalTime.of(22, 0));
        routine2.setAllowedDelayMinutes(20);
        routineRepository.save(routine2);

        LocationLog log1 = new LocationLog();
        log1.setUser(user);
        log1.setLocationName("Campus");
        log1.setLatitude(12.9716);
        log1.setLongitude(77.5946);
        log1.setLogTime(LocalDateTime.now().minusHours(3));
        log1.setMovementStatus("MOVING");
        locationLogRepository.save(log1);

        LocationLog log2 = new LocationLog();
        log2.setUser(user);
        log2.setLocationName("Unknown Mall");
        log2.setLatitude(12.9750);
        log2.setLongitude(77.6000);
        log2.setLogTime(LocalDateTime.now().minusHours(2));
        log2.setMovementStatus("NO_MOVEMENT");
        locationLogRepository.save(log2);

        LocationLog log3 = new LocationLog();
        log3.setUser(user);
        log3.setLocationName("Home");
        log3.setLatitude(12.9800);
        log3.setLongitude(77.6100);
        log3.setLogTime(LocalDateTime.now().minusHours(1));
        log3.setMovementStatus("MOVING");
        locationLogRepository.save(log3);

        SafetyCheck safetyCheck = new SafetyCheck();
        safetyCheck.setUser(user);
        safetyCheck.setRiskScore(55);
        safetyCheck.setRiskReason("Late arrival and no movement detected");
        safetyCheck.setRequestedTime(LocalDateTime.now().minusHours(1));
        safetyCheck.setResponseStatus("PENDING");
        safetyCheckRepository.save(safetyCheck);

        Alert alert = new Alert();
        alert.setUser(user);
        alert.setLastKnownLocation("Unknown Mall");
        alert.setRiskScore(78);
        alert.setRiskReason("Unknown location with no movement and delay");
        alert.setAlertTime(LocalDateTime.now().minusMinutes(30));
        alert.setAlertStatus("OPEN");
        alert.setAlertType("HIGH");
        alertRepository.save(alert);
    }
}
