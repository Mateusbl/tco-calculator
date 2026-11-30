package com.mateus.tcocalculator.application.service;

import com.mateus.tcocalculator.domain.BrazilianState;
import com.mateus.tcocalculator.domain.FuelType;
import com.mateus.tcocalculator.domain.Vehicle;
import com.mateus.tcocalculator.domain.VehicleDetails;
import com.mateus.tcocalculator.domain.VehicleFactory;
import com.mateus.tcocalculator.domain.port.out.FuelConsumptionPort;
import com.mateus.tcocalculator.domain.port.out.VehiclePricePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BuildVehicleServiceTest {

    @Test
    @DisplayName("should assemble Vehicle from FIPE details and verify fuel consumption lookup")
    void shouldAssembleVehicleFromFipeDetailsAndLookupConsumption() {
        VehiclePricePort vehiclePricePort = mock(VehiclePricePort.class);
        FuelConsumptionPort fuelConsumptionPort = mock(FuelConsumptionPort.class);
        VehicleFactory vehicleFactory = new VehicleFactory();

        VehicleDetails details = new VehicleDetails("Toyota", "Etios", 2023, "001004-9", FuelType.GASOLINE);
        when(vehiclePricePort.findVehicleDetails(59, 5940, "2023-1")).thenReturn(details);
        when(fuelConsumptionPort.findConsumption("Toyota", "Etios")).thenReturn(new BigDecimal("12.5"));

        BuildVehicleService service = new BuildVehicleService(vehiclePricePort, fuelConsumptionPort, vehicleFactory);

        Vehicle vehicle = service.build(59, 5940, "2023-1", BrazilianState.SP);

        assertThat(vehicle).isEqualTo(new Vehicle(
                "Toyota",
                "Etios",
                2023,
                "001004-9",
                FuelType.GASOLINE,
                59,
                5940,
                BrazilianState.SP
        ));
        verify(vehiclePricePort).findVehicleDetails(59, 5940, "2023-1");
        verify(fuelConsumptionPort).findConsumption("Toyota", "Etios");
    }

    @Test
    @DisplayName("should fetch details, look up consumption, and delegate creation to VehicleFactory in order")
    void shouldDelegateCreationToVehicleFactoryInOrder() {
        VehiclePricePort vehiclePricePort = mock(VehiclePricePort.class);
        FuelConsumptionPort fuelConsumptionPort = mock(FuelConsumptionPort.class);
        VehicleFactory vehicleFactory = mock(VehicleFactory.class);

        VehicleDetails details = new VehicleDetails("Ford", "Focus", 2021, "003410-0", FuelType.FLEX);
        Vehicle expected = new Vehicle("Ford", "Focus", 2021, "003410-0", FuelType.FLEX, 22, 5940, BrazilianState.RJ);

        when(vehiclePricePort.findVehicleDetails(22, 5940, "2021-1")).thenReturn(details);
        when(fuelConsumptionPort.findConsumption("Ford", "Focus")).thenReturn(new BigDecimal("10.8"));
        when(vehicleFactory.create(details, 22, 5940, BrazilianState.RJ)).thenReturn(expected);

        BuildVehicleService service = new BuildVehicleService(vehiclePricePort, fuelConsumptionPort, vehicleFactory);

        Vehicle result = service.build(22, 5940, "2021-1", BrazilianState.RJ);

        assertThat(result).isSameAs(expected);
        var order = inOrder(vehiclePricePort, fuelConsumptionPort, vehicleFactory);
        order.verify(vehiclePricePort).findVehicleDetails(22, 5940, "2021-1");
        order.verify(fuelConsumptionPort).findConsumption("Ford", "Focus");
        order.verify(vehicleFactory).create(details, 22, 5940, BrazilianState.RJ);
    }

    @Test
    @DisplayName("should propagate exception when FIPE details lookup fails")
    void shouldPropagateExceptionWhenFipeDetailsLookupFails() {
        VehiclePricePort vehiclePricePort = mock(VehiclePricePort.class);
        FuelConsumptionPort fuelConsumptionPort = mock(FuelConsumptionPort.class);
        VehicleFactory vehicleFactory = mock(VehicleFactory.class);

        when(vehiclePricePort.findVehicleDetails(22, 9999, "2021-1"))
                .thenThrow(new IllegalStateException("FIPE unavailable"));

        BuildVehicleService service = new BuildVehicleService(vehiclePricePort, fuelConsumptionPort, vehicleFactory);

        assertThatThrownBy(() -> service.build(22, 9999, "2021-1", BrazilianState.RJ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("FIPE unavailable");

        verify(fuelConsumptionPort, never()).findConsumption(anyString(), anyString());
        verify(vehicleFactory, never()).create(any(), any(), any(), any());
    }

    @Test
    @DisplayName("should propagate exception when fuel consumption lookup fails")
    void shouldPropagateExceptionWhenFuelConsumptionLookupFails() {
        VehiclePricePort vehiclePricePort = mock(VehiclePricePort.class);
        FuelConsumptionPort fuelConsumptionPort = mock(FuelConsumptionPort.class);
        VehicleFactory vehicleFactory = mock(VehicleFactory.class);

        VehicleDetails details = new VehicleDetails("Unknown", "Car", 2022, "000000-0", FuelType.GASOLINE);
        when(vehiclePricePort.findVehicleDetails(1, 2, "2022-1")).thenReturn(details);
        when(fuelConsumptionPort.findConsumption("Unknown", "Car"))
                .thenThrow(new IllegalArgumentException("Veiculo nao encontrado: Unknown Car"));

        BuildVehicleService service = new BuildVehicleService(vehiclePricePort, fuelConsumptionPort, vehicleFactory);

        assertThatThrownBy(() -> service.build(1, 2, "2022-1", BrazilianState.MG))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Veiculo nao encontrado: Unknown Car");

        verify(vehicleFactory, never()).create(any(), any(), any(), any());
    }
}
