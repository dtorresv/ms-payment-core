package com.payments.core.adapter.controller.processor;

import com.payments.core.adapter.controller.model.ResponseRest;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Component
public class PaymentRequestProcessor implements RequestProcessor {

    private static final String QUERY_STRING = "query_string";
    private static final String X_B3_TRACEID = "X-B3-TraceId";
    private static final String X_B3_SPANID = "X-B3-SpanId";

    @Override
    public <T> ResponseRest<T> processRequest(final EnrichedRequest request,
                                               final Function<EnrichedRequest, ResponseRest<T>> operation) {
        return operation.apply(request);
    }

    @Override
    public Map<String, String> buildMetadata(final HttpServletRequest request, final Tracer tracer) {
        final var metadata = new HashMap<String, String>();
        final var traceContext = Optional.ofNullable(tracer.currentSpan()).map(Span::context);

        traceContext.map(TraceContext::traceId).ifPresent(id -> metadata.put(X_B3_TRACEID, id));
        traceContext.map(TraceContext::spanId).ifPresent(id -> metadata.put(X_B3_SPANID, id));

        Optional.ofNullable(request.getQueryString())
                .ifPresent(qs -> metadata.put(QUERY_STRING, qs));
        return metadata;
    }
}
