package com.example.projekt3_gruppe_2.Controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class searchExceptionFlow {

    @Autowired
    pageController pageController;

    @Test
    void testSearchCarEmptyVin(){
        Model model = new ExtendedModelMap();
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(pageController).build();

        String result = pageController.searchCar("", model);

        assertEquals("searchCar", result);
        assertNull(model.getAttribute("car"));
        assertNull(model.getAttribute("error"));
    }


}
