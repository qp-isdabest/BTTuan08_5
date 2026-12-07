package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.Product;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Hiển thị tất cả product có price từ thấp đến cao
    List<Product> findAllByOrderByUnitPriceAsc();

    // Lấy tất cả product của 01 category (sắp xếp theo giá tăng dần)
    List<Product> findByCategoryCategoryIdOrderByUnitPriceAsc(Long categoryId);

    // Tìm kiếm có phân trang trên bảng product
    Page<Product> findByProductNameContainingIgnoreCase(String keyword, Pageable pageable);
}
