package com.payments.core.adapter.controller.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResponseRest<T> {

    String id;
    Integer status;
    String resource;
    T data;
    Map<String, String> metadata;
}
