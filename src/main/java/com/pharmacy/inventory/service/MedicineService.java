package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dto.InventorySummary;
import com.pharmacy.inventory.model.Medicine;
import com.pharmacy.inventory.repository.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    private static final int EXPIRY_ALERT_DAYS = 30;

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    public Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    public List<Medicine> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return medicineRepository.search(query.trim());
    }

    public Medicine create(Medicine medicine) {
        medicine.setId(null);
        return medicineRepository.save(medicine);
    }

    public Medicine update(Long id, Medicine incoming) {
        Medicine existing = findById(id);
        existing.setName(incoming.getName());
        existing.setManufacturer(incoming.getManufacturer());
        existing.setCategory(incoming.getCategory());
        existing.setBatchNumber(incoming.getBatchNumber());
        existing.setQuantity(incoming.getQuantity());
        existing.setUnitPrice(incoming.getUnitPrice());
        existing.setExpiryDate(incoming.getExpiryDate());
        existing.setReorderLevel(incoming.getReorderLevel());
        return medicineRepository.save(existing);
    }

    public void delete(Long id) {
        if (!medicineRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found");
        }
        medicineRepository.deleteById(id);
    }

    public InventorySummary summary() {
        List<Medicine> medicines = medicineRepository.findAll();
        LocalDate cutoff = LocalDate.now().plusDays(EXPIRY_ALERT_DAYS);

        long totalUnits = medicines.stream().mapToLong(Medicine::getQuantity).sum();
        long lowStock = medicines.stream()
                .filter(m -> m.getQuantity() <= m.getReorderLevel())
                .count();
        long expiringSoon = medicines.stream()
                .filter(m -> !m.getExpiryDate().isAfter(cutoff))
                .count();
        BigDecimal value = medicines.stream()
                .map(m -> m.getUnitPrice().multiply(BigDecimal.valueOf(m.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InventorySummary(medicines.size(), totalUnits, value, lowStock, expiringSoon);
    }
}
