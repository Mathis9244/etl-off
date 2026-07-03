package fr.sdv.etloff.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.sdv.etloff.dao.AdditifDao;
import fr.sdv.etloff.dao.AllergeneDao;
import fr.sdv.etloff.dao.CategorieDao;
import fr.sdv.etloff.dao.IngredientDao;
import fr.sdv.etloff.dao.MarqueDao;
import fr.sdv.etloff.domain.Additif;
import fr.sdv.etloff.domain.Allergene;
import fr.sdv.etloff.domain.Categorie;
import fr.sdv.etloff.domain.Ingredient;
import fr.sdv.etloff.domain.Marque;
import fr.sdv.etloff.etl.ReferenceScanResult;

@Service
public class ReferenceDataService {

    private final CategorieDao categorieDao;
    private final MarqueDao marqueDao;
    private final IngredientDao ingredientDao;
    private final AllergeneDao allergeneDao;
    private final AdditifDao additifDao;
    private final CacheManager cacheManager;

    public ReferenceDataService(
            CategorieDao categorieDao,
            MarqueDao marqueDao,
            IngredientDao ingredientDao,
            AllergeneDao allergeneDao,
            AdditifDao additifDao,
            CacheManager cacheManager) {
        this.categorieDao = categorieDao;
        this.marqueDao = marqueDao;
        this.ingredientDao = ingredientDao;
        this.allergeneDao = allergeneDao;
        this.additifDao = additifDao;
        this.cacheManager = cacheManager;
    }

    @Transactional
    public void bulkLoad(ReferenceScanResult scan) {
        saveAllCategories(scan.categories());
        saveAllMarques(scan.marques());
        saveAllIngredients(scan.ingredients());
        saveAllAllergenes(scan.allergenes());
        saveAllAdditifs(scan.additifs());
    }

    @Cacheable(cacheNames = "categories", key = "#nom.toLowerCase()", unless = "#nom == null || #nom.isBlank()")
    public Categorie findCategorie(String nom) {
        return categorieDao.findByNomIgnoreCase(nom).orElse(null);
    }

    @Cacheable(cacheNames = "marques", key = "#nom.toLowerCase()", unless = "#nom == null || #nom.isBlank()")
    public Marque findMarque(String nom) {
        return marqueDao.findByNomIgnoreCase(nom).orElse(null);
    }

    @Cacheable(cacheNames = "ingredients", key = "#nom.toLowerCase()", unless = "#nom == null || #nom.isBlank()")
    public Ingredient findIngredient(String nom) {
        return ingredientDao.findByNomIgnoreCase(nom).orElse(null);
    }

    @Cacheable(cacheNames = "allergenes", key = "#nom.toLowerCase()", unless = "#nom == null || #nom.isBlank()")
    public Allergene findAllergene(String nom) {
        return allergeneDao.findByNomIgnoreCase(nom).orElse(null);
    }

    @Cacheable(cacheNames = "additifs", key = "#nom.toLowerCase()", unless = "#nom == null || #nom.isBlank()")
    public Additif findAdditif(String nom) {
        return additifDao.findByNomIgnoreCase(nom).orElse(null);
    }

    private void saveAllCategories(Set<String> names) {
        List<Categorie> entities = new ArrayList<>(names.size());
        for (String nom : names) {
            entities.add(new Categorie(nom));
        }
        categorieDao.saveAll(entities).forEach(c -> putInCache("categories", c.getNom(), c));
    }

    private void saveAllMarques(Set<String> names) {
        List<Marque> entities = new ArrayList<>(names.size());
        for (String nom : names) {
            entities.add(new Marque(nom));
        }
        marqueDao.saveAll(entities).forEach(m -> putInCache("marques", m.getNom(), m));
    }

    private void saveAllIngredients(Set<String> names) {
        List<Ingredient> entities = new ArrayList<>(names.size());
        for (String nom : names) {
            entities.add(new Ingredient(nom));
        }
        ingredientDao.saveAll(entities).forEach(i -> putInCache("ingredients", i.getNom(), i));
    }

    private void saveAllAllergenes(Set<String> names) {
        List<Allergene> entities = new ArrayList<>(names.size());
        for (String nom : names) {
            entities.add(new Allergene(nom));
        }
        allergeneDao.saveAll(entities).forEach(a -> putInCache("allergenes", a.getNom(), a));
    }

    private void saveAllAdditifs(Set<String> names) {
        List<Additif> entities = new ArrayList<>(names.size());
        for (String nom : names) {
            entities.add(new Additif(nom));
        }
        additifDao.saveAll(entities).forEach(a -> putInCache("additifs", a.getNom(), a));
    }

    private void putInCache(String cacheName, String nom, Object value) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null && nom != null) {
            cache.put(nom.toLowerCase(), value);
        }
    }
}
