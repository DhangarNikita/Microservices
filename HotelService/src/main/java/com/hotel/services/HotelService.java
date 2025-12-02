package com.hotel.services;

import com.hotel.entites.Hotel;

import java.util.List;

public interface HotelService {

    //create hotel
    Hotel create (Hotel hotel);

    //getAll
    List<Hotel> getAll();

    //get single
    Hotel get(String id);
}
