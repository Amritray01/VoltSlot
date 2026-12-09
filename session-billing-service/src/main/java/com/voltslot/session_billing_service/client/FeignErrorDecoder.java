package com.voltslot.session_billing_service.client;

import com.voltslot.session_billing_service.exception.BusinessValidationException;
import com.voltslot.session_billing_service.exception.DownstreamServerException;
import com.voltslot.session_billing_service.exception.ResourceNotFoundException;
import com.voltslot.session_billing_service.exception.SlotConflictException;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        String body = readBody(response);
        int status = response.status();
        return switch (status) {
            case 404 -> new ResourceNotFoundException("Downstream resource not found (" + methodKey + "): " + body);
            case 409 -> new SlotConflictException("Downstream conflict (" + methodKey + "): " + body);
            default -> {
                if (status >= 400 && status < 500) {
                    yield new BusinessValidationException("Downstream rejected (" + status + " " + methodKey + "): " + body);
                }
                if (status >= 500) {
                    yield new DownstreamServerException("Downstream server error " + status + " on " + methodKey);
                }
                yield defaultDecoder.decode(methodKey, response);
            }
        };
    }

    private String readBody(Response response) {
        if (response.body() == null) {
            return "";
        }
        try {
            return new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return "";
        }
    }
}
