package vn.iotstar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GraphQLApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode executeGraphQL(String query, Map<String, Object> variables) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("query", query, "variables", variables));
        MvcResult result = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertNull(root.get("errors"), "GraphQL errors: " + root.toPrettyString());
        return root.get("data");
    }

    @Test
    void allProductsSortedByPriceAscReturnsAscendingOrder() throws Exception {
        JsonNode data = executeGraphQL(
                "query { allProductsSortedByPriceAsc { productId productName unitPrice category { categoryId categoryName } } }",
                Map.of());
        JsonNode list = data.get("allProductsSortedByPriceAsc");
        assertTrue(list.isArray() && list.size() >= 10);
        double prev = -1;
        for (JsonNode p : list) {
            double price = p.get("unitPrice").asDouble();
            assertTrue(price >= prev, "Expected ascending price order");
            prev = price;
        }
    }

    @Test
    void productsByCategoryFiltersCorrectly() throws Exception {
        JsonNode cats = executeGraphQL("query { allCategories { categoryId categoryName } }", Map.of())
                .get("allCategories");
        assertTrue(cats.size() > 0);
        String catId = cats.get(0).get("categoryId").asText();

        JsonNode data = executeGraphQL(
                "query($cid: ID!) { productsByCategory(categoryId: $cid) { productId productName category { categoryId } } }",
                Map.of("cid", catId));
        JsonNode products = data.get("productsByCategory");
        assertTrue(products.size() > 0);
        for (JsonNode p : products) {
            assertEquals(catId, p.get("category").get("categoryId").asText());
        }
    }

    @Test
    void categoriesAndProductsSearchWithPagination() throws Exception {
        JsonNode catPage = executeGraphQL(
                "query($kw: String, $p: Int, $s: Int) { categories(keyword: $kw, page: $p, size: $s) { content { categoryId categoryName } totalElements totalPages pageNumber pageSize } }",
                Map.of("kw", "", "p", 0, "s", 3)).get("categories");
        assertEquals(3, catPage.get("content").size());
        assertTrue(catPage.get("totalPages").asInt() >= 2);

        JsonNode prodSearch = executeGraphQL(
                "query($kw: String, $p: Int, $s: Int) { products(keyword: $kw, page: $p, size: $s) { content { productId productName } totalElements } }",
                Map.of("kw", "Laptop", "p", 0, "s", 5)).get("products");
        assertTrue(prodSearch.get("totalElements").asInt() >= 2);
        for (JsonNode p : prodSearch.get("content")) {
            assertTrue(p.get("productName").asText().toLowerCase().contains("laptop"));
        }
    }

    @Test
    void categoryAndProductCrudMutationsWork() throws Exception {
        // Create category
        JsonNode createdCat = executeGraphQL(
                "mutation($input: CategoryInput!) { createCategory(input: $input) { categoryId categoryName icon } }",
                Map.of("input", Map.of("categoryName", "Test Cat GraphQL", "icon", "fa-star")))
                .get("createCategory");
        String catId = createdCat.get("categoryId").asText();
        assertEquals("Test Cat GraphQL", createdCat.get("categoryName").asText());

        // Update category
        JsonNode updatedCat = executeGraphQL(
                "mutation($id: ID!, $input: CategoryInput!) { updateCategory(id: $id, input: $input) { categoryId categoryName } }",
                Map.of("id", catId, "input", Map.of("categoryName", "Test Cat Updated", "icon", "fa-check")))
                .get("updateCategory");
        assertEquals("Test Cat Updated", updatedCat.get("categoryName").asText());

        // Create product in new category
        JsonNode createdProd = executeGraphQL(
                "mutation($input: ProductInput!) { createProduct(input: $input) { productId productName unitPrice category { categoryId } } }",
                Map.of("input", Map.of(
                        "productName", "GraphQL Test Product",
                        "quantity", 12,
                        "unitPrice", 99000.0,
                        "discount", 5.0,
                        "description", "Mô tả test",
                        "status", 1,
                        "categoryId", catId)))
                .get("createProduct");
        String prodId = createdProd.get("productId").asText();
        assertEquals("GraphQL Test Product", createdProd.get("productName").asText());

        // Update product
        JsonNode updatedProd = executeGraphQL(
                "mutation($id: ID!, $input: ProductInput!) { updateProduct(id: $id, input: $input) { productId productName unitPrice } }",
                Map.of("id", prodId, "input", Map.of(
                        "productName", "GraphQL Test Product Updated",
                        "quantity", 20,
                        "unitPrice", 150000.0,
                        "discount", 10.0,
                        "description", "Mô tả mới",
                        "status", 1,
                        "categoryId", catId)))
                .get("updateProduct");
        assertEquals("GraphQL Test Product Updated", updatedProd.get("productName").asText());

        // Delete product & category
        assertTrue(executeGraphQL("mutation($id: ID!) { deleteProduct(id: $id) }", Map.of("id", prodId))
                .get("deleteProduct").asBoolean());
        assertTrue(executeGraphQL("mutation($id: ID!) { deleteCategory(id: $id) }", Map.of("id", catId))
                .get("deleteCategory").asBoolean());
    }

    @Test
    void thymeleafAjaxViewsRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("allProductsSortedByPriceAsc")))
                .andExpect(content().string(containsString("productsByCategory")));

        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("createCategory")));

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("createProduct")));
    }
}
