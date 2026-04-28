package com.secondhand.init;

import com.secondhand.enums.InspectionStatus;
import com.secondhand.enums.ProductCondition;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.Product;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final InMemoryStorage storage;
    
    public DataInitializer(InMemoryStorage storage) {
        this.storage = storage;
    }
    
    @Override
    public void run(String... args) {
        initUsers();
        initProducts();
    }
    
    private void initUsers() {
        User seller1 = User.builder()
                .id(IdGenerator.generateUUID())
                .username("seller001")
                .password("123456")
                .nickname("数码卖家小王")
                .avatar("https://picsum.photos/200/200?random=1")
                .balance(new BigDecimal("10000.00"))
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        User seller2 = User.builder()
                .id(IdGenerator.generateUUID())
                .username("seller002")
                .password("123456")
                .nickname("二手达人小李")
                .avatar("https://picsum.photos/200/200?random=2")
                .balance(new BigDecimal("5000.00"))
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        User buyer1 = User.builder()
                .id(IdGenerator.generateUUID())
                .username("buyer001")
                .password("123456")
                .nickname("买家小张")
                .avatar("https://picsum.photos/200/200?random=3")
                .balance(new BigDecimal("20000.00"))
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        User buyer2 = User.builder()
                .id(IdGenerator.generateUUID())
                .username("buyer002")
                .password("123456")
                .nickname("买家小刘")
                .avatar("https://picsum.photos/200/200?random=4")
                .balance(new BigDecimal("15000.00"))
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        storage.getUsers().put(seller1.getId(), seller1);
        storage.getUsers().put(seller2.getId(), seller2);
        storage.getUsers().put(buyer1.getId(), buyer1);
        storage.getUsers().put(buyer2.getId(), buyer2);
        
        System.out.println("=== Test Users ===");
        System.out.println("Seller 1: ID=" + seller1.getId() + ", Name=" + seller1.getNickname());
        System.out.println("Seller 2: ID=" + seller2.getId() + ", Name=" + seller2.getNickname());
        System.out.println("Buyer 1: ID=" + buyer1.getId() + ", Name=" + buyer1.getNickname());
        System.out.println("Buyer 2: ID=" + buyer2.getId() + ", Name=" + buyer2.getNickname());
    }
    
    private void initProducts() {
        User seller1 = storage.getUsers().values().stream()
                .filter(u -> "seller001".equals(u.getUsername()))
                .findFirst()
                .orElse(null);
        
        User seller2 = storage.getUsers().values().stream()
                .filter(u -> "seller002".equals(u.getUsername()))
                .findFirst()
                .orElse(null);
        
        if (seller1 == null || seller2 == null) {
            return;
        }
        
        Product product1 = Product.builder()
                .id(IdGenerator.generateUUID())
                .sellerId(seller1.getId())
                .title("iPhone 13 Pro Max 256GB 远峰蓝色")
                .description("自用iPhone 13 Pro Max，256GB远峰蓝，外观9成新，无磕碰划痕，电池健康度87%，所有功能正常，配件齐全带原装盒子。")
                .images(Arrays.asList(
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2013%20Pro%20Max%20smartphone%20blue%20color%20front%20view&image_size=square",
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2013%20Pro%20Max%20smartphone%20back%20view&image_size=square",
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%20original%20box%20and%20accessories&image_size=square"
                ))
                .price(new BigDecimal("5999.00"))
                .condition(ProductCondition.EXCELLENT)
                .brand("Apple")
                .model("iPhone 13 Pro Max")
                .category("手机数码")
                .needInspection(true)
                .inspectionStatus(InspectionStatus.NOT_REQUIRED)
                .stockStatus(StockStatus.IN_STOCK)
                .quantity(1)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .deleted(false)
                .build();
        
        Product product2 = Product.builder()
                .id(IdGenerator.generateUUID())
                .sellerId(seller1.getId())
                .title("MacBook Pro 14寸 M1 Pro 芯片 16GB+512GB")
                .description("公司配的MacBook Pro 14寸，M1 Pro芯片，16GB内存，512GB固态，使用一年多，成色很新，续航强劲。")
                .images(Arrays.asList(
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20silver&image_size=square",
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%20open%20view&image_size=square"
                ))
                .price(new BigDecimal("9999.00"))
                .condition(ProductCondition.LIKE_NEW)
                .brand("Apple")
                .model("MacBook Pro 14")
                .category("笔记本电脑")
                .needInspection(true)
                .inspectionStatus(InspectionStatus.NOT_REQUIRED)
                .stockStatus(StockStatus.IN_STOCK)
                .quantity(1)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .deleted(false)
                .build();
        
        Product product3 = Product.builder()
                .id(IdGenerator.generateUUID())
                .sellerId(seller2.getId())
                .title("索尼WH-1000XM4 无线降噪耳机")
                .description("索尼旗舰降噪耳机，降噪效果一流，音质出色，成色95新，配件齐全。")
                .images(Arrays.asList(
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM4%20wireless%20headphones%20black&image_size=square"
                ))
                .price(new BigDecimal("1299.00"))
                .condition(ProductCondition.EXCELLENT)
                .brand("Sony")
                .model("WH-1000XM4")
                .category("耳机音响")
                .needInspection(false)
                .inspectionStatus(InspectionStatus.NOT_REQUIRED)
                .stockStatus(StockStatus.IN_STOCK)
                .quantity(1)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .deleted(false)
                .build();
        
        Product product4 = Product.builder()
                .id(IdGenerator.generateUUID())
                .sellerId(seller2.getId())
                .title("任天堂Switch OLED 白色版")
                .description("Switch OLED白色版，屏幕效果好，续航长，附带3个游戏卡带，一起打包出售。")
                .images(Arrays.asList(
                        "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Nintendo%20Switch%20OLED%20white%20gaming%20console&image_size=square"
                ))
                .price(new BigDecimal("2199.00"))
                .condition(ProductCondition.GOOD)
                .brand("Nintendo")
                .model("Switch OLED")
                .category("游戏设备")
                .needInspection(false)
                .inspectionStatus(InspectionStatus.NOT_REQUIRED)
                .stockStatus(StockStatus.IN_STOCK)
                .quantity(1)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .deleted(false)
                .build();
        
        storage.getProducts().put(product1.getId(), product1);
        storage.getProducts().put(product2.getId(), product2);
        storage.getProducts().put(product3.getId(), product3);
        storage.getProducts().put(product4.getId(), product4);
        
        System.out.println("=== Test Products ===");
        System.out.println("Product 1: ID=" + product1.getId() + ", Title=" + product1.getTitle());
        System.out.println("Product 2: ID=" + product2.getId() + ", Title=" + product2.getTitle());
        System.out.println("Product 3: ID=" + product3.getId() + ", Title=" + product3.getTitle());
        System.out.println("Product 4: ID=" + product4.getId() + ", Title=" + product4.getTitle());
    }
}