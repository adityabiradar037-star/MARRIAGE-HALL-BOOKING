package com.example.marriagehall.controller;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.service.MarriageHallService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hall-bookings")
@CrossOrigin(origins = "*")
public class MarriageHallController {
    private final MarriageHallService service;
    public MarriageHallController(MarriageHallService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<HallBookingDTO> create(@Valid @RequestBody HallBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping
    public List<HallBookingDTO> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public HallBookingDTO findById(@PathVariable Integer id) { return service.findById(id); }

    @PutMapping("/{id}")
    public HallBookingDTO update(@PathVariable Integer id, @Valid @RequestBody HallBookingDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/dates")
    public List<HallBookingDTO> byDates(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return service.findByDates(start, end);
    }

    @GetMapping("/reports/capacity")
    public List<HallBookingDTO> byCapacity(@RequestParam Integer minCapacity) {
        return service.findByCapacity(minCapacity);
    }

    @GetMapping("/reports/status")
    public List<HallBookingDTO> byStatus(@RequestParam String status) {
        return service.findByStatus(status);
    }
}
