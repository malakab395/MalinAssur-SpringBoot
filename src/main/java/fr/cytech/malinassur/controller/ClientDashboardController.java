package fr.cytech.malinassur.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ClientDashboardController {

    @GetMapping("/client/dashboard")
    public String dashboard() {
        return "client/dashboard";
    }
}