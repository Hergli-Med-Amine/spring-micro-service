package com.carrental.rental.service;

import com.carrental.rental.client.CarRestClient;
import com.carrental.rental.client.CustomerRestClient;
import com.carrental.rental.dto.RentalRequestDTO;
import com.carrental.rental.dto.RentalResponseDTO;
import com.carrental.rental.entity.Rental;
import com.carrental.rental.entity.RentalStatus;
import com.carrental.rental.exception.BusinessException;
import com.carrental.rental.exception.ResourceNotFoundException;
import com.carrental.rental.mapper.RentalMapper;
import com.carrental.rental.model.Car;
import com.carrental.rental.model.Customer;
import com.carrental.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {

    /** Un client ne peut avoir qu'une seule location en cours. */
    static final int MAX_ONGOING_RENTALS_PER_CUSTOMER = 1;

    private final RentalRepository rentalRepository;
    private final CarRestClient carRestClient;
    private final CustomerRestClient customerRestClient;
    private final RentalMapper rentalMapper;
    private final PricingService pricingService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponseDTO> findAll() {
        return rentalRepository.findAll().stream().map(this::enrich).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RentalResponseDTO findById(Long id) {
        return enrich(getRental(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponseDTO> findByCustomer(Long customerId) {
        Customer customer = customerRestClient.getCustomer(customerId); // 404 si inconnu
        return rentalRepository.findByCustomerIdOrderByStartDateDesc(customerId).stream()
                .map(r -> rentalMapper.toDto(r, safeGetCar(r.getCarId()), customer))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponseDTO> findByCar(Long carId) {
        Car car = carRestClient.getCar(carId); // 404 si inconnu
        return rentalRepository.findByCarIdOrderByStartDateDesc(carId).stream()
                .map(r -> rentalMapper.toDto(r, car, safeGetCustomer(r.getCustomerId())))
                .toList();
    }

    /**
     * Communication synchrone entre micro-services :
     * 1. GET customer-service /api/customers/{id}  -> le client est-il éligible (âge, permis, liste noire) ?
     * 2. PUT car-service      /api/cars/{id}/reserve -> le véhicule passe à RENTED (409 s'il n'est pas disponible)
     * 3. Enregistrement local du contrat avec le prix journalier et le kilométrage de départ.
     */
    @Override
    public RentalResponseDTO rent(RentalRequestDTO request) {
        Customer customer = customerRestClient.getCustomer(request.customerId());
        if (customer.blacklisted()) {
            throw new BusinessException("Le client " + customer.fullName() + " est sur liste noire");
        }
        if (!customer.eligibleToRent()) {
            throw new BusinessException("Le client " + customer.fullName()
                    + " n'est pas éligible (âge : " + customer.age()
                    + " ans, permis depuis " + customer.licenseYears() + " an(s))");
        }
        if (rentalRepository.countByCustomerIdAndStatus(customer.id(), RentalStatus.ONGOING)
                >= MAX_ONGOING_RENTALS_PER_CUSTOMER) {
            throw new BusinessException("Le client a déjà une location en cours");
        }

        Car car = carRestClient.reserve(request.carId());

        LocalDate start = LocalDate.now(clock);
        LocalDate plannedEnd = start.plusDays(request.days());
        Rental rental = Rental.builder()
                .carId(car.id())
                .customerId(customer.id())
                .startDate(start)
                .plannedEndDate(plannedEnd)
                .dailyPrice(car.dailyPrice())
                .startMileage(car.mileage())
                .estimatedPrice(pricingService.estimate(car.dailyPrice(), start, plannedEnd))
                .status(RentalStatus.ONGOING)
                .build();
        try {
            rental = rentalRepository.saveAndFlush(rental);
        } catch (RuntimeException e) {
            // compensation : on libère le véhicule si l'enregistrement local échoue
            log.error("Échec d'enregistrement de la location, libération du véhicule {}", car.id(), e);
            carRestClient.release(car.id(), car.mileage());
            throw e;
        }
        return rentalMapper.toDto(rental, car, customer);
    }

    /**
     * Retour du véhicule : car-service met à jour le kilométrage et repasse le véhicule
     * à AVAILABLE, puis le prix final (avec pénalités de retard) est calculé.
     */
    @Override
    public RentalResponseDTO returnCar(Long rentalId, int mileage) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() == RentalStatus.COMPLETED) {
            throw new BusinessException("Cette location est déjà clôturée");
        }
        if (mileage < rental.getStartMileage()) {
            throw new BusinessException("Kilométrage de retour (" + mileage
                    + ") inférieur au kilométrage de départ (" + rental.getStartMileage() + ")");
        }
        Car car = carRestClient.release(rental.getCarId(), mileage);

        LocalDate today = LocalDate.now(clock);
        rental.setReturnDate(today);
        rental.setEndMileage(mileage);
        rental.setFinalPrice(pricingService.finalPrice(
                rental.getDailyPrice(), rental.getStartDate(), rental.getPlannedEndDate(), today));
        rental.setStatus(RentalStatus.COMPLETED);
        return rentalMapper.toDto(rental, car, safeGetCustomer(rental.getCustomerId()));
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable : " + id));
    }

    private RentalResponseDTO enrich(Rental r) {
        return rentalMapper.toDto(r, safeGetCar(r.getCarId()), safeGetCustomer(r.getCustomerId()));
    }

    /** En lecture, un service distant indisponible ne doit pas empêcher d'afficher la location. */
    private Car safeGetCar(Long id) {
        try {
            return carRestClient.getCar(id);
        } catch (Exception e) {
            log.warn("car-service indisponible pour le véhicule {} : {}", id, e.getMessage());
            return null;
        }
    }

    private Customer safeGetCustomer(Long id) {
        try {
            return customerRestClient.getCustomer(id);
        } catch (Exception e) {
            log.warn("customer-service indisponible pour le client {} : {}", id, e.getMessage());
            return null;
        }
    }
}
