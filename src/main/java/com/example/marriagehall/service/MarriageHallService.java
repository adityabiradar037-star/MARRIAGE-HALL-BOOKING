package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import java.time.LocalDate;
import java.util.List;

public interface MarriageHallService {
    HallBookingDTO create(HallBookingDTO dto);
    List<HallBookingDTO> findAll();
    HallBookingDTO findById(Integer id);
    HallBookingDTO update(Integer id, HallBookingDTO dto);
    void delete(Integer id);
    List<HallBookingDTO> findByDates(LocalDate start, LocalDate end);
    List<HallBookingDTO> findByCapacity(Integer minCapacity);
    List<HallBookingDTO> findByStatus(String status);
}
