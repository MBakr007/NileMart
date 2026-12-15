package org.route.nilemartspringboot.brand.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.brand.dto.AddBrandRequest;
import org.route.nilemartspringboot.brand.dto.BrandResponse;
import org.route.nilemartspringboot.brand.exception.BrandException;
import org.route.nilemartspringboot.brand.mapper.BrandMapper;
import org.route.nilemartspringboot.brand.model.Brand;
import org.route.nilemartspringboot.brand.repository.BrandRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    public BrandService(BrandRepository brandRepository, BrandMapper brandMapper) {
        this.brandRepository = brandRepository;
        this.brandMapper = brandMapper;
    }

    /** Finds the active brands, sorted by name. */
    public List<BrandResponse> getActiveBrands() {
        log.info("start getting active brands");
        return brandRepository.findByActiveTrue(Sort.by("name")).stream()
                .map(brandMapper::toBrandResponse)
                .toList();
    }

    /**
     * Saves a new, active brand.
     *
     * @throws BrandException with {@link HttpStatus#CONFLICT} if the name or slug is already used
     */
    @Transactional
    public BrandResponse addBrand(AddBrandRequest request) {
        log.info("start adding brand with name: {}", request.getName());
        if (brandRepository.existsByNameIgnoreCase(request.getName().trim())) {
            log.warn("brand name: {} is already used", request.getName());
            throw new BrandException("Brand name is already used", HttpStatus.CONFLICT);
        }
        if (brandRepository.existsBySlug(request.getSlug())) {
            log.warn("brand slug: {} is already used", request.getSlug());
            throw new BrandException("Brand slug is already used", HttpStatus.CONFLICT);
        }

        Brand brand = brandMapper.toBrand(request);
        brand.setName(brand.getName().trim());
        Brand savedBrand = brandRepository.save(brand);
        log.info("saved brand with id: {}", savedBrand.getId());
        return brandMapper.toBrandResponse(savedBrand);
    }

    /**
     * Activates or deactivates a brand. The products of an inactive brand cannot be added to a cart or ordered.
     *
     * @throws BrandException with {@link HttpStatus#NOT_FOUND} if the brand does not exist
     */
    @Transactional
    public BrandResponse updateStatus(Integer id, boolean active) {
        log.info("start setting brand with id: {} active: {}", id, active);
        Brand brand = findBrand(id);
        brand.setActive(active);
        return brandMapper.toBrandResponse(brand);
    }

    /**
     * Finds a brand entity by its id, for services that need the entity rather than the response.
     *
     * @throws BrandException with {@link HttpStatus#NOT_FOUND} if the brand does not exist
     */
    public Brand findBrand(Integer id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("brand with id: {} not found", id);
                    return new BrandException("Brand with id: " + id + " not found", HttpStatus.NOT_FOUND);
                });
    }
}
