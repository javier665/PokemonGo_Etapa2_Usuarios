package cl.pokemon.service;
import cl.pokemon.dto.PokemonRequest;import cl.pokemon.model.Pokemon;import cl.pokemon.repository.PokemonRepository;import org.springframework.stereotype.Service;import java.util.*;
@Service public class PokemonService {
 private final PokemonRepository r;public PokemonService(PokemonRepository r){this.r=r;} public List<Pokemon> all(){return r.findAll();}
 public Pokemon get(Long id){return r.findById(id).orElseThrow(()->new NoSuchElementException("Pokémon no encontrado"));}
 private Pokemon map(PokemonRequest x){return new Pokemon(x.getNombre(),x.getTipo(),x.getHp(),x.getAtaque(),x.getDefensa(),x.getVelocidad());}
 public Pokemon create(PokemonRequest x){return r.save(map(x));}
 public Pokemon update(Long id,PokemonRequest x){Pokemon p=get(id);p.setNombre(x.getNombre());p.setTipo(x.getTipo());p.setHp(x.getHp());p.setAtaque(x.getAtaque());p.setDefensa(x.getDefensa());p.setVelocidad(x.getVelocidad());return r.save(p);}
 public void delete(Long id){r.delete(get(id));}
}