package com.example.orderservice;

import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import com.example.orderservice.repository.OrderRepository;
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
    @Autowired OrderRepository repository;
    static final HttpServer products;
    static {
        try {
            products=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            products.createContext("/api/products/",exchange -> {
                long id=Long.parseLong(exchange.getRequestURI().getPath().substring("/api/products/".length()));
                int status=200; String body;
                String price=switch((int)id) { case 1 -> "100.25"; case 2 -> "10.50"; case 3 -> "20"; case 11 -> "12000"; default -> null; };
                if(id==777) { status=500; body="{}"; }
                else if(id==778) { body="{broken"; }
                else if(price==null) { status=404; body="{}"; }
                else body="{\"id\":"+id+",\"name\":\"Product "+id+"\",\"price\":"+price+"}";
                byte[] bytes=body.getBytes(StandardCharsets.UTF_8); exchange.getResponseHeaders().set("Content-Type","application/json");
                exchange.sendResponseHeaders(status,bytes.length); exchange.getResponseBody().write(bytes); exchange.close();
            }); products.start();
        } catch(Exception e) { throw new ExceptionInInitializerError(e); }
    }
    @DynamicPropertySource static void properties(DynamicPropertyRegistry p) { p.add("services.product.url",() -> "http://127.0.0.1:"+products.getAddress().getPort()); }
    @AfterAll static void closeServer() { products.stop(0); }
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
            .content(j("{'customerName':'Updated','status':'CONFIRMED','items':[{'productId':3,'quantity':5,'unitPrice':20}]}")))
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

    @Test void authoritativePricesAndRollbackWhenAnyProductFails() throws Exception {
        long before=repository.count();
        mvc.perform(post("/api/orders").contentType("application/json").content(j("{'customerName':'A','items':[]}")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.items").exists());
        mvc.perform(post("/api/orders").contentType("application/json")
            .content(j("{'customerName':'A','items':[{'productId':1,'quantity':2},{'productId':9999,'quantity':1}]}")))
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        org.junit.jupiter.api.Assertions.assertEquals(before,repository.count());
        long id=create("orders","{'customerName':'Original','status':'COMPLETED','totalAmount':1,'items':[{'productId':1,'quantity':2,'unitPrice':0.01,'productName':'Forged'}]}");
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.totalAmount").value(200.5))
            .andExpect(jsonPath("$.status").value("PENDING")).andExpect(jsonPath("$.items[0].productName").value("Product 1"))
            .andExpect(jsonPath("$.items[0].order").doesNotExist());
        mvc.perform(put("/api/orders/{id}",id).contentType("application/json")
            .content(j("{'customerName':'Should roll back','status':'CONFIRMED','items':[{'productId':2,'quantity':1},{'productId':9999,'quantity':1}]}")))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/orders/{id}",id)).andExpect(jsonPath("$.customerName").value("Original"))
            .andExpect(jsonPath("$.totalAmount").value(200.5));
        mvc.perform(put("/api/orders/{id}",id).contentType("application/json")
            .content(j("{'customerName':'Original','status':'CONFIRMED'}"))).andExpect(status().isOk())
            .andExpect(jsonPath("$.totalAmount").value(200.5)).andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(delete("/api/orders/{id}",id)).andExpect(status().isOk());
    }
    @Test void dependencyErrorsUseAppropriateStatusesAndDoNotSaveOrders() throws Exception {
        long before=repository.count();
        mvc.perform(get("/api/orders/product/1")).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(100.25));
        mvc.perform(get("/api/orders/product/9999")).andExpect(status().isNotFound());
        for(int id:new int[]{777,778}) {
            mvc.perform(get("/api/orders/product/{id}",id)).andExpect(status().isBadGateway()).andExpect(jsonPath("$.message").isNotEmpty());
            mvc.perform(post("/api/orders").contentType("application/json").content(j("{'customerName':'A','items':[{'productId':"+id+",'quantity':1}]}")))
                .andExpect(status().isBadGateway());
        }
        org.junit.jupiter.api.Assertions.assertEquals(before,repository.count());
    }
}
