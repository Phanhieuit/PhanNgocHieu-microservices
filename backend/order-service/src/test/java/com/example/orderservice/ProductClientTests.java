package com.example.orderservice;
import com.example.orderservice.client.ProductClient;
import com.example.orderservice.exception.DependencyException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import java.net.InetSocketAddress;
import static org.junit.jupiter.api.Assertions.*;
class ProductClientTests {
    @Test void connectionRefusedReturns503() throws Exception {
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        int port=server.getAddress().getPort(); server.start(); server.stop(0);
        var client=new ProductClient(RestClient.builder(),"http://127.0.0.1:"+port,100,100);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,assertThrows(DependencyException.class,()->client.getById(1L)).getStatus());
    }
    @Test void emptyAndInvalidPriceReturn502() throws Exception {
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/products/1",e->{e.sendResponseHeaders(204,-1);e.close();});
        server.createContext("/api/products/2",e->{byte[] body="{\"id\":2,\"name\":\"Invalid\",\"price\":-1}".getBytes();e.getResponseHeaders().set("Content-Type","application/json");e.sendResponseHeaders(200,body.length);e.getResponseBody().write(body);e.close();});
        server.start();
        try { var client=new ProductClient(RestClient.builder(),"http://127.0.0.1:"+server.getAddress().getPort(),1000,1000);
            for(long id:new long[]{1,2}) assertEquals(HttpStatus.BAD_GATEWAY,assertThrows(DependencyException.class,()->client.getById(id)).getStatus());
        } finally { server.stop(0); }
    }
    @Test void slowDependencyReturns503WithinReadTimeout() throws Exception {
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/products/1",e->{try{Thread.sleep(800);}catch(InterruptedException ignored){Thread.currentThread().interrupt();}finally{e.close();}});server.start();
        try { var client=new ProductClient(RestClient.builder(),"http://127.0.0.1:"+server.getAddress().getPort(),100,100);
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE,assertThrows(DependencyException.class,()->client.getById(1L)).getStatus());
        } finally { server.stop(0); }
    }
}
