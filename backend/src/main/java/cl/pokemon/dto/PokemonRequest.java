package cl.pokemon.dto;
import jakarta.validation.constraints.*;
public class PokemonRequest {
 @NotBlank @Size(min=2,max=60) private String nombre; private String tipo; @Min(0) private Integer hp; @Min(0) private Integer ataque; @Min(0) private Integer defensa; @Min(0) private Integer velocidad;
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;} public String getTipo(){return tipo;} public void setTipo(String v){tipo=v;}
 public Integer getHp(){return hp;} public void setHp(Integer v){hp=v;} public Integer getAtaque(){return ataque;} public void setAtaque(Integer v){ataque=v;}
 public Integer getDefensa(){return defensa;} public void setDefensa(Integer v){defensa=v;} public Integer getVelocidad(){return velocidad;} public void setVelocidad(Integer v){velocidad=v;}
}