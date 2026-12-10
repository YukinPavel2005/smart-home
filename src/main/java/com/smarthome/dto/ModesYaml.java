package com.smarthome.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// структура yaml-файла с режимами:
// modes:
//   - type: dinner
//     settings:
//       light: 40
//       speakers: 25
@Data
public class ModesYaml {

    private List<ModeItem> modes = new ArrayList<>();

    @Data
    public static class ModeItem {
        private String type;
        private Map<String, Double> settings = new LinkedHashMap<>();
    }
}
