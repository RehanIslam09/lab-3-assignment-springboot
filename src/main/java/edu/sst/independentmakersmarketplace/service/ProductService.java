package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(
        ProductRepository productRepository,
        SellerProfileRepository sellerProfileRepository
    ) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        SellerProfile owner = getOwnerOrThrow(request.getOwnerId());
        Product product = new Product(
            request.getName().trim(),
            request.getDescription().trim(),
            ServiceSupport.trimTags(request.getTags()),
            owner
        );
        Product saved = productRepository.saveAndFlush(product);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size) {
        Pageable pageable = ServiceSupport.createPageable(page, size);
        Page<Product> result = productRepository.findAll(pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = getProductOrThrow(id);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getProductOrThrow(id);
        SellerProfile owner = getOwnerOrThrow(request.getOwnerId());

        product.setName(request.getName().trim());
        product.setDescription(request.getDescription().trim());
        product.setTags(ServiceSupport.trimTags(request.getTags()));
        product.setOwner(owner);

        Product saved = productRepository.saveAndFlush(product);
        return toResponse(saved);
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getProductOrThrow(id);

        if (request.isOwnerIdProvided()) {
            SellerProfile owner = getOwnerOrThrow(request.getOwnerId());
            product.setOwner(owner);
        }

        if (request.isNameProvided()) {
            product.setName(request.getName().trim());
        }

        if (request.isDescriptionProvided()) {
            product.setDescription(request.getDescription().trim());
        }

        if (request.isTagsProvided()) {
            product.setTags(ServiceSupport.trimTags(request.getTags()));
        }

        Product saved = productRepository.saveAndFlush(product);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceSupport.requireValidSearchTag(tag);
        Pageable pageable = ServiceSupport.createPageable(page, size);
        Page<Product> result = productRepository.findDistinctByTag(normalizedTag, pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new SellerProfileNotFoundException(ownerId);
        }
        Pageable pageable = ServiceSupport.createPageable(page, size);
        Page<Product> result = productRepository.findByOwner_Id(ownerId, pageable);
        return toPageResponse(result);
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private SellerProfile getOwnerOrThrow(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
            .orElseThrow(() -> new SellerProfileNotFoundException(ownerId));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getTags(),
            product.getOwner().getId()
        );
    }

    private ProductPageResponse toPageResponse(Page<Product> pageResult) {
        List<ProductResponse> content = pageResult.getContent().stream()
            .map(this::toResponse)
            .toList();
        boolean noMatches = pageResult.getTotalElements() == 0;
        boolean first = noMatches || pageResult.isFirst();
        boolean last = noMatches || pageResult.isLast();
        return new ProductPageResponse(
            content,
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements(),
            pageResult.getTotalPages(),
            first,
            last
        );
    }
}
