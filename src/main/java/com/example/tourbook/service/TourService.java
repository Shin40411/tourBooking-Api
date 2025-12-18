package com.example.tourbook.service;

import com.example.tourbook.dto.TourDto;
import com.example.tourbook.entity.Booking;
import com.example.tourbook.entity.Location;
import com.example.tourbook.entity.Tour;
import com.example.tourbook.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class TourService {

    private final TourRepository tourRepository;
    private final LocationRepository locationRepository;
    private final BookingRepository bookingRepository;
    private final PaymentInfoRepository paymentInfoRepository;
    private final ContactInfoRepository contactInfoRepository;

    private List<String> distinctPreserveOriginal(List<String> values) {
        if (values == null) return Collections.emptyList();
        Map<String, String> map = new LinkedHashMap<>();
        for (String v : values) {
            if (v == null) continue;
            String key = v.trim().toLowerCase();
            if (!map.containsKey(key)) {
                map.put(key, v.trim());
            }
        }
        return new ArrayList<>(map.values());
    }

    private void validateNoOverlapBetweenIncludesAndExtras(List<String> includes, List<String> extras) {
        List<String> inc = Optional.ofNullable(includes).orElseGet(List::of).stream()
                .filter(Objects::nonNull).map(s -> s.trim().toLowerCase()).collect(Collectors.toList());
        List<String> ext = Optional.ofNullable(extras).orElseGet(List::of).stream()
                .filter(Objects::nonNull).map(s -> s.trim().toLowerCase()).collect(Collectors.toList());

        Set<String> intersection = inc.stream()
                .filter(ext::contains)
                .collect(Collectors.toSet());

        if (!intersection.isEmpty()) {
            throw new IllegalArgumentException("Một số tên xuất hiện cả trong includes và extras: " + intersection);
        }
    }

    public Page<Tour> getAllTours(
            List<Long> locationIds,
            List<String> extras,
            List<String> includes,
            String title,
            LocalDate fromDate,
            LocalDate toDate,
            Double priceMin,
            Double priceMax,
            int page,
            int size
    ) {
        List<Tour> allTours = tourRepository.findAll(Sort.by("date").descending());

        List<Tour> filtered = allTours.stream()
                .filter(tour -> {
                    if (title != null && !title.isEmpty()) {
                        if (!tour.getTitle().toLowerCase().contains(title.toLowerCase())) return false;
                    }
                    if (fromDate != null && tour.getDate().isBefore(fromDate)) return false;
                    if (toDate != null && tour.getDate().isAfter(toDate)) return false;
                    if (includes != null && !includes.isEmpty()) {
                        boolean match = tour.getIncludes().stream()
                                .anyMatch(i -> includes.stream().anyMatch(req -> i.equalsIgnoreCase(req)));
                        if (!match) return false;
                    }
                    if (extras != null && !extras.isEmpty()) {
                        boolean match = tour.getExtras().stream()
                                .anyMatch(e -> extras.stream().anyMatch(req -> e.equalsIgnoreCase(req)));
                        if (!match) return false;
                    }
                    if (locationIds != null && !locationIds.isEmpty()) {
                        boolean match = tour.getLocations().stream()
                                .anyMatch(loc -> locationIds.contains(loc.getId()));
                        if (!match) return false;
                    }
                    if (priceMin != null && tour.getPrice() < priceMin) return false;
                    if (priceMax != null && tour.getPrice() > priceMax) return false;

                    return true;
                })
                .collect(Collectors.toList());

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());
        List<Tour> paged = filtered.subList(start, end);

        return new PageImpl<>(paged, PageRequest.of(page, size), filtered.size());
    }

    public List<String> getAllIncludes() {
        return tourRepository.findAll().stream()
                .flatMap(t -> Optional.ofNullable(t.getIncludes()).orElseGet(List::of).stream())
                .map(s -> s == null ? null : s.trim())
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        this::distinctPreserveOriginal
                ));
    }

    public List<String> getAllExtras() {
        return tourRepository.findAll().stream()
                .flatMap(t -> Optional.ofNullable(t.getExtras()).orElseGet(List::of).stream())
                .map(s -> s == null ? null : s.trim())
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        this::distinctPreserveOriginal
                ));
    }

    public Optional<Tour> getTourById(Long id) {
        return tourRepository.findById(id);
    }

    public Tour createTour(TourDto dto) {
        validateNoOverlapBetweenIncludesAndExtras(dto.getIncludes(), dto.getExtras());

        List<Location> locations = locationRepository.findAllById(dto.getLocationIds());

        Tour tour = Tour.builder()
                .tourCode(dto.getTourCode())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .duration(dto.getDuration())
                .price(dto.getPrice())
                .slots(dto.getSlots())
                .date(dto.getDate())
                .image(dto.getImage())
                .includes(Optional.ofNullable(dto.getIncludes())
                        .map(list -> list.stream().filter(Objects::nonNull).map(String::trim).collect(Collectors.toList()))
                        .orElseGet(ArrayList::new))
                .extras(Optional.ofNullable(dto.getExtras())
                        .map(list -> list.stream().filter(Objects::nonNull).map(String::trim).collect(Collectors.toList()))
                        .orElseGet(ArrayList::new))
                .locations(locations)
                .build();

        return tourRepository.save(tour);
    }

    public Tour updateTour(Long id, TourDto dto) {
        validateNoOverlapBetweenIncludesAndExtras(dto.getIncludes(), dto.getExtras());

        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tour không tồn tại với ID: " + id));

        List<Location> locations = locationRepository.findAllById(dto.getLocationIds());
        tour.setTourCode(dto.getTourCode());
        tour.setTitle(dto.getTitle());
        tour.setDescription(dto.getDescription());
        tour.setDuration(dto.getDuration());
        tour.setPrice(dto.getPrice());
        tour.setSlots(dto.getSlots());
        tour.setDate(dto.getDate());
        tour.setImage(dto.getImage());
        tour.setLocations(locations);
        tour.setIncludes(Optional.ofNullable(dto.getIncludes())
                .map(list -> list.stream().filter(Objects::nonNull).map(String::trim).collect(Collectors.toList()))
                .orElseGet(ArrayList::new));
        tour.setExtras(Optional.ofNullable(dto.getExtras())
                .map(list -> list.stream().filter(Objects::nonNull).map(String::trim).collect(Collectors.toList()))
                .orElseGet(ArrayList::new));

        return tourRepository.save(tour);
    }

    @Transactional
    public void deleteTour(Long id) {
        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tour không tồn tại với ID: " + id));

        List<Booking> bookings = bookingRepository.findAndDelByTour(tour);

        for (Booking booking : bookings) {
            if (booking.getPaymentInfo() != null) {
                paymentInfoRepository.delete(booking.getPaymentInfo());
            }
            if (booking.getContactInfo() != null) {
                contactInfoRepository.delete(booking.getContactInfo());
            }
            bookingRepository.delete(booking);
        }

        tourRepository.delete(tour);
    }
}