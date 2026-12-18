package com.assignment.productorders;

import com.assignment.productorders.model.Category;
import com.assignment.productorders.repository.CategoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryDataInitializer implements ApplicationRunner {
    private final CategoryRepository categories;

    public CategoryDataInitializer(CategoryRepository categories) {
        this.categories = categories;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (categories.count() == 0) {
            categories.saveAll(List.of(
                    new Category("Electronics", "Phones, computers, and other electronic devices"),
                    new Category("Clothing", "Apparel and accessories"),
                    new Category("Home & Kitchen", "Furniture, decor, and kitchen essentials"),
                    new Category("Books", "Books and other reading materials"),
                    new Category("Sports & Outdoors", "Sports equipment and outdoor gear")
            ));
        }
    }
}
