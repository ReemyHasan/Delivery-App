package com.employee.modules.employee.service;

import com.employee.general.enums.Gender;
import com.employee.general.exception.CustomException;
import com.employee.modules.client.dto.response.EmployeeClientResponse;
import com.employee.modules.client.mapper.ClientMapper;
import com.employee.modules.client.model.Client;
import com.employee.modules.client.model.ProfileReviewStatus;
import com.employee.modules.client.service.ClientDetailsService;
import com.employee.modules.employee.dto.request.VerifyClientProfileRequest;
import com.employee.modules.employee.dto.request.VerifyUpdateClientProfileRequest;
import com.employee.modules.employee.model.Employee;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class ClientApproveService {

    @Autowired
    private ClientDetailsService clientDetailsService;

    @Autowired
    private ClientMapper clientMapper;

    public EmployeeClientResponse findByPhoneNumber(String phoneNumber, Employee employee) {

        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);
        return clientMapper.toEmployeeDto(client);

    }


    @Transactional
    public EmployeeClientResponse updateProfile(VerifyUpdateClientProfileRequest request, String phoneNumber, Employee employee) {

        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);

        if (client.getProfileReviewStatus() == ProfileReviewStatus.REVIEWED_AND_ACTIVATED
                || client.getProfileReviewStatus() == ProfileReviewStatus.REVIEWED_AND_REJECTED) {
            throw new CustomException(getMessage("client_already_verified"));
        }


        if (request.getNational_id() != null && !request.getNational_id().isEmpty()) {
            client.setNationalId(request.getNational_id());
        }

        if (request.getFull_name() != null && !request.getFull_name().isEmpty()) {
            client.setFullName(request.getFull_name());
        }

        if (request.getGender() != null && !request.getGender().isEmpty()) {
            client.setGender(Gender.valueOf(request.getGender()));
        }


        if (request.getBirth_date() != null) {
            client.setBirthDate(request.getBirth_date());
        }


        client.setProfileReviewStatus(ProfileReviewStatus.REVIEWED_AND_ACTIVATED);
        client.setVerifiedBy(employee);

        clientDetailsService.save(client);
        return clientMapper.toEmployeeDto(client);
    }


    @Transactional
    public EmployeeClientResponse verifyClient(VerifyClientProfileRequest request, String phoneNumber, Employee employee) {

        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);

        if (client.getProfileReviewStatus() == ProfileReviewStatus.REVIEWED_AND_ACTIVATED
                || client.getProfileReviewStatus() == ProfileReviewStatus.REVIEWED_AND_REJECTED) {
            throw new CustomException(getMessage("client_already_verified"));
        }


        if (Objects.equals(request.getStatus(), ProfileReviewStatus.REVIEWED_AND_ACTIVATED.name())) {
            client.setProfileReviewStatus(ProfileReviewStatus.REVIEWED_AND_ACTIVATED);
            client.setVerifiedBy(employee);

        } else if (Objects.equals(request.getStatus(), ProfileReviewStatus.REVIEWED_AND_REJECTED.name())) {

            if (request.getRejection_reason() == null || request.getRejection_reason().isEmpty()) {
                throw new CustomException(getMessage("rejection_reason_required_when_reject_client"));

            }

            client.setProfileReviewStatus(ProfileReviewStatus.REVIEWED_AND_REJECTED);
            client.setRejectionReason(request.getRejection_reason());
        }else{
            throw new CustomException(getMessage("status_should_approve_reject"));

        }

        clientDetailsService.save(client);
        return clientMapper.toEmployeeDto(client);
    }

}
