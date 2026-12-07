package vn.iotstar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.Date;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedGraphqlData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category laptop = categoryRepository.save(new Category(null, "Laptop", "fa-laptop"));
                Category phone = categoryRepository.save(new Category(null, "Điện thoại", "fa-mobile-screen"));
                Category fashion = categoryRepository.save(new Category(null, "Thời trang", "fa-shirt"));
                Category accessory = categoryRepository.save(new Category(null, "Phụ kiện", "fa-headphones"));
                categoryRepository.save(new Category(null, "Gia dụng", "fa-blender"));
                categoryRepository.save(new Category(null, "Sách & Văn phòng phẩm", "fa-book"));

                saveProduct(productRepository, "Laptop IBM ThinkPad W540", 10, 15500000, 5, "Laptop workstation bền bỉ", laptop);
                saveProduct(productRepository, "Laptop Asus Vivobook 15", 20, 12900000, 10, "Laptop mỏng nhẹ cho sinh viên", laptop);
                saveProduct(productRepository, "MacBook Air M3 13 inch", 8, 26900000, 3, "Hiệu năng cao, pin lâu", laptop);

                saveProduct(productRepository, "iPhone 15 Pro 128GB", 15, 24500000, 5, "Chip A17 Pro mạnh mẽ", phone);
                saveProduct(productRepository, "Samsung Galaxy S24", 18, 18900000, 8, "Màn hình AMOLED 120Hz", phone);
                saveProduct(productRepository, "Xiaomi Redmi Note 13", 30, 4800000, 0, "Pin 5000mAh, sạc nhanh", phone);

                saveProduct(productRepository, "Áo Sơ Mi Oxford Nam", 50, 350000, 10, "Vải Oxford thoáng mát", fashion);
                saveProduct(productRepository, "Quần Jeans Slim Fit", 40, 490000, 5, "Co giãn nhẹ, dễ phối đồ", fashion);

                saveProduct(productRepository, "Tai nghe Bluetooth Sony WH-1000XM5", 12, 7900000, 12, "Chống ồn chủ động hàng đầu", accessory);
                saveProduct(productRepository, "Chuột không dây Logitech MX Master 3S", 25, 2150000, 0, "Thiết kế công thái học", accessory);
            }
        };
    }

    private void saveProduct(ProductRepository repo, String name, int qty, double price, double discount, String desc, Category cat) {
        Product p = new Product();
        p.setProductName(name);
        p.setQuantity(qty);
        p.setUnitPrice(price);
        p.setDiscount(discount);
        p.setDescription(desc);
        p.setImages("https://via.placeholder.com/120x90?text=" + name.split(" ")[0]);
        p.setCreateDate(new Date());
        p.setStatus(1);
        p.setCategory(cat);
        repo.save(p);
    }
}
