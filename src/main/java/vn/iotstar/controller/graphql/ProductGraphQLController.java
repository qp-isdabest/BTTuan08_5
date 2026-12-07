package vn.iotstar.controller.graphql;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPage;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.Date;
import java.util.List;

@Controller
public class ProductGraphQLController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public ProductGraphQLController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Product> allProductsSortedByPriceAsc() {
        return productRepository.findAllByOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryCategoryIdOrderByUnitPriceAsc(categoryId);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public ProductPage products(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        int pageIndex = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.ASC, "productId"));

        Page<Product> result;
        if (StringUtils.hasText(keyword)) {
            result = productRepository.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            result = productRepository.findAll(pageable);
        }

        return new ProductPage(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với id: " + input.getCategoryId()));

        Product product = new Product();
        product.setProductName(input.getProductName().trim());
        product.setQuantity(input.getQuantity());
        product.setUnitPrice(input.getUnitPrice());
        product.setImages(input.getImages());
        product.setDescription(input.getDescription() != null ? input.getDescription() : "");
        product.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        product.setStatus(input.getStatus() != null ? input.getStatus() : 1);
        product.setCreateDate(new Date());
        product.setCategory(category);
        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product với id: " + id));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với id: " + input.getCategoryId()));

        existing.setProductName(input.getProductName().trim());
        existing.setQuantity(input.getQuantity());
        existing.setUnitPrice(input.getUnitPrice());
        existing.setImages(input.getImages());
        existing.setDescription(input.getDescription() != null ? input.getDescription() : "");
        existing.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        existing.setStatus(input.getStatus() != null ? input.getStatus() : 1);
        existing.setCategory(category);
        return productRepository.save(existing);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }
}
