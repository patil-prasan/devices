package org.prasan.devices.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.prasan.devices.domain.Device;
import org.prasan.devices.domain.DeviceState;
import org.prasan.devices.dto.DeviceRequest;
import org.prasan.devices.dto.DeviceResponse;
import org.prasan.devices.exception.ResourceNotFoundException;
import org.prasan.devices.exception.ValidationException;
import org.prasan.devices.repository.DeviceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {

    private final DeviceRepository deviceRepository;

    @Transactional
    public DeviceResponse createDevice(DeviceRequest request) {
        log.info("Creating new device: {} - {}", request.getBrand(), request.getName());
        Device device = Device.builder()
                .name(request.getName())
                .brand(request.getBrand())
                .state(request.getState())
                .build();

        Device savedDevice = deviceRepository.save(device);
        log.info("Device created with id: {}", savedDevice.getId());
        return mapToResponse(savedDevice);
    }

    @Transactional(readOnly = true)
    public DeviceResponse getDeviceById(Long id) {
        log.debug("Fetching device by id: {}", id);
        Device device = findDeviceById(id);
        return mapToResponse(device);
    }

    @Transactional(readOnly = true)
    public Page<DeviceResponse> getAllDevices(String brand, DeviceState state, Pageable pageable) {
        log.debug("Fetching all devices with brand: {}, state: {} and pageable: {}", brand, state, pageable);
        return deviceRepository.findAllWithFilters(brand, state, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public DeviceResponse updateDevice(Long id, DeviceRequest request) {
        log.info("Fully updating device: {}", id);
        Device device = findDeviceById(id);

        validateUpdate(device, request.getName(), request.getBrand());

        device.setName(request.getName());
        device.setBrand(request.getBrand());
        device.setState(request.getState());

        Device updatedDevice = deviceRepository.save(device);
        log.info("Device {} fully updated", id);
        return mapToResponse(updatedDevice);
    }

    @Transactional
    public DeviceResponse patchDevice(Long id, Map<String, Object> updates) {
        log.info("Partially updating device: {}", id);
        Device device = findDeviceById(id);

        String newName = updates.containsKey("name") ? (String) updates.get("name") : device.getName();
        String newBrand = updates.containsKey("brand") ? (String) updates.get("brand") : device.getBrand();

        if (updates.containsKey("name") || updates.containsKey("brand")) {
            validateUpdate(device, newName, newBrand);
        }

        if (updates.containsKey("name")) {
            device.setName((String) updates.get("name"));
        }
        if (updates.containsKey("brand")) {
            device.setBrand((String) updates.get("brand"));
        }
        if (updates.containsKey("state")) {
            device.setState(DeviceState.valueOf(((String) updates.get("state")).toUpperCase()));
        }

        Device updatedDevice = deviceRepository.save(device);
        log.info("Device {} partially updated", id);
        return mapToResponse(updatedDevice);
    }

    @Transactional
    public void deleteDevice(Long id) {
        log.info("Deleting device: {}", id);
        Device device = findDeviceById(id);

        if (device.getState() == DeviceState.IN_USE) {
            log.warn("Attempt to delete device {} which is IN_USE", id);
            throw new ValidationException("In use devices cannot be deleted.");
        }

        deviceRepository.delete(device);
        log.info("Device {} deleted", id);
    }

    private Device findDeviceById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + id));
    }

    private void validateUpdate(Device existingDevice, String newName, String newBrand) {
        if (existingDevice.getState() == DeviceState.IN_USE) {
            if (!existingDevice.getName().equals(newName) || !existingDevice.getBrand().equals(newBrand)) {
                log.warn("Attempt to update name or brand of IN_USE device: {}", existingDevice.getId());
                throw new ValidationException("Name and brand properties cannot be updated if the device is in use.");
            }
        }
    }

    private DeviceResponse mapToResponse(Device device) {
        return DeviceResponse.builder()
                .id(device.getId())
                .name(device.getName())
                .brand(device.getBrand())
                .state(device.getState())
                .creationTime(device.getCreationTime())
                .build();
    }
}
