package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class ServiceSupport {

    static final int MAX_PAGE_SIZE = 100;

    private ServiceSupport() {
    }

    static Pageable createPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("Page index must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    static List<String> trimTags(List<String> tags) {
        if (tags == null) {
            throw new InvalidRequestException("Category tags are required");
        }
        return tags.stream()
            .map(tag -> {
                if (tag == null || tag.trim().isEmpty()) {
                    throw new InvalidRequestException("Tag must not be blank");
                }
                return tag.trim();
            })
            .toList();
    }

    static String requireValidSearchTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new InvalidRequestException("Search tag must not be blank");
        }
        String trimmed = tag.trim();
        if (trimmed.length() > 40) {
            throw new InvalidRequestException("Search tag must not exceed 40 characters after trimming");
        }
        return trimmed;
    }
}
