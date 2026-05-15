package com.jsonview.view;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jsonview.model.entity.Order;
import com.jsonview.model.entity.User;
import com.jsonview.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonViewTest {

    private ObjectMapper objectMapper;
    private User userWithOrders;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        userWithOrders = new User();
        userWithOrders.setId(1L);
        userWithOrders.setName("Иван Петров");
        userWithOrders.setEmail("ivan@example.com");

        Order order1 = new Order();
        order1.setId(1L);
        order1.setItems("Ноутбук");
        order1.setAmount(new BigDecimal("150000.00"));
        order1.setStatus(OrderStatus.PAID);

        Order order2 = new Order();
        order2.setId(2L);
        order2.setItems("Мышь");
        order2.setAmount(new BigDecimal("2500.00"));
        order2.setStatus(OrderStatus.SHIPPED);

        userWithOrders.setOrders(List.of(order1, order2));
    }

    @Test
    void userSummaryView_ShouldNotIncludeOrders() throws Exception {
        String json = objectMapper
                .writerWithView(Views.UserSummary.class)
                .writeValueAsString(userWithOrders);

        assertTrue(json.contains("\"id\" : 1"));
        assertTrue(json.contains("\"name\" : \"Иван Петров\""));
        assertTrue(json.contains("\"email\" : \"ivan@example.com\""));

        assertFalse(json.contains("\"orders\""));
        assertFalse(json.contains("\"items\""));
        assertFalse(json.contains("\"amount\""));
    }

    @Test
    void userDetailsView_ShouldIncludeOrders() throws Exception {
        String json = objectMapper
                .writerWithView(Views.UserDetails.class)
                .writeValueAsString(userWithOrders);

        assertTrue(json.contains("\"id\" : 1"));
        assertTrue(json.contains("\"name\" : \"Иван Петров\""));
        assertTrue(json.contains("\"email\" : \"ivan@example.com\""));

        assertTrue(json.contains("\"orders\""));
        assertTrue(json.contains("\"items\" : \"Ноутбук\""));
        assertTrue(json.contains("\"amount\" : 150000.00"));
        assertTrue(json.contains("\"status\" : \"PAID\""));
    }

    @Test
    void userDetailsView_ShouldContainAllOrders() throws Exception {
        String json = objectMapper
                .writerWithView(Views.UserDetails.class)
                .writeValueAsString(userWithOrders);

        assertTrue(json.contains("\"items\" : \"Ноутбук\""));
        assertTrue(json.contains("\"items\" : \"Мышь\""));
    }

    @Test
    void userWithoutOrders_UserSummaryView_ShouldWorkCorrectly() throws Exception {
        User userWithoutOrders = new User();
        userWithoutOrders.setId(2L);
        userWithoutOrders.setName("Анна Сидорова");
        userWithoutOrders.setEmail("anna@example.com");

        String json = objectMapper
                .writerWithView(Views.UserSummary.class)
                .writeValueAsString(userWithoutOrders);

        assertTrue(json.contains("\"id\" : 2"));
        assertTrue(json.contains("\"name\" : \"Анна Сидорова\""));
        assertTrue(json.contains("\"email\" : \"anna@example.com\""));
        assertFalse(json.contains("\"orders\""));
    }
}
