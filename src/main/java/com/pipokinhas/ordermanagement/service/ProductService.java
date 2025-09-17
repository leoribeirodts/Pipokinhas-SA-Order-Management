package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.ProductRequestDTO;
import com.pipokinhas.ordermanagement.dto.ProductResponseDTO;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.exception.ProductNotFoundException;
import com.pipokinhas.ordermanagement.exception.InsufficientStockException;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ProductService(ProductRepository productRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
        if (productRequestDTO == null) {
            throw new NullPointerException("ProductRequestDTO must not be null");
        }
        Product product = modelMapper.map(productRequestDTO, Product.class);
        Product savedProduct = productRepository.save(product);

        return modelMapper.map(savedProduct, ProductResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        return modelMapper.map(product, ProductResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> findAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(product -> modelMapper.map(product, ProductResponseDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> findAvailableProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAvailableProducts(pageable);
        return products.map(product -> modelMapper.map(product, ProductResponseDTO.class));
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO productRequestDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        modelMapper.map(productRequestDTO, existingProduct);
        Product updatedProduct = productRepository.save(existingProduct);

        return modelMapper.map(updatedProduct, ProductResponseDTO.class);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public void updateStock(Long productId, Integer quantityToReduce) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        if (product.getStock() < quantityToReduce) {
            throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName() +
                            ". Available: " + product.getStock() + ", Required: " + quantityToReduce);
        }

        product.setStock(product.getStock() - quantityToReduce);
        productRepository.save(product);
    }
}