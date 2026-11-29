package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.ChangeAdminPasswordRequest;

public interface AdminPasswordService {

    void changePassword(
            String authenticatedUsername,
            ChangeAdminPasswordRequest request
    );

}
