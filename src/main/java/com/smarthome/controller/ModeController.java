package com.smarthome.controller;

import com.smarthome.dto.ModeRequest;
import com.smarthome.dto.ModeResponse;
import com.smarthome.service.ModeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modes")
@RequiredArgsConstructor
public class ModeController {

    private final ModeService modeService;

    @GetMapping
    public List<ModeResponse> getAll() {
        return modeService.findAll();
    }

    @GetMapping("/{id}")
    public ModeResponse getById(@PathVariable Long id) {
        return modeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModeResponse create(@Valid @RequestBody ModeRequest request) {
        return modeService.create(request);
    }

    @PutMapping("/{id}")
    public ModeResponse update(@PathVariable Long id, @Valid @RequestBody ModeRequest request) {
        return modeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        modeService.delete(id);
    }
}
