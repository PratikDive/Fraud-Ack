package com.I4C.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.I4C.Dao.PaymentService;

@Service
@RequiredArgsConstructor
public class PaymentServiceFactory {

    private final NeftService neftService;
    private final RtgsService rtgsService;
    private final ImpsService impsService;
    private final UpiService upiService;
    private final AtmService atmService;
    private final PosService posService;

    public PaymentService getService(String transferType) {
        switch (transferType.toUpperCase()) {
            case "NEFT":
                return neftService;
            case "RTGS":
                return rtgsService;
            case "IMPS":
                return impsService;
            case "UPI":
                return upiService;
            case "ATM":
                return atmService;
            default:
                throw new IllegalArgumentException("Unsupported transfer type: " + transferType);
        }
    }
}