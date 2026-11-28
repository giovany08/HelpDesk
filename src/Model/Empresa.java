package Model;

public class Empresa {

    private int idEmpresa;
    private String razaoSocial;
    private String cnpj;
    private String cep;
    private String logradouro;
    private String numero;
    private String bairro;
    private String cidade;
    private String uf;
    
    public Empresa() {
    }

    public Empresa(String razaoSocial, String cnpj) {
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
    }

    public Empresa(int idEmpresa, String razaoSocial, String cnpj) {
        this.idEmpresa = idEmpresa;
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
    }

    public int getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(int idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    public String getCep() {
        return cep; 
    }
    public void setCep(String cep) {
        this.cep = cep; 
    }

    public String getLogradouro() { 
        return logradouro; 
    }
    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro; 
    }

    public String getNumero() {
        return numero; 
    }
    public void setNumero(String numero) { 
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }
    public void setBairro(String bairro) { 
        this.bairro = bairro; 
    }

    public String getCidade() {
        return cidade; 
    }
    public void setCidade(String cidade) { 
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }
    public void setUf(String uf) {
        this.uf = uf; 
    }

    @Override
    public String toString() {
        return razaoSocial;
    }
}