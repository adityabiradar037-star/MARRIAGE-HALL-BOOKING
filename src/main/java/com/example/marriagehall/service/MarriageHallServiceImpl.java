package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.entity.MarriageHallBooking;
import com.example.marriagehall.repository.MarriageHallRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MarriageHallServiceImpl implements MarriageHallService {
    private final MarriageHallRepository repository;

    public MarriageHallServiceImpl(MarriageHallRepository repository) {
        this.repository = repository;
    }

    @Override
    public HallBookingDTO create(HallBookingDTO dto) {
        checkConflict(dto, null);
        MarriageHallBooking entity = toEntity(dto);
        return toDto(repository.save(entity));
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public HallBookingDTO findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Override
    public HallBookingDTO update(Integer id, HallBookingDTO dto) {
        MarriageHallBooking existing = getEntity(id);
        checkConflict(dto, id);
        existing.setCustomerName(dto.getCustomerName());
        existing.setHallName(dto.getHallName());
        existing.setEventDate(dto.getEventDate());
        existing.setHallCapacity(dto.getHallCapacity());
        existing.setRentAmount(dto.getRentAmount());
        existing.setBookingStatus(dto.getBookingStatus());
        return toDto(repository.save(existing));
    }

    @Override
    public void delete(Integer id) {
        repository.delete(getEntity(id));
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> findByDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start))
            throw new IllegalArgumentException("Provide a valid date range: end must be on or after start.");
        return repository.findByEventDateBetween(start, end).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> findByCapacity(Integer minCapacity) {
        if (minCapacity == null || minCapacity < 51)
            throw new IllegalArgumentException("Minimum capacity must be greater than 50.");
        return repository.findByHallCapacityGreaterThanEqual(minCapacity).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> findByStatus(String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Status is required.");
        return repository.findByBookingStatusIgnoreCase(status).stream().map(this::toDto).toList();
    }

    private MarriageHallBooking getEntity(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    private void checkConflict(HallBookingDTO dto, Integer currentId) {
        if ("CANCELLED".equalsIgnoreCase(dto.getBookingStatus())) return;
        boolean conflict = currentId == null
            ? repository.existsByHallNameIgnoreCaseAndEventDateAndBookingStatusNotIgnoreCase(
                dto.getHallName(), dto.getEventDate(), "CANCELLED")
            : repository.existsByHallNameIgnoreCaseAndEventDateAndBookingStatusNotIgnoreCaseAndBookingIdNot(
                dto.getHallName(), dto.getEventDate(), "CANCELLED", currentId);
        if (conflict) throw new BookingConflictException(
            "This hall already has an active booking on " + dto.getEventDate() + ".");
    }

    private MarriageHallBooking toEntity(HallBookingDTO dto) {
        MarriageHallBooking e = new MarriageHallBooking();
        e.setCustomerName(dto.getCustomerName()); e.setHallName(dto.getHallName());
        e.setEventDate(dto.getEventDate()); e.setHallCapacity(dto.getHallCapacity());
        e.setRentAmount(dto.getRentAmount()); e.setBookingStatus(dto.getBookingStatus().toUpperCase());
        return e;
    }

    private HallBookingDTO toDto(MarriageHallBooking e) {
        HallBookingDTO d = new HallBookingDTO();
        d.setBookingId(e.getBookingId()); d.setCustomerName(e.getCustomerName());
        d.setHallName(e.getHallName()); d.setEventDate(e.getEventDate());
        d.setHallCapacity(e.getHallCapacity()); d.setRentAmount(e.getRentAmount());
        d.setBookingStatus(e.getBookingStatus());
        return d;
    }
}
