package com.example.productservice;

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
class ProductApiTests {
    @Autowired MockMvc mvc;
    static String j(String s) { return s.replace('\'', '"'); }
    long create(String resource, String json) throws Exception {
        String body=mvc.perform(post("/api/"+resource).contentType("application/json").content(j(json)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(body,"$.id")).longValue();
    }

    @Test void crudForAllTablesAndForeignKeys() throws Exception {
        long c=create("categories","{'name':'Peripherals'}");
        long b=create("brands","{'name':'Lab Brand'}");
        mvc.perform(get("/api/categories/{id}",c)).andExpect(jsonPath("$.name").value("Peripherals"));
        mvc.perform(get("/api/brands/{id}",b)).andExpect(status().isOk());
        mvc.perform(put("/api/categories/{id}",c).contentType("application/json").content(j("{'name':'Updated category'}")))
            .andExpect(status().isOk());
        mvc.perform(put("/api/brands/{id}",b).contentType("application/json").content(j("{'name':'Updated brand'}")))
            .andExpect(status().isOk());
        String p="{'name':'Mouse test','price':150000,'quantity':10,'categoryId':%d,'brandId':%d}".formatted(c,b);
        long id=create("products",p);
        mvc.perform(get("/api/products/{id}",id)).andExpect(jsonPath("$.category.id").value(c));
        mvc.perform(get("/api/products").param("name","Mouse test").param("categoryId",""+c).param("brandId",""+b))
            .andExpect(jsonPath("$",hasSize(1)));
        mvc.perform(get("/api/products").param("name","Mouse test").param("brandId","999999"))
            .andExpect(jsonPath("$",hasSize(0)));
        mvc.perform(put("/api/products/{id}",id).contentType("application/json").content(j(p.replace("150000","175000"))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(175000));
        mvc.perform(delete("/api/categories/{id}",c)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/brands/{id}",b)).andExpect(status().isBadRequest());
        long img=create("product-images","{'productId':%d,'imageUrl':'/mouse.png','isPrimary':true}".formatted(id));
        mvc.perform(get("/api/product-images/{id}",img)).andExpect(status().isOk());
        mvc.perform(get("/api/product-images").param("productId",""+id)).andExpect(jsonPath("$",hasSize(1)));
        mvc.perform(put("/api/product-images/{id}",img).contentType("application/json")
            .content(j("{'productId':"+id+",'imageUrl':'/new.png','isPrimary':false}"))).andExpect(status().isOk());
        mvc.perform(delete("/api/product-images/{id}",img)).andExpect(status().isOk());
        mvc.perform(get("/api/product-images/{id}",img)).andExpect(status().isNotFound());
        create("product-images","{'productId':%d,'imageUrl':'/cascade.png'}".formatted(id));
        mvc.perform(delete("/api/products/{id}",id)).andExpect(status().isOk());
        mvc.perform(get("/api/products/{id}",id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/product-images").param("productId",""+id)).andExpect(jsonPath("$",hasSize(0)));
        mvc.perform(delete("/api/brands/{id}",b)).andExpect(status().isOk());
        mvc.perform(delete("/api/categories/{id}",c)).andExpect(status().isOk());
    }

    @Test void corsAllowsReactAndRejectsUnknownOrigins() throws Exception {
        mvc.perform(options("/api/products").header("Origin","http://localhost:5173").header("Access-Control-Request-Method","POST"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));
        mvc.perform(options("/api/products").header("Origin","https://unknown.example").header("Access-Control-Request-Method","POST"))
            .andExpect(status().isForbidden()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
    @Test void requestAndResponseDoNotExposeEntityGraph() throws Exception {
        long p=create("products","{'name':'DTO product','price':10,'quantity':1}");
        mvc.perform(get("/api/products/{id}",p)).andExpect(jsonPath("$.images").isArray()).andExpect(jsonPath("$.categoryId").doesNotExist());
        mvc.perform(post("/api/products").contentType("application/json").content(j("{'name':'Free item','price':0}")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.price").exists()).andExpect(jsonPath("$.path").value("/api/products"));
        mvc.perform(delete("/api/products/{id}",p)).andExpect(status().isOk());
    }
    @Test void invalidInputAndMissingRecords() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json").content(j("{'name':' ','price':-1}")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
        mvc.perform(post("/api/products").contentType("application/json").content(j("{'name':'Mouse','price':1,'images':[{'imageUrl':''}]}")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType("application/json").content(j("{'name':'Mouse','price':1,'categoryId':999999}")))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/product-images").contentType("application/json").content(j("{'imageUrl':'/a.png'}")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/not-a-number")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/products/999999").contentType("application/json").content(j("{'name':'x','price':1}")))
            .andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/products").contentType("application/json").content("{")).andExpect(status().isBadRequest());
        long c=create("categories","{'name':'Unique category'}");
        mvc.perform(post("/api/categories").contentType("application/json").content(j("{'name':' unique CATEGORY '}")))
            .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/categories/{id}",c)).andExpect(status().isOk());
    }
}
