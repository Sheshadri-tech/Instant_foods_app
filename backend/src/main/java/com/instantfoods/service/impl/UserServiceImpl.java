package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.Address;
import com.instantfoods.entity.User;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ConflictException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.AddressRepository;
import com.instantfoods.repository.UserRepository;
import com.instantfoods.service.UserService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        User user = findUser(userId);
        return DtoMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        String newPhone = request.getPhone().trim();
        if (!user.getPhone().equals(newPhone) && userRepository.existsByPhone(newPhone)) {
            throw new ConflictException("Phone number is already registered with another account");
        }
        user.setFullName(request.getFullName().trim());
        user.setPhone(newPhone);
        user.setProfileImageUrl(request.getProfileImageUrl());
        return DtoMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(DtoMapper::toAddressResponse)
                .toList();
    }

    @Override
    @Transactional
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        User user = findUser(userId);
        List<Address> existing = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        boolean makeDefault = request.isDefault() || existing.isEmpty();

        if (makeDefault) {
            clearDefaultFlag(existing);
        }

        Address address = Address.builder()
                .user(user)
                .label(request.getLabel().trim())
                .streetAddress(request.getStreetAddress().trim())
                .apartment(request.getApartment())
                .city(request.getCity().trim())
                .state(request.getState().trim())
                .postalCode(request.getPostalCode().trim())
                .landmark(request.getLandmark())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(makeDefault)
                .build();

        return DtoMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (request.isDefault()) {
            clearDefaultFlag(addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId));
        }

        address.setLabel(request.getLabel().trim());
        address.setStreetAddress(request.getStreetAddress().trim());
        address.setApartment(request.getApartment());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPostalCode(request.getPostalCode().trim());
        address.setLandmark(request.getLandmark());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        address.setDefault(request.isDefault());

        return DtoMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        addressRepository.delete(address);
    }

    private void clearDefaultFlag(List<Address> addresses) {
        for (Address addr : addresses) {
            if (addr.isDefault()) {
                addr.setDefault(false);
                addressRepository.save(addr);
            }
        }
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
