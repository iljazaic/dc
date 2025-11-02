package com.enc.danCompute.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GatewayController {


    public GatewayController(){};


    @GetMapping("/")
    public String getHomePage() {
        return "index";
    }

    @GetMapping("/checkout")
    public String getCheckout() {
        return "checkout";
    }

    @GetMapping("/terms")
    public String getTerms(@RequestParam String param) {
        return "terms";
    }

    @GetMapping("/payment-completed")
    public String getPaymentCompleted() {
        return "payment_completed";
    }

    @GetMapping("/create-rule")
    public String getCreateRule(@RequestParam String param) {
        return new String();
    }
    

}
