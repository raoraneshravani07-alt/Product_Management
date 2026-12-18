package com.assignment.productorders;

import com.assignment.productorders.model.Category;
import com.assignment.productorders.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class CategoryDataInitializerTest {
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final CategoryDataInitializer initializer = new CategoryDataInitializer(categories);

    @Test
    void seedsDefaultCategoriesWhenNoneExist() throws Exception {
        when(categories.count()).thenReturn(0L);

        initializer.run(mock(ApplicationArguments.class));

        verify(categories).saveAll(anyList());
    }

    @Test
    void preservesExistingCategories() throws Exception {
        when(categories.count()).thenReturn(1L);

        initializer.run(mock(ApplicationArguments.class));

        verify(categories, never()).saveAll(anyList());
    }
}
