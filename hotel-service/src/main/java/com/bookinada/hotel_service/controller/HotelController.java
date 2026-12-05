package com.bookinada.hotel_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HotelController {

    @GetMapping("/")
    public String index() {
        return "This is a Hotel Service";
    }

}