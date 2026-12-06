package sn.isep.marche.modele;

import java.time.LocalDateTime;
import java.util.List;

/** La fiche commune d'un produit, indépendante des vendeurs (EF-06, EF-07). */
public record Produit(long id, long categorieId, String nom, String description,
                      String marque, LocalDateTime dateCreation, List<Attribut> attributs) {
                        
                       }
