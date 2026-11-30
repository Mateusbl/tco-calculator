package com.mateus.tcocalculator.application.service;

import com.mateus.tcocalculator.adapter.out.inmetro.InmetroAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FuelConsumptionServiceTest {

    @Test
    @DisplayName("should return fuel consumption looked up through InmetroAdapter")
    void shouldReturnConsumptionFromInmetroAdapter() throws IOException {
        InmetroAdapter inmetroAdapter = mock(InmetroAdapter.class);
        byte[] pdfBytes = "sample-pdf-bytes".getBytes(StandardCharsets.UTF_8);
        String extractedText = "Mercedes-Benz CLA200 ... 12.0";

        when(inmetroAdapter.downloadPDF()).thenReturn(pdfBytes);
        when(inmetroAdapter.extractText(pdfBytes)).thenReturn(extractedText);
        when(inmetroAdapter.findConsumption(extractedText, "Mercedes-Benz", "CLA200"))
                .thenReturn(new BigDecimal("12.0"));

        FuelConsumptionService service = new FuelConsumptionService(inmetroAdapter);

        BigDecimal result = service.findConsumption("Mercedes-Benz", "CLA200");

        assertThat(result).isEqualByComparingTo(new BigDecimal("12.0"));
        verify(inmetroAdapter).downloadPDF();
        verify(inmetroAdapter).extractText(pdfBytes);
        verify(inmetroAdapter).findConsumption(extractedText, "Mercedes-Benz", "CLA200");
    }

    @Test
    @DisplayName("should propagate IllegalArgumentException when vehicle is not found in Inmetro data")
    void shouldPropagateExceptionWhenVehicleIsNotFound() throws IOException {
        InmetroAdapter inmetroAdapter = mock(InmetroAdapter.class);
        byte[] pdfBytes = "sample-pdf-bytes".getBytes(StandardCharsets.UTF_8);
        String extractedText = "BYD DOLPHIN ...";

        when(inmetroAdapter.downloadPDF()).thenReturn(pdfBytes);
        when(inmetroAdapter.extractText(pdfBytes)).thenReturn(extractedText);
        when(inmetroAdapter.findConsumption(extractedText, "Unknown", "Model"))
                .thenThrow(new IllegalArgumentException("Veiculo nao encontrado: Unknown Model"));

        FuelConsumptionService service = new FuelConsumptionService(inmetroAdapter);

        assertThatThrownBy(() -> service.findConsumption("Unknown", "Model"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Veiculo nao encontrado: Unknown Model");
    }

    @Test
    @DisplayName("should wrap IOException in RuntimeException when downloading Inmetro PDF fails")
    void shouldWrapIOExceptionWhenDownloadFails() throws IOException {
        InmetroAdapter inmetroAdapter = mock(InmetroAdapter.class);
        IOException cause = new IOException("connection reset");

        when(inmetroAdapter.downloadPDF()).thenThrow(cause);

        FuelConsumptionService service = new FuelConsumptionService(inmetroAdapter);

        assertThatThrownBy(() -> service.findConsumption("Toyota", "Etios"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro ao processar PDF do Inmetro")
                .hasCause(cause);

        verify(inmetroAdapter, never()).extractText(any());
        verify(inmetroAdapter, never()).findConsumption(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("should wrap IOException in RuntimeException when extracting text from Inmetro PDF fails")
    void shouldWrapIOExceptionWhenTextExtractionFails() throws IOException {
        InmetroAdapter inmetroAdapter = mock(InmetroAdapter.class);
        byte[] pdfBytes = "corrupted-pdf".getBytes(StandardCharsets.UTF_8);
        IOException cause = new IOException("corrupted pdf");

        when(inmetroAdapter.downloadPDF()).thenReturn(pdfBytes);
        when(inmetroAdapter.extractText(pdfBytes)).thenThrow(cause);

        FuelConsumptionService service = new FuelConsumptionService(inmetroAdapter);

        assertThatThrownBy(() -> service.findConsumption("Toyota", "Etios"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro ao processar PDF do Inmetro")
                .hasCause(cause);

        verify(inmetroAdapter, never()).findConsumption(anyString(), anyString(), anyString());
    }
}
