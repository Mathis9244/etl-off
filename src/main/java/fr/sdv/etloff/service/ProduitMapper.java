package fr.sdv.etloff.service;

import java.util.List;

import org.springframework.stereotype.Component;

import fr.sdv.etloff.domain.Additif;
import fr.sdv.etloff.domain.Allergene;
import fr.sdv.etloff.domain.Ingredient;
import fr.sdv.etloff.domain.Produit;
import fr.sdv.etloff.etl.CsvProductRecord;

@Component
public class ProduitMapper {

    private final ReferenceDataService referenceDataService;

    public ProduitMapper(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public Produit toEntity(CsvProductRecord record) {
        if (record == null || record.getNom() == null || record.getNom().isBlank()) {
            return null;
        }
        Produit produit = new Produit();
        produit.setNom(record.getNom());
        produit.setNutritionGradeFr(record.getNutritionGradeFr());
        produit.setIngredientsText(record.getIngredientsRaw());
        produit.setEnergie100g(record.getEnergie100g());
        produit.setGraisse100g(record.getGraisse100g());
        produit.setSucres100g(record.getSucres100g());
        produit.setFibres100g(record.getFibres100g());
        produit.setProteines100g(record.getProteines100g());
        produit.setSel100g(record.getSel100g());
        produit.setVitA100g(record.getVitA100g());
        produit.setVitD100g(record.getVitD100g());
        produit.setVitE100g(record.getVitE100g());
        produit.setVitK100g(record.getVitK100g());
        produit.setVitC100g(record.getVitC100g());
        produit.setVitB1100g(record.getVitB1100g());
        produit.setVitB2100g(record.getVitB2100g());
        produit.setVitPP100g(record.getVitPP100g());
        produit.setVitB6100g(record.getVitB6100g());
        produit.setVitB9100g(record.getVitB9100g());
        produit.setVitB12100g(record.getVitB12100g());
        produit.setCalcium100g(record.getCalcium100g());
        produit.setMagnesium100g(record.getMagnesium100g());
        produit.setIron100g(record.getIron100g());
        produit.setFer100g(record.getFer100g());
        produit.setBetaCarotene100g(record.getBetaCarotene100g());
        produit.setPresenceHuilePalme(record.getPresenceHuilePalme());

        if (record.getCategorie() != null && !record.getCategorie().isBlank()) {
            produit.setCategorie(referenceDataService.findCategorie(record.getCategorie()));
        }
        if (record.getMarque() != null && !record.getMarque().isBlank()) {
            produit.setMarque(referenceDataService.findMarque(record.getMarque()));
        }
        linkIngredients(produit, record.getIngredients());
        linkAllergenes(produit, record.getAllergenes());
        linkAdditifs(produit, record.getAdditifs());
        return produit;
    }

    private void linkIngredients(Produit produit, List<String> names) {
        if (names == null) {
            return;
        }
        for (String name : names) {
            Ingredient ingredient = referenceDataService.findIngredient(name);
            if (ingredient != null) {
                produit.addIngredient(ingredient);
            }
        }
    }

    private void linkAllergenes(Produit produit, List<String> names) {
        if (names == null) {
            return;
        }
        for (String name : names) {
            Allergene allergene = referenceDataService.findAllergene(name);
            if (allergene != null) {
                produit.addAllergene(allergene);
            }
        }
    }

    private void linkAdditifs(Produit produit, List<String> names) {
        if (names == null) {
            return;
        }
        for (String name : names) {
            Additif additif = referenceDataService.findAdditif(name);
            if (additif != null) {
                produit.addAdditif(additif);
            }
        }
    }
}
