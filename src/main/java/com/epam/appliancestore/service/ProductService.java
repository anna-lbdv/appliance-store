package com.epam.appliancestore.service;

import com.epam.appliancestore.dto.ProductCreateUpdateDto;
import com.epam.appliancestore.dto.ProductDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    ProductDto createProduct(ProductCreateUpdateDto createDto);
    ProductDto updateProduct(Long id, ProductCreateUpdateDto updateDto);
    ProductDto findById(Long id);
    Page<ProductDto> findAll(Pageable pageable);
    Page<ProductDto> searchByName(String name, Pageable pageable);
    Page<ProductDto> findByCategory(Long categoryId, Pageable pageable);
    List<ProductDto> findAllList();
}
