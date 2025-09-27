package com.jhonicauan.lista8_ramon;

import java.util.Arrays;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonCreator.Mode;
import com.jhonicauan.lista8_ramon.models.Ano;
import com.jhonicauan.lista8_ramon.models.Marca;
import com.jhonicauan.lista8_ramon.models.Modelo;
import com.jhonicauan.lista8_ramon.models.ModeloResponse;
import com.jhonicauan.lista8_ramon.models.Valor;

@RestController
public class CarroController {
    
private RestClient cliente = RestClient.create("https://parallelum.com.br/fipe/api/v1/carros");
  
 
  public Marca buscaMarca(String nome) {
        return Arrays.asList(cliente.get().uri("/marcas").retrieve().body(Marca[].class)).stream().filter(marca -> marca.getNome().equals(nome)).findFirst().orElseThrow(()-> new RuntimeException("Não foi encontrado a marca"));
    }

    public Modelo buscaModelo(Long codigoMarca,String nome) {
        System.out.println("/marcas/"+codigoMarca+"/modelos");
        return cliente.get().uri("/marcas/"+codigoMarca+"/modelos").retrieve().body(ModeloResponse.class).getModelos().stream().filter(modelo -> modelo.getNome().contains(nome)).findFirst().orElseThrow(()-> new RuntimeException("Não foi encontrado o modelo"));
    }

    public Ano buscaAno(Long codigoMarca,Long codigoModelo,String nome) {
        return Arrays.asList(cliente.get().uri("/marcas/"+codigoMarca+"/modelos/"+codigoModelo+"/anos").retrieve().body(Ano[].class)).stream().filter(ano -> ano.getNome().contains(nome)).findFirst().orElseThrow(()-> new RuntimeException("Não foi encontrado o ano"));
    }

    @GetMapping("/{marca}/{modelo}/{ano}")
    public Valor buscarValor(@PathVariable String marca,@PathVariable String modelo,@PathVariable String ano){
        Marca marcaB = buscaMarca(marca);
        Modelo modeloB = buscaModelo(marcaB.getCodigo(),modelo);
        System.out.println(modeloB);
        Ano anoB = buscaAno(marcaB.getCodigo(), modeloB.getCodigo(), ano);
        return cliente.get().uri("/marcas/"+marcaB.getCodigo()+"/modelos/"+modeloB.getCodigo()+"/anos/"+anoB.getCodigo()).retrieve().body(Valor.class);
    }
}
