package com.example.demo;

import com.example.demo.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Product> productPage = productRepository.findAll(pageable);
        List<ProductResponse> content = productPage.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(
                content,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public ProductResponse getOne(long id) {
        return productRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findLowStock(int below) {
        return productRepository.findByStockLessThan(below).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Supplier supplier = resolveSupplier(request.supplierId());
        Product product = new Product(
                request.sku(),
                request.name(),
                request.category(),
                request.price(),
                request.stock(),
                supplier
        );
        Product saved = productRepository.save(product);
        log.info("Created product id={} sku={}", saved.getId(), saved.getSku());
        return toResponse(saved);
    }

    @Transactional
    public Optional<ProductResponse> update(long id, ProductRequest request) {
        return productRepository.findById(id)
                .map(existing -> {
                    Supplier supplier = resolveSupplier(request.supplierId());
                    existing.setSku(request.sku());
                    existing.setName(request.name());
                    existing.setCategory(request.category());
                    existing.setPrice(request.price());
                    existing.setStock(request.stock());
                    existing.setSupplier(supplier);
                    Product saved = productRepository.save(existing);
                    return toResponse(saved);
                });
    }

    @Transactional
    public boolean delete(long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private Supplier resolveSupplier(Long supplierId) {
        if (supplierId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "supplierId is required");
        }
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Supplier not found with id: " + supplierId
                ));
    }

    private ProductResponse toResponse(Product product) {
        Supplier supplier = product.getSupplier();
        Long supplierId = supplier != null ? supplier.getId() : null;
        String supplierName = supplier != null ? supplier.getName() : null;
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                supplierId,
                supplierName
        );
    }
}
