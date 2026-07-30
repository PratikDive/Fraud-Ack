package com.I4C.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.IncidentDetailsDto;
import com.I4C.Dto.UtrEnquiryResponseDto;
import com.I4C.Service.transaction.UtrEnquiryApiService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UtrEnquiryService {

    private final UtrEnquiryApiService utrEnquiryApiService;


    public List<IncidentDetailsDto> validateUtr(AcknowlegementCoreDetailsDto request) {
        List<IncidentDetailsDto> validateUtr = utrEnquiryApiService.validateUtr(request);
        return validateUtr;
    }


}
