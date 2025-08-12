package com.example.orderms.web;

import com.example.orderms.model.OrderEvent;
import com.example.orderms.producer.OrderEventProducer;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestController {
    private final OrderEventProducer producer;

    public TestController(OrderEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/ok")
    public String ok(@RequestParam String id) {
        OrderEvent ev = new OrderEvent();
        ev.setOrderId(id);
        ev.setStatus("RESULTED");
        ev.setData("valid-payload");
        ev.setEventTime(System.currentTimeMillis());
        producer.send(ev);
        return "sent ok";
    }

    @PostMapping("/bad")
    public String bad(@RequestParam String id) {
        OrderEvent ev = new OrderEvent();
        ev.setOrderId(id);
        ev.setStatus("RESULTED");
        ev.setData(null); // Trigger DLQ
        ev.setEventTime(System.currentTimeMillis());
        producer.send(ev);
        return "sent bad";
    }
}
