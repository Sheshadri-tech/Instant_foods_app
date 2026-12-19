package com.instantfoods.service;

import com.instantfoods.dto.*;

public interface ComplaintService {
    ComplaintResponse createComplaint(Long userId, ComplaintRequest request);
    PagedResponse<ComplaintResponse> getMyComplaints(Long userId, int page, int size);
    PagedResponse<ComplaintResponse> getAllComplaints(int page, int size);
    ComplaintResponse updateComplaint(Long complaintId, ComplaintUpdateRequest request);
}
