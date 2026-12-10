package com.university.houserental.config;

import com.university.houserental.entity.Amenity;
import com.university.houserental.repository.AmenityRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.annotation.Order;
import java.util.List;

@Component
@Order(10)
public class AmenityBootstrap implements ApplicationRunner {
    private final AmenityRepository amenities;
    public AmenityBootstrap(AmenityRepository amenities) { this.amenities = amenities; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String name : List.of("Điều hòa", "Chỗ đỗ xe", "Wi-Fi", "Máy giặt", "Nội thất")) {
            if (!amenities.existsByName(name)) amenities.save(new Amenity(name));
        }
    }
}
