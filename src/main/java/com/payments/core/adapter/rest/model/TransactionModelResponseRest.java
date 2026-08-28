
package com.payments.core.adapter.rest.model;

import com.payments.core.adapter.controller.model.ResponseRest;
import lombok.AllArgsConstructor;

import java.util.Map;

@AllArgsConstructor
public class TransactionModelResponseRest extends ResponseRest<GenerateTransactionRestResponse> {

    public TransactionModelResponseRest(String id, Integer status, String resource, GenerateTransactionRestResponse data, Map<String, String> metadata) {
        super(id, status, resource, data, metadata);
    }
}
