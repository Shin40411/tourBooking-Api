package com.example.tourbook.config;

import com.example.tourbook.entity.*;
import com.example.tourbook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final TourRepository tourRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (userRepository.count() == 0 && tourRepository.count() == 0 && locationRepository.count() == 0) {
            seedUsers();
            seedTours();
            System.out.println("Seed dữ liệu thành công!");
        } else {
            System.out.println("Bỏ qua seeding.");
        }
    }

    private void seedUsers() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@example.com");
        admin.setRole(Role.ROLE_ADMIN);
        userRepository.save(admin);

        User user = new User();
        user.setUsername("user1");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setEmail("user1@example.com");
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);
    }

    private void seedTours() {
        Location dalat = new Location(null, "Đà Lạt");
        Location vungtau = new Location(null, "Vũng Tàu");
        Location hanoi = new Location(null, "Hà Nội");
        Location danang = new Location(null, "Đà Nẵng");
        locationRepository.saveAll(List.of(dalat, vungtau, hanoi, danang));

        Tour tour1 = createTour1(dalat, vungtau);
        Tour tour2 = createTour2(hanoi);
        Tour tour3 = createTour3(danang);

        tourRepository.saveAll(List.of(tour1, tour2, tour3));
    }

    private Tour createTour1(Location dalat, Location vungtau) {
        Tour tour = new Tour();
        tour.setTourCode("20251025-DALAT-VUNGTAU");
        tour.setTitle("Tour Đà Lạt - Vũng Tàu");
        tour.setDuration("3 ngày 2 đêm");
        tour.setPrice(2990000.0);
        tour.setDescription("Hành trình khám phá Đà Lạt mộng mơ và Vũng Tàu xinh đẹp.");
        tour.setSlots(10);
        tour.setDate(LocalDate.of(2025, 10, 25));
        tour.setImage("/assets/images/travel/dalat.jpg");
        tour.setIncludes(List.of(
                "Khách sạn 3 sao",
                "Ăn uống theo chương trình",
                "Hướng dẫn viên du lịch",
                "Vé tham quan các điểm đến"
        ));
        tour.setExtras(List.of("Xe đưa đón tận nơi"));
        tour.setLocations(List.of(dalat, vungtau));
        return tour;
    }

    private Tour createTour2(Location hanoi) {
        Tour tour = new Tour();
        tour.setTourCode("20251110-HANOI");
        tour.setTitle("Tour Hà Nội Cổ Kính");
        tour.setDuration("3 ngày 2 đêm");
        tour.setPrice(3500000.0);
        tour.setDescription("Khám phá những điểm đến nổi tiếng và văn hóa đặc trưng của Hà Nội.");
        tour.setSlots(15);
        tour.setDate(LocalDate.of(2025, 11, 10));
        tour.setImage("/assets/images/travel/hanoi.jpg");
        tour.setIncludes(List.of(
                "Khách sạn 4 sao",
                "Ăn uống đầy đủ",
                "Hướng dẫn viên chuyên nghiệp"
        ));
        tour.setExtras(List.of("Vé máy bay khứ hồi"));
        tour.setLocations(List.of(hanoi));
        return tour;
    }

    private Tour createTour3(Location danang) {
        Tour tour = new Tour();
        tour.setTourCode("2025125-DANANG");
        tour.setTitle("Tour Đà Nẵng - Biển Mỹ Khê");
        tour.setDuration("4 ngày 3 đêm");
        tour.setPrice(4200000.0);
        tour.setDescription("Tham quan Bà Nà Hills, biển Mỹ Khê và nhiều danh lam thắng cảnh khác.");
        tour.setSlots(20);
        tour.setDate(LocalDate.of(2025, 12, 5));
        tour.setImage("/assets/images/travel/danang.jpg");
        tour.setIncludes(List.of(
                "Khách sạn 4 sao view biển",
                "Ăn uống theo chương trình",
                "Xe đưa đón sân bay",
                "Vé vào cổng Bà Nà Hills"
        ));
        tour.setExtras(List.of("Chụp ảnh lưu niệm miễn phí"));
        tour.setLocations(List.of(danang));
        return tour;
    }
}