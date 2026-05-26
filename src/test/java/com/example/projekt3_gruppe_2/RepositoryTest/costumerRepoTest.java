package com.example.projekt3_gruppe_2.RepositoryTest;


import com.example.projekt3_gruppe_2.Model.Car;
import com.example.projekt3_gruppe_2.Model.Costumer;
import com.example.projekt3_gruppe_2.Repository.costumerRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class costumerRepoTest {

@Autowired
costumerRepo costumerRepo;

@Test
    void getAllCostumersTest(){
    ArrayList<Costumer> costumer = costumerRepo.getAllCostumer();
    assertNotNull(costumer);
    assertFalse(costumer.isEmpty());
    System.out.println("number of customers found: " + costumer.size());
}

@Test
    void getCostumerbyIdTest() {
    Costumer costumer = costumerRepo.getCostumerbyId(1);
    assertNotNull(costumer);
    assertEquals("Anders Jensen", costumer.getName());
    System.out.println("Navn:"+costumer.getName()+" email: " + costumer.getEmail());
}

}
