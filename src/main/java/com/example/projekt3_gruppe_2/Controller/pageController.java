package com.example.projekt3_gruppe_2.Controller;

import com.example.projekt3_gruppe_2.Model.*;
import com.example.projekt3_gruppe_2.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@Controller
public class pageController {

    @Autowired
    carRepo carRepo;

    @Autowired
    costumerRepo costumerRepo;

    @Autowired
    rentalAgreementRepo rentalRepo;

    @Autowired
    damageReportRepo damageReportRepo;

    @Autowired
    damageRepo damageRepo;

//startsiden som faktisk bare er availableCarsDash
    @GetMapping("/")
    public String availableCars(Model model) {
        ArrayList<Car> availCars = new ArrayList<>();

        for(Car car: carRepo.getAllCars()){
            if(car.getStatus()==Status.AVAILABLE){
                availCars.add(car);
            }
        }
        model.addAttribute("carList", availCars);
        return "availableCarsDash";
    }

    @GetMapping("/unavailableCarsDash")
    public String unavailableCars(Model model) {
        ArrayList<Car>rentedCars= new ArrayList<>();
        ArrayList<Car>underRepairCars= new ArrayList<>();
        for(Car car: carRepo.getAllCars()){
            if(car.getStatus()==Status.RENTED){
                rentedCars.add(car);
            }else if(car.getStatus()==Status.UNDER_REPAIR){
                underRepairCars.add(car);
            }
        }
        model.addAttribute("rentedCarList", rentedCars);
        model.addAttribute("repairCarList",underRepairCars);

        return "unavailableCarsDash";
    }

    @GetMapping("/car/{id}")
    public String showCar(@PathVariable int id, Model model){

        Car car = carRepo.getCarbyId(id);
        model.addAttribute("car", car);

        if(car.getRentalAgreementId()!=null){
            rentalAgreement rental = rentalRepo.getRentalbyId(car.getRentalAgreementId());
            model.addAttribute("rental", rental);

            if(rental.getCostumerId()!=null){
                Costumer costumer = costumerRepo.getCostumerbyId(rental.getCostumerId());
                model.addAttribute("costumer", costumer);
            }
        }

        if(car.getDamageReportId()!=null){
            damageReport dmgReport = damageReportRepo.getDamageReportbyId(car.getDamageReportId());
            model.addAttribute("damageReport",dmgReport);

            ArrayList<Damage>damages = damageRepo.getDamagesByReportId(car.getDamageReportId());
            model.addAttribute("damages",damages);
        }

        return "showCar";
    }
//Opdater bilstatus metode
    @PostMapping("/car/status/{id}")
    public String updateStatus(@PathVariable int id, @RequestParam String status){
        Car car = carRepo.getCarbyId(id);
        car.setStatus(Status.valueOf(status));

        if(Status.valueOf(status)==Status.AVAILABLE){
            if(car.getRentalAgreementId()!=null){
                int rentalId = car.getRentalAgreementId();
                rentalAgreement rental = rentalRepo.getRentalbyId(rentalId);

                if(rental.getCostumerId()!=null){
                    costumerRepo.deleteCostumer(rental.getCostumerId());
                }
                rentalRepo.deleteRental(rentalId);
                car.setRentalAgreementId(null);
            }
            if(car.getDamageReportId()!=null){
                damageRepo.deleteDamagesByReportId(car.getDamageReportId());
                damageReportRepo.deleteDamageReport(car.getDamageReportId());
                car.setDamageReportId(null);
            }
        }

        carRepo.editCar(car);
        return"redirect:/car/"+id;
    }


    @GetMapping("/costumerInfo/{id}")
    public String costomerInfo(@PathVariable int id, Model model){

        Car car = carRepo.getCarbyId(id);
        model.addAttribute("car", car);
        model.addAttribute("costumer", new Costumer());
        model.addAttribute("rental", new rentalAgreement());

        return "costumerInfo";
    }


