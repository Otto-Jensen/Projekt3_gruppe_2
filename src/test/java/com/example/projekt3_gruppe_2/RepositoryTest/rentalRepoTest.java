package com.example.projekt3_gruppe_2.RepositoryTest;

import com.example.projekt3_gruppe_2.Model.Costumer;
import com.example.projekt3_gruppe_2.Model.Location;
import com.example.projekt3_gruppe_2.Model.damageReport;
import com.example.projekt3_gruppe_2.Model.rentalAgreement;
import com.example.projekt3_gruppe_2.Repository.costumerRepo;
import com.example.projekt3_gruppe_2.Repository.damageReportRepo;
import com.example.projekt3_gruppe_2.Repository.rentalAgreementRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class rentalRepoTest {

@Autowired
rentalAgreementRepo rentalRepo;

@Autowired
costumerRepo costumerRepo;

    @Test
    void testGetAllRentals() {
        ArrayList<rentalAgreement> rentals = rentalRepo.getAllRentals();
        assertNotNull(rentals);
        assertFalse(rentals.isEmpty());
        System.out.println("Number of dmgReports found" + rentals.size());
    }


    @Test
    void testGetRentalById(){
        rentalAgreement rental = rentalRepo.getRentalbyId(1);
        assertNotNull(rental);
        assertEquals(2099,rental.getPrice());
    }

    @Test
    void testDeleteRental(){
        Costumer costumer = new Costumer();
        costumer.setEmail("lars@gmail");
        costumer.setName("lars");
        costumer.setPhoneNumber(60121212);
        costumerRepo.saveCostumer(costumer);
            System.out.println("Navn: " + costumer.getName());

        int costumerId = costumerRepo.getLastInstertedId();
            System.out.println("Navn: " + costumer.getName() + "Id: " + costumerId);

        rentalAgreement rental = new rentalAgreement();
        rental.setStartDato(java.sql.Date.valueOf("2026-12-12"));
        rental.setEndDate(java.sql.Date.valueOf("2027-02-02"));
        rental.setPrice(3000);
        rental.setLocation(Location.ADRESS1);
        rental.setCostumerId(costumerId);

        rentalRepo.saveRental(rental);

        int rentalId = rentalRepo.getLastInstertedId();
            System.out.println("rental id er: " + rentalId + "rental price: " + rental.getPrice());

        rentalRepo.deleteRental(rentalId);
        costumerRepo.deleteCostumer(costumerId);
        rentalAgreement deleted = rentalRepo.getRentalbyId(rentalId);
        assertNull(deleted);
    }
}
