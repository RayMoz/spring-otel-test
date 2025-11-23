package com.example.demo.controllers;

import java.net.http.HttpRequest;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.actuate.web.exchanges.HttpExchange.Request;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributesBuilder;
import io.opentelemetry.api.common.Attributes;
import jakarta.servlet.http.HttpServletRequest;

import io.opentelemetry.context.Scope;

@Controller
public class DemoController {
    private Tracer tracer;

    public DemoController(OpenTelemetry openTelemetry) {
         
        this.tracer = openTelemetry.getTracer("instana-otel-demo");
    }

    @RequestMapping(value="/index.html", method=RequestMethod.GET)
    @ResponseBody
 
    public String index(HttpServletRequest request) throws InterruptedException {
        String headerValue = request.getHeader("x-test-state");

        System.out.println("Headervalue: " + headerValue);
        Span span = tracer.spanBuilder("business-logic")
            .setAttribute("http.method", request.getMethod())
            .setSpanKind(io.opentelemetry.api.trace.SpanKind.INTERNAL)
            .setAttribute("service.name", "Die Logik")
            .setAttribute("url.path", "Mein-Endpoint")
            //.setAttribute("http.request.header.x-test-state", headerValue)   
            .setAttribute("custom.attribute", "custom-value")
            .setAttribute("test.state", "Mein Test")
            .startSpan();
            
        try (Scope scope = span.makeCurrent()) {
    
            AttributesBuilder builder = Attributes.builder();
            Thread.sleep(500);
            System.out.println("In der Geschäftslogik");
        
            // Geschäftslogik-Events aufzeichnen
            if (span != null) {
            builder.put("level", "INFO")
                    .put("message", "Starting business logic");

            span.addEvent("LogEvent", builder.build());
            }
            if (headerValue != null && headerValue.equals("Error")) {
                System.out.println("Fehler ... Aaaah, run away");
                throw new RuntimeException("Simulierter Fehler basierend auf Header-Wert");
            }

            myInternalMethod();
            span.addEvent("Business logic completed");

        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(io.opentelemetry.api.trace.StatusCode.ERROR, e.getMessage());
            throw e;
        } finally {
            span.end();
        }    

        return "Mein erstes Return";
    }
    @RequestMapping(value="/home.html", method = RequestMethod.GET)

    public String home(){

        try {myInternalMethod();} 
        catch (InterruptedException e) {e.printStackTrace();}

        return "home.html";
    }
    @RequestMapping(value="/losgehts", method=RequestMethod.GET)
    @ResponseBody
    public String losgehts(@RequestParam String was) {
        return String.format("Hello, %s — So lange sollte es laufen", was);
    }
    

    public void myInternalMethod() throws InterruptedException {
        Span span = tracer.spanBuilder("internal-logic")
            .setSpanKind(io.opentelemetry.api.trace.SpanKind.INTERNAL)
            .setAttribute("intern.value", "myInteral Value")
            .setAttribute("url.path","mein-endpoint")
            .startSpan();
      Thread.sleep(200);
      System.out.println("Meine Methode");
      span.end();
     }

}
