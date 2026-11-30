package com.mateus.tcocalculator.adapter.out.inmetro;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

public class InmetroAdapterTest {

    private static HttpServer server;
    private static String listingUrl;

    @BeforeAll
    static void startFixtureServer() throws IOException {
        byte[] listingHtml = loadFixture("/inmetro/listing.html");
        byte[] samplePdf = loadFixture("/inmetro/pbe-sample.pdf");

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/pbe-veicular", exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, listingHtml.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(listingHtml);
            }
        });
        server.createContext("/inmetro/tabelas/pbe-veicular-2026.pdf/@@download/file", exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/pdf");
            exchange.sendResponseHeaders(200, samplePdf.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(samplePdf);
            }
        });
        server.start();
        listingUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/pbe-veicular";
    }

    @AfterAll
    static void stopFixtureServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static byte[] loadFixture(String path) throws IOException {
        try (InputStream in = Objects.requireNonNull(
                InmetroAdapterTest.class.getResourceAsStream(path),
                "Missing test fixture: " + path)) {
            return in.readAllBytes();
        }
    }

    private InmetroAdapter newAdapter() {
        return new InmetroAdapter(RestClient.create(), listingUrl);
    }

    @Test
    @DisplayName("inmetro pdf download test")
    void shouldDownloadPdfSuccessfully() throws IOException {
        InmetroAdapter adapter = newAdapter();

        byte[] pdfBytes = adapter.downloadPDF();
        assertThat(pdfBytes).isNotEmpty();
        assertThat(pdfBytes.length).isGreaterThan(1000);
    }

    @Test
    @DisplayName("deve extrair texto do PDF baixado")
    void shouldExtractTextFromPdf() throws IOException {
        InmetroAdapter adapter = newAdapter();

        byte[] pdfBytes = adapter.downloadPDF();
        String text = adapter.extractText(pdfBytes);

        assertThat(text).contains("BYD");
        assertThat(text).contains("DOLPHIN");
    }

    @Test
    @DisplayName("deve parsear consumo cidade de uma linha conhecida")
    void shouldParseConsumptionFromKnownLine() {
        InmetroAdapter adapter = newAdapter();

        String line = "Extra Grande Mercedes-Benz CLA200 AMG LINE 1.3-16V Híbrido DCT-7 S E G 33 125 3 B \\ 104 \\ \\ \\ 12.0 14.0 \\ \\ 1.68 \\ C C -";

        BigDecimal result = adapter.parseConsumptionFromLine(line);

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(12.0));
    }

    @Test
    @DisplayName("test for real consumptiom from pdf ")
    void shouldFindConsumptionForRealVehicle() throws IOException {
        InmetroAdapter adapter = newAdapter();
        byte[] pdfBytes = adapter.downloadPDF();
        String text = adapter.extractText(pdfBytes);

        BigDecimal result = adapter.findConsumption(text, "Mercedes-Benz", "CLA200");

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(12.0));
    }

    @Test
    @DisplayName("find latest pdf test")
    void shouldFindLatestPdfUrl() throws IOException {
        InmetroAdapter adapter = newAdapter();

        String url = adapter.findLatestPdfUrl();

        assertThat(url).contains("@@download/file");
        assertThat(url).contains(".pdf");
    }

}
