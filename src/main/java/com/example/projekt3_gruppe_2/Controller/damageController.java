package com.example.projekt3_gruppe_2.Controller;

import com.example.projekt3_gruppe_2.Model.Car;
import com.example.projekt3_gruppe_2.Model.Damage;
import com.example.projekt3_gruppe_2.Model.Status;
import com.example.projekt3_gruppe_2.Model.damageReport;
import com.example.projekt3_gruppe_2.Repository.carRepo;
import com.example.projekt3_gruppe_2.Repository.damageRepo;
import com.example.projekt3_gruppe_2.Repository.damageReportRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class damageController {

    @Autowired
    damageRepo damageRepo;

    @Autowired
    carRepo carRepo;

    @Autowired
    damageReportRepo damageReportRepo;

    @GetMapping("/damageReport/{id}")
    public String showDamagePage(@PathVariable int id, Model model) {
        Car car = carRepo.getCarbyId(id);
        model.addAttribute("car", car);
        return "damageReport";
    }

    @PostMapping("/damageReport/{id}")
    public String saveDamage(@PathVariable int id,
                             @RequestParam String description,
                             @RequestParam int price) {

        damageReport report = new damageReport();
        report.setDate(new java.util.Date());
        report.setTotalPrice(price);

        damageReportRepo.saveDamageReport(report);

        int damageReportId = damageReportRepo.getLastInstertedId();

        Damage damage = new Damage();
        damage.setDescription(description);
        damage.setPrice(price);
        damage.setDamageReportId(damageReportId);

        damageRepo.saveDamage(damage);

        Car car = carRepo.getCarbyId(id);
        car.setDamageReportId(damageReportId);
        car.setStatus(Status.UNDER_REPAIR);

        carRepo.editCar(car);

        return "redirect:/car/" + id;
    }
}