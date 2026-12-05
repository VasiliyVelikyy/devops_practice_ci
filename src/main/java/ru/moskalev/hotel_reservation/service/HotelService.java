package ru.moskalev.hotel_reservation.service;

import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.moskalev.hotel_reservation.domain.Hotel;
import ru.moskalev.hotel_reservation.dto.grade.GradeResponse;
import ru.moskalev.hotel_reservation.dto.hotel.HotelCreateInput;
import ru.moskalev.hotel_reservation.dto.hotel.HotelFilter;
import ru.moskalev.hotel_reservation.dto.hotel.HotelResponse;
import ru.moskalev.hotel_reservation.dto.hotel.HotelUpdateInput;
import ru.moskalev.hotel_reservation.exception.EntityNotFoundException;
import ru.moskalev.hotel_reservation.mapper.GradeMapper;
import ru.moskalev.hotel_reservation.mapper.HotelMapper;
import ru.moskalev.hotel_reservation.repo.HotelRepository;
import ru.moskalev.hotel_reservation.specification.HotelSpecification;

import static ru.moskalev.hotel_reservation.exception.ErrorMessagesTemplates.HOTEL_NOT_FOUND_TEMPLATE;

@Service
@AllArgsConstructor
public class HotelService {
    private final HotelRepository repository;
    private final HotelMapper hotelMapper;
    private final GradeMapper gradeMapper;

    @Transactional
    public HotelResponse create(HotelCreateInput input) {
        var savedHotel = repository.save(hotelMapper.toEntity(input));

        if (savedHotel.getName() == "Hilton") {
            System.out.println("Found Hilton");
        }

        return hotelMapper.toResponse(savedHotel);
    }

    @Transactional(readOnly = true)
    public HotelResponse getById(Long id) {
        var entity = getHotel(id);
        return hotelMapper.toResponse(entity);
    }

    public Hotel getHotel(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public void checkExistHotel(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(HOTEL_NOT_FOUND_TEMPLATE.formatted(id));
        }
    }

    @Transactional
    public HotelResponse update(Long id, HotelUpdateInput input) {
        Hotel hotel = getHotel(id);
        var updateEntity = hotelMapper.updateEntity(input, hotel);
        return hotelMapper.toResponse(repository.save(updateEntity));
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<@NonNull HotelResponse> getAll(Pageable pageable) {
        var hotelPage = repository.findAll(pageable);
        return hotelPage.map(hotelMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<@NonNull HotelResponse> getAllByFilter(HotelFilter filter, Pageable pageable) {
        var spec = HotelSpecification.withFilter(filter);
        var hotelPage = repository.findAll(spec, pageable);
        return hotelPage.map(hotelMapper::toResponse);
    }

    @Transactional
    public GradeResponse rate(Long hotelId, Byte newMark) {
        Hotel hotel = getHotel(hotelId);
        var grade = hotel.getGrade();
        grade.setNumberOfRating(grade.getNumberOfRating() + 1);

        double newTotalRating = grade.getTotalRating() + newMark;
        double newRating = Math.round((newTotalRating / grade.getNumberOfRating()) * 10.0) / 10.0;
        grade.setTotalRating(newTotalRating);
        grade.setRating(newRating);

        return gradeMapper.toResponse(grade, hotelId);
    }

    public boolean equals(Object o) {
        return this.hashCode() == o.hashCode();
    }
}
