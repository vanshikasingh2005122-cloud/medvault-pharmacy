package com.pharmacy.inventory.config;

import com.pharmacy.inventory.model.Medicine;
import com.pharmacy.inventory.repository.MedicineRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final MedicineRepository medicineRepository;

    public DataSeeder(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Override
    public void run(String... args) {
        if (medicineRepository.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        medicineRepository.saveAll(List.of(
                new Medicine("Paracetamol 500mg", "GSK", "Analgesic", "PCM-24011",
                        180, new BigDecimal("12.50"), today.plusMonths(14), 40),
                new Medicine("Amoxicillin 250mg", "Sun Pharma", "Antibiotic", "AMX-11802",
                        22, new BigDecimal("48.00"), today.plusMonths(8), 30),
                new Medicine("Cetirizine 10mg", "Cipla", "Antihistamine", "CTZ-33019",
                        95, new BigDecimal("8.75"), today.plusDays(18), 25),
                new Medicine("Metformin 500mg", "Dr. Reddy's", "Antidiabetic", "MET-55201",
                        140, new BigDecimal("18.20"), today.plusMonths(11), 35),
                new Medicine("Ibuprofen 400mg", "Abbott", "NSAID", "IBU-77410",
                        12, new BigDecimal("22.00"), today.plusDays(9), 20),
                new Medicine("Omeprazole 20mg", "Torrent", "Antacid", "OMP-90144",
                        60, new BigDecimal("31.50"), today.plusMonths(6), 20),
                new Medicine("Azithromycin 500mg", "Alkem", "Antibiotic", "AZI-22087",
                        8, new BigDecimal("95.00"), today.plusDays(25), 15),
                new Medicine("Vitamin D3 60K", "Mankind", "Supplement", "VIT-44012",
                        75, new BigDecimal("42.00"), today.plusMonths(16), 20),
                new Medicine("Amlodipine 5mg", "Lupin", "Antihypertensive", "AML-66308",
                        110, new BigDecimal("15.80"), today.plusMonths(9), 25),
                new Medicine("Cough Syrup 100ml", "Himalaya", "Respiratory", "CSY-15033",
                        18, new BigDecimal("78.00"), today.plusDays(12), 20)
        ));
    }
}
