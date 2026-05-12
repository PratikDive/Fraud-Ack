package com.I4C.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.util.ErrorHandler;

import com.I4C.Dto.I4CErrorRequest;
import com.I4C.Service.I4CErrorRequestProcessor;
import com.I4C.utils.I4CErroRequestMapping;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GlobalSchedulerExceptionHandler implements ErrorHandler {
	private final I4CErrorRequestProcessor I4CErrorRequestProcessor;

	@Override
	public void handleError(Throwable t) {
//		Throwable root = unwrap(t);
//
//		if (root instanceof DataAccessException) {
//			throw new DatabaseDownException(60003, " Database Connection Failed");
//
//		}
//		if (root instanceof ServerDownException) {
//			 I4CErrorRequest errorRequest = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//
//		}
//
//		if (root instanceof AccountNotFoundException) {
//			 I4CErrorRequest errorRequest  = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//
//		if (root instanceof InvalidRrnException) {
//			 I4CErrorRequest errorRequest  = I4CErroRequestMapping.mapToDtoForInvalidRrn(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//		if (root instanceof DatabaseDownException) {
//
//			 I4CErrorRequest errorRequest  = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//
//		if (root instanceof InsufficientBalanceException) {
//			 I4CErrorRequest errorRequest   = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//
//		if (root instanceof LienAlreadyExistException) {
//			 I4CErrorRequest errorRequest   = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//
//		if (root instanceof UnauthorizedAccessTokenException) {
//			// 40101
//			 I4CErrorRequest errorRequest  = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//		if (root instanceof EncryptionDecryptionException) {
//			 I4CErrorRequest errorRequest = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//		
//		if (root instanceof PayloadSizeException) {
//			 I4CErrorRequest errorRequest  = I4CErroRequestMapping.mapToDto(root);
//			I4CErrorRequestProcessor.processRequest(errorRequest);
//		}
//		if(root instanceof Exception ) {
//			root.printStackTrace();
//		}
}

	private Throwable unwrap(Throwable t) {
		return (t.getCause() != null) ? t.getCause() : t;
	}

}
