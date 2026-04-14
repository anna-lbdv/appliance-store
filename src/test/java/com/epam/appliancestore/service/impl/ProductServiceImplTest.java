package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.ProductCreateUpdateDto;
import com.epam.appliancestore.dto.ProductDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.Category;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.repository.CategoryRepository;
import com.epam.appliancestore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private GenericMapper mapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductCreateUpdateDto createDto;
    private Category category;

    @BeforeEach
    void setUp() {
        createDto = new ProductCreateUpdateDto();
        createDto.setName("Test Product");
        createDto.setPrice(BigDecimal.valueOf(100.0));
        createDto.setStockQuantity(10);
        createDto.setCategoryId(1L);

        category = new Category();
        category.setId(1L);
        category.setName("Electronics");
    }

    @Test
    void createProduct_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        
        Product savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("Test Product");
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductDto expectedDto = ProductDto.builder()
            .id(1L)
            .name("Test Product")
            .description("Description")
            .price(BigDecimal.valueOf(100.0))
            .stockQuantity(10)
            .build();
        when(mapper.toProductDto(any(Product.class))).thenReturn(expectedDto);

        ProductDto result = productService.createProduct(createDto);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_CategoryNotFound() {
        when(categoryRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(createDto));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void searchByName_Success() {
        PageRequest pageable = PageRequest.of(0, 10);
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        
        Page<Product> page = new PageImpl<>(Collections.singletonList(product));
        when(productRepository.searchByNameOrBrand("Test", pageable)).thenReturn(page);
        
        ProductDto dto = ProductDto.builder()
            .id(1L)
            .name("Test Product")
            .description("Description")
            .price(BigDecimal.valueOf(100.0))
            .stockQuantity(10)
            .build();
        when(mapper.toProductDto(any(Product.class))).thenReturn(dto);

        Page<ProductDto> result = productService.searchByName("Test", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Product", result.getContent().get(0).getName());
    }
}
