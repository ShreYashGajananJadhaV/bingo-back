package com.example.bingo_back.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DataMap {

    private String name;
    private String groupId;
    private Map<String, String> constValMap;
}
