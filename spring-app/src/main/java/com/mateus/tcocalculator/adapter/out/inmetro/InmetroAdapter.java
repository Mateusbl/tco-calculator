package com.mateus.tcocalculator.adapter.out.inmetro;

import java.io.IOException;
import java.math.BigDecimal;



import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.web.client.RestClient;

public class InmetroAdapter {
    private static final String DEFAULT_LISTING_PAGE_URL = "https://www.gov.br/inmetro/pt-br/assuntos/regulamentacao/avaliacao-da-conformidade/programa-brasileiro-de-etiquetagem/tabelas-de-eficiencia-energetica/veiculos-automotivos-pbe-veicular";

    private final RestClient restClient;
    private final String listingPageUrl;

    public InmetroAdapter(RestClient restClient) {
        this(restClient, DEFAULT_LISTING_PAGE_URL);
    }

    public InmetroAdapter(RestClient restClient, String listingPageUrl) {
        this.restClient = restClient;
        this.listingPageUrl = listingPageUrl;
    }

    public byte[] downloadPDF() throws IOException {
        String url = findLatestPdfUrl();
        return restClient.get().uri(url).retrieve().body(byte[].class);
    }

    public String extractText(byte[] pdfBytes) throws IOException {
        try (var document = Loader.loadPDF(pdfBytes)) {
            var stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    public BigDecimal parseConsumptionFromLine(String line) {
        String[] tokens = line.trim().split("\\s+");
        String cidade = tokens[tokens.length - 9];
        return new BigDecimal(cidade.replace(",", "."));
    }

    public BigDecimal findConsumption(String text, String make, String model) {
        String[] lines = text.split("\n");
        String makeKeyword = make.split(" ")[0];
        String modelKeyword = model.split(" ")[0];

        for (String line : lines) {
            if (line.contains(makeKeyword) && line.contains(modelKeyword)) {
                return parseConsumptionFromLine(line);
            }
        }

        throw new IllegalArgumentException("Veiculo nao encontrado: " + make + " " + model);
    }

    public String findLatestPdfUrl() throws IOException {
        Document doc = Jsoup.connect(listingPageUrl).get();
        Element link = doc.select("a[href*=@@download/file]").first();
        return link.absUrl("href");
    }

}
