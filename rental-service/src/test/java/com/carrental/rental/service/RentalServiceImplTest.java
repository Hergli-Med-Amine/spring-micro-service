package com.carrental.rental.service;

import com.carrental.rental.client.CarRestClient;
import com.carrental.rental.client.CustomerRestClient;
import com.carrental.rental.dto.RentalRequestDTO;
import com.carrental.rental.dto.RentalResponseDTO;
import com.carrental.rental.entity.Rental;
import com.carrental.rental.entity.RentalStatus;
import com.carrental.rental.exception.BusinessException;
import com.carrental.rental.mapper.RentalMapper;
import com.carrental.rental.model.Car;
import com.carrental.rental.model.Customer;
import com.carrental.rental.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock RentalRepository rentalRepository;
    @Mock CarRestClient carRestClient;
    @Mock CustomerRestClient customerRestClient;

    final LocalDate today = LocalDate.of(2026, 12, 10);
    final Clock clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    RentalServiceImpl service;

    final Customer eligible = new Customer(1L, "Amine Ben Salah", "a@x.com", 31, 12, false, true);
    final Car polo = new Car(7L, "215 TU 4521", "Volkswagen Polo (2022)", 38500,
            new BigDecimal("90.00"), "RENTED", false);

    @BeforeEach
    void setUp() {
        service = new RentalServiceImpl(rentalRepository, carRestClient, customerRestClient,
                new RentalMapper(clock), new PricingService(new BigDecimal("0.20")), clock);
    }

    @Test
    void rent_reservesCarAndCreatesContract() {
        when(customerRestClient.getCustomer(1L)).thenReturn(eligible);
        when(carRestClient.reserve(7L)).thenReturn(polo);
        when(rentalRepository.saveAndFlush(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(3L);
            return r;
        });

        RentalResponseDTO dto = service.rent(new RentalRequestDTO(7L, 1L, 3));

        assertThat(dto.id()).isEqualTo(3L);
        assertThat(dto.carLabel()).isEqualTo("Volkswagen Polo (2022)");
        assertThat(dto.customerName()).isEqualTo("Amine Ben Salah");
        assertThat(dto.plannedEndDate()).isEqualTo(today.plusDays(3));
        assertThat(dto.estimatedPrice()).isEqualByComparingTo("270.00");
        assertThat(dto.status()).isEqualTo(RentalStatus.ONGOING);
        verify(carRestClient).reserve(7L);
    }

    @Test
    void rent_refusedForIneligibleCustomer() {
        when(customerRestClient.getCustomer(2L))
                .thenReturn(new Customer(2L, "Youssef Gharbi", "y@x.com", 22, 0, false, false));

        assertThatThrownBy(() -> service.rent(new RentalRequestDTO(7L, 2L, 3)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("éligible");
        verifyNoInteractions(carRestClient);
    }

    @Test
    void rent_refusedWhenCustomerAlreadyHasOngoingRental() {
        when(customerRestClient.getCustomer(1L)).thenReturn(eligible);
        when(rentalRepository.countByCustomerIdAndStatus(1L, RentalStatus.ONGOING)).thenReturn(1L);

        assertThatThrownBy(() -> service.rent(new RentalRequestDTO(7L, 1L, 3)))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(carRestClient);
    }

    @Test
    void returnCar_late_appliesPenaltyAndReleasesCar() {
        Rental rental = Rental.builder().id(3L).carId(7L).customerId(1L)
                .startDate(today.minusDays(5)).plannedEndDate(today.minusDays(2)) // 3 jours prévus, 2 de retard
                .dailyPrice(new BigDecimal("90.00")).startMileage(38500)
                .estimatedPrice(new BigDecimal("270.00")).status(RentalStatus.ONGOING).build();
        when(rentalRepository.findById(3L)).thenReturn(Optional.of(rental));
        when(carRestClient.release(7L, 39100)).thenReturn(polo);
        when(customerRestClient.getCustomer(1L)).thenReturn(eligible);

        RentalResponseDTO dto = service.returnCar(3L, 39100);

        assertThat(dto.status()).isEqualTo(RentalStatus.COMPLETED);
        assertThat(dto.distanceKm()).isEqualTo(600);
        assertThat(dto.late()).isTrue();
        assertThat(dto.finalPrice()).isEqualByComparingTo("486.00");
    }

    @Test
    void returnCar_refusesLowerMileage() {
        Rental rental = Rental.builder().id(3L).carId(7L).customerId(1L)
                .startDate(today).plannedEndDate(today.plusDays(1)).dailyPrice(BigDecimal.TEN)
                .startMileage(38500).estimatedPrice(BigDecimal.TEN).status(RentalStatus.ONGOING).build();
        when(rentalRepository.findById(3L)).thenReturn(Optional.of(rental));

        assertThatThrownBy(() -> service.returnCar(3L, 1000)).isInstanceOf(BusinessException.class);
        verifyNoInteractions(carRestClient);
    }
}
