package main.java.bikeshop.service;

import main.java.bikeshop.repository.BicycleRepository;
import main.java.bikeshop.model.Bicycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class BicycleService {

    private final BicycleRepository bicycleRepository;

    @Autowired
    public BicycleService(BicycleRepository bicycleRepository) {
        this.bicycleRepository = bicycleRepository;
    }

    // CREATE
    public Bicycle createBicycle(Bicycle bicycle) {
        return bicycleRepository.save(bicycle);
    }

    // READ
    public List<Bicycle> getAllBicycles() {
        return bicycleRepository.findAll();
    }

    public Optional<Bicycle> getBicycleById(Integer id) {
        return bicycleRepository.findById(id);
    }

    public List<Bicycle> getBicyclesByManufacturer(String manufacturer) {
        return bicycleRepository.findByManufacturer(manufacturer);
    }

    public List<Bicycle> getBicyclesByType(String type) {
        return bicycleRepository.findByType(type);
    }

    public List<Bicycle> getBicyclesInStock() {
        return bicycleRepository.findInStock();
    }

    // UPDATE
    public Bicycle updateBicycle(Integer id, Bicycle bicycle) {
        bicycle.setId(id);
        return bicycleRepository.save(bicycle);
    }

    public boolean updateStockStatus(Integer id, Boolean inStock) {
        return bicycleRepository.updateStockStatus(id, inStock) > 0;
    }

    public boolean updatePrice(Integer id, BigDecimal price) {
        return bicycleRepository.updatePrice(id, price) > 0;
    }

    // DELETE
    public boolean deleteBicycle(Integer id) {
        return bicycleRepository.deleteById(id) > 0;
    }

    public void deleteAllBicycles() {
        bicycleRepository.deleteAll();
    }

    // UTILITY
    public int getBicycleCount() {
        return bicycleRepository.count();
    }
}