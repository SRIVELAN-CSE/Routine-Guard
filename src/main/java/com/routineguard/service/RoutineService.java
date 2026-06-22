package com.routineguard.service;

import com.routineguard.dto.RoutineDto;
import com.routineguard.entity.Routine;
import com.routineguard.entity.User;
import com.routineguard.repository.RoutineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoutineService {

    private final RoutineRepository routineRepository;
    private final UserService userService;

    public RoutineService(RoutineRepository routineRepository, UserService userService) {
        this.routineRepository = routineRepository;
        this.userService = userService;
    }

    public Routine saveRoutine(Long userId, RoutineDto dto) {
        User user = userService.getUserById(userId);
        Routine routine = new Routine();
        routine.setUser(user);
        routine.setRoutineName(dto.getRoutineName());
        routine.setExpectedPlace(dto.getExpectedPlace());
        routine.setExpectedArrivalTime(dto.getExpectedArrivalTime());
        routine.setDepartureTime(dto.getDepartureTime());
        routine.setAllowedDelayMinutes(dto.getAllowedDelayMinutes());
        return routineRepository.save(routine);
    }

    public List<Routine> getRoutinesByUser(Long userId) {
        return routineRepository.findByUserIdOrderByExpectedArrivalTimeAsc(userId);
    }

    public Routine getRoutine(Long id) {
        return routineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Routine not found"));
    }

    public Routine updateRoutine(Long id, RoutineDto dto) {
        Routine routine = getRoutine(id);
        routine.setRoutineName(dto.getRoutineName());
        routine.setExpectedPlace(dto.getExpectedPlace());
        routine.setExpectedArrivalTime(dto.getExpectedArrivalTime());
        routine.setDepartureTime(dto.getDepartureTime());
        routine.setAllowedDelayMinutes(dto.getAllowedDelayMinutes());
        return routineRepository.save(routine);
    }

    public void deleteRoutine(Long id) {
        routineRepository.deleteById(id);
    }

    public long countRoutines() {
        return routineRepository.count();
    }
}
