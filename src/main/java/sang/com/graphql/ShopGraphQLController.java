package sang.com.graphql;

import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import sang.com.domain.AppUser;
import sang.com.domain.Category;
import sang.com.domain.Product;
import sang.com.repo.AppUserRepository;
import sang.com.repo.CategoryRepository;
import sang.com.repo.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ShopGraphQLController {

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final AppUserRepository userRepo;

    // ===== QUERIES (tùy chọn, nhưng hữu ích để test nhanh) =====
    @QueryMapping
    public List<Product> products() { return productRepo.findAll(); }

    @QueryMapping
    public List<Product> productsByPriceAsc() { return productRepo.findAllByOrderByPriceAsc(); }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepo.findByCategory_IdOrderByIdAsc(categoryId);
    }

    @QueryMapping
    public List<Category> categories() { return categoryRepo.findAll(); }

    @QueryMapping
    public List<AppUser> users() { return userRepo.findAll(); }

    // Resolve field lồng (nếu cần)
    @SchemaMapping(typeName = "Product", field = "category")
    public Category category(Product product) {
        // product.getCategory() có thể là proxy lazy; đảm bảo trả về entity đầy đủ
        return categoryRepo.findById(product.getCategory().getId()).orElse(null);
    }

    // ===== MUTATIONS (CRUD Product) =====
    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category cat = categoryRepo.findById(input.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Product p = Product.builder()
                .name(input.name())
                .price(BigDecimal.valueOf(input.price()))
                .category(cat)
                .build();
        return productRepo.save(p);
    }

    @MutationMapping
    public Product updateProduct(@Argument ProductInput input) {
        Product p = productRepo.findById(input.id())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        p.setName(input.name());
        p.setPrice(BigDecimal.valueOf(input.price()));
        if (input.categoryId() != null) {
            Category cat = categoryRepo.findById(input.categoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            p.setCategory(cat);
        }
        return productRepo.save(p);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        productRepo.deleteById(id);
        return true;
    }

    // ===== MUTATIONS (CRUD User) =====
    @MutationMapping
    public AppUser createUser(@Argument AppUserInput input) {
        AppUser u = AppUser.builder()
                .username(input.username())
                .email(input.email())
                .build();
        return userRepo.save(u);
    }

    @MutationMapping
    public AppUser updateUser(@Argument AppUserInput input) {
        AppUser u = userRepo.findById(input.id())
                .orElseThrow(() -> new RuntimeException("User not found"));
        u.setUsername(input.username());
        u.setEmail(input.email());
        return userRepo.save(u);
    }

    @MutationMapping
    public Boolean deleteUser(@Argument Long id) {
        userRepo.deleteById(id);
        return true;
    }

    // ===== GraphQL input records (nên để static trong class) =====
    public record ProductInput(Long id, String name, Double price, Long categoryId) {}
    public record AppUserInput(Long id, String username, String email) {}
}
