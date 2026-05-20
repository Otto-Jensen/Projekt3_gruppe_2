package com.example.projekt3_gruppe_2.RepositoryTest;

import com.example.projekt3_gruppe_2.Model.Car;
import com.example.projekt3_gruppe_2.Model.Status;
import com.example.projekt3_gruppe_2.Repository.carRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class carRepoTest {

    @Autowired
    carRepo carRepo;


    @Test
    void testGetAllCars(){
        ArrayList<Car> car = carRepo.getAllCars();
        assertNotNull(car);
        assertFalse(car.isEmpty());
        System.out.println("Number of cars found" + car.size());
    }


    @Test
    void testGetCarById(){
        Car car = carRepo.getCarbyId(1);
        assertNotNull(car);
        assertEquals("Ford", car.getBrand());
        System.out.println("Brand:"+car.getBrand()+" Vin: " + car.getVin());
    }

    @Test
    void testSaveCar(){
        Car car = new Car();
        car.setCartNumber("TEST123");
        car.setVin("testVin");
        car.setBrand("testbrand");
        car.setModel("testModel");
        car.setColor("black");
        car.setStatus(Status.AVAILABLE);
        carRepo.saveCar(car);

        int id = carRepo.getLastInstertedId();
        Car car2=carRepo.getCarbyId(id);
        System.out.println(car2.getCartNumber()+" id: "+car2.getId());
    }

    @Test
    void testDeleteCar(){
        Car car=carRepo.getCarbyId(3);
        System.out.println("Bil cartnumber: " + car.getCartNumber());
        carRepo.deleteCar(3);

        Car deletedCar = carRepo.getCarbyId(3);
        assertNull(deletedCar);
    }

    @Test
    void testEditCar(){
        Car car = carRepo.getCarbyId(1);

        System.out.println("Car status" + car.getStatus());

        car.setStatus(Status.UNDER_REPAIR);

        carRepo.editCar(car);

        Car updatedCar = carRepo.getCarbyId(1);
        System.out.println("Car status:" + updatedCar.getStatus());

        assertEquals(Status.UNDER_REPAIR, updatedCar.getStatus());

    }

}

