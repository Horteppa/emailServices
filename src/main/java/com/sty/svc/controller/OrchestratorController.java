package com.sty.svc.controller;

import com.sty.svc.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrchestratorController {

    @Autowired
    MailService mailService;

    @GetMapping("/getData")
    public ResponseEntity<String> getDashboardData(){
        String venderjsonData = mailService.sendEmail();
        return new ResponseEntity<>(venderjsonData, HttpStatus.OK);
    }
}
