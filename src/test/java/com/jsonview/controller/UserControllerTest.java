package com.jsonview.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsonview.model.entity.Order;
import com.jsonview.model.entity.User;
import com.jsonview.model.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Иван Петров");
        testUser.setEmail("ivan@example.com");
    }

    @Test
    void getAllUsers_ShouldReturnOk() throws Exception {
        when(userService.getAllUsers(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(testUser)));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserById_ShouldReturnUserWithOrders() throws Exception {
        User userWithOrders = new User();
        userWithOrders.setId(1L);
        userWithOrders.setName("Иван Петров");
        userWithOrders.setEmail("ivan@example.com");

        Order order = new Order();
        order.setId(100L);
        order.setItems("Ноутбук");
        order.setAmount(new BigDecimal("75000"));
        order.setStatus(com.jsonview.model.OrderStatus.PAID);

        userWithOrders.setOrders(List.of(order));

        when(userService.getUserById(1L)).thenReturn(userWithOrders);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван Петров"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"))
                .andExpect(jsonPath("$.orders").exists())
                .andExpect(jsonPath("$.orders[0].items").value("Ноутбук"));
    }

    @Test
    void createUser_ShouldReturnCreated() throws Exception {
        User newUser = new User();
        newUser.setName("Новый Пользователь");
        newUser.setEmail("new@example.com");

        User savedUser = new User();
        savedUser.setId(2L);
        savedUser.setName("Новый Пользователь");
        savedUser.setEmail("new@example.com");

        when(userService.createUser(any(User.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated());
    }

    @Test
    void createUser_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        User invalidUser = new User();
        invalidUser.setName("Тест");
        invalidUser.setEmail("invalid-email");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUser_ShouldReturnOk() throws Exception {
        User updatedDetails = new User();
        updatedDetails.setName("Обновлённое Имя");
        updatedDetails.setEmail("updated@example.com");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setName("Обновлённое Имя");
        updatedUser.setEmail("updated@example.com");

        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDetails)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUser_ShouldReturnNoContent() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }
}