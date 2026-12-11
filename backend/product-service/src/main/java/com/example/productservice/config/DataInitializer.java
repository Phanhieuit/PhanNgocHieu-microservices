package com.example.productservice.config;
import com.example.productservice.entity.*;
import com.example.productservice.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Component @ConditionalOnProperty(name="app.seed-data",havingValue="true")
public class DataInitializer implements CommandLineRunner {
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductRepository products;
    public DataInitializer(CategoryRepository categories,BrandRepository brands,ProductRepository products) { this.categories=categories;this.brands=brands;this.products=products; }
    @Override @Transactional public void run(String... args) {
        if(categories.count()>0 || brands.count()>0 || products.count()>0) return;
        var c=categories.saveAll(List.of(new Category("Chuột & lót chuột","Thoải mái mỗi thao tác"),new Category("Bàn phím","Cho từng dòng ý tưởng"),new Category("Màn hình","Mở rộng góc nhìn"),new Category("Kết nối & lưu trữ","Kết nối mọi thiết bị"),new Category("Âm thanh & hình ảnh","Cho mọi cuộc trò chuyện")));
        var b=brands.saveAll(List.of(new Brand("Logitech","Thiết bị ngoại vi"),new Brand("Dell","Màn hình và phụ kiện"),new Brand("Samsung","Thiết bị lưu trữ"),new Brand("Keychron","Bàn phím cơ"),new Brand("Anker","Kết nối và phụ kiện")));
        String[][] rows={
            {"Mouse Pebble","150000","50","Chuột không dây gọn nhẹ, vừa vặn trong lòng bàn tay.","0","0","mouse"},
            {"Keyboard K3","1250000","35","Bàn phím cơ thanh mảnh, cảm giác gõ thoải mái.","1","3","keyboard"},
            {"Monitor 24 Full HD","2500000","20","Màn hình 24 inch cho không gian làm việc rõ nét.","2","1","monitor"},
            {"Laptop Stand","320000","40","Giá đỡ laptop bằng hợp kim nhôm, nâng tầm nhìn.","2","1","stand"},
            {"USB-C Hub 6 in 1","450000","30","Bộ chuyển đổi đa năng cho bàn làm việc gọn gàng.","3","4","hub"},
            {"Webcam HD 1080p","680000","25","Hình ảnh rõ nét cho cuộc họp và học trực tuyến.","4","0","webcam"},
            {"Headset Studio","890000","18","Tai nghe chụp tai có micro, đệm tai mềm mại.","4","0","headset"},
            {"Mouse Pad XL","120000","60","Lót chuột khổ lớn, bề mặt mịn và đế chống trượt.","0","0","mousepad"},
            {"External SSD 1TB","2150000","15","Ổ cứng di động SSD 1TB, kết nối USB 3.2.","3","2","ssd"},
            {"Mechanical Switches","350000","100","Bộ 35 switch bàn phím cơ cho trải nghiệm gõ riêng.","1","3","switches"}
        };
        for(var row:rows) { Product p=new Product(row[0],new BigDecimal(row[1]),Integer.valueOf(row[2]),row[3],c.get(Integer.parseInt(row[4])),b.get(Integer.parseInt(row[5])));p.getImages().add(new ProductImage("/catalog/"+row[6]+".svg",true,p));products.save(p); }
    }
}
