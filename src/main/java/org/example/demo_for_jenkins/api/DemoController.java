package org.example.demo_for_jenkins.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/controller")
public class DemoController {

    @GetMapping("/message")
    private ResponseEntity<String> getMessage(){
        return new ResponseEntity<>("able to access the api", HttpStatus.OK);
    }
}
