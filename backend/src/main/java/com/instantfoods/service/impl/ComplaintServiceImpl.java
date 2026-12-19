package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.Complaint;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.User;
import com.instantfoods.enums.ComplaintStatus;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.ComplaintRepository;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.UserRepository;
import com.instantfoods.service.ComplaintService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;

    @Override
    @Transactional
    public ComplaintResponse createComplaint(Long userId, ComplaintRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Orders order = null;
        if (request.getOrderId() != null) {
            order = ordersRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        }

        Complaint complaint = Complaint.builder()
                .user(user)
                .order(order)
                .subject(request.getSubject().trim())
                .description(request.getDescription().trim())
                .status(ComplaintStatus.OPEN)
                .build();

        return DtoMapper.toComplaintResponse(complaintRepository.save(complaint));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintResponse> getMyComplaints(Long userId, int page, int size) {
        return PagedResponse.from(
                complaintRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                        .map(DtoMapper::toComplaintResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintResponse> getAllComplaints(int page, int size) {
        return PagedResponse.from(
                complaintRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                        .map(DtoMapper::toComplaintResponse)
        );
    }

    @Override
    @Transactional
    public ComplaintResponse updateComplaint(Long complaintId, ComplaintUpdateRequest request) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        complaint.setStatus(request.getStatus());
        complaint.setAdminResponse(request.getAdminResponse());
        if (request.getStatus() == ComplaintStatus.RESOLVED || request.getStatus() == ComplaintStatus.CLOSED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }
        return DtoMapper.toComplaintResponse(complaintRepository.save(complaint));
    }
}
