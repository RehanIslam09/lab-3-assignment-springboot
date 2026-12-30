package edu.sst.independentmakersmarketplace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ServiceUnitTest {

    @Mock
    private SellerProfileRepository sellerProfileRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private SellerProfileService sellerProfileService;

    @InjectMocks
    private ProductService productService;

    @Test
    void sellerProfileServiceDelegatesPaginationToRepositoryWithIdAscSort() {
        SellerProfile profile = new SellerProfile("Clay Shop", "clay@example.com", "Handmade ceramics.", List.of("ceramics"));
        profile.setId(1L);
        Page<SellerProfile> page = new PageImpl<>(List.of(profile), PageRequest.of(0, 10), 1);

        when(sellerProfileRepository.findAll(any(Pageable.class))).thenReturn(page);

        SellerProfilePageResponse response = sellerProfileService.findAll(0, 10);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(sellerProfileRepository).findAll(pageableCaptor.capture());
        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(0);
        assertThat(used.getPageSize()).isEqualTo(10);
        assertThat(used.getSort()).isEqualTo(Sort.by(Sort.Direction.ASC, "id"));
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1L);
    }

    @Test
    void productServiceDelegatesOwnerPaginationToRepository() {
        SellerProfile owner = new SellerProfile("Clay Shop", "clay@example.com", "Handmade ceramics.", List.of("ceramics"));
        owner.setId(7L);
        Product product = new Product("Bowl", "Hand-thrown bowl.", List.of("ceramics"), owner);
        product.setId(12L);
        Page<Product> page = new PageImpl<>(List.of(product), PageRequest.of(0, 5), 1);

        when(sellerProfileRepository.existsById(7L)).thenReturn(true);
        when(productRepository.findByOwner_Id(eq(7L), any(Pageable.class))).thenReturn(page);

        ProductPageResponse response = productService.findByOwnerId(7L, 0, 5);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository).findByOwner_Id(eq(7L), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.ASC, "id"));
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getOwnerId()).isEqualTo(7L);
    }

    @Test
    void sellerProfileServiceTranslatesDataIntegrityViolationToDuplicateEmailException() {
        when(sellerProfileRepository.findByEmailIgnoreCase("dup@example.com")).thenReturn(Optional.empty());
        when(sellerProfileRepository.saveAndFlush(any(SellerProfile.class)))
            .thenThrow(new DataIntegrityViolationException("Unique index violation"));

        var request = new edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest(
            "Dup Shop",
            "dup@example.com",
            "Handmade ceramics studio.",
            List.of("ceramics")
        );

        assertThatThrownBy(() -> sellerProfileService.create(request))
            .isInstanceOf(DuplicateSellerProfileEmailException.class);
    }

    @Test
    void productServiceThrowsNotFoundForMissingOwnerOnByOwnerLookup() {
        when(sellerProfileRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> productService.findByOwnerId(404L, 0, 10))
            .isInstanceOf(SellerProfileNotFoundException.class);
    }

    @Test
    void serviceSupportRejectsInvalidPaginationBounds() {
        assertThatThrownBy(() -> sellerProfileService.findAll(-1, 10))
            .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> sellerProfileService.findAll(0, 101))
            .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> productService.searchByTag("   ", 0, 10))
            .isInstanceOf(InvalidRequestException.class);
    }
}
