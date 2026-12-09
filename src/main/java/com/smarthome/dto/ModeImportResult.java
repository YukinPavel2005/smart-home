package com.smarthome.dto;

import java.util.List;

public record ModeImportResult(int created, int updated, List<ModeResponse> modes) {
}
