package API;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.fluid.FluidUpdateVO;
import br.com.sankhya.jape.wrapper.fluid.FluidCreateVO;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class IntegracaoViaCEP implements AcaoRotinaJava {

    private static final String URL_BASE = "https://viacep.com.br/ws/";

    @Override
    public void doAction(ContextoAcao contexto) throws Exception {

        try {
            Object cepObj = contexto.getParam("CEP");

            if (cepObj == null) {
                contexto.setMensagemRetorno("CEP não informado.");
                return;
            }

            String cep = cepObj.toString().trim().replaceAll("[^0-9]", "");

            if (cep.length() != 8) {
                contexto.setMensagemRetorno("CEP inválido.");
                return;
            }

            // Bloco de Consulta da API
            String jsonResponse = consultarViaCep(cep);

            if (jsonResponse.contains("\"erro\":true")) {
                contexto.setMensagemRetorno("CEP não encontrado na base do ViaCEP.");
                return;
            }

            // Lógica de verificação e persistência
            DynamicVO registroExistente = buscarCepLocal(cep);

            if (registroExistente != null) {
                FluidUpdateVO updateVO = JapeFactory.dao("AD_VIACEP").prepareToUpdate(registroExistente);
                preencherCampos(updateVO, jsonResponse);
                updateVO.update();
                contexto.setMensagemRetorno("CEP " + cep + " atualizado com sucesso!");
            } else {
                FluidCreateVO createVO = JapeFactory.dao("AD_VIACEP").create();
                createVO.set("CEP", cep);
                preencherCampos(createVO, jsonResponse);
                createVO.save();
                contexto.setMensagemRetorno("CEP " + cep + " cadastrado com sucesso!");
            }

        } catch (Exception e) {
            contexto.setMensagemRetorno("Erro ao processar ação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Metodo para buscar se o CEP já existe na tabela local
    private DynamicVO buscarCepLocal(String cep) throws Exception {
        return JapeFactory.dao("AD_VIACEP").findOne("CEP = ?", cep);
    }

    // Metodo auxiliar para setar os campos (aceita tanto Create quanto Update)
    private void preencherCampos(Object vo, String json) {
        if (vo instanceof FluidUpdateVO) {
            FluidUpdateVO u = (FluidUpdateVO) vo;
            u.set("LOGRADOURO", extrairCampo(json, "logradouro"));
            u.set("BAIRRO", extrairCampo(json, "bairro"));
            u.set("CIDADE", extrairCampo(json, "localidade"));
            u.set("ESTADO", extrairCampo(json, "uf"));
            u.set("IBGE", extrairCampo(json, "ibge"));
            u.set("COMPLEMENTO", extrairCampo(json, "complemento"));
        } else if (vo instanceof FluidCreateVO) {
            FluidCreateVO c = (FluidCreateVO) vo;
            c.set("LOGRADOURO", extrairCampo(json, "logradouro"));
            c.set("BAIRRO", extrairCampo(json, "bairro"));
            c.set("CIDADE", extrairCampo(json, "localidade"));
            c.set("ESTADO", extrairCampo(json, "uf"));
            c.set("IBGE", extrairCampo(json, "ibge"));
            c.set("COMPLEMENTO", extrairCampo(json, "complemento"));
        }
    }

    private String consultarViaCep(String cep) throws Exception {
        String urlCompleta = URL_BASE + cep + "/json/";
        URL url = new URL(urlCompleta);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);

        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
        String inputLine;
        StringBuilder response = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        connection.disconnect();
        return response.toString();
    }

    private String extrairCampo(String json, String campo) {
        String busca = "\"" + campo + "\"";
        int indiceCampo = json.indexOf(busca);
        if (indiceCampo == -1) return "";
        int inicioValor = json.indexOf("\"", indiceCampo + busca.length() + 1);
        if (inicioValor == -1) return "";
        inicioValor++;
        int fimValor = json.indexOf("\"", inicioValor);
        if (fimValor == -1) return "";
        return json.substring(inicioValor, fimValor);
    }
}