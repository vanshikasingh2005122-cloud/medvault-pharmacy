package com.pharmacy.inventory.controller;

import com.pharmacy.inventory.dto.InventorySummary;
import com.pharmacy.inventory.model.Medicine;
import com.pharmacy.inventory.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping
    public List<Medicine> getAll(@RequestParam(required = false) String q) {
        return medicineService.search(q);
    }

    @GetMapping("/summary")
    public InventorySummary summary() {
        return medicineService.summary();
    }

    @GetMapping("/{id:\\d+}")
    public Medicine getById(@PathVariable Long id) {
        return medicineService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Medicine create(@Valid @RequestBody Medicine medicine) {
        return medicineService.create(medicine);
    }

    @PutMapping("/{id:\\d+}")
    public Medicine update(@PathVariable Long id, @Valid @RequestBody Medicine medicine) {
        return medicineService.update(id, medicine);
    }

    @DeleteMapping("/{id:\\d+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        medicineService.delete(id);
    }
}
