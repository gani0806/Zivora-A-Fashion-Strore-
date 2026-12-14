package com.zivora.Controller;

import com.zivora.Response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/api/status")
    public ApiResponse HomeController(){
        ApiResponse apiResponse=new ApiResponse();
        apiResponse.setMessage("WelCome to E-Commerece WebApplication");
        return apiResponse;
    }
}
