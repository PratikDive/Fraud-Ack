package com.I4C.exception;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.I4C.Dao.CheckedRunnable;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Service.ApiFailureProcessor;


public class SafeExecutor {

    private final ApiFailureProcessor failureProcessor;
    private final Logger log = LoggerFactory.getLogger(SafeExecutor.class);

    public SafeExecutor(ApiFailureProcessor failureProcessor) {
        this.failureProcessor = failureProcessor;
    }

    // For void-returning methods
    public boolean safeExecute(String label, DisputeRequestDTO request, CheckedRunnable action) {
        try {
            action.run();
            return true;
        } catch (ServerDownException ex) {
            log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
            failureProcessor.processFailure(request, ex.getMessage(), ex.getErrorCode());
            return false;
        } catch (Exception ex) {
            log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
            failureProcessor.processFailure(request, "SERVICE UNAVAILABLE", "60002");
            return false;
        }
    }

    // For value-returning methods (no fallback, returns null on failure)
    public <T> T safeCall(String label, DisputeRequestDTO request, Supplier<T> action) {
        try {
            return action.get();
        } catch (ServerDownException ex) {
            log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
            failureProcessor.processFailure(request, ex.getMessage(), ex.getErrorCode());
            return null;
        }catch (Exception ex) {
          log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
          failureProcessor.processFailure(request, "SERVICE UNAVAILABLE", "60002");
          return null; // ✅ return null for other exceptions too
      }
        
    }
    
//    // For value-returning methods (no fallback, returns null on failure)
//    public <T> T safeCall(String label, DisputeRequestDTO request, Supplier<T> action) {
//        try {
//            return action.get();
//        } catch (ServerDownException ex) {
//            log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
//            failureProcessor.processFailure(request, ex.getMessage(), ex.getErrorCode());
//            return null; // ✅ return null, not false
//        } catch (Exception ex) {
//            log.error("{} failed for request {}: {}", label, request.getRrnTransactionId(), ex.getMessage(), ex);
//            failureProcessor.processFailure(request, ex.getMessage(), 500);
//            return null; // ✅ return null for other exceptions too
//        }
//    }
    	
    
    private int resolveErrorCode(Exception ex) {
        if (ex instanceof IllegalStateException) return 400;
        if (ex instanceof org.springframework.web.reactive.function.client.WebClientResponseException.Unauthorized) return 401;
        if (ex instanceof ServerDownException) return 503;
        return 500;
    }
}
