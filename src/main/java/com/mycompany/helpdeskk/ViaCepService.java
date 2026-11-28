package com.mycompany.helpdeskk;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ViaCepService {

    public static class Endereco {
        public String logradouro, complemento, bairro, localidade, uf;
    }

    // Retorna null se o CEP não existir
    public static Endereco buscar(String cep) throws Exception {
        cep = cep.replaceAll("\\D", ""); 
        if (cep.length() != 8) {
            throw new IllegalArgumentException("O CEP deve ter 8 dígitos.");
        }

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://viacep.com.br/ws/" + cep + "/json/"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Erro ao consultar o ViaCEP (HTTP " + response.statusCode() + ")");
        }
        String json = response.body();
        if (json.contains("\"erro\"")) {
            return null;
        }

        Endereco e = new Endereco();
        e.logradouro  = campo(json, "logradouro");
        e.complemento = campo(json, "complemento");
        e.bairro      = campo(json, "bairro");
        e.localidade  = campo(json, "localidade");
        e.uf          = campo(json, "uf");
        return e;
    }

    private static String campo(String json, String nome) {
        Matcher m = Pattern.compile("\"" + nome + "\"\\s*:\\s*\"(.*?)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }
}