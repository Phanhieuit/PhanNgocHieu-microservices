package com.example.orderservice.client;


import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.exception.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import java.time.Duration;
@Component
public class ProductClient {
    private final RestClient client;
    public ProductClient(RestClient.Builder builder,@Value("${services.product.url}") String url,
            @Value("${services.product.connect-timeout-ms:2000}") int connectTimeout,
            @Value("${services.product.read-timeout-ms:5000}") int readTimeout) {
        var factory=new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeout)); factory.setReadTimeout(Duration.ofMillis(readTimeout));
        client=builder.requestFactory(factory).baseUrl(url).build();
    }
    public ProductResponse getById(Long id) {
        try {
            ProductResponse product=client.get().uri("/api/products/{id}",id).retrieve().body(ProductResponse.class);
            if(product==null || !id.equals(product.id()) || product.name()==null || product.name().isBlank()
                    || product.price()==null || product.price().signum()<=0 || product.price().scale()>2
                    || product.price().compareTo(new java.math.BigDecimal("9999999999999.99"))>0)
                throw new DependencyException(HttpStatus.BAD_GATEWAY,"Product Service trả dữ liệu sản phẩm không hợp lệ");
            return product;
        } catch(HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm với id = "+id);
        } catch(ResourceAccessException ex) {
            throw new DependencyException(HttpStatus.SERVICE_UNAVAILABLE,"Không thể kết nối Product Service. Vui lòng thử lại sau");
        } catch(RestClientException ex) {
            throw new DependencyException(HttpStatus.BAD_GATEWAY,"Product Service trả về lỗi không mong đợi");
        }
    }
}
