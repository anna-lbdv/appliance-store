package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.ProductCreateUpdateDto;
import com.epam.appliancestore.dto.ProductDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.Category;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.repository.CategoryRepository;
import com.epam.appliancestore.repository.ProductRepository;
import com.epam.appliancestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final GenericMapper mapper;

    @Override
    @Transactional
    public ProductDto createProduct(ProductCreateUpdateDto createDto) {
        log.info("Creating a new product: {}", createDto.getName());
        Category category = categoryRepository.findById(createDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = new Product();
        product.setName(createDto.getName());
        product.setDescription(createDto.getDescription());
        product.setPrice(createDto.getPrice());
        product.setStockQuantity(createDto.getStockQuantity());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);
        return mapper.toProductDto(savedProduct);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long id, ProductCreateUpdateDto updateDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Category category = categoryRepository.findById(updateDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(updateDto.getName());
        product.setDescription(updateDto.getDescription());
        product.setPrice(updateDto.getPrice());
        product.setStockQuantity(updateDto.getStockQuantity());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);
        log.info("Successfully updated product with ID: {}", id);
        return mapper.toProductDto(updatedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        return productRepository.findById(id)
                .map(mapper::toProductDto)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> findAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(mapper::toProductDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> searchByName(String name, Pageable pageable) {
        return productRepository.searchByNameOrBrand(name, pageable)
                .map(mapper::toProductDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategory_Id(categoryId, pageable)
                .map(mapper::toProductDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> findAllList() {
        return productRepository.findAll().stream()
                .map(mapper::toProductDto)
                .collect(Collectors.toList());
    }
}
