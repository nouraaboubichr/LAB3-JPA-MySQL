package com.example.lab3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.lab3.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Lab3JpaApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired OrderRepository orderRepo;

    @Test
    void relationsCrudAndOrders() throws Exception {
        String category = mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronique\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long categoryId = json.readTree(category).get("id").asLong();

        String product = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Smartphone\",\"price\":699.99,\"categoryId\":" + categoryId + "}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.categoryId").value(categoryId))
            .andReturn().getResponse().getContentAsString();
        long productId = json.readTree(product).get("id").asLong();
        mvc.perform(get("/api/products/{id}", productId)).andExpect(status().isOk());
        mvc.perform(get("/api/products?page=0&size=5&sort=price"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
        mvc.perform(get("/api/categories/{id}/products", categoryId))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(productId));
        mvc.perform(get("/api/products/search?keyword=smart"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(productId));

        mvc.perform(put("/api/products/{id}", productId).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Smartphone Pro\",\"price\":799.99,\"categoryId\":" + categoryId + "}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(799.99));

        String order = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"productId\":" + productId + ",\"quantity\":2}]}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.items[0].productId").value(productId))
            .andReturn().getResponse().getContentAsString();
        long orderId = json.readTree(order).get("id").asLong();
        mvc.perform(get("/api/orders/{id}", orderId)).andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].quantity").value(2));
        mvc.perform(delete("/api/products/{id}", productId)).andExpect(status().isConflict());

        long count = orderRepo.count();
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"productId\":" + productId + ",\"quantity\":2},{\"productId\":99999,\"quantity\":1}]}"))
            .andExpect(status().isNotFound());
        assertEquals(count, orderRepo.count());

        String disposable = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Produit temporaire\",\"price\":10,\"categoryId\":" + categoryId + "}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(disposable).get("id").asLong();
        mvc.perform(delete("/api/products/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidInput() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"\",\"price\":-1}"))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/products?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
            .andExpect(status().isBadRequest());
    }
}
