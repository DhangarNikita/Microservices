package com.user.service.Services.impl;

import com.user.service.Services.UserService;
import com.user.service.entity.Hotel;
import com.user.service.entity.Rating;
import com.user.service.entity.User;
import com.user.service.exception.ResourceNotFoundException;
import com.user.service.external.service.HotelService;
import com.user.service.external.service.RatingService;
import com.user.service.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Autowired
    private HotelService hotelService;

    @Autowired
   private RatingService ratingService;

    @Autowired
    private RestTemplate restTemplate;
    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public User saveUser(User user) {
        // generate random userId
        String randomUserId = UUID.randomUUID().toString();
        user.setUserId(randomUserId);
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    @Override
    public User getUser(String userId) {

        /*// using RestTemplate to call RATING SERVICE and HOTEL SERVICE
        User user = userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException(userId+ " Not found on server"));
        //fetch ratings from RATING SERVICE

    Rating[] ratingsOfUser = restTemplate. getForObject("http://RATINGSERVICE/ratings/user/"+user.getUserId(),Rating[].class);
       logger.info("{} ",ratingsOfUser);

        List<Rating> ratings = Arrays.stream(ratingsOfUser).toList();

       List<Rating> ratingList = ratings.stream().map(rating -> {
           // api call to HOTEL SERVICE to get the hotel
           ResponseEntity<Hotel> forEntity = restTemplate.getForEntity("http://HOTELSERVICE/hotels/get/" +rating.getHotelId(), Hotel.class);
           Hotel hotel = forEntity.getBody();
           logger.info("Hotel Response : {} ", forEntity.getStatusCode());

           // set the hotel to rating
           rating.setHotel(hotel);
           //return Rating
           return rating;
       }).toList();

       user.setRatings(ratingList);
        return user;*/

        // Using Feign Client
        User user = userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException(userId+ " Not found on server"));
        //fetch ratings from RATING SERVICE
      List<Rating> ratings = ratingService.getRatingsByUserId(user.getUserId());
        List<Rating> ratingList = ratings.stream().map(rating -> {
            // api call to HOTEL SERVICE to get the hotel
            Hotel hotel = hotelService.getHotel(rating.getHotelId());
            logger.info("Hotel : {} ", hotel);

            // set the hotel to rating
            rating.setHotel(hotel);
            //return Rating
            return rating;
        }).toList();
        user.setRatings(ratingList);
        return user;
    }
}