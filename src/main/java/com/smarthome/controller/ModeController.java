package com.smarthome.controller;

import com.smarthome.dto.ModeRequest;
import com.smarthome.dto.ModeResponse;
import com.smarthome.service.ModeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modes")
@RequiredArgsConstructor
public class ModeController {

    private final ModeService modeService;

    @GetMapping
    @PreAuthorize("hasAuthority('MODE:READ')")
    public List<ModeResponse> getAll() {
        return modeService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:READ')")
    public ModeResponse getById(@PathVariable Long id) {
        return modeService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    @ResponseStatus(HttpStatus.CREATED)
    public ModeResponse create(@Valid @RequestBody ModeRequest request) {
        return modeService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse update(@PathVariable Long id, @Valid @RequestBody ModeRequest request) {
        return modeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:DELETE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        modeService.delete(id);
    }
}
