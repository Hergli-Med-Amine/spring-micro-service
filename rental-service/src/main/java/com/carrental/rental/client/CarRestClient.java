package com.carrental.rental.client;

import com.carrental.rental.model.Car;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/** Communication synchrone (REST via OpenFeign + Eureka) avec car-service. */
@FeignClient(name = "CAR-SERVICE")
public interface CarRestClient {

    @GetMapping("/api/cars/{id}")
    Car getCar(@PathVariable("id") Long id);

    @PutMapping("/api/cars/{id}/reserve")
    Car reserve(@PathVariable("id") Long id);

    @PutMapping("/api/cars/{id}/release")
    Car release(@PathVariable("id") Long id, @RequestBody Map<String, Integer> body);

    default Car release(Long id, int mileage) {
        return release(id, Map.of("mileage", mileage));
    }
}
