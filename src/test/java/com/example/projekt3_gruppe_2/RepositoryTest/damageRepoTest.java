package com.example.projekt3_gruppe_2.RepositoryTest;

import com.example.projekt3_gruppe_2.Model.Damage;
import com.example.projekt3_gruppe_2.Model.damageReport;
import com.example.projekt3_gruppe_2.Model.rentalAgreement;
import com.example.projekt3_gruppe_2.Repository.damageRepo;
import com.example.projekt3_gruppe_2.Repository.damageReportRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class damageRepoTest {
    @Autowired
    damageRepo damageRepo;

    @Autowired
    damageReportRepo reportRepo;


    @Test
    void testGetAllDamages() {
        ArrayList<Damage> damage = damageRepo.getAllDamages();
        assertNotNull(damage);
        assertFalse(damage.isEmpty());
        System.out.println("Number of damages found" + damage.size());
    }
    @Test
    void testGetDamagesByReportId(){
      damageReport report = new damageReport();
      report.setDate(java.sql.Date.valueOf("2026-12-12"));
      report.setTotalPrice(5000);
      reportRepo.saveDamageReport(report);
      int reportId = reportRepo.getLastInstertedId();
        System.out.println("report id: " + reportId);

      Damage damage1 = new Damage(0,"ridse", 1500, reportId);
      Damage damage2 = new Damage(0,"kat", 3500, reportId);
      damageRepo.saveDamage(damage1);
      damageRepo.saveDamage(damage2);

      ArrayList<Damage>damages = damageRepo.getDamagesByReportId(reportId);

      assertNotNull(damages);
      assertEquals(2,damages.size());
    }

    @Test
    void updateDamageTest(){
        damageReport report = new damageReport();
        report.setDate(java.sql.Date.valueOf("2026-11-11"));
        report.setTotalPrice(3000);
        reportRepo.saveDamageReport(report);
        int reportId = reportRepo.getLastInstertedId();
        System.out.println("Report id:" + reportId);

        Damage damage1 = new Damage(0,"smadret dør", 3000, reportId);
        System.out.println("Skade: " + damage1.getDescription() + "damage Pris:" + damage1.getPrice());

        damageRepo.updateDamage(damage1);
        damage1.setPrice(2000);
        System.out.println("ny pris:" + damage1.getPrice());

        assertNotEquals(3000, damage1.getPrice());
    }

    @Test
    void deleteDamagesbyReportId(){
        damageReport report = new damageReport();
        report.setDate(java.sql.Date.valueOf("2026-10-10"));
        report.setTotalPrice(7000);
        reportRepo.saveDamageReport(report);
        int reportId = reportRepo.getLastInstertedId();
        System.out.println("report id: " + reportId);

        Damage damage1 = new Damage(0,"ridse", 4500, reportId);
        Damage damage2 = new Damage(0,"klat", 2500, reportId);
        damageRepo.saveDamage(damage1);
        damageRepo.saveDamage(damage2);

        ArrayList<Damage>damages = damageRepo.getDamagesByReportId(reportId);
        damageRepo.deleteDamagesByReportId(reportId);

        assertNotNull(damages);
        assertEquals(2,damages.size());
    }


}
