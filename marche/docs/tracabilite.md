# Traçabilité des classes
| Classe | Exigences | Règles |
|---|---|---|
| Utilisateur | EF-01, EF-29 | RG-15 |
| Adresse | EF-04 | - |
| Boutique | EF-02, EF-03 | RG-01, RG-08, RG-15 |
| Categorie | EF-05, EF-10 | RG-08 |
| Produit, Attribut | EF-06, EF-09, EF-10, EF-11, EF-12 | - |
| Offre | EF-07, EF-08, EF-13, EF-14, EF-15 | RG-01, RG-02, RG-03, RG-07 |
| MouvementStock | EF-13 | RG-03 |
| Panier, LignePanier | EF-16 | RG-04 |
| Commande | EF-17, EF-18, EF-19 | RG-06, RG-11, RG-12 |
| SousCommande | EF-17, EF-18, EF-23 | RG-11, RG-12, RG-13 |
| LigneCommande | EF-22, EF-23 | RG-05, RG-08, RG-09 |
| Paiement | EF-20, EF-21, EF-24 | RG-10, RG-11 |
| Expedition, EvenementSuivi | EF-25, EF-26, EF-27 | RG-12, RG-13 |
| Avis | EF-28 | RG-14 |

# Passage objet -> relationnel
- Enumération : colonne ENUM.
- Plusieurs-à-plusieurs (Utilisateur / Role) : table utilisateur_role.
- Auto-association (Categorie) : clé étrangère parent_id.
- Composition : clé étrangère, généralement avec ON DELETE CASCADE.