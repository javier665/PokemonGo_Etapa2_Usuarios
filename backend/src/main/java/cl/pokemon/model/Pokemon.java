package cl.pokemon.model;
import jakarta.persistence.*;
@Entity @Table(name="pokemons")
public class Pokemon {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String nombre; private String tipo; private Integer hp,ataque,defensa,velocidad;
 public Pokemon(){} public Pokemon(String n,String t,Integer h,Integer a,Integer d,Integer v){nombre=n;tipo=t;hp=h;ataque=a;defensa=d;velocidad=v;}
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getTipo(){return tipo;} public void setTipo(String v){tipo=v;} public Integer getHp(){return hp;} public void setHp(Integer v){hp=v;}
 public Integer getAtaque(){return ataque;} public void setAtaque(Integer v){ataque=v;} public Integer getDefensa(){return defensa;} public void setDefensa(Integer v){defensa=v;}
 public Integer getVelocidad(){return velocidad;} public void setVelocidad(Integer v){velocidad=v;}
}