    @PostMapping("/costumerInfo/{id}")
    public String saveCostumer (@PathVariable int id, @RequestParam String name,
                           @RequestParam int phoneNumber,
                           @RequestParam String email,
                            @RequestParam String startDate,
                            @RequestParam String endDate,
                            @RequestParam int price,
                            @RequestParam String location){

        Costumer costumer = new Costumer();
        costumer.setName(name);
        costumer.setPhoneNumber(phoneNumber);
        costumer.setEmail(email);
        costumerRepo.saveCostumer(costumer);

        int costumerId=costumerRepo.getLastInstertedId();

        rentalAgreement rental = new rentalAgreement();
        rental.setStartDato(java.sql.Date.valueOf(startDate));
        rental.setEndDate(java.sql.Date.valueOf(endDate));
        rental.setPrice(price);
        rental.setLocation(Location.valueOf(location));
        rental.setCostumerId(costumerId);
        rentalRepo.saveRental(rental);

        int rentalId=rentalRepo.getLastInstertedId();

        Car car = carRepo.getCarbyId(id);
        car.setRentalAgreementId(rentalId);
        car.setStatus(Status.RENTED);
        carRepo.editCar(car);
        return "redirect:/";
    }

@GetMapping("/damageReport/{id}")
    public String showDamageReportForm(@PathVariable int id, Model model){
        Car car = carRepo.getCarbyId(id);
        model.addAttribute("car",car);

        if(car.getDamageReportId() !=null){
            damageReport existing = damageReportRepo.getDamageReportbyId(car.getDamageReportId());
            ArrayList<Damage> damage=damageRepo.getDamagesByReportId(car.getDamageReportId());

            int total=damage.stream().mapToInt(Damage::getPrice).sum();
            model.addAttribute("damage",damage);
            model.addAttribute("inspectionDate", existing.getDate());
            model.addAttribute("reportId", car.getDamageReportId());
            model.addAttribute("total", total);
        } else{
            model.addAttribute("damage", List.of(new Damage()));
            model.addAttribute("inspectionDate", "");
            model.addAttribute("reportId", null);
            model.addAttribute("total", 0);
        }
        return "damageReport";
}


@PostMapping("/damageReport/{id}/addDamage")
    public String addDamage(@PathVariable int id,
                            @RequestParam(required=false) String inspectionDate,
                            @RequestParam (required=false) Integer reportId,
                            @RequestParam (required=false)List<String> descriptions,
                            @RequestParam (required=false)List<Integer>prices,
                            Model model){
       Car car = carRepo.getCarbyId(id);
       model.addAttribute("car", car);
       model.addAttribute("inspectionDate", inspectionDate!=null?inspectionDate:"");
       model.addAttribute("reportId", reportId);

       List<Damage>damage = new ArrayList<>();
       if(descriptions!=null){
           for(int i=0; i<descriptions.size();i++){
               int price=(prices!=null && i<prices.size()) ? prices.get(i):0;
               damage.add(new Damage(descriptions.get(i), price));
           }
       }
       damage.add(new Damage());

       int total=damage.stream().mapToInt(Damage::getPrice).sum();
       model.addAttribute("damage", damage);
       model.addAttribute("total", total);
       return "damageReport";
}

@PostMapping("/damageReport/{id}/save")
    public String saveDamageReport(@PathVariable int id,
                                   @RequestParam(required=false) String inspectionDate,
                                   @RequestParam (required=false) Integer reportId,
                                   @RequestParam (required=false)List<String> descriptions,
                                   @RequestParam (required=false)List<Integer>prices){
        int total = 0;
      if(prices!=null){
          for(int price:prices){
              total+=price;
          }
      }
      if(reportId!=null){
          damageReportRepo.updateTotalPrice(reportId, total);
          damageRepo.deleteDamagesByReportId(reportId);
          if(descriptions!=null){
              for(int i=0; i<descriptions.size();i++){
                  int price=(prices!=null && i<prices.size() ? prices.get(i): 0);
                  damageRepo.saveDamage(new Damage(0,descriptions.get(i),price, reportId));
              }
          }
      }else{
          damageReport report = new damageReport();
          report.setDate(java.sql.Date.valueOf(inspectionDate));
          report.setTotalPrice(total);
          damageReportRepo.saveDamageReport(report);
          int newReportId = damageReportRepo.getLastInstertedId();
          if(descriptions!=null){
              for(int i=0; i<descriptions.size();i++){
                  int price=(prices!=null && i<prices.size()) ? prices.get(i) : 0;
                  damageRepo.saveDamage(new Damage(0,descriptions.get(i), price, newReportId));
              }
          }
          Car car = carRepo.getCarbyId(id);
          car.setDamageReportId(newReportId);
          carRepo.editCar(car);
      }
      return "redirect:/car/" + id;
}


@GetMapping("/economy")
    public String economy(Model model){
        int totalRevenue = 0;
        int rentalRevenue = 0;
        int soldRevenue = 0;
        int rentalCount = 0;
        int soldCount = 0;
    Map<String, Integer> monthlyRevenue = new LinkedHashMap<>();
    Map<String, Integer> monthlyCounts = new LinkedHashMap<>();

    for(int i=1;i<=12;i++){
        String month = String.format("%02d", i);
        monthlyRevenue.put(month,0);
        monthlyCounts.put(month,0);
    }

        for(rentalAgreement rental : rentalRepo.getAllRentals()){
            rentalRevenue += rental.getPrice();
            rentalCount++;

            String month = ((java.sql.Date) rental.getStartDato()).toLocalDate().format(DateTimeFormatter.ofPattern("MM"));

            monthlyRevenue.put(month, monthlyRevenue.get(month) + rental.getPrice());
            monthlyCounts.put(month, monthlyCounts.get(month) +1);
            }

            for(Car car : carRepo.getAllCars())
                if(car.getStatus()==Status.SOLD){
                    if(car.getSalePrice()!=null){
                        soldCount++;
                        soldRevenue+=car.getSalePrice();
                    }
                }
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("rentedCount", rentalCount);
        model.addAttribute("rentalRevenue", rentalRevenue);
        model.addAttribute("soldRevenue", soldRevenue);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("monthlyCounts", monthlyCounts);
        return "economy";
}

@GetMapping("/soldCarsDash")
    public String soldCars(Model model) {
    ArrayList<Car> soldCars = new ArrayList<>();

    for (Car car : carRepo.getAllCars()) {
        if (car.getStatus() == Status.SOLD) {
            soldCars.add(car);
        }
    }
    model.addAttribute("carList", soldCars);
    return "soldCarsDash";
}

@PostMapping("/soldCarsDash/price/{id}")
    public String saveSalePrice(@PathVariable int id, @RequestParam int salePrice){
        Car car = carRepo.getCarbyId(id);
        car.setSalePrice(salePrice);
        carRepo.editCar(car);

        return "redirect:/soldCarsDash";
}

    @GetMapping("/searchCar")
    public String searchCar(@RequestParam(required = false) String vin, Model model){

        if(vin == null || vin.isEmpty()){
            return "searchCar";
        }

        Car car = carRepo.getCarByVin(vin);

        if(car == null){
            model.addAttribute("error", "Ingen bil fundet med dette stelnummer");
        } else {
            model.addAttribute("car", car);
        }

        return "searchCar";
    }

}

