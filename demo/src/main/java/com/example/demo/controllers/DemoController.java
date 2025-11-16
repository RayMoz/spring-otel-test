package com.example.demo.controllers;

import java.net.http.HttpRequest;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.actuate.web.exchanges.HttpExchange.Request;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;


@Controller
public class DemoController {

    public DemoController() {
         
    }

    @RequestMapping(value="/index.html", method=RequestMethod.GET)
    @ResponseBody
 
    public String index(HttpServletRequest request) throws InterruptedException {
        String headerValue = request.getHeader("x-test-state");

        System.out.println("Headervalue: " + headerValue);

        
        try  {
    
            Thread.sleep(500);
            System.out.println("In der Geschäftslogik");
        
            // Geschäftslogik-Events aufzeichnen

            if (headerValue != null && headerValue.equals("Error")) {
                System.out.println("Fehler ... Aaaah, run away");
                throw new RuntimeException("Simulierter Fehler basierend auf Header-Wert");
            }

            myInternalMethod();

        } catch (Exception e) {
            throw e;
        } finally {
        }    

        return "Mein erstes Return";
    }
    @RequestMapping(value="/home.html", method = RequestMethod.GET)

    public String home(){

        try {myInternalMethod();} 
        catch (InterruptedException e) {e.printStackTrace();}

        return "home.html";
    }

    public void myInternalMethod() throws InterruptedException {
      Thread.sleep(200);
      System.out.println("Meine Methode");  
     }

}
