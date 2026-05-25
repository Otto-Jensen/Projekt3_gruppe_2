package com.example.projekt3_gruppe_2.RepositoryTest;

import com.example.projekt3_gruppe_2.Model.Car;
import com.example.projekt3_gruppe_2.Model.Status;
import com.example.projekt3_gruppe_2.Model.damageReport;
import com.example.projekt3_gruppe_2.Repository.carRepo;
import com.example.projekt3_gruppe_2.Repository.damageReportRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
    @SpringBootTest
    @Transactional
    public class damageReportRepoTest {

        @Autowired
        damageReportRepo damageReportRepo;

        @Autowired
        carRepo carRepo;

        @Test
        void testGetAllReports() {
            ArrayList<damageReport> dmgReport = damageReportRepo.getAllReports();
            assertNotNull(dmgReport);
            assertFalse(dmgReport.isEmpty());
            System.out.println("Number of dmgReports found" + dmgReport.size());
        }

        @Test
        void testGetReportById() {
            damageReport dmgReport = damageReportRepo.getDamageReportbyId(1);
            assertNotNull(dmgReport);
            assertEquals(5000, dmgReport.getTotalPrice());
            System.out.println("TotalPrice" + dmgReport.getTotalPrice());
        }

        @Test
        void testSaveDamageReport() {
            damageReport dmgReport = new damageReport();
            dmgReport.setDate(Date.valueOf("2026-12-12"));
            dmgReport.setTotalPrice(6000);

            damageReportRepo.saveDamageReport(dmgReport);
            int id = damageReportRepo.getLastInstertedId();
            damageReport dmgReport2 = damageReportRepo.getDamageReportbyId(id);
            System.out.println("dmgReport" + dmgReport2.getDate() + " " + dmgReport2.getTotalPrice());
        }

        @Test
        void testDeleteDamageReport(){
            damageReport report = new damageReport();
            report.setDate(java.sql.Date.valueOf("2026-01-01"));
            report.setTotalPrice(2000);
            damageReportRepo.saveDamageReport(report);

            int id = damageReportRepo.getLastInstertedId();
            System.out.println("id er: " + id);

            damageReportRepo.deleteDamageReport(id);

            damageReport deleted = damageReportRepo.getDamageReportbyId(id);
            assertNull(deleted);
        }

        @Test
        void testUpdateTotalPrice(){
          damageReport report = new damageReport();
          report.setTotalPrice(2000);
            report.setDate(java.sql.Date.valueOf("2026-01-01"));
            damageReportRepo.saveDamageReport(report);

            int id = damageReportRepo.getLastInstertedId();
            System.out.println("id er: " + id + "price er: "+report.getTotalPrice());

            damageReportRepo.updateTotalPrice(id,1000);

            damageReport newPrice = damageReportRepo.getDamageReportbyId(id);
            assertEquals(1000, newPrice.getTotalPrice());
        }

    }