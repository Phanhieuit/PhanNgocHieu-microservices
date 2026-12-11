package com.example.orderservice;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class OrderApiTests {
    @Autowired MockMvc mvc;
    static String j(String s) { return s.replace('\'', '"'); }
    long create(String resource, String json) throws Exception {
        String body=mvc.perform(post("/api/"+resource).contentType("application/json").content(j(json)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(body,"$.id")).longValue();
    }

    @Test void cartAndCartItemCrudAndCascade() throws Exception {
        long id=create("carts","{'customerId':1,'customerName':'Customer A'}");
        mvc.perform(get("/api/carts/{id}",id)).andExpect(status().isOk());
        mvc.perform(get("/api/carts").param("customerId","1")).andExpect(jsonPath("$",hasSize(1)));
        mvc.perform(put("/api/carts/{id}",id).contentType("application/json").content(j("{'customerId':1,'customerName':'Updated'}")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.customerName").value("Updated"));
        String p="{'cartId':%d,'productId':11,'quantity':2,'unitPrice':12000}".formatted(id);
        long item=create("cart-items",p);
        mvc.perform(get("/api/cart-items/{id}",item)).andExpect(status().isOk());
        mvc.perform(get("/api/cart-items").param("cartId",""+id)).andExpect(jsonPath("$",hasSize(1)));
        mvc.perform(put("/api/cart-items/{id}",item).contentType("application/json").content(j(p.replace("'quantity':2","'quantity':3"))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(3));
        mvc.perform(delete("/api/cart-items/{id}",item)).andExpect(status().isOk());
        mvc.perform(get("/api/cart-items/{id}",item)).andExpect(status().isNotFound());
        create("cart-items",p);
        mvc.perform(delete("/api/carts/{id}",id)).andExpect(status().isOk());
        mvc.perform(get("/api/carts/{id}",id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/cart-items").param("cartId",""+id)).andExpect(jsonPath("$",hasSize(0)));
    }

    @Test void orderCrudRecalculatesTotals() throws Exception {
        long id=create("orders","{'customerName':'Customer B','totalAmount':999999,'items':[{'productId':1,'quantity':2,'unitPrice':100.25}]}");
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.totalAmount").value(200.5));
        mvc.perform(get("/api/orders").param("status","PENDING")).andExpect(status().isOk());
        String p="{'orderId':%d,'productId':2,'quantity':3,'unitPrice':10.50}".formatted(id);
        long item=create("order-items",p);
        mvc.perform(get("/api/order-items/{id}",item)).andExpect(status().isOk());
        mvc.perform(get("/api/order-items").param("orderId",""+id)).andExpect(jsonPath("$",hasSize(2)));
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.totalAmount").value(232.0));
        mvc.perform(put("/api/order-items/{id}",item).contentType("application/json").content(j(p.replace("'quantity':3","'quantity':4"))))
            .andExpect(status().isOk());
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.totalAmount").value(242.5));
        mvc.perform(delete("/api/order-items/{id}",item)).andExpect(status().isOk());
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.totalAmount").value(200.5));
        mvc.perform(put("/api/orders/{id}",id).contentType("application/json")
            .content(j("{'customerName':'Updated','status':'confirmed','items':[{'productId':3,'quantity':5,'unitPrice':20}]}")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"))
            .andExpect(jsonPath("$.totalAmount").value(100));
        mvc.perform(delete("/api/orders/{id}",id)).andExpect(status().isOk());
        mvc.perform(get("/api/orders/{id}",id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/order-items").param("orderId",""+id)).andExpect(jsonPath("$",hasSize(0)));
    }

    @Test void invalidDataAndMissingReferences() throws Exception {
        mvc.perform(post("/api/orders").contentType("application/json").content(j("{'customerName':' '}"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders").contentType("application/json").content(j("{'customerName':'A','items':[{'productId':1,'quantity':0,'unitPrice':-1}]}")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders").contentType("application/json").content(j("{'customerName':'A','status':'WRONG'}")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/order-items").contentType("application/json").content(j("{'orderId':999999,'productId':1,'quantity':1,'unitPrice':1}")))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/cart-items").contentType("application/json").content(j("{'productId':1,'quantity':1}")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders/not-a-number")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/carts/999999")).andExpect(status().isNotFound());
    }
}
