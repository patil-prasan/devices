package org.prasan.devices.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.prasan.devices.domain.DeviceState;
import org.prasan.devices.dto.DeviceRequest;
import org.prasan.devices.dto.DeviceResponse;
import org.prasan.devices.service.DeviceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Device Management", description = "APIs for managing devices")
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Create a new device")
    public ResponseEntity<DeviceResponse> createDevice(@Valid @RequestBody DeviceRequest request) {
        log.info("REST request to create device: {}", request.getName());
        return new ResponseEntity<>(deviceService.createDevice(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a single device by ID")
    public ResponseEntity<DeviceResponse> getDevice(@PathVariable Long id) {
        log.info("REST request to get device: {}", id);
        return ResponseEntity.ok(deviceService.getDeviceById(id));
    }

    @GetMapping
    @Operation(summary = "Fetch all devices (with optional filters and pagination)")
    public ResponseEntity<Page<DeviceResponse>> getAllDevices(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) DeviceState state,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        log.info("REST request to get all devices with filters - brand: {}, state: {}, pageable: {}", brand, state, pageable);
        return ResponseEntity.ok(deviceService.getAllDevices(brand, state, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Fully update an existing device")
    public ResponseEntity<DeviceResponse> updateDevice(
            @PathVariable Long id,
            @Valid @RequestBody DeviceRequest request) {
        log.info("REST request to fully update device: {}", id);
        return ResponseEntity.ok(deviceService.updateDevice(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update an existing device")
    public ResponseEntity<DeviceResponse> patchDevice(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        log.info("REST request to partially update device: {}", id);
        return ResponseEntity.ok(deviceService.patchDevice(id, updates));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a single device")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(@PathVariable Long id) {
        log.info("REST request to delete device: {}", id);
        deviceService.deleteDevice(id);
    }
}
