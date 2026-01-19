package main.java.bikeshop.controller;

import main.java.bikeshop.model.Bicycle;
import main.java.bikeshop.service.BicycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bicycles")
@CrossOrigin(origins = "http://localhost:3000")
public class BicycleController {

    private final BicycleService bicycleService;

    @Autowired
    public BicycleController(BicycleService bicycleService) {
        this.bicycleService = bicycleService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Bicycle> createBicycle(@RequestBody Bicycle bicycle) {
        Bicycle createdBicycle = bicycleService.createBicycle(bicycle);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBicycle);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Bicycle>> createBicycles(@RequestBody List<Bicycle> bicycles) {
        bicycles.forEach(bicycleService::createBicycle);
        return ResponseEntity.status(HttpStatus.CREATED).body(bicycleService.getAllBicycles());
    }

    // READ
    @GetMapping
    public ResponseEntity<List<Bicycle>> getAllBicycles() {
        List<Bicycle> bicycles = bicycleService.getAllBicycles();
        return ResponseEntity.ok(bicycles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bicycle> getBicycleById(@PathVariable Integer id) {
        Optional<Bicycle> bicycle = bicycleService.getBicycleById(id);
        return bicycle.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/manufacturer/{manufacturer}")
    public ResponseEntity<List<Bicycle>> getBicyclesByManufacturer(@PathVariable String manufacturer) {
        List<Bicycle> bicycles = bicycleService.getBicyclesByManufacturer(manufacturer);
        return ResponseEntity.ok(bicycles);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Bicycle>> getBicyclesByType(@PathVariable String type) {
        List<Bicycle> bicycles = bicycleService.getBicyclesByType(type);
        return ResponseEntity.ok(bicycles);
    }

    @GetMapping("/instock")
    public ResponseEntity<List<Bicycle>> getBicyclesInStock() {
        List<Bicycle> bicycles = bicycleService.getBicyclesInStock();
        return ResponseEntity.ok(bicycles);
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> getBicycleCount() {
        int count = bicycleService.getBicycleCount();
        return ResponseEntity.ok(count);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Bicycle> updateBicycle(@PathVariable Integer id, @RequestBody Bicycle bicycle) {
        Bicycle updatedBicycle = bicycleService.updateBicycle(id, bicycle);
        return ResponseEntity.ok(updatedBicycle);
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStockStatus(@PathVariable Integer id, @RequestParam Boolean inStock) {
        boolean updated = bicycleService.updateStockStatus(id, inStock);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<Void> updatePrice(@PathVariable Integer id, @RequestParam BigDecimal price) {
        boolean updated = bicycleService.updatePrice(id, price);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBicycle(@PathVariable Integer id) {
        boolean deleted = bicycleService.deleteBicycle(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllBicycles() {
        bicycleService.deleteAllBicycles();
        return ResponseEntity.noContent().build();
    }
}
