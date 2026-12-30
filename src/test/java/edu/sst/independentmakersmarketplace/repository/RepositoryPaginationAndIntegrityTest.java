package edu.sst.independentmakersmarketplace.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class RepositoryPaginationAndIntegrityTest {

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void databaseUniqueConstraintRejectsCaseInsensitiveDuplicateEmail() {
        sellerProfileRepository.saveAndFlush(
            new SellerProfile("Shop A", "CeramicMaker@Example.com", "Fine ceramics studio.", List.of("ceramics"))
        );

        assertThatThrownBy(() -> sellerProfileRepository.saveAndFlush(
            new SellerProfile("Shop B", "ceramicmaker@example.com", "Another studio.", List.of("clay"))
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void productCannotBePersistedWithoutOwner() {
        Product orphan = new Product("Orphan Vase", "Vase without an owner.", List.of("ceramics"), null);

        assertThatThrownBy(() -> productRepository.saveAndFlush(orphan))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void repositoryPageableQueriesReturnDistinctRecordsAndAccurateTotals() {
        SellerProfile owner1 = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Shop 1", "s1@example.com", "Ceramics studio 1.", List.of("ceramics", "CERAMICS"))
        );
        SellerProfile owner2 = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Shop 2", "s2@example.com", "Ceramics studio 2.", List.of("ceramics", "pottery"))
        );
        sellerProfileRepository.saveAndFlush(
            new SellerProfile("Shop 3", "s3@example.com", "Woodwork studio 3.", List.of("woodwork"))
        );

        Page<SellerProfile> profilePage = sellerProfileRepository.findDistinctByTag(
            "ceramics",
            PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "id"))
        );
        assertThat(profilePage.getTotalElements()).isEqualTo(2);
        assertThat(profilePage.getTotalPages()).isEqualTo(2);
        assertThat(profilePage.getContent()).hasSize(1);
        assertThat(profilePage.getContent().get(0).getId()).isEqualTo(owner1.getId());

        Product p1 = productRepository.saveAndFlush(
            new Product("Mug 1", "Stoneware mug 1.", List.of("ceramics", "Ceramics"), owner1)
        );
        Product p2 = productRepository.saveAndFlush(
            new Product("Bowl 2", "Stoneware bowl 2.", List.of("ceramics"), owner1)
        );
        productRepository.saveAndFlush(
            new Product("Tray 3", "Walnut serving tray.", List.of("woodwork"), owner2)
        );

        Page<Product> productTagPage = productRepository.findDistinctByTag(
            "ceramics",
            PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id"))
        );
        assertThat(productTagPage.getTotalElements()).isEqualTo(2);
        assertThat(productTagPage.getContent()).extracting(Product::getId).containsExactly(p1.getId(), p2.getId());

        Page<Product> byOwnerPage = productRepository.findByOwner_Id(
            owner1.getId(),
            PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "id"))
        );
        assertThat(byOwnerPage.getTotalElements()).isEqualTo(2);
        assertThat(byOwnerPage.getTotalPages()).isEqualTo(2);
        assertThat(byOwnerPage.getContent().get(0).getId()).isEqualTo(p1.getId());
    }
}
