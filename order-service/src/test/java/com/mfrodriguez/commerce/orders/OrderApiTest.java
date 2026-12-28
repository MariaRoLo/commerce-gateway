package com.mfrodriguez.commerce.orders;

import com.jayway.jsonpath.JsonPath;
import com.mfrodriguez.commerce.orders.application.ConcurrentOrderUpdateException;
import com.mfrodriguez.commerce.orders.application.port.out.OrderRepository;
import com.mfrodriguez.commerce.orders.domain.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Everything together: HTTP, use cases, JPA and the real Flyway migration, on in-memory H2. */
@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OrderRepository orders;

    @Test
    void takesAnOrderFromPlacedToDelivered() throws Exception {
        String id = placeOrder();
        send(id, "payment", "{\"amount\": 281700, \"currency\": \"COP\"}").andExpect(status().isOk());
        send(id, "preparation", "").andExpect(status().isOk());
        send(id, "shipment", "{\"trackingNumber\": \"GUIA-123\"}").andExpect(status().isOk());
        send(id, "delivery", "").andExpect(status().isOk());

        mvc.perform(get("/api/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.trackingNumber").value("GUIA-123"))
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.total.amount").value(281700.0));

        send(id, "cancellation", "{\"reason\": \"Too late\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Order cannot go from DELIVERED to CANCELLED"));
    }

    @Test
    void mapsEachKindOfErrorToItsStatus() throws Exception {
        String id = placeOrder();
        send(id, "payment", "{\"amount\": 1, \"currency\": \"COP\"}").andExpect(status().is(422));
        send(id, "payment", "{\"currency\": \"COP\"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders/" + UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders/not-a-uuid")).andExpect(status().isBadRequest());
        place("{\"customerId\": \"c-1\", \"items\": []}").andExpect(status().isBadRequest());
        place("{\"customerId\": \"c-1\", \"items\": [{\"sku\": \"NOPE\", \"quantity\": 1}]}")
                .andExpect(status().is(422));
    }

    @Test
    void doesNotLetTwoRequestsOverwriteEachOther() throws Exception {
        UUID id = UUID.fromString(placeOrder());
        Order first = orders.findById(id).orElseThrow();
        Order second = orders.findById(id).orElseThrow();

        first.pay(first.total(), Instant.now());
        orders.save(first);

        second.cancel("Customer changed their mind");
        assertThrows(ConcurrentOrderUpdateException.class, () -> orders.save(second));
    }

    private String placeOrder() throws Exception {
        String body = place("""
                {"customerId": "customer-1", "items": [
                  {"sku": "BACKPACK-01", "quantity": 1},
                  {"sku": "BOTTLE-01", "quantity": 2}]}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions place(String json) throws Exception {
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions send(String id, String action, String json) throws Exception {
        return mvc.perform(post("/api/orders/" + id + "/" + action)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
