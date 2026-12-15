package org.route.nilemartspringboot.address.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.address.dto.AddressRequest;
import org.route.nilemartspringboot.address.dto.AddressResponse;
import org.route.nilemartspringboot.address.exception.AddressException;
import org.route.nilemartspringboot.address.mapper.AddressMapper;
import org.route.nilemartspringboot.address.model.Address;
import org.route.nilemartspringboot.address.repository.AddressRepository;
import org.route.nilemartspringboot.common.properties.StoreProperties;
import org.route.nilemartspringboot.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserService userService;
    private final AddressMapper addressMapper;
    private final StoreProperties storeProperties;

    public AddressService(AddressRepository addressRepository, UserService userService, AddressMapper addressMapper,
                          StoreProperties storeProperties) {
        this.addressRepository = addressRepository;
        this.userService = userService;
        this.addressMapper = addressMapper;
        this.storeProperties = storeProperties;
    }

    /**
     * Adds an address to the user's address book. The user's first address becomes their default.
     *
     * @throws AddressException with {@link HttpStatus#CONFLICT} if the user already has the maximum number of
     *                          addresses
     */
    @Transactional
    public AddressResponse addAddress(Integer userId, AddressRequest request) {
        log.info("start adding address for user with id: {}", userId);
        long addressCount = addressRepository.countByUserId(userId);
        if (addressCount >= storeProperties.getMaxAddresses()) {
            log.warn("user with id: {} already has {} addresses", userId, addressCount);
            throw new AddressException("Maximum of " + storeProperties.getMaxAddresses() + " addresses reached",
                    HttpStatus.CONFLICT);
        }

        Address address = addressMapper.toAddress(request);
        address.setUser(userService.findUser(userId));
        address.setIsDefault(addressCount == 0);
        Address savedAddress = addressRepository.save(address);
        log.info("added address with id: {} for user with id: {}, default: {}", savedAddress.getId(), userId,
                savedAddress.getIsDefault());
        return addressMapper.toAddressResponse(savedAddress);
    }

    /**
     * Finds one of the user's own addresses.
     *
     * @throws AddressException with {@link HttpStatus#NOT_FOUND} if the address does not exist or belongs to
     *                          another user
     */
    public Address findUserAddress(Integer addressId, Integer userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> {
                    log.warn("address with id: {} not found for user with id: {}", addressId, userId);
                    return new AddressException("Address with id: " + addressId + " not found", HttpStatus.NOT_FOUND);
                });
    }
}
