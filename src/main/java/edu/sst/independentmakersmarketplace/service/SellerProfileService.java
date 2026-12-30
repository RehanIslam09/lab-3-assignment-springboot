package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String trimmedEmail = request.getEmail().trim();
        ensureEmailAvailable(trimmedEmail, null);

        SellerProfile profile = new SellerProfile(
            request.getShopName().trim(),
            trimmedEmail,
            request.getShopDescription().trim(),
            ServiceSupport.trimTags(request.getTags())
        );

        SellerProfile saved = saveWithDuplicateProtection(profile, trimmedEmail);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = ServiceSupport.createPageable(page, size);
        Page<SellerProfile> result = sellerProfileRepository.findAll(pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        SellerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getProfileOrThrow(id);
        String trimmedEmail = request.getEmail().trim();
        ensureEmailAvailable(trimmedEmail, id);

        profile.setShopName(request.getShopName().trim());
        profile.setEmail(trimmedEmail);
        profile.setShopDescription(request.getShopDescription().trim());
        profile.setTags(ServiceSupport.trimTags(request.getTags()));

        SellerProfile saved = saveWithDuplicateProtection(profile, trimmedEmail);
        return toResponse(saved);
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getProfileOrThrow(id);

        String targetEmail = profile.getEmail();
        if (request.isEmailProvided()) {
            targetEmail = request.getEmail().trim();
            ensureEmailAvailable(targetEmail, id);
            profile.setEmail(targetEmail);
        }

        if (request.isShopNameProvided()) {
            profile.setShopName(request.getShopName().trim());
        }

        if (request.isShopDescriptionProvided()) {
            profile.setShopDescription(request.getShopDescription().trim());
        }

        if (request.isTagsProvided()) {
            profile.setTags(ServiceSupport.trimTags(request.getTags()));
        }

        SellerProfile saved = saveWithDuplicateProtection(profile, targetEmail);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceSupport.requireValidSearchTag(tag);
        Pageable pageable = ServiceSupport.createPageable(page, size);
        Page<SellerProfile> result = sellerProfileRepository.findDistinctByTag(normalizedTag, pageable);
        return toPageResponse(result);
    }

    private SellerProfile getProfileOrThrow(Long id) {
        return sellerProfileRepository.findById(id)
            .orElseThrow(() -> new SellerProfileNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        sellerProfileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new DuplicateSellerProfileEmailException(email);
            }
        });
    }

    private SellerProfile saveWithDuplicateProtection(SellerProfile profile, String email) {
        try {
            return sellerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSellerProfileEmailException(email);
        }
    }

    private SellerProfileResponse toResponse(SellerProfile profile) {
        return new SellerProfileResponse(
            profile.getId(),
            profile.getShopName(),
            profile.getEmail(),
            profile.getShopDescription(),
            profile.getTags()
        );
    }

    private SellerProfilePageResponse toPageResponse(Page<SellerProfile> pageResult) {
        List<SellerProfileResponse> content = pageResult.getContent().stream()
            .map(this::toResponse)
            .toList();
        boolean noMatches = pageResult.getTotalElements() == 0;
        boolean first = noMatches || pageResult.isFirst();
        boolean last = noMatches || pageResult.isLast();
        return new SellerProfilePageResponse(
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
