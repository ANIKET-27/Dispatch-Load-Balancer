package com.example.dispatch_system.vehicle_service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class VehicleLocationRepository {

    private static final String VEHICLE_GEO_KEY = "vehicles:location";
    private final RedisTemplate<String, String> redisTemplate;

    public void updateVehicleLocation(String vehicleId, double longitude, double latitude) {
        redisTemplate.opsForGeo().add(VEHICLE_GEO_KEY, new Point(longitude, latitude), vehicleId);
    }

    public List<String> findVehiclesWithinRadius(double longitude, double latitude, double radiusKm) {
        Circle searchArea = new Circle(new Point(longitude, latitude), new Distance(radiusKm, Metrics.KILOMETERS));
        var results = redisTemplate.opsForGeo().radius(VEHICLE_GEO_KEY, searchArea);
        if (results == null) {
            return List.of();
        }
        return results.getContent().stream()
                .map(result -> result.getContent().getName())
                .collect(Collectors.toList());
    }
}
