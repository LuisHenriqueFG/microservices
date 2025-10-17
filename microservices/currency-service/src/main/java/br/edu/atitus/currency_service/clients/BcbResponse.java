package br.edu.atitus.currency_service.clients;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class BcbResponse {
    
    @JsonProperty("value")
    private List<BcbCotacao> value;

    public List<BcbCotacao> getValue() {
        return value;
    }

    public void setValue(List<BcbCotacao> value) {
        this.value = value;
    }
    
    public static class BcbCotacao {
        @JsonProperty("cotacaoCompra")
        private Double cotacaoCompra;
        
        @JsonProperty("cotacaoVenda")
        private Double cotacaoVenda;
        
        @JsonProperty("dataHoraCotacao")
        private String dataHoraCotacao;

        public Double getCotacaoCompra() {
            return cotacaoCompra;
        }

        public void setCotacaoCompra(Double cotacaoCompra) {
            this.cotacaoCompra = cotacaoCompra;
        }

        public Double getCotacaoVenda() {
            return cotacaoVenda;
        }

        public void setCotacaoVenda(Double cotacaoVenda) {
            this.cotacaoVenda = cotacaoVenda;
        }

        public String getDataHoraCotacao() {
            return dataHoraCotacao;
        }

        public void setDataHoraCotacao(String dataHoraCotacao) {
            this.dataHoraCotacao = dataHoraCotacao;
        }
    }
}
