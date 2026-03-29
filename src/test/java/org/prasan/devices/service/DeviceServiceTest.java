package org.prasan.devices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prasan.devices.domain.Device;
import org.prasan.devices.domain.DeviceState;
import org.prasan.devices.dto.DeviceRequest;
import org.prasan.devices.dto.DeviceResponse;
import org.prasan.devices.exception.ValidationException;
import org.prasan.devices.repository.DeviceRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    private Device device;
    private DeviceRequest request;

    @BeforeEach
    void setUp() {
        device = Device.builder()
                .id(1L)
                .name("iPhone 15")
                .brand("Apple")
                .state(DeviceState.AVAILABLE)
                .creationTime(LocalDateTime.now())
                .build();

        request = DeviceRequest.builder()
                .name("iPhone 15 Pro")
                .brand("Apple")
                .state(DeviceState.IN_USE)
                .build();
    }

    @Test
    void createDevice_ShouldReturnResponse() {
        when(deviceRepository.save(any(Device.class))).thenReturn(device);

        DeviceResponse response = deviceService.createDevice(request);

        assertThat(response.getName()).isEqualTo(device.getName());
        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void updateDevice_WhenInUse_ShouldThrowException() {
        device.setState(DeviceState.IN_USE);
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        assertThatThrownBy(() -> deviceService.updateDevice(1L, request))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Name and brand properties cannot be updated if the device is in use.");
    }

    @Test
    void updateDevice_WhenInUseAndSameNameBrand_ShouldSucceed() {
        device.setState(DeviceState.IN_USE);
        request.setName(device.getName());
        request.setBrand(device.getBrand());
        
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
        when(deviceRepository.save(any(Device.class))).thenReturn(device);

        DeviceResponse response = deviceService.updateDevice(1L, request);

        assertThat(response.getState()).isEqualTo(request.getState());
        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void deleteDevice_WhenInUse_ShouldThrowException() {
        device.setState(DeviceState.IN_USE);
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        assertThatThrownBy(() -> deviceService.deleteDevice(1L))
                .isInstanceOf(ValidationException.class)
                .hasMessage("In use devices cannot be deleted.");
    }

    @Test
    void deleteDevice_WhenAvailable_ShouldSucceed() {
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        deviceService.deleteDevice(1L);

        verify(deviceRepository).delete(device);
    }

    @Test
    void getAllDevices_ShouldReturnPaginatedResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Device> page = new PageImpl<>(List.of(device));
        when(deviceRepository.findAllWithFilters(null, null, pageable)).thenReturn(page);

        Page<DeviceResponse> result = deviceService.getAllDevices(null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo(device.getName());
        verify(deviceRepository).findAllWithFilters(null, null, pageable);
    }
}